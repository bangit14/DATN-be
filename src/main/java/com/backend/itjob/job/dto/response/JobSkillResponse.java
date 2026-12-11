package com.backend.itjob.job.dto.response;

import com.backend.itjob.job.enums.ImportanceLevel;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSkillResponse {
    private Long id;
    private Long skillId;                // FK sang bảng skills
    private String skillName;            // hiển thị ra cho FE
    private ImportanceLevel importanceLevel;
    private String note;
}
