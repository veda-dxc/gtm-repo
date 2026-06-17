
ALTER TABLE research_submissions 
ADD COLUMN IF NOT EXISTS business_key VARCHAR(500);

CREATE UNIQUE INDEX IF NOT EXISTS uk_business_key 
ON research_submissions (business_key);
