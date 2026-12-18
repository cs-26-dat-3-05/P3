CREATE TABLE case_details (
    case_id                       BIGINT       PRIMARY KEY REFERENCES cases(id) ON DELETE CASCADE,
    rejected_registration_number VARCHAR(30) NOT NULL,
    rejected_account_number      VARCHAR(30) NOT NULL,
    contact                      VARCHAR(255) NOT NULL,
    email                        VARCHAR(320) NOT NULL,
    phone                        VARCHAR(50)  NOT NULL
);
