package com.backend.itjob;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.backend.itjob.application.entity.Application;
import com.backend.itjob.common.config.AuditMetaObjectHandler;
import com.backend.itjob.common.config.PostgresJsonbTypeHandler;
import com.backend.itjob.common.core.enums.FilterOpEnum;
import com.backend.itjob.job.entity.JobPost;
import com.backend.itjob.job.entity.JobPostNorm;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MonolithResourcesTest {

    @Test
    void unifiedFlywaySchemaContainsAllDomainTablesAndSeeds() throws Exception {
        ClassPathResource schema = new ClassPathResource("db/migration/V1__init_schema.sql");
        assertTrue(schema.exists());
        String sql = schema.getContentAsString(StandardCharsets.UTF_8);

        List<String> requiredTables = List.of(
                "user_accounts",
                "industries", "job_categories", "skill_categories", "skills",
                "companies", "employers",
                "candidate_profiles", "candidate_educations", "candidate_experiences", "candidate_skills",
                "cv_templates", "cvs", "cv_norms",
                "jobs", "job_norms", "job_skills",
                "applications", "application_histories", "notifications"
        );

        for (String table : requiredTables) {
            assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS " + table), "Missing table: " + table);
        }

        // Verify eliminated/merged/renamed tables are no longer created
        for (String removed : List.of("refresh_tokens", "verification_tokens", "company_images",
                "email_verifications", "password_resets",
                "candidate_projects", "candidate_certifications", "candidate_social_links",
                "cv_norm_snapshot", "job_norm_snapshot", "application_notes",
                "interview_schedules", "interview_practice_questions",
                "saved_jobs", "job_views", "job_posts", "job_post_norms",
                "job_requirements", "cv_documents", "cv_items", "match_results", "match_batches")) {
            assertFalse(sql.contains("CREATE TABLE IF NOT EXISTS " + removed),
                    "Merged/removed table must not exist: " + removed);
        }

        assertFalse(sql.contains("UUID PRIMARY KEY"), "All primary keys must be BIGINT, not UUID");
        assertTrue(sql.contains("CREATE EXTENSION IF NOT EXISTS vector"));
        assertTrue(sql.contains("CREATE EXTENSION IF NOT EXISTS pg_trgm"));
        assertFalse(sql.contains("uk_employers_company_id"), "1-employer-per-company unique index must not exist");
        assertTrue(sql.contains("uk_cvs_one_default_per_user"));
        assertTrue(sql.contains("set_updated_at_timestamp()"));

        List<String> expectedForeignKeys = List.of(
                "fk_employers_user", "fk_candidate_profiles_user",
                "fk_cvs_user", "fk_cvs_template",
                "fk_cv_norms_cv", "fk_jobs_company", "fk_jobs_posted_by",
                "fk_applications_job", "fk_applications_employer_user",
                "fk_applications_candidate_user", "fk_applications_cv"
        );
        for (String fk : expectedForeignKeys) {
            assertTrue(sql.contains(fk), "Missing FK constraint in unified V1: " + fk);
        }

        assertTrue(sql.contains("INSERT INTO industries"));
        assertTrue(sql.contains("INSERT INTO skill_categories"));
        assertTrue(sql.contains("INSERT INTO skills"));
        assertTrue(sql.contains("INSERT INTO job_categories"));
        assertTrue(sql.contains("INSERT INTO cv_templates"));

        assertFalse(new ClassPathResource("db/migration/V2__refine_schema.sql").exists(),
                "Schema must be unified into V1__init_schema.sql without separate V2");
    }

    @Test
    void fontsAndMybatisMappersExistOnClasspath() {
        assertTrue(new ClassPathResource("fonts/NotoSans-Regular.ttf").exists());
        assertTrue(new ClassPathResource("fonts/NotoSans-Bold.ttf").exists());
        assertTrue(new ClassPathResource("mapper/CVDbMapper.xml").exists());
        assertTrue(new ClassPathResource("mapper/JobPostDbMapper.xml").exists());
        assertTrue(new ClassPathResource("mapper/SkillDbMapper.xml").exists());
    }

    @Test
    void jobPostNormMapsAllJsonbColumnsWithTypeHandler() throws Exception {
        TableName tableName = JobPostNorm.class.getAnnotation(TableName.class);
        assertNotNull(tableName);
        assertTrue(tableName.autoResultMap());

        for (String fieldName : List.of("skillsNorm", "educationLevels", "majors", "domains", "workModesNorm", "locationsNorm")) {
            Field field = JobPostNorm.class.getDeclaredField(fieldName);
            TableField tf = field.getAnnotation(TableField.class);
            assertNotNull(tf, "Missing @TableField on " + fieldName);
            assertTrue(tf.exist(), fieldName + " must not be marked exist=false");
            assertEquals(PostgresJsonbTypeHandler.class, tf.typeHandler(), fieldName + " must use PostgresJsonbTypeHandler");
        }
    }

    @Test
    void auditMetaObjectHandlerAndFilterOperatorsBehaveCorrectly() {
        assertEquals(">=", FilterOpEnum.AT_LEAST.getSqlOp());
        assertEquals("<=", FilterOpEnum.AT_BEST.getSqlOp());

        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, JobPost.class);
        TableInfoHelper.initTableInfo(assistant, Application.class);

        AuditMetaObjectHandler handler = new AuditMetaObjectHandler();
        JobPost post = new JobPost();
        MetaObject meta = SystemMetaObject.forObject(post);
        handler.insertFill(meta);
        assertNotNull(post.getCreatedAt());
        assertNotNull(post.getUpdatedAt());

        Instant initialUpdated = post.getUpdatedAt().minusSeconds(60);
        post.setUpdatedAt(initialUpdated);
        handler.updateFill(meta);
        assertTrue(post.getUpdatedAt().isAfter(initialUpdated));

        Application app = new Application();
        MetaObject appMeta = SystemMetaObject.forObject(app);
        handler.insertFill(appMeta);
        assertNotNull(app.getAppliedAt());
        assertNotNull(app.getUpdatedAt());
        assertNull(app.getViewedAt(), "viewedAt must stay null on application insert");
    }
}
