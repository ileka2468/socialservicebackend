-- Add time tracking columns to transcription_tasks table
ALTER TABLE transcription_tasks ADD COLUMN started_at TIMESTAMP;
ALTER TABLE transcription_tasks ADD COLUMN submitted_at TIMESTAMP;
ALTER TABLE transcription_tasks ADD COLUMN reviewed_at TIMESTAMP;
ALTER TABLE transcription_tasks ADD COLUMN quality_score INTEGER;

-- Add indexes for performance
CREATE INDEX idx_transcription_tasks_started_at ON transcription_tasks(started_at);
CREATE INDEX idx_transcription_tasks_submitted_at ON transcription_tasks(submitted_at);
CREATE INDEX idx_transcription_tasks_user_status ON transcription_tasks(user_id, status);
CREATE INDEX idx_transcription_tasks_quality_score ON transcription_tasks(quality_score);
CREATE INDEX idx_transcription_tasks_reviewed_at ON transcription_tasks(reviewed_at);

-- Update existing records (set reasonable defaults)
UPDATE transcription_tasks SET started_at = created_at WHERE started_at IS NULL AND status != 'PENDING';
UPDATE transcription_tasks SET submitted_at = updated_at WHERE submitted_at IS NULL AND status IN ('COMPLETE', 'APPROVED', 'REJECTED');

-- Add constraint to ensure quality score is between 0 and 100
ALTER TABLE transcription_tasks ADD CONSTRAINT chk_quality_score CHECK (quality_score >= 0 AND quality_score <= 100);
