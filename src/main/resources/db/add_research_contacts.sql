-- Adds normalized contact storage for ResearchEntry.
-- Safe to run once in SQL Server before deploying the patched application.

IF OBJECT_ID('dbo.research_contacts', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.research_contacts (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        research_entry_id BIGINT NOT NULL,
        contact_name NVARCHAR(255) NULL,
        email_id NVARCHAR(255) NULL,
        phone_no NVARCHAR(50) NULL,
        linked_in_id NVARCHAR(500) NULL,
        CONSTRAINT fk_research_contacts_entry
            FOREIGN KEY (research_entry_id)
            REFERENCES dbo.research_entries(id)
    );
END;

-- Migrate existing single email/phone values into the new contacts table.
-- The NOT EXISTS condition prevents duplicate migration if this script is re-run.
INSERT INTO dbo.research_contacts (research_entry_id, contact_name, email_id, phone_no, linked_in_id)
SELECT
    re.id,
    'Primary Contact',
    re.email_id,
    re.phone_no,
    NULL
FROM dbo.research_entries re
WHERE (re.email_id IS NOT NULL OR re.phone_no IS NOT NULL)
  AND NOT EXISTS (
      SELECT 1
      FROM dbo.research_contacts rc
      WHERE rc.research_entry_id = re.id
  );
