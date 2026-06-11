CREATE TABLE interviews (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id uuid NOT NULL,
    application_id uuid NOT NULL,
    type varchar(32) NOT NULL,
    status varchar(32) NOT NULL DEFAULT 'PLANNED',
    scheduled_at timestamptz NOT NULL,
    duration_minutes integer NULL,
    interviewer_name varchar(160) NULL,
    interviewer_role varchar(160) NULL,
    meeting_link varchar(800) NULL,
    preparation_notes text NULL,
    feedback text NULL,
    result varchar(32) NOT NULL DEFAULT 'UNKNOWN',
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_interviews_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_interviews_application
        FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE RESTRICT,
    CONSTRAINT chk_interviews_type CHECK (type IN (
        'HR_SCREENING', 'TECHNICAL', 'LIVE_CODING', 'SYSTEM_DESIGN',
        'TEAM_FIT', 'FINAL', 'OFFER_DISCUSSION', 'OTHER'
    )),
    CONSTRAINT chk_interviews_status CHECK (status IN (
        'PLANNED', 'COMPLETED', 'CANCELLED', 'RESCHEDULED', 'NO_SHOW'
    )),
    CONSTRAINT chk_interviews_result CHECK (result IN (
        'UNKNOWN', 'PASSED', 'FAILED', 'WAITING', 'CANCELLED'
    )),
    CONSTRAINT chk_interviews_duration CHECK (
        duration_minutes IS NULL OR duration_minutes > 0
    )
);
