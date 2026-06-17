-- 1) Inspect duplicate emails (case-insensitive)
SELECT LOWER(email) AS normalized_email, COUNT(*) AS cnt
FROM users
GROUP BY LOWER(email)
HAVING COUNT(*) > 1;

-- 2) Inspect duplicate rows before deleting them
-- Replace the email below if needed.
-- SELECT id, full_name, email, role FROM users WHERE LOWER(email) = LOWER('lead@test.com') ORDER BY id;

-- 3) Keep the lowest id for each email and delete the rest
DELETE FROM users
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (PARTITION BY LOWER(email) ORDER BY id) AS rn
        FROM users
    ) t
    WHERE t.rn > 1
);

-- 4) Enforce case-insensitive uniqueness at DB level
CREATE UNIQUE INDEX IF NOT EXISTS uk_users_email_lower
ON users (LOWER(email));
