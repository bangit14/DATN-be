package com.backend.itjob.auth.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum Role {
    ADMIN("ADMIN"),
    EMPLOYER("EMPLOYER"),
    CANDIDATE("CANDIDATE");

    @EnumValue
    @JsonValue
    private final String value;

    Role(String value) {
        this.value = value;
    }

    /** Blank or unknown -> CANDIDATE, the only role a user can sign up with. */
    @JsonCreator
    public static Role fromValue(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        for (Role r : values()) {
            if (r.value.equals(normalized)) {
                return r;
            }
        }
        return CANDIDATE;
    }
}
