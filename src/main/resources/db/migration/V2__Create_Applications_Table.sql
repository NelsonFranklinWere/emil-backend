-- Create applications table
CREATE TABLE IF NOT EXISTS applications (
    application_id UUID PRIMARY KEY,
    job_id VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(255),
    cover_letter TEXT,
    skills TEXT,
    cv_url TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    score INTEGER,
    reasons TEXT,
    calendar_id VARCHAR(255),
    meeting_link TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_applications_job_id ON applications(job_id);
CREATE INDEX IF NOT EXISTS idx_applications_status ON applications(status);
CREATE INDEX IF NOT EXISTS idx_applications_email ON applications(email);
CREATE INDEX IF NOT EXISTS idx_applications_created_at ON applications(created_at);

-- Add foreign key constraint if jobs table exists
-- ALTER TABLE applications ADD CONSTRAINT fk_applications_job_id FOREIGN KEY (job_id) REFERENCES jobs(id);

