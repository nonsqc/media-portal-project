CREATE TABLE articles (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    text        TEXT NOT NULL,
    author      VARCHAR(255) NOT NULL,
    published_at TIMESTAMP NOT NULL
);

CREATE TABLE videos (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    url              VARCHAR(512) NOT NULL,
    duration_seconds INTEGER NOT NULL CHECK (duration_seconds > 0)
);

CREATE TABLE podcasts (
    id   BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL
);

CREATE TABLE episodes (
    id               BIGSERIAL PRIMARY KEY,
    podcast_id       BIGINT NOT NULL REFERENCES podcasts(id) ON DELETE CASCADE,
    episode_number   INTEGER NOT NULL,
    title            VARCHAR(255) NOT NULL,
    audio_url        VARCHAR(512) NOT NULL,
    duration_seconds INTEGER NOT NULL CHECK (duration_seconds > 0),
    CONSTRAINT uq_episode_number_per_podcast UNIQUE (podcast_id, episode_number)
);
