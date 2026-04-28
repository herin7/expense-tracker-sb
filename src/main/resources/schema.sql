CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(120) NOT NULL,
    display_name VARCHAR(80),
    onboarding_completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_app_user_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS user_profile (
    id BIGINT PRIMARY KEY,
    salary DOUBLE NOT NULL,
    city VARCHAR(120),
    family_size INT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS expense (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL DEFAULT 1,
    title VARCHAR(255),
    amount DOUBLE,
    category VARCHAR(255),
    date DATE
);

CREATE TABLE IF NOT EXISTS category_budget (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category VARCHAR(255) NOT NULL,
    monthly_limit DOUBLE NOT NULL,
    CONSTRAINT uq_category_budget_user_cat UNIQUE (user_id, category)
);

CREATE TABLE IF NOT EXISTS financial_goal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    target_amount DOUBLE NOT NULL,
    monthly_contribution DOUBLE NOT NULL,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS agent_memory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    memory_type VARCHAR(64) NOT NULL,
    payload_json CLOB NOT NULL,
    feedback VARCHAR(2000),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS firecrawl_cache (
    cache_key VARCHAR(220) PRIMARY KEY,
    response_json CLOB NOT NULL,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS budget_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    rule_type VARCHAR(32) NOT NULL,
    category VARCHAR(255),
    limit_amount DOUBLE NOT NULL,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS alert_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL DEFAULT 1,
    alert_type VARCHAR(64) NOT NULL,
    severity VARCHAR(32) NOT NULL,
    message VARCHAR(2000) NOT NULL,
    payload VARCHAR(4000),
    created_at TIMESTAMP NOT NULL,
    email_sent BOOLEAN DEFAULT FALSE,
    acknowledged BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS app_settings (
    setting_key VARCHAR(120) PRIMARY KEY,
    setting_value VARCHAR(2000)
);

CREATE TABLE IF NOT EXISTS chat_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_key VARCHAR(160) NOT NULL,
    role VARCHAR(20) NOT NULL,
    content VARCHAR(8000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_chat_message_conv ON chat_message(conversation_key);

CREATE TABLE IF NOT EXISTS feedback_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL DEFAULT 1,
    submitter_name VARCHAR(120) NOT NULL,
    submitter_email VARCHAR(160) NOT NULL,
    role_type VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    message VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_feedback_user_created ON feedback_submission(user_id, created_at);

CREATE TABLE IF NOT EXISTS split_expense (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL DEFAULT 1,
    title VARCHAR(255) NOT NULL,
    total_amount DOUBLE NOT NULL,
    paid_by VARCHAR(120) NOT NULL,
    participants_csv VARCHAR(1200) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_split_expense_user_created ON split_expense(user_id, created_at);
