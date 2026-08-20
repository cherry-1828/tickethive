CREATE SCHEMA IF NOT EXISTS tickethive_booking;

CREATE TABLE tickethive_booking.bookings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_email VARCHAR(255) NOT NULL,
    show_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    hold_expires_at TIMESTAMPTZ,
    amount NUMERIC(10, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE tickethive_booking.booking_seats (
    booking_id UUID NOT NULL REFERENCES tickethive_booking.bookings (id),
    seat_id UUID NOT NULL,
    PRIMARY KEY (booking_id, seat_id)
);

CREATE INDEX idx_bookings_email ON tickethive_booking.bookings (user_email);
CREATE INDEX idx_bookings_status_expires ON tickethive_booking.bookings (status, hold_expires_at);
