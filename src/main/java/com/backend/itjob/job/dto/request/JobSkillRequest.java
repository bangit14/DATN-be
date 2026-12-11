package com.backend.itjob.job.dto.request;

import com.backend.itjob.job.enums.ImportanceLevel;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSkillRequest {
    private String skillName;        // có thể FE gửi skillName hoặc skillId
    private String skillId;          // Long dạng String (do FE gửi)
    private ImportanceLevel importanceLevel;
    private String note;
}
