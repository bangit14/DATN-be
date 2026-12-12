package com.backend.itjob.job.dto.response;

import java.util.List;

/**
 * Form fields read from an uploaded JD file, for the employer to review before posting. A field the file does not
 * state is null, so the form keeps its own value. jdText goes back unchanged in the create request: it is what
 * candidates read and what the AI scores.
 * level, workMode, location use the job form's own option values; deadline is yyyy-MM-dd; salaries are whole amounts.
 */
public record JdDraftResponse(String jdText, String title, String level, String description, String requirements,
                              String benefits, String location, String workMode, Long minSalary, Long maxSalary,
                              String currency, Boolean salaryNegotiable, Integer vacancies, String deadline,
                              List<Skill> skills) {

    public record Skill(String skillId, String skillName, String importanceLevel, boolean isMustHave) {
    }
}
