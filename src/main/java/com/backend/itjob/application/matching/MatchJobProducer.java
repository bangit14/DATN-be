package com.backend.itjob.application.matching;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MatchJobProducer {

    public static final String STREAM = "match-jobs";
    private static final long MAX_STREAM_LEN = 10_000;

    private final StringRedisTemplate redis;

    public static final String APPLICATION = "applicationId";
    public static final String JOB_POST = "jobPostId";

    /** Queues scoring of one application once the surrounding transaction commits. */
    public void enqueueAfterCommit(UUID applicationId) {
        afterCommit(Map.of(APPLICATION, applicationId.toString()));
    }

    /** Queues AI indexing of an approved job post's JD (then re-scoring of its older applications). */
    public void enqueueJdAfterCommit(UUID jobPostId) {
        afterCommit(Map.of(JOB_POST, jobPostId.toString()));
    }

    // The worker must never see an uncommitted row.
    private void afterCommit(Map<String, String> job) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            enqueue(job);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                enqueue(job);
            }
        });
    }

    // ponytail: if Redis is down here the application stays PENDING with no job; add a sweeper over PENDING rows if that matters.
    private void enqueue(Map<String, String> job) {
        try {
            var ops = redis.opsForStream();
            ops.add(StreamRecords.string(job).withStreamKey(STREAM));
            ops.trim(STREAM, MAX_STREAM_LEN, true);
        } catch (Exception e) {
            log.error("Could not enqueue match job {}: {}", job, e.getMessage());
        }
    }
}
