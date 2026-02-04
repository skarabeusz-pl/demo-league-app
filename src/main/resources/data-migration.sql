-- Add UNDEFINED to the position enum if it doesn't exist
-- H2 doesn't support ALTER TYPE, so we need to alter the column constraint
ALTER TABLE users ALTER COLUMN position ENUM('GOALKEEPER', 'DEFENDER', 'MIDFIELDER', 'STRIKER', 'UNDEFINED');

-- Update existing position values to match enum constants
-- First, handle NULL and empty values
UPDATE users SET position = 'UNDEFINED' WHERE position IS NULL OR position = '';

-- Then update case-mismatched values
UPDATE users SET position = 'GOALKEEPER' WHERE position = 'Goalkeeper';
UPDATE users SET position = 'DEFENDER' WHERE position = 'Defender';
UPDATE users SET position = 'MIDFIELDER' WHERE position = 'Midfielder';
UPDATE users SET position = 'STRIKER' WHERE position = 'Striker';
UPDATE users SET position = 'UNDEFINED' WHERE position = 'Unknown';
UPDATE users SET position = 'UNDEFINED' WHERE position = 'UNKNOWN';
