-- V1: initial schema for articles, tags, and notes.
-- Naming convention: snake_case columns, plural table names, UUID PKs.

CREATE TABLE article (
    id           UUID         PRIMARY KEY,
    url          VARCHAR(2048),
    title        VARCHAR(512) NOT NULL,
    author       VARCHAR(255),
    content      TEXT,
    status       VARCHAR(32)  NOT NULL,
    published_at TIMESTAMPTZ,
    added_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    read_at      TIMESTAMPTZ,
    CONSTRAINT article_status_chk CHECK (status IN ('PENDING','FETCHED','FAILED','ARCHIVED'))
);

CREATE INDEX idx_article_status   ON article (status);
CREATE INDEX idx_article_added_at ON article (added_at DESC);

CREATE TABLE tag (
    id    UUID         PRIMARY KEY,
    name  VARCHAR(64)  NOT NULL UNIQUE,
    color VARCHAR(16)
);

CREATE TABLE article_tag (
    article_id UUID NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    tag_id     UUID NOT NULL REFERENCES tag(id)     ON DELETE CASCADE,
    PRIMARY KEY (article_id, tag_id)
);

CREATE TABLE note (
    id         UUID        PRIMARY KEY,
    article_id UUID        NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    body       TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_note_article_id ON note (article_id);
