-- ============================================================================
-- V6: Persistent DB table for hourly scheduled Employer Talent Pool AI matching
-- ============================================================================

CREATE TABLE IF NOT EXISTS talent_pool_matches (
    id                  BIGSERIAL PRIMARY KEY,
    job_id              BIGINT NOT NULL REFERENCES jobs (id) ON DELETE CASCADE,
    cv_id               BIGINT NOT NULL REFERENCES cvs (id) ON DELETE CASCADE,
    candidate_user_id   BIGINT REFERENCES user_accounts (id) ON DELETE CASCADE,
    jd_hash             TEXT NOT NULL DEFAULT '',
    match_status        TEXT NOT NULL DEFAULT 'PENDING',
    match_score         DOUBLE PRECISION,
    match_level         INTEGER,
    match_explanation   TEXT,
    match_model_version TEXT,
    matched_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_talent_pool_matches_job_cv UNIQUE (job_id, cv_id)
);

CREATE INDEX IF NOT EXISTS idx_talent_pool_matches_job_rank
    ON talent_pool_matches (job_id, match_status, match_level DESC, match_score DESC);

CREATE INDEX IF NOT EXISTS idx_talent_pool_matches_cv
    ON talent_pool_matches (cv_id);
