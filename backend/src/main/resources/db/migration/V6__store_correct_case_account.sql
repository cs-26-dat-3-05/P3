ALTER TABLE case_details
    ADD COLUMN correct_registration_number VARCHAR(30) NOT NULL DEFAULT '',
    ADD COLUMN correct_account_number VARCHAR(30) NOT NULL DEFAULT '';

ALTER TABLE case_details
    ALTER COLUMN rejected_registration_number DROP NOT NULL,
    ALTER COLUMN rejected_account_number DROP NOT NULL;
