CREATE TABLE contacts (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id uuid NOT NULL,
    company_id uuid NULL,
    name varchar(200) NOT NULL,
    role varchar(160) NULL,
    email varchar(320) NULL,
    telegram varchar(120) NULL,
    linkedin_url varchar(800) NULL,
    notes text NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_at timestamptz NULL,

    CONSTRAINT fk_contacts_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_contacts_company
        FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE SET NULL,
    CONSTRAINT chk_contacts_name_not_blank CHECK (length(trim(name)) > 0)
);
