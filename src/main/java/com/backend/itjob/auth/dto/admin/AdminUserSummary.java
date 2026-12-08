package com.backend.itjob.auth.dto.admin;

import com.backend.itjob.auth.enums.AccountStatus;
import com.backend.itjob.auth.enums.AccountType;
import com.backend.itjob.auth.enums.Role;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserSummary {
    private UUID id;
    private String email;
    private Role role;
    private AccountType accountType;
    private AccountStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
