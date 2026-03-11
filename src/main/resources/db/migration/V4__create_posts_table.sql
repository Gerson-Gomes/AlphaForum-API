CREATE TABLE IF NOT EXISTS posts (
    id BIGSERIAL PRIMARY KEY,
    content TEXT NOT NULL,
    author_id UUID NOT NULL,
    thread_id BIGINT NOT NULL,
    parent_post_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users (id),
    CONSTRAINT fk_posts_thread FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE,
    CONSTRAINT fk_posts_parent FOREIGN KEY (parent_post_id) REFERENCES posts (id) ON DELETE SET NULL
);

CREATE INDEX idx_posts_author_id ON posts (author_id);
CREATE INDEX idx_posts_thread_id ON posts (thread_id);
CREATE INDEX idx_posts_parent_post_id ON posts (parent_post_id);
CREATE INDEX idx_posts_thread_created ON posts (thread_id, created_at ASC);
