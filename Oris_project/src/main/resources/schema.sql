CREATE TABLE subjects (
                          id INTEGER PRIMARY KEY,
                          name CHARACTER VARYING(100) NOT NULL,
                          code CHARACTER VARYING(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS task_types (
                                          id              SERIAL PRIMARY KEY,
                                          subject_id      INTEGER NOT NULL,
                                          number          INTEGER NOT NULL,
                                          topic           VARCHAR(255) NOT NULL,
                                          answer_type     VARCHAR(10) CHECK (answer_type IN ('short', 'long')),
                                          exercise_count  INTEGER DEFAULT 0,
                                          max_score       INTEGER DEFAULT 1
);

CREATE TABLE IF NOT EXISTS tasks (
                                     id               BIGSERIAL PRIMARY KEY,
                                     task_type_id     INTEGER NOT NULL REFERENCES task_types(id) ON DELETE CASCADE,
                                     content          TEXT NOT NULL,
                                     correct_answer   VARCHAR(500),
                                     has_image        BOOLEAN DEFAULT FALSE,
                                     image_url        TEXT,
                                     created_at       TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                     requires_files   BOOLEAN DEFAULT FALSE,
                                     difficulty_level VARCHAR(20) CHECK (difficulty_level IN ('easy', 'medium', 'hard')),
                                     solution_text    TEXT
);

CREATE TABLE IF NOT EXISTS task_files (
                                          id           SERIAL PRIMARY KEY,
                                          task_id      INTEGER NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    file_name    VARCHAR(255) NOT NULL,
    file_path    VARCHAR(500) NOT NULL,
    file_type    VARCHAR(50),
    description  TEXT,
    upload_date  TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
                                     id          BIGSERIAL PRIMARY KEY,
                                     name        VARCHAR(255),
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    nickname    VARCHAR(100) UNIQUE
    );

CREATE TABLE IF NOT EXISTS videos (
                                      id           SERIAL PRIMARY KEY,
                                      subject      VARCHAR(50) NOT NULL,
    topic        VARCHAR(100) NOT NULL,
    title        VARCHAR(200) NOT NULL,
    description  TEXT,
    video_url    TEXT NOT NULL
    );

CREATE TABLE IF NOT EXISTS user_task_progress (
    id SERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    status VARCHAR(20) DEFAULT 'not_started' CHECK (status IN ('not_started', 'completed', 'in_progress')),
    score INTEGER,
    attempts INTEGER DEFAULT 0,
    last_attempt_at TIMESTAMP WITHOUT TIME ZONE,
    completed_at TIMESTAMP WITHOUT TIME ZONE,
    user_answer TEXT,
    is_correct BOOLEAN,
    UNIQUE(user_id, task_id)
);

CREATE INDEX IF NOT EXISTS idx_user_task_progress_user_id ON user_task_progress(user_id);
CREATE INDEX IF NOT EXISTS idx_user_task_progress_task_id ON user_task_progress(task_id);
CREATE INDEX IF NOT EXISTS idx_user_task_progress_status ON user_task_progress(status);

ALTER TABLE videos ADD COLUMN IF NOT EXISTS yandex_disk_url VARCHAR(500);