-- Here the mock database is created and populated with some test data. This is used for testing purposes only.

-- Tables

-- Organizer table
CREATE TABLE organizer (
    id        SERIAL         PRIMARY KEY,
    name      TEXT           NOT NULL,
    cvr       VARCHAR(8)     NOT NULL UNIQUE,
    email     TEXT           NOT NULL,
    contact   VARCHAR(50)    NULL,
    phone     TEXT           NULL
);

-- BankAccount Table
CREATE TABLE bank_account (
    id            SERIAL PRIMARY KEY,
    organizer_id  INTEGER     NOT NULL REFERENCES organizer (id),
    accprefix     VARCHAR(4)  NOT NULL, -- Registreringsnummer
    accmain       VARCHAR(10) NOT NULL, -- Kontonummer
    event_default BOOLEAN     NOT NULL DEFAULT FALSE,
    active        BOOLEAN     NOT NULL DEFAULT TRUE
);

-- Event Table
CREATE TABLE event (
    id              SERIAL PRIMARY KEY,
    organizer_id    INTEGER NOT NULL REFERENCES organizer (id),
    bank_account_id INTEGER NOT NULL REFERENCES bank_account (id),
    name            TEXT    NOT NULL,
    amount	    DECIMAL(18, 2),
    payout_date DATE
);

-- Test data
INSERT INTO organizer (name, cvr, email, contact, phone) VALUES
    ('Aalborg Jazz Festival', '12345678', 'info@aalborgjazzfestival.dk', 'Mette', '12345678'),
    ('Nordjysk Teaterforening', '87654321', 'kontakt@nordjyskteaterforening.dk', 'Hans', '87654321'),
    ('Musikhuset Vest', '11223344', 'info@musikhusetvest.dk', 'Søren','11223344'),
    ('Princes Juliana', '82392832', 'restaurant@pj.dk', 'Per', '67676767');

INSERT INTO bank_account (organizer_id, accprefix, accmain, event_default, active) VALUES
    (1, '9070', '1234567890', TRUE,  TRUE),
    (1, '9070', '0987654321', FALSE, TRUE),
    (2, '5301', '0000123456', TRUE,  TRUE),
    (3, '2211', '4455667788', TRUE,  FALSE),
    (4, '9000', '1111111111', TRUE, TRUE);

INSERT INTO event (organizer_id, bank_account_id, name, amount, payout_date) VALUES
    (1, 1, 'Aalborg Jazz Festival 2026', 6767.67, '2026-12-01'),
    (1, 2, 'Jazz i Parken', 50.23, '2026-12-10'),
    (2, 3, 'Hamlet', 11.11, '2026-11-15'),
    (2, 3, 'Juleforestilling', 6.76, '2026-10-30'),
    (3, 4, 'Lars Lilholt', 9999999999.99, '2026-11-03'),
    (1, 1, 'Ikast cirkus', 8608.00, '2026-12-07'),
    (2, 3, 'Aalborg kultur og kongrescenter', 1000.00, '2026-12-09'),
    (3, 4, 'Aab', 1000.00, '2026-12-09'),
    (1, 2, 'Jazz brunch', 250.00, '2026-12-11'),
    (1, 2, 'Jazz aften', 250.00, '2026-12-11'),
    (4, 4, 'Julefrokost', 55555.55, '2026-12-01');

-- Read-only user for backend
CREATE ROLE p3_project_reader WITH LOGIN PASSWORD 'reader';
GRANT CONNECT ON DATABASE place2book TO p3_project_reader;
GRANT USAGE ON SCHEMA public TO p3_project_reader;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO p3_project_reader;
