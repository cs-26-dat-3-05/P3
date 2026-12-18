-- Organizers, events, bank accounts and amounts match mocks/place2book-db/init.sql,
-- so an id in this database points to the same data in Place2Book's database
TRUNCATE transactions, organizers, User_Table, cases, case_log, retransfers, notes, bank_statement RESTART IDENTITY CASCADE;

INSERT INTO transactions(ulid, booking_date, amount, currency, remittance_text, created_at) VALUES
    ('01M6F3TCCKQXZW4M9TPK0VEHA1', '2026-09-30', 6767.67, 'DKK', 'Udbetaling Place2Book den 30. september 2026', '2026-09-30 09:00:00'),
    ('01M6F44A7A5N59T2XPX66T0HT9', '2026-10-16', 11.11, 'SEK', 'Udbetaling Place2Book den 16. oktober 2026', '2026-10-16 09:00:00'),
    ('01M6F47ZAHJBHRE24HW0M0QSP1', '2026-11-01', 6.76, 'DKK', 'Udbetaling Place2Book den 1. november 2026', '2026-11-01 09:00:00');

INSERT INTO organizers(id, name, email, contact, phone, registration_number, account_number) VALUES
    ('1', 'Aalborg Jazz Festival', 'info@aalborgjazzfestival.dk', 'Mette', '12345678', '9070', '1234567890'),
    ('2', 'Nordjysk Teaterforening', 'kontakt@nordjyskteaterforening.dk', 'Hans', '87654321', '5301', '0000123456'),
    ('3', 'Musikhuset Vest', 'info@musikhusetvest.dk', 'Søren' ,'11223344', '2211', '4455667788');

INSERT INTO User_Table(UserID, Name) VALUES
    (1, 'Anders'),
    (2, 'Anton'),
    (3, 'Christoffer');

-- Ids are generated, so the cases get id 1, 2 and 3 in this order
-- Case 1: event 1 (Aalborg Jazz Festival 2026), case 2: event 3 (Hamlet), case 3: event 4 (Juleforestilling)
INSERT INTO cases(organizer_id, transaction_id, status, event_id, rejected_registration_number, rejected_account_number, amount, created_at, requires_action) VALUES
    ('1', 1, 'RETRANSFERRED', '1', '9070', '1234567890', 6767.67, '2026-10-01 09:00:00', false),
    ('2', 2, 'ORGANIZER_IDENTIFIED', '3', '5301', '0000123456', 11.11, '2026-10-17 09:00:00', true),
    ('2', 3, 'REGISTERED', '4', '5301', '0000123456', 6.76, '2026-11-02 09:00:00', false),
    ('3', 3, 'ORGANIZER_IDENTIFIED', '2', '1111', '0000123456', 6.76, '2026-11-02 09:00:00', false);

INSERT INTO case_log(case_id, status, performed_by, created_at) VALUES
    (1, 'REGISTERED', 'Anders', '2026-10-01 09:00:00'),
    (1, 'ORGANIZER_IDENTIFIED', 'Anders', '2026-10-01 10:00:00'),
    (1, 'BANK_DETAILS_REQUESTED', 'Anton', '2026-10-02 09:00:00'),
    (1, 'BANK_DETAILS_RECEIVED', 'Anders', '2026-10-15 09:00:00'),
    (1, 'RETRANSFERRED', 'Anders', '2026-10-20 09:00:00'),
    (2, 'REGISTERED', 'Anton', '2026-10-17 09:00:00'),
    (2, 'ORGANIZER_IDENTIFIED', 'Anton', '2026-10-30 09:00:00'),
    (3, 'REGISTERED', NULL, '2026-11-02 09:00:00');

-- Case 1 is retransferred to the organizer's other bank account in Place2Book
INSERT INTO retransfers(id, case_id, registration_number, account_number, amount, payment_id, status_code, created_at) VALUES
    (1, 1, '9070', '0987654321', 6767.67, 'PAY-20261020-0001', 'ACSC', '2026-10-20 09:00:00');

INSERT INTO notes(case_id, text, created_by, created_at) VALUES
    (1, 'Følg op på Aalborg Jazz Festival, da de ikke svarer.', 'Anders', '2026-10-02 09:00:00'),
    (1, 'Aalborg Jazz Festival har åbenbart problemer med at skifte konto.', 'Anders', '2026-10-05 09:00:00'),
    (1, 'De er helt væk, men transaktionen er fuldført.', 'Anders', '2026-10-20 09:00:00'),
    (2, 'Jeg har tjekket op på Nordjysk Teaterforening og der mangler bare at bekræftes.', 'Anton', '2026-10-20 09:00:00'),
    (3, 'Samme konto som Hamlet-sagen, så den er nok også lukket.', 'Anton', '2026-11-02 09:00:00');
