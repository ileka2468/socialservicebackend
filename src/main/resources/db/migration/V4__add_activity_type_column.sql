-- Add type column to activities table
-- This supports the frontend flow where activities are looked up by type

ALTER TABLE activities ADD COLUMN type VARCHAR(50);

-- Add some default activity types for existing records
UPDATE activities SET type = 'transcription' WHERE name ILIKE '%transcription%';
UPDATE activities SET type = 'cleanup' WHERE name ILIKE '%cleanup%';
UPDATE activities SET type = 'education' WHERE name ILIKE '%education%' OR name ILIKE '%course%';

-- Set a default type for any remaining activities
UPDATE activities SET type = 'general' WHERE type IS NULL;

-- Add index for performance
CREATE INDEX idx_activities_type ON activities(type);
