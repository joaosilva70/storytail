-- Table: users
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    user_type VARCHAR(20) NOT NULL CHECK (user_type IN ('FATHER', 'MOTHER')),
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Table: children
CREATE TABLE IF NOT EXISTS children (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    age INTEGER NOT NULL CHECK (age BETWEEN 3 AND 12),
    special_needs VARCHAR(20) NOT NULL CHECK (special_needs IN ('ADHD', 'DYSLEXIA', 'ASD', 'NONE')),
    adhd_type VARCHAR(40) CHECK (adhd_type IN ('PREDOMINANTLY_INATTENTIVE', 'PREDOMINANTLY_HYPERACTIVE_IMPULSIVE', 'COMBINED')),
    asd_level VARCHAR(10) CHECK (asd_level IN ('LEVEL_1', 'LEVEL_2', 'LEVEL_3')),
    dyslexia_level VARCHAR(20) CHECK (dyslexia_level IN ('MILD', 'MODERATE', 'SEVERE')),
    desired_lesson VARCHAR(500) NOT NULL,
    special_interests VARCHAR(500),
    story_style VARCHAR(20) NOT NULL CHECK (story_style IN ('ANIME', 'CARTOON', 'COMIC', 'KAWAII', 'CRAYON', 'BLACK_AND_WHITE')),
    reading_device VARCHAR(20) NOT NULL CHECK (reading_device IN ('PRINT', 'PHONE', 'TABLET', 'COMPUTER')),
    photo_url VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_children_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for users
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_user_type ON users(user_type);

-- Indexes for children
CREATE INDEX IF NOT EXISTS idx_children_user_id ON children(user_id);
CREATE INDEX IF NOT EXISTS idx_children_special_needs ON children(special_needs);
CREATE INDEX IF NOT EXISTS idx_children_age ON children(age);