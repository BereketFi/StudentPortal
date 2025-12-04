USE student_portal;

-- Users table (for authentication)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','STUDENT') NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Students profile table (linked to user)
CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    full_name VARCHAR(200),
    gender VARCHAR(20),
    email VARCHAR(150),
    phone VARCHAR(50),
    address TEXT,
    department VARCHAR(100),
    year INT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- System settings (feature flags, e.g., allow student registration)
CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(200) NOT NULL
);

-- Add default setting for registration (false by default)
INSERT INTO system_settings (setting_key, setting_value)
VALUES ('student_registration_enabled', 'false')
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);
