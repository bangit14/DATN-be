package com.backend.itjob.common.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import feign.form.FormData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * AI CV<->JD scoring service (api.md). It keeps its own tables (doc, item, score); the backend only calls this API.
 * jd_id = jobs.id, cv_id = cvs.id. The AI hashes each file: same id + same text = no new extraction, so sending
 * the files on every call is cheap and never hits the 404 "send the file" case.
 */
@FeignClient(name = "ai-match-service", url = "${integrations.ai-match.base-url}")
public interface AiMatchClient {

    @PostMapping(value = "/score", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ScoreResponse score(@RequestPart("jd_id") String jdId, @RequestPart("jd_file") FormData jdFile,
                        @RequestPart("cv_id") String cvId, @RequestPart("cv_file") FormData cvFile);

    /** Text sent as a .txt upload: both JD paths (form, uploaded file) and the CV snapshot go to the AI this way. */
    static FormData txt(String name, String text) {
        return new FormData("text/plain", name + ".txt", text.getBytes(StandardCharsets.UTF_8));
    }

    record ScoreResponse(Double score, Integer level,
                         @JsonProperty("level_name") String levelName,
                         Explanation explanation,
                         @JsonProperty("model_version") String modelVersion) {
    }

    record RequirementMatch(String requirement,
                            String type,
                            Boolean required,
                            Double weight,
                            Double coverage,
                            Boolean met,
                            String evidence) {
    }

    record Explanation(String summary, List<RequirementMatch> requirements, List<String> gaps) {
    }
}
