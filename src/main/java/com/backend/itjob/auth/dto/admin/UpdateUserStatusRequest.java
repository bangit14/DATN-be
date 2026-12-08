package com.backend.itjob.auth.dto.admin;

import com.backend.itjob.auth.enums.AccountStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserStatusRequest {
    private AccountStatus status;
}
