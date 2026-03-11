CREATE TABLE IF NOT EXISTS threads (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(280) NOT NULL,
    content TEXT NOT NULL,
    is_pinned BOOLEAN NOT NULL DEFAULT FALSE,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    author_id UUID NOT NULL,
    category_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_threads_slug UNIQUE (slug),
    CONSTRAINT fk_threads_author FOREIGN KEY (author_id) REFERENCES users (id),
    CONSTRAINT fk_threads_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

CREATE INDEX idx_threads_slug ON threads (slug);
CREATE INDEX idx_threads_author_id ON threads (author_id);
CREATE INDEX idx_threads_category_id ON threads (category_id);
CREATE INDEX idx_threads_category_pinned_created ON threads (category_id, is_pinned DESC, created_at DESC);
