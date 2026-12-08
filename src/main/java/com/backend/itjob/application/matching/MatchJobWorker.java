package com.backend.itjob.application.matching;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessage;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import com.backend.itjob.job.service.JdIndexer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Consumes {@link MatchJobProducer#STREAM} through a consumer group. A job is ACKed only after it succeeds (or has
 * failed {@code max-attempts} times); otherwise it stays pending and is re-claimed once idle, which doubles as backoff.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchJobWorker {

    static final String GROUP = "match-workers";

    private final StringRedisTemplate redis;
    private final ApplicationMatcher matcher;
    private final JdIndexer jdIndexer;

    @Value("${matching.worker.concurrency:1}")
    private int concurrency;
    @Value("${matching.worker.max-attempts:3}")
    private int maxAttempts;
    // Must exceed the AI read timeout, or a slow job is claimed by a second consumer while still running.
    @Value("${matching.worker.reclaim-idle-seconds:120}")
    private long reclaimIdleSeconds;

    private volatile boolean running = true;
    private ExecutorService pool;

    @PostConstruct
    void start() {
        pool = Executors.newFixedThreadPool(concurrency);
        String host = hostName();
        for (int i = 0; i < concurrency; i++) {
            String consumer = "worker-" + host + "-" + i;
            pool.submit(() -> loop(consumer));
        }
    }

    @PreDestroy
    void stop() {
        running = false;
        pool.shutdown();
    }

    private void loop(String consumer) {
        boolean groupReady = false;
        var options = StreamReadOptions.empty().count(1).block(Duration.ofSeconds(5));
        while (running) {
            try {
                if (!groupReady) {
                    ensureGroup();
                    groupReady = true;
                }
                List<MapRecord<String, Object, Object>> records = redis.opsForStream().read(
                        Consumer.from(GROUP, consumer), options,
                        StreamOffset.create(MatchJobProducer.STREAM, ReadOffset.lastConsumed()));
                if (records == null || records.isEmpty()) {
                    reclaimStale(consumer); // idle: pick up jobs whose consumer died or that failed earlier
                    continue;
                }
                records.forEach(r -> handle(r, 1));
            } catch (Exception e) {
                if (!running) return;
                log.warn("Match worker {} error, retrying in 2s: {}", consumer, e.getMessage());
                groupReady = false;
                sleep(2000);
            }
        }
    }

    private void reclaimStale(String consumer) {
        var ops = redis.opsForStream();
        var pending = ops.pending(MatchJobProducer.STREAM, GROUP, Range.unbounded(), 10);
        if (pending == null) return;
        for (PendingMessage pm : pending) {
            if (pm.getElapsedTimeSinceLastDelivery().getSeconds() < reclaimIdleSeconds) continue;
            int attempt = (int) pm.getTotalDeliveryCount() + 1;
            List<MapRecord<String, Object, Object>> claimed = ops.claim(MatchJobProducer.STREAM, GROUP, consumer,
                    Duration.ofSeconds(reclaimIdleSeconds), pm.getId());
            claimed.forEach(r -> handle(r, attempt));
        }
    }

    private void handle(MapRecord<String, Object, Object> record, int attempt) {
        boolean jd = record.getValue().containsKey(MatchJobProducer.JOB_POST);
        String what = jd ? "JD of job post" : "match for application";
        UUID id;
        try {
            id = UUID.fromString(String.valueOf(record.getValue().get(jd ? MatchJobProducer.JOB_POST : MatchJobProducer.APPLICATION)));
        } catch (IllegalArgumentException e) {
            log.error("Dropping malformed match job {}", record.getId());
            ack(record);
            return;
        }
        try {
            if (jd) jdIndexer.index(id);
            else matcher.match(id);
            ack(record);
        } catch (Exception e) {
            if (attempt >= maxAttempts) {
                log.error("AI {} {} failed after {} attempts: {}", what, id, attempt, e.getMessage());
                if (jd) jdIndexer.markFailed(id, e.getMessage());
                else matcher.markFailed(id, e.getMessage());
                ack(record);
            } else {
                log.warn("AI {} {} failed (attempt {}), will retry: {}", what, id, attempt, e.getMessage());
            }
        }
    }

    private void ack(MapRecord<String, Object, Object> record) {
        redis.opsForStream().acknowledge(MatchJobProducer.STREAM, GROUP, record.getId());
    }

    private void ensureGroup() {
        try {
            redis.opsForStream().createGroup(MatchJobProducer.STREAM, ReadOffset.from("0"), GROUP);
        } catch (Exception e) {
            if (!String.valueOf(e.getMessage()).contains("BUSYGROUP") && !String.valueOf(e.getCause()).contains("BUSYGROUP")) {
                throw e;
            }
        }
    }

    private static String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "local";
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
