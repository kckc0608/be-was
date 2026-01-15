CREATE TABLE IF NOT EXISTS post (
    post_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    content TEXT,
    image_url varchar(255),
    like_count BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS comment (
    comment_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    content TEXT,
    post_id BIGINT NOT NULL,
    CONSTRAINT fk_comment_post FOREIGN KEY(post_id) REFERENCES post(post_id)
);