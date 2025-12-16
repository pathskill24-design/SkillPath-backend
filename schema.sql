CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    role VARCHAR(50),
    provider VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS goals (
    id UUID PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(1000),
    category VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS recommendations (
    id UUID PRIMARY KEY,
    goal_name VARCHAR(255),
    title VARCHAR(255),
    free_course_title VARCHAR(255),
    free_course_url VARCHAR(255),
    paid_course_title VARCHAR(255),
    paid_course_url VARCHAR(255),
    roadmap TEXT,
    motivation TEXT,
    mermaid_diagram TEXT,
    progress INTEGER DEFAULT 0,
    created_at TIMESTAMP,
    user_id UUID,
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS recommendation_completed_step_ids (
    recommendation_id UUID NOT NULL,
    completed_step_ids VARCHAR(255),
    FOREIGN KEY (recommendation_id) REFERENCES recommendations(id) ON DELETE CASCADE
);
