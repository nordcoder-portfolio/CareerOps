CREATE TABLE timeline_events (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id uuid NOT NULL,
    entity_type varchar(32) NOT NULL,
    entity_id uuid NOT NULL,
    event_type varchar(64) NOT NULL,
    title varchar(240) NOT NULL,
    description text NULL,
    occurred_at timestamptz NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_timeline_events_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_timeline_events_entity_type CHECK (entity_type IN (
        'COMPANY', 'VACANCY', 'APPLICATION', 'INTERVIEW', 'CONTACT', 'USER'
    )),
    CONSTRAINT chk_timeline_events_event_type CHECK (event_type IN (
        'COMPANY_CREATED', 'COMPANY_UPDATED', 'COMPANY_DELETED',
        'VACANCY_CREATED', 'VACANCY_UPDATED', 'VACANCY_STATUS_CHANGED',
        'VACANCY_ARCHIVED', 'VACANCY_DELETED',
        'APPLICATION_CREATED', 'APPLICATION_UPDATED', 'APPLICATION_STATUS_CHANGED',
        'APPLICATION_DELETED',
        'INTERVIEW_SCHEDULED', 'INTERVIEW_UPDATED', 'INTERVIEW_COMPLETED',
        'INTERVIEW_CANCELLED', 'INTERVIEW_DELETED',
        'CONTACT_CREATED', 'CONTACT_UPDATED', 'CONTACT_DELETED',
        'USER_REGISTERED'
    )),
    CONSTRAINT chk_timeline_events_title_not_blank CHECK (length(trim(title)) > 0)
);
