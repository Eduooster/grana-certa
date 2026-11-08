-- Legacy rules intentionally keep both fields NULL. Do not generate keys or infer an origin.
ALTER TABLE grana_certa_recurrence
    ADD COLUMN idempotency_key UUID;

ALTER TABLE grana_certa_recurrence
    ADD COLUMN creation_mode VARCHAR(30);

ALTER TABLE grana_certa_recurrence
    ADD CONSTRAINT uk_recurrence_user_idempotency_key UNIQUE (user_id, idempotency_key);
