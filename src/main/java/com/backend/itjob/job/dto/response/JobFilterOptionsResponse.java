package com.backend.itjob.job.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobFilterOptionsResponse {
    private List<IndustryOption> industries;
    private List<OptionCount> locations;
    private List<OptionCount> levels;
    private List<OptionCount> workModes;
    private List<SkillOption> skills;
    private List<CompanyOption> companies;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IndustryOption {
        private Long id;
        private String name;
        private long count;
        private List<String> positions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionCount {
        private String value;
        private String label;
        private long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillOption {
        private Long id;
        private String name;
        private String category;
        private long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyOption {
        private Long id;
        private String name;
        private long count;
    }
}
