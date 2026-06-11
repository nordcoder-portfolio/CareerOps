CREATE TABLE companies (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id uuid NOT NULL,
    name varchar(200) NOT NULL,
    website varchar(500) NULL,
    country varchar(120) NULL,
    city varchar(120) NULL,
    industry varchar(120) NULL,
    size varchar(32) NOT NULL DEFAULT 'UNKNOWN',
    description text NULL,
    rating integer NULL,
    notes text NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_at timestamptz NULL,

    CONSTRAINT fk_companies_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_companies_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT chk_companies_size CHECK (size IN (
        'UNKNOWN', 'STARTUP', 'SMALL', 'MEDIUM', 'LARGE', 'ENTERPRISE'
    )),
    CONSTRAINT chk_companies_rating CHECK (rating IS NULL OR rating BETWEEN 1 AND 5)
);

CREATE UNIQUE INDEX uq_companies_owner_lower_name_active
ON companies(owner_id, lower(name))
WHERE deleted_at IS NULL;
