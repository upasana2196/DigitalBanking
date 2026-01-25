-- Flyway Migration V2: Add sample data and constraints
-- Description: Add additional constraints and sample data if needed

-- Add constraint to ensure valid status values
ALTER TABLE receivers
ADD CONSTRAINT ck_receivers_status CHECK (status IN ('ACTIVE','INACTIVE'));

-- Add constraint to ensure valid verification_status values
ALTER TABLE receivers
ADD CONSTRAINT ck_receivers_verification_status CHECK (verification_status IN ('PENDING', 'VERIFIED','FAILED'));

-- Create a function to automatically update the updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger for updated_at
CREATE TRIGGER trigger_receivers_update_timestamp
BEFORE UPDATE ON receivers
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_timestamp();

