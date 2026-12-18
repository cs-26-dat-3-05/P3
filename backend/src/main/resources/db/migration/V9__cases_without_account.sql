-- Just ensuring for edge cases if a returned payout arrives wihtout a usable bban eg. an IBAN -

ALTER TABLE cases
    ALTER COLUMN rejected_registration_number DROP NOT NULL,
    ALTER COLUMN rejected_account_number DROP NOT NULL;