CREATE TABLE applications (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id uuid NOT NULL,
    vacancy_id uuid NOT NULL,
    status varchar(32) NOT NULL DEFAULT 'SUBMITTED',
    applied_at timestamptz NULL,
    resume_version varchar(120) NULL,
    cover_letter text NULL,
    contact_email varchar(320) NULL,
    next_action_at timestamptz NULL,
    next_action_note text NULL,
    rejection_reason text NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_applications_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_vacancy
        FOREIGN KEY (vacancy_id) REFERENCES vacancies(id) ON DELETE RESTRICT,
    CONSTRAINT chk_applications_status CHECK (status IN (
        'DRAFT', 'SUBMITTED', 'SCREENING', 'INTERVIEWING', 'TEST_TASK',
        'OFFER', 'REJECTED', 'WITHDRAWN', 'CLOSED'
    ))
);

CREATE UNIQUE INDEX uq_applications_owner_vacancy_active
ON applications(owner_id, vacancy_id)
WHERE status NOT IN ('REJECTED', 'WITHDRAWN', 'CLOSED');
