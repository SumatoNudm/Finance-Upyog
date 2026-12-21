--ALTER TABLE accountentitymaster ADD COLUMN amount NUMERIC(19, 2) DEFAULT 0.00;

ALTER TABLE accountentitymaster
    ADD COLUMN amount NUMERIC(19, 2);