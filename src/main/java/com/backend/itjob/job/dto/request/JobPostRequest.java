package com.backend.itjob.job.dto.request;

import com.backend.itjob.job.enums.WorkMode;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostRequest {
    private String title;
    private String position;
    private String description;
    private String requirements;
    private String benefits;
    private String level;
    /** jd_text returned by POST /employer/jd-file; null = the JD is built from the form fields. */
    private String jdText;
    private String duration;
    private String location;
    private WorkMode workMode;

    // Danh sách kỹ năng yêu cầu
    private List<JobSkillRequest> skills;
}
