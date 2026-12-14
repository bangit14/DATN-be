package com.backend.itjob.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Admin takes a post down; the employer sees the reason. */
public record RemovePostRequest(
        @NotBlank(message = "Vui lòng nhập lý do gỡ tin")
        @Size(max = 1000, message = "Lý do tối đa 1000 ký tự")
        String reason) {
}
