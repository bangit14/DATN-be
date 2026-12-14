-- Why an admin took a post down (status REJECTED); NULL for every other status.
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS removed_reason TEXT;
