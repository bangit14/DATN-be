package com.backend.itjob.profile.dto.request;

import com.backend.itjob.profile.enums.Gender;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployerUpdateRequest {
    private String name;
    private Gender gender;
    private String position;
}
