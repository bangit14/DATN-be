package com.backend.itjob.application.dto.request;

import com.backend.itjob.application.enums.ApplicationStatus;
import lombok.Data;

@Data
public class UpdateApplicationStatusRequest {
    private ApplicationStatus status;
    private String note;
}