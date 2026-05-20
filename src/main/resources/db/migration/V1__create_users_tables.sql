-- Phase 0: Core User Tables + Family Member Profiles
-- Create all user-related tables with proper constraints

-- Main users table (base for all user types)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    cognito_id VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    gdpr_consent BOOLEAN DEFAULT FALSE,
    data_retention_until DATE,
    -- Updated role constraint: FAMILY_MEMBER removed (not an auth role)
    CONSTRAINT chk_valid_role CHECK (role IN ('ADMIN', 'PATIENT', 'GP', 'GP_STAFF'))
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_cognito_id ON users(cognito_id);

-- Patients table (extends users - authenticated patients only)
CREATE TABLE patients (
    id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    date_of_birth DATE,
    gender VARCHAR(10),
    address TEXT,
    profile_picture VARCHAR(500)
    -- Removed: is_primary_account, primary_patient_id, relationship_to_primary
    -- Family members are now in separate table (family_member_profiles)
);

-- Family Member Profiles (NOT users - managed by primary patients)
CREATE TABLE family_member_profiles (
    id BIGSERIAL PRIMARY KEY,
    primary_patient_id BIGINT NOT NULL REFERENCES patients(id) ON DELETE CASCADE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(10),
    relationship_to_primary VARCHAR(50),
    email VARCHAR(255),  -- For notifications only, NOT authentication
    phone VARCHAR(20),   -- For notifications only, NOT authentication
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_family_member_patient ON family_member_profiles(primary_patient_id);

-- GPs table (extends users, includes GP staff)
CREATE TABLE gps (
    id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    full_official_name VARCHAR(255) NOT NULL,
    specialization VARCHAR(100),
    experience_years INT,
    external_id VARCHAR(100),
    location_lat DECIMAL(10, 8),
    location_lng DECIMAL(11, 8),
    short_bio TEXT,
    profile_photo VARCHAR(500),
    category VARCHAR(20) NOT NULL,
    parent_gp_id BIGINT REFERENCES gps(id),
    CONSTRAINT chk_category CHECK (category IN ('PRIMARY', 'SECONDARY')),
    CONSTRAINT chk_staff_hierarchy CHECK (
        (category = 'PRIMARY' AND parent_gp_id IS NULL) OR
        (category = 'SECONDARY' AND parent_gp_id IS NOT NULL)
    )
);

CREATE INDEX idx_gp_location ON gps(location_lat, location_lng);
CREATE INDEX idx_gp_staff ON gps(parent_gp_id) WHERE parent_gp_id IS NOT NULL;

-- Admins table (extends users)
CREATE TABLE admins (
    id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE
);

-- Audit logs (immutable)
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT,
    metadata JSONB,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
