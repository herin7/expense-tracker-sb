-- Single app user (id=1).  Auth is disabled; password is irrelevant.
INSERT INTO app_user (id, email, password_hash, display_name, onboarding_completed)
SELECT 1, 'admin@local', '{noop}unused', 'Me', TRUE
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE id = 1);

INSERT INTO user_profile (id, salary, city, family_size)
SELECT 1, 120000, 'Mumbai', 3
WHERE NOT EXISTS (SELECT 1 FROM user_profile WHERE id = 1);


INSERT INTO category_budget (id, user_id, category, monthly_limit)
SELECT 1, 1, 'Food', 15000
WHERE NOT EXISTS (SELECT 1 FROM category_budget WHERE id = 1);

INSERT INTO category_budget (id, user_id, category, monthly_limit)
SELECT 2, 1, 'electronics', 8000
WHERE NOT EXISTS (SELECT 1 FROM category_budget WHERE id = 2);

INSERT INTO category_budget (id, user_id, category, monthly_limit)
SELECT 3, 1, 'transport', 6000
WHERE NOT EXISTS (SELECT 1 FROM category_budget WHERE id = 3);

INSERT INTO financial_goal (id, user_id, name, target_amount, monthly_contribution, active)
SELECT 1, 1, 'Emergency fund', 300000, 10000, TRUE
WHERE NOT EXISTS (SELECT 1 FROM financial_goal WHERE id = 1);

INSERT INTO budget_rule (id, name, rule_type, category, limit_amount, active)
SELECT 1, 'Monthly cap', 'MONTHLY_TOTAL', NULL, 50000, TRUE
WHERE NOT EXISTS (SELECT 1 FROM budget_rule WHERE id = 1);

INSERT INTO budget_rule (id, name, rule_type, category, limit_amount, active)
SELECT 2, 'Food cap', 'CATEGORY_MONTHLY', 'Food', 20000, TRUE
WHERE NOT EXISTS (SELECT 1 FROM budget_rule WHERE id = 2);

INSERT INTO app_settings (setting_key, setting_value)
SELECT 'email_notifications_enabled', 'false'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'email_notifications_enabled');

INSERT INTO app_settings (setting_key, setting_value)
SELECT 'last_brevo_request_at', '0'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'last_brevo_request_at');

INSERT INTO app_settings (setting_key, setting_value)
SELECT 'brevo_api_key', ''
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'brevo_api_key');

INSERT INTO app_settings (setting_key, setting_value)
SELECT 'notification_recipient_email', ''
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'notification_recipient_email');

INSERT INTO app_settings (setting_key, setting_value)
SELECT 'openai_api_key', ''
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'openai_api_key');

INSERT INTO app_settings (setting_key, setting_value)
SELECT 'anthropic_api_key', ''
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'anthropic_api_key');
