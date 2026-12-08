package com.backend.itjob;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MonolithResourcesTest {

    @Test
    void unifiedFlywaySchemaContainsAllDomainTablesAndSeeds() throws Exception {
        ClassPathResource schema = new ClassPathResource("db/migration/V1__init_schema.sql");
        assertTrue(schema.exists());
        String sql = schema.getContentAsString(StandardCharsets.UTF_8);

        List<String> requiredTables = List.of(
                "user_accounts", "refresh_tokens", "email_verifications", "password_resets",
                "skill_categories", "skills", "companies", "company_images", "employers",
                "candidate_profiles", "candidate_educations", "candidate_experiences",
                "candidate_projects", "candidate_certifications", "candidate_skills", "candidate_social_links",
                "cv_templates", "files", "cvs", "cv_norm",
                "cv_norm_snapshot", "job_norm_snapshot",
                "interview_practice_questions",
                "job_categories", "job_posts", "job_post_norms", "job_skills", "saved_jobs", "job_views",
                "industries", "job_industries",
                "applications", "application_status_history", "application_notes",
                "job_requirements", "cv_documents", "cv_items", "match_results", "match_batches"
        );

        for (String table : requiredTables) {
            assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS " + table), "Missing table: " + table);
        }

        assertTrue(sql.contains("CREATE EXTENSION IF NOT EXISTS vector"));
        assertTrue(sql.contains("INSERT INTO industries"));
        assertTrue(sql.contains("INSERT INTO skill_categories"));
        assertTrue(sql.contains("INSERT INTO skills"));
        assertTrue(sql.contains("INSERT INTO job_categories"));
        assertTrue(sql.contains("INSERT INTO interview_practice_questions"));
    }

    @Test
    void fontsAndMybatisMappersExistOnClasspath() {
        assertTrue(new ClassPathResource("fonts/NotoSans-Regular.ttf").exists());
        assertTrue(new ClassPathResource("fonts/NotoSans-Bold.ttf").exists());
        assertTrue(new ClassPathResource("mapper/CVDbMapper.xml").exists());
        assertTrue(new ClassPathResource("mapper/JobPostDbMapper.xml").exists());
        assertTrue(new ClassPathResource("mapper/SkillDbMapper.xml").exists());
    }
}
