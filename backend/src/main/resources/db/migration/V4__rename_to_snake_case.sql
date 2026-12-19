-- Renames the tables and columns from V1 to snake_case, like the tables from V2 and V3 --
-- Primary keys are renamed to id and table names are made plural, like cases and notes --
-- User_Table is left unchanged until it is replaced by users from SSO --

-- transactions --
ALTER TABLE transaction RENAME TO transactions;
ALTER TABLE transactions RENAME COLUMN transactionid TO id;
ALTER TABLE transactions RENAME COLUMN bookingdate TO booking_date;
ALTER TABLE transactions RENAME COLUMN remittancetext TO remittance_text;
ALTER TABLE transactions RENAME COLUMN createdat TO created_at;
ALTER TABLE transactions RENAME CONSTRAINT transaction_pkey TO transactions_pkey;
ALTER TABLE transactions RENAME CONSTRAINT transaction_ulid_key TO transactions_ulid_key;

-- organizers --
ALTER TABLE organizer RENAME TO organizers;
ALTER TABLE organizers RENAME COLUMN organizerid TO id;
ALTER TABLE organizers RENAME COLUMN registrationnumber TO registration_number;
ALTER TABLE organizers RENAME COLUMN accountnumber TO account_number;
ALTER TABLE organizers RENAME CONSTRAINT organizer_pkey TO organizers_pkey;

-- retransfers --
ALTER TABLE retransfer RENAME TO retransfers;
ALTER TABLE retransfers RENAME COLUMN retransferid TO id;
ALTER TABLE retransfers RENAME COLUMN caseid TO case_id;
ALTER TABLE retransfers RENAME COLUMN registrationnumber TO registration_number;
ALTER TABLE retransfers RENAME COLUMN accountnumber TO account_number;
ALTER TABLE retransfers RENAME COLUMN paymentid TO payment_id;
ALTER TABLE retransfers RENAME COLUMN statuscode TO status_code;
ALTER TABLE retransfers RENAME COLUMN createdat TO created_at;
ALTER TABLE retransfers RENAME CONSTRAINT retransfer_pkey TO retransfers_pkey;
ALTER TABLE retransfers RENAME CONSTRAINT retransfer_caseid_fkey TO retransfers_case_id_fkey;
