CREATE TYPE user_role as ENUM ('ADMIN', 'USER', 'MODERATOR');
CREATE TYPE post_status as ENUM ('ACTIVE', 'INACTIVE');

CREATE CAST (varchar AS user_role) WITH INOUT AS IMPLICIT;
CREATE CAST (varchar AS post_status) WITH INOUT AS IMPLICIT;

CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(255) NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    phone      VARCHAR(50),
    birth_date DATE         NOT NULL,
    role       user_role    NOT NULL DEFAULT 'USER',
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    content VARCHAR(280) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    status post_status NOT NULL DEFAULT 'ACTIVE',
    author_id BIGINT NOT NULL,
    CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE INDEX idx_posts_author_id ON posts (author_id);
CREATE INDEX idx_posts_status_created_at ON posts (status, created_at DESC);
CREATE INDEX idx_posts_author_status ON posts (author_id, status, created_at DESC);
