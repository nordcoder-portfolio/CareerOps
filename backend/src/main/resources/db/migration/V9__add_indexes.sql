CREATE INDEX idx_companies_owner_created_at
ON companies(owner_id, created_at DESC)
WHERE deleted_at IS NULL;

CREATE INDEX idx_companies_owner_country
ON companies(owner_id, country)
WHERE deleted_at IS NULL;

CREATE INDEX idx_companies_owner_industry
ON companies(owner_id, industry)
WHERE deleted_at IS NULL;

CREATE INDEX idx_vacancies_owner_status
ON vacancies(owner_id, status)
WHERE deleted_at IS NULL;

CREATE INDEX idx_vacancies_owner_company
ON vacancies(owner_id, company_id)
WHERE deleted_at IS NULL;

CREATE INDEX idx_vacancies_owner_created_at
ON vacancies(owner_id, created_at DESC)
WHERE deleted_at IS NULL;

CREATE INDEX idx_vacancies_owner_deadline
ON vacancies(owner_id, deadline_at)
WHERE deleted_at IS NULL AND deadline_at IS NOT NULL;

CREATE INDEX idx_vacancies_owner_priority
ON vacancies(owner_id, priority)
WHERE deleted_at IS NULL;

CREATE INDEX idx_applications_owner_status
ON applications(owner_id, status);

CREATE INDEX idx_applications_owner_next_action
ON applications(owner_id, next_action_at)
WHERE next_action_at IS NOT NULL;

CREATE INDEX idx_applications_owner_created_at
ON applications(owner_id, created_at DESC);

CREATE INDEX idx_interviews_owner_scheduled_at
ON interviews(owner_id, scheduled_at);

CREATE INDEX idx_interviews_owner_status_scheduled_at
ON interviews(owner_id, status, scheduled_at);

CREATE INDEX idx_interviews_owner_application
ON interviews(owner_id, application_id);

CREATE INDEX idx_contacts_owner_company
ON contacts(owner_id, company_id)
WHERE deleted_at IS NULL;

CREATE INDEX idx_contacts_owner_name
ON contacts(owner_id, lower(name))
WHERE deleted_at IS NULL;

CREATE INDEX idx_contacts_owner_created_at
ON contacts(owner_id, created_at DESC)
WHERE deleted_at IS NULL;

CREATE INDEX idx_timeline_owner_occurred_at
ON timeline_events(owner_id, occurred_at DESC);

CREATE INDEX idx_timeline_owner_entity
ON timeline_events(owner_id, entity_type, entity_id, occurred_at DESC);

CREATE INDEX idx_timeline_owner_event_type
ON timeline_events(owner_id, event_type, occurred_at DESC);
