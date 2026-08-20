CREATE SCHEMA IF NOT EXISTS tickethive_show;

CREATE TABLE tickethive_show.movies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    language VARCHAR(50) NOT NULL,
    duration_minutes INTEGER NOT NULL,
    poster_url VARCHAR(500)
);

CREATE TABLE tickethive_show.shows (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    movie_id UUID NOT NULL REFERENCES tickethive_show.movies (id),
    screen_name VARCHAR(100) NOT NULL,
    start_at TIMESTAMPTZ NOT NULL,
    price NUMERIC(10, 2) NOT NULL
);

CREATE TABLE tickethive_show.seats (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    show_id UUID NOT NULL REFERENCES tickethive_show.shows (id),
    row_label VARCHAR(5) NOT NULL,
    number INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,
    hold_id UUID,
    hold_expires_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE (show_id, row_label, number)
);

CREATE INDEX idx_shows_movie_id ON tickethive_show.shows (movie_id);
CREATE INDEX idx_seats_show_id ON tickethive_show.seats (show_id);
CREATE INDEX idx_seats_hold_id ON tickethive_show.seats (hold_id);
