package com.backend.itjob.cv.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OnlineCvPdfRequest {

    @NotBlank(message = "HTML content is required")
    @Size(max = 1_000_000, message = "HTML content is too large")
    private String htmlContent;
}
