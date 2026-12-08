package com.backend.itjob.job.dto.response;

import java.util.List;

/**
 * Form fields read from an uploaded JD file, for the employer to review before posting.
 * jdText goes back unchanged in the create request: it is what candidates read and what the AI already indexed.
 */
public record JdDraftResponse(String jdText, String title, String level, String requirements, List<Skill> skills) {

    public record Skill(String skillId, String skillName, String importanceLevel, boolean isMustHave) {
    }
}
