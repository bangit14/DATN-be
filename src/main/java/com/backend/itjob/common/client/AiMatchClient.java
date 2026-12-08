package com.backend.itjob.common.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/** FastAPI CV<->JD matching service sharing it_job_db (job_posts, job_requirements, cv_documents, match_results). */
@FeignClient(name = "ai-match-service", url = "${integrations.ai-match.base-url}")
public interface AiMatchClient {

    @PostMapping("/v1/match")
    MatchResponse match(@RequestBody MatchRequest request);

    @PostMapping("/v1/jds")
    JdResponse registerJd(@RequestBody JdRequest request);

    @PostMapping(value = "/v1/jds/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    JdFileResponse registerJdFile(@RequestPart("file") MultipartFile file);

    record JdFileResponse(String id, String level,
                          @JsonProperty("jd_text") String jdText,
                          List<Requirement> requirements) {
    }

    record Requirement(String text, String type, boolean required) {
    }

    record JdRequest(@JsonProperty("jd_id") String jdId, @JsonProperty("jd_text") String jdText, @JsonProperty("jd_name") String jdName) {
    }

    record JdResponse(String id, @JsonProperty("jd_hash") String jdHash) {
    }

    record MatchRequest(@JsonProperty("cv_text") String cvText,
                        @JsonProperty("jd_id") String jdId,
                        @JsonProperty("cv_name") String cvName,
                        @JsonProperty("include_entities") boolean includeEntities) {
    }

    record MatchResponse(BigDecimal score, Integer level, String explanation,
                         @JsonProperty("jd_hash") String jdHash,
                         @JsonProperty("cv_id") String cvId) {
    }
}
