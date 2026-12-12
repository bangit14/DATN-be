package com.backend.itjob.profile.dto.request.candidate;



import com.backend.itjob.profile.enums.Gender;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateUpdateRequest {
    private String fullName;
    private String avatarUrl;
    private String cvUrl;
    private String headline;
    private LocalDate dob;
    private Gender gender;
    private String phone;
    private String address;
    private String bio;
    private String summary;
    private List<Map<String, String>> languages;
    private Integer experienceYears;
    private BigDecimal currentSalary;
    private BigDecimal expectedSalaryMin;
    private BigDecimal expectedSalaryMax;
    private Boolean openToWork;
    private String profileVisibility;
}
