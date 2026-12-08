package com.backend.itjob.common.client;

import com.backend.itjob.cv.dto.CvNlpRequest;
import com.backend.itjob.cv.dto.CvNlpResultDto;
import com.backend.itjob.job.dto.request.ProcessPostRequest;
import com.backend.itjob.job.dto.response.ProcessPostResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ai-nlp-service", url = "${integrations.ai-nlp.base-url}")
public interface AiNlpClient {

    @PostMapping("/api/nlp/v1/process-cv")
    CvNlpResultDto processCv(@RequestBody CvNlpRequest request);

    @PostMapping("/api/nlp/v1/process-post")
    ProcessPostResponse processJob(@RequestBody ProcessPostRequest request);
}
