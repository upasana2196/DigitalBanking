-- Flyway Migration V1: Create Receivers Table
-- Description: Initial schema creation for Digital Banking - Account Management Service

-- Create sequence for receiver_id (explicit sequence management)
CREATE SEQUENCE IF NOT EXISTS receivers_receiver_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- Create receivers table
CREATE TABLE IF NOT EXISTS receivers (
    receiver_id BIGINT NOT NULL DEFAULT nextval('receivers_receiver_id_seq'),
    customer_id BIGINT NOT NULL,
    receiver_name VARCHAR(255) NOT NULL,
    bank_code VARCHAR(255) NOT NULL,
    account_number VARCHAR(255) NOT NULL,
    ifsc VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL DEFAULT 'INACTIVE',
    verification_status VARCHAR(255) NOT NULL DEFAULT 'PENDING',
    verified_at TIMESTAMP(6),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6),
    created_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT NOW(),
    PRIMARY KEY (receiver_id)
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_receivers_status ON receivers(status);
CREATE INDEX IF NOT EXISTS idx_receivers_created_at ON receivers(created_at);

-- Add comments for documentation
COMMENT ON TABLE receivers IS 'Stores receiver details for digital banking account management';
COMMENT ON COLUMN receivers.receiver_id IS 'Unique identifier for receiver';
COMMENT ON COLUMN receivers.customer_id IS 'Associated account ID';
COMMENT ON COLUMN receivers.receiver_name IS 'Name of the receiver';
COMMENT ON COLUMN receivers.bank_code IS 'Bank code of receiver bank';
COMMENT ON COLUMN receivers.account_number IS 'Account number of receiver';
COMMENT ON COLUMN receivers.ifsc IS 'IFSC code of receiver bank';
COMMENT ON COLUMN receivers.status IS 'Status of receiver (ACTIVE/INACTIVE/DEACTIVATED)';
COMMENT ON COLUMN receivers.verification_status IS 'Verification status (PENDING/VERIFIED)';
COMMENT ON COLUMN receivers.verified_at IS 'Timestamp when receiver was verified';
COMMENT ON COLUMN receivers.is_deleted IS 'Soft delete flag (true = deleted)';
COMMENT ON COLUMN receivers.deleted_at IS 'Timestamp when receiver was soft deleted';
COMMENT ON COLUMN receivers.created_at IS 'Timestamp when receiver was created';
COMMENT ON COLUMN receivers.updated_at IS 'Timestamp when receiver was last updated';

