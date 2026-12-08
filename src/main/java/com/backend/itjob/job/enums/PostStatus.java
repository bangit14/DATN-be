package com.backend.itjob.job.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum PostStatus {
    PENDING("PENDING"),
    ACTIVE("ACTIVE"),
    REJECTED("REJECTED"),
    HIDDEN("HIDDEN"),
    EXPIRED("EXPIRED"),
    /** JD only the AI uses (pipeline upload, JD file not posted yet): never listed or counted in the portal. */
    AI_ONLY("AI_ONLY");

    @EnumValue
    @JsonValue
    private final String value;

    PostStatus(String value) {
        this.value = value;
    }
}
