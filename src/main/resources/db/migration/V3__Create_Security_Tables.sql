-- Create security-related tables for enhanced data protection
-- This migration adds security tables for rate limiting, encryption, and monitoring

-- Create rate_limiting table for tracking attempts
CREATE TABLE IF NOT EXISTS rate_limiting (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    identifier VARCHAR(255) NOT NULL, -- email, IP address, or user ID
    action_type VARCHAR(50) NOT NULL, -- LOGIN, REGISTRATION, EMAIL_VERIFICATION, PASSWORD_RESET
    attempt_count INTEGER DEFAULT 1,
    first_attempt_time TIMESTAMP NOT NULL,
    last_attempt_time TIMESTAMP NOT NULL,
    window_start TIMESTAMP NOT NULL,
    window_end TIMESTAMP NOT NULL,
    is_blocked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create security_events table for detailed security monitoring
CREATE TABLE IF NOT EXISTS security_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(50) NOT NULL, -- LOGIN_ATTEMPT, REGISTRATION_ATTEMPT, PASSWORD_CHANGE, etc.
    user_id UUID,
    email VARCHAR(255),
    ip_address VARCHAR(45) NOT NULL,
    user_agent TEXT,
    success BOOLEAN NOT NULL,
    failure_reason TEXT,
    severity VARCHAR(20) DEFAULT 'MEDIUM', -- LOW, MEDIUM, HIGH, CRITICAL
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create encrypted_data table for sensitive information
CREATE TABLE IF NOT EXISTS encrypted_data (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(50) NOT NULL, -- USER, COMPANY, APPLICATION
    entity_id UUID NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    encrypted_value TEXT NOT NULL,
    encryption_algorithm VARCHAR(50) DEFAULT 'AES-256-GCM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create session_tokens table for enhanced session management
CREATE TABLE IF NOT EXISTS session_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token VARCHAR(255) UNIQUE NOT NULL,
    user_id UUID NOT NULL,
    token_type VARCHAR(20) NOT NULL, -- ACCESS, REFRESH, VERIFICATION, RESET
    expires_at TIMESTAMP NOT NULL,
    is_revoked BOOLEAN DEFAULT FALSE,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create data_encryption_keys table for key management
CREATE TABLE IF NOT EXISTS data_encryption_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    key_name VARCHAR(100) UNIQUE NOT NULL,
    encrypted_key TEXT NOT NULL,
    key_version INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    rotated_at TIMESTAMP
);

-- Create security_policies table for configurable security rules
CREATE TABLE IF NOT EXISTS security_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_name VARCHAR(100) UNIQUE NOT NULL,
    policy_type VARCHAR(50) NOT NULL, -- PASSWORD, RATE_LIMIT, SESSION, ENCRYPTION
    policy_config JSONB NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create security_alerts table for monitoring and alerting
CREATE TABLE IF NOT EXISTS security_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_type VARCHAR(50) NOT NULL, -- BRUTE_FORCE, SUSPICIOUS_ACTIVITY, DATA_BREACH, etc.
    severity VARCHAR(20) NOT NULL, -- LOW, MEDIUM, HIGH, CRITICAL
    title VARCHAR(255) NOT NULL,
    description TEXT,
    user_id UUID,
    ip_address VARCHAR(45),
    details JSONB,
    is_resolved BOOLEAN DEFAULT FALSE,
    resolved_at TIMESTAMP,
    resolved_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for security tables
CREATE INDEX IF NOT EXISTS idx_rate_limiting_identifier ON rate_limiting(identifier);
CREATE INDEX IF NOT EXISTS idx_rate_limiting_action_type ON rate_limiting(action_type);
CREATE INDEX IF NOT EXISTS idx_rate_limiting_window_start ON rate_limiting(window_start);
CREATE INDEX IF NOT EXISTS idx_rate_limiting_is_blocked ON rate_limiting(is_blocked);

CREATE INDEX IF NOT EXISTS idx_security_events_event_type ON security_events(event_type);
CREATE INDEX IF NOT EXISTS idx_security_events_user_id ON security_events(user_id);
CREATE INDEX IF NOT EXISTS idx_security_events_ip_address ON security_events(ip_address);
CREATE INDEX IF NOT EXISTS idx_security_events_success ON security_events(success);
CREATE INDEX IF NOT EXISTS idx_security_events_created_at ON security_events(created_at);

CREATE INDEX IF NOT EXISTS idx_encrypted_data_entity_type ON encrypted_data(entity_type);
CREATE INDEX IF NOT EXISTS idx_encrypted_data_entity_id ON encrypted_data(entity_id);
CREATE INDEX IF NOT EXISTS idx_encrypted_data_field_name ON encrypted_data(field_name);

CREATE INDEX IF NOT EXISTS idx_session_tokens_user_id ON session_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_session_tokens_token ON session_tokens(token);
CREATE INDEX IF NOT EXISTS idx_session_tokens_token_type ON session_tokens(token_type);
CREATE INDEX IF NOT EXISTS idx_session_tokens_expires_at ON session_tokens(expires_at);
CREATE INDEX IF NOT EXISTS idx_session_tokens_is_revoked ON session_tokens(is_revoked);

CREATE INDEX IF NOT EXISTS idx_security_alerts_alert_type ON security_alerts(alert_type);
CREATE INDEX IF NOT EXISTS idx_security_alerts_severity ON security_alerts(severity);
CREATE INDEX IF NOT EXISTS idx_security_alerts_user_id ON security_alerts(user_id);
CREATE INDEX IF NOT EXISTS idx_security_alerts_is_resolved ON security_alerts(is_resolved);
CREATE INDEX IF NOT EXISTS idx_security_alerts_created_at ON security_alerts(created_at);

-- Insert default security policies
INSERT INTO security_policies (policy_name, policy_type, policy_config) VALUES 
('Password Policy', 'PASSWORD', '{"minLength": 8, "maxLength": 128, "requireUppercase": true, "requireLowercase": true, "requireNumbers": true, "requireSpecialChars": true, "preventCommonPasswords": true, "preventSequentialChars": true, "preventRepeatedChars": 3}'),
('Login Rate Limit', 'RATE_LIMIT', '{"maxAttempts": 5, "windowMinutes": 15, "blockDurationMinutes": 30}'),
('Registration Rate Limit', 'RATE_LIMIT', '{"maxAttempts": 3, "windowMinutes": 60, "blockDurationMinutes": 60}'),
('Email Verification Rate Limit', 'RATE_LIMIT', '{"maxAttempts": 3, "windowMinutes": 30, "blockDurationMinutes": 30}'),
('Password Reset Rate Limit', 'RATE_LIMIT', '{"maxAttempts": 3, "windowMinutes": 30, "blockDurationMinutes": 30}'),
('Session Management', 'SESSION', '{"accessTokenExpirationMinutes": 15, "refreshTokenExpirationDays": 7, "maxConcurrentSessions": 5}'),
('Data Encryption', 'ENCRYPTION', '{"algorithm": "AES-256-GCM", "keyRotationDays": 90, "encryptSensitiveFields": true}')
ON CONFLICT (policy_name) DO NOTHING;

-- Insert default encryption key (this should be replaced with a real key in production)
INSERT INTO data_encryption_keys (key_name, encrypted_key, key_version) VALUES 
('default_encryption_key', 'emilAiSecureEncryptionKey2024Base64EncodedForProductionUse', 1)
ON CONFLICT (key_name) DO NOTHING;
