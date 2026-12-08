package com.backend.itjob.cv.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OnlineCvRequest {

    @NotBlank(message = "CV name is required")
    @Size(max = 255, message = "CV name must not exceed 255 characters")
    private String cvName;

    @NotBlank(message = "Template key is required")
    @Size(max = 100, message = "Template key must not exceed 100 characters")
    private String templateKey;

    @NotBlank(message = "CV content is required")
    @Size(max = 500_000, message = "CV content is too large")
    private String contentJson;
}
