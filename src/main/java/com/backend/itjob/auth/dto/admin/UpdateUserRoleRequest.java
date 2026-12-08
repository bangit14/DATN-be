package com.backend.itjob.auth.dto.admin;

import com.backend.itjob.auth.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRoleRequest {
    private Role role;
}
