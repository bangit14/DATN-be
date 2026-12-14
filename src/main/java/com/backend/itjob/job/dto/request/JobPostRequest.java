package com.backend.itjob.job.dto.request;

import com.backend.itjob.job.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    // Pay, openings and deadline from the job form; null = not given (an update keeps the stored value).
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private Boolean salaryNegotiable;
    private String currency;
    private Integer vacancies;
    /** Last day to apply: the post expires at the end of that day (Vietnam time). */
    private LocalDate deadline;

    // Danh sách kỹ năng yêu cầu
    private List<JobSkillRequest> skills;
}
