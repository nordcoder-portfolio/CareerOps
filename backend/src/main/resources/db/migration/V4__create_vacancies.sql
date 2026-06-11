CREATE TABLE vacancies (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id uuid NOT NULL,
    company_id uuid NOT NULL,
    title varchar(240) NOT NULL,
    level varchar(32) NOT NULL DEFAULT 'UNKNOWN',
    employment_type varchar(32) NOT NULL DEFAULT 'UNKNOWN',
    remote_type varchar(32) NOT NULL DEFAULT 'UNKNOWN',
    location varchar(240) NULL,
    salary_min numeric(14, 2) NULL,
    salary_max numeric(14, 2) NULL,
    currency varchar(8) NULL,
    source varchar(120) NULL,
    source_url varchar(800) NULL,
    description text NULL,
    status varchar(32) NOT NULL DEFAULT 'SAVED',
    priority varchar(32) NOT NULL DEFAULT 'MEDIUM',
    deadline_at timestamptz NULL,
    archived_at timestamptz NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_at timestamptz NULL,

    CONSTRAINT fk_vacancies_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_vacancies_company
        FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE RESTRICT,
    CONSTRAINT chk_vacancies_title_not_blank CHECK (length(trim(title)) > 0),
    CONSTRAINT chk_vacancies_level CHECK (level IN (
        'INTERN', 'JUNIOR', 'JUNIOR_PLUS', 'MIDDLE', 'SENIOR', 'LEAD', 'UNKNOWN'
    )),
    CONSTRAINT chk_vacancies_employment_type CHECK (employment_type IN (
        'FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP', 'FREELANCE', 'UNKNOWN'
    )),
    CONSTRAINT chk_vacancies_remote_type CHECK (remote_type IN (
        'REMOTE', 'HYBRID', 'OFFICE', 'UNKNOWN'
    )),
    CONSTRAINT chk_vacancies_status CHECK (status IN (
        'SAVED', 'READY_TO_APPLY', 'APPLIED', 'SCREENING', 'INTERVIEWING',
        'TEST_TASK', 'OFFER', 'REJECTED', 'WITHDRAWN', 'ARCHIVED'
    )),
    CONSTRAINT chk_vacancies_priority CHECK (priority IN (
        'LOW', 'MEDIUM', 'HIGH', 'DREAM'
    )),
    CONSTRAINT chk_vacancies_salary_min CHECK (salary_min IS NULL OR salary_min >= 0),
    CONSTRAINT chk_vacancies_salary_max CHECK (salary_max IS NULL OR salary_max >= 0),
    CONSTRAINT chk_vacancies_salary_range CHECK (
        salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max
    ),
    CONSTRAINT chk_vacancies_salary_currency CHECK (
        (salary_min IS NULL AND salary_max IS NULL) OR currency IS NOT NULL
    )
);
