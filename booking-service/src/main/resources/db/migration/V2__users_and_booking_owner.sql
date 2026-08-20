CREATE SCHEMA IF NOT EXISTS tickethive_auth;

CREATE TABLE tickethive_auth.users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE INDEX idx_users_role ON tickethive_auth.users (role);

INSERT INTO tickethive_auth.users (email, password_hash, display_name, role)
VALUES
    ('admin@tickethive.com', '$2a$10$00S6.7TnlXT49SUip.MdW.5vX.09HtmKd/6QwqqBKA9jGFGqArQxq', 'TicketHive Admin', 'ADMIN'),
    ('rahul@example.com',    '$2a$10$jZdpV4W6XzhNNZD80atU3euKOw3edLJhQzEn/iVLig2wBzYzuvm0C', 'Rahul Mehta', 'USER'),
    ('priya@example.com',    '$2a$10$CV.NMAC02N11CJh3FUgLIuyGY10E6L3PtxBxc/wB5jvcp10FDk4YW', 'Priya Shah', 'USER');

ALTER TABLE tickethive_booking.bookings
    ADD COLUMN user_id UUID REFERENCES tickethive_auth.users (id);

CREATE INDEX idx_bookings_user_id ON tickethive_booking.bookings (user_id);

CREATE TABLE tickethive_booking.payment_idempotency (
    idempotency_key VARCHAR(80) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES tickethive_auth.users (id),
    booking_id UUID NOT NULL REFERENCES tickethive_booking.bookings (id),
    response_json TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_payment_idempotency_user ON tickethive_booking.payment_idempotency (user_id);
