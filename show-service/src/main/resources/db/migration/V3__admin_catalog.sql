ALTER TABLE tickethive_show.movies
    ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

ALTER TABLE tickethive_show.shows DROP CONSTRAINT IF EXISTS shows_movie_id_fkey;
ALTER TABLE tickethive_show.shows
    ADD CONSTRAINT shows_movie_id_fkey
    FOREIGN KEY (movie_id) REFERENCES tickethive_show.movies (id) ON DELETE CASCADE;

ALTER TABLE tickethive_show.seats DROP CONSTRAINT IF EXISTS seats_show_id_fkey;
ALTER TABLE tickethive_show.seats
    ADD CONSTRAINT seats_show_id_fkey
    FOREIGN KEY (show_id) REFERENCES tickethive_show.shows (id) ON DELETE CASCADE;

CREATE UNIQUE INDEX IF NOT EXISTS uq_movies_title_language ON tickethive_show.movies (lower(title), lower(language));
