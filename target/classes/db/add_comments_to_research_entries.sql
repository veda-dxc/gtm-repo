IF COL_LENGTH('dbo.research_entries', 'comments') IS NULL
BEGIN
    ALTER TABLE dbo.research_entries
    ADD comments NVARCHAR(MAX) NULL;
END;
