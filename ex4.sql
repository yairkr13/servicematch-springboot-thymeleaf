-- ===============================
-- ServiceMatch Database Schema (MySQL Compatible)
-- Database: ex4
-- ===============================

-- ===============================
-- Table: users
-- ===============================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(180) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    is_pro BOOLEAN NOT NULL DEFAULT FALSE,
    banned BOOLEAN NOT NULL DEFAULT FALSE,
    banned_at TIMESTAMP NULL
);

CREATE INDEX idx_users_email ON users(email);

-- ===============================
-- Table: categories
-- ===============================
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- ===============================
-- Table: service_requests
-- ===============================
CREATE TABLE service_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    category_id BIGINT NOT NULL,
    seeker_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    desired_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    FOREIGN KEY (seeker_id) REFERENCES users(id)
);

-- ===============================
-- Table: proposals
-- ===============================
CREATE TABLE proposals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES service_requests(id),
    FOREIGN KEY (provider_id) REFERENCES users(id)
);

-- ===============================
-- Table: user_profiles
-- ===============================
CREATE TABLE user_profiles (
    user_id BIGINT PRIMARY KEY,
    bio TEXT,
    location VARCHAR(200),
    phone_number VARCHAR(100),
    skills TEXT,
    website VARCHAR(200),
    years_of_experience INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ===============================
-- Table: provider_categories (Many-to-Many)
-- ===============================
CREATE TABLE provider_categories (
    user_id BIGINT,
    category_id BIGINT,
    PRIMARY KEY (user_id, category_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

-- ===============================
-- Table: ratings
-- ===============================
CREATE TABLE ratings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proposal_id BIGINT NOT NULL,
    rater_id BIGINT NOT NULL,
    rated_user_id BIGINT NOT NULL,
    score INT NOT NULL CHECK (score >= 1 AND score <= 5),
    comment TEXT,
    quality_score INT CHECK (quality_score >= 1 AND quality_score <= 5),
    communication_score INT CHECK (communication_score >= 1 AND communication_score <= 5),
    timeliness_score INT CHECK (timeliness_score >= 1 AND timeliness_score <= 5),
    professionalism_score INT CHECK (professionalism_score >= 1 AND professionalism_score <= 5),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (proposal_id) REFERENCES proposals(id),
    FOREIGN KEY (rater_id) REFERENCES users(id),
    FOREIGN KEY (rated_user_id) REFERENCES users(id)
);

CREATE UNIQUE INDEX unique_rating ON ratings(proposal_id, rater_id);

-- ===============================
-- Table: applications
-- ===============================
CREATE TABLE applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP,
    message VARCHAR(500),
    FOREIGN KEY (request_id) REFERENCES service_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (provider_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX unique_application ON applications(request_id, provider_id);

-- ===============================
-- Table: provider_ratings
-- ===============================
CREATE TABLE provider_ratings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    seeker_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    FOREIGN KEY (seeker_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (provider_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX unique_rating_per_application ON provider_ratings(application_id, seeker_id);

-- ===============================
-- Table: provider_stats
-- ===============================
CREATE TABLE provider_stats (
    provider_id BIGINT PRIMARY KEY,
    average_rating DECIMAL(3,2),
    total_ratings INT NOT NULL DEFAULT 0,
    average_quality_score DECIMAL(3,2),
    average_communication_score DECIMAL(3,2),
    average_timeliness_score DECIMAL(3,2),
    average_professionalism_score DECIMAL(3,2),
    total_proposals INT NOT NULL DEFAULT 0,
    accepted_proposals INT NOT NULL DEFAULT 0,
    completed_jobs INT NOT NULL DEFAULT 0,
    acceptance_rate DECIMAL(5,2),
    completion_rate DECIMAL(5,2),
    average_response_time DECIMAL(8,2),
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (provider_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ===============================
-- Initial Data
-- ===============================

-- Insert Categories
INSERT INTO categories (name) VALUES 
('Web Development'),
('Graphic Design'),
('Writing & Translation'),
('Digital Marketing'),
('Video & Animation'),
('Music & Audio'),
('Programming & Tech'),
('Business'),
('Lifestyle'),
('Home & Garden');

-- Insert Admin User (password: admin123)
INSERT INTO users (email, password, role, first_name, last_name) VALUES 
('admin@servicematch.com', 'PLACEHOLDER', 'ADMIN', 'Admin', 'User');

-- Insert Sample Seekers (password: password123)
INSERT INTO users (email, password, role, first_name, last_name) VALUES 
('john.seeker@email.com', 'PLACEHOLDER', 'SEEKER', 'John', 'Smith'),
('sarah.client@email.com', 'PLACEHOLDER', 'SEEKER', 'Sarah', 'Johnson'),
('mike.buyer@email.com', 'PLACEHOLDER', 'SEEKER', 'Mike', 'Davis');

-- Insert Sample Providers (password: password123)
INSERT INTO users (email, password, role, first_name, last_name) VALUES 
('alice.dev@email.com', 'PLACEHOLDER', 'PROVIDER', 'Alice', 'Wilson'),
('bob.designer@email.com', 'PLACEHOLDER', 'PROVIDER', 'Bob', 'Brown'),
('emma.writer@email.com', 'PLACEHOLDER', 'PROVIDER', 'Emma', 'Taylor');

-- Insert User Profiles
INSERT INTO user_profiles (user_id, bio, location, skills, years_of_experience) VALUES 
(4, 'Full-stack developer with expertise in Spring Boot and React', 'Tel Aviv, Israel', 'Java, Spring Boot, React, MySQL, JavaScript', 5),
(5, 'Creative graphic designer specializing in brand identity and web design', 'Haifa, Israel', 'Photoshop, Illustrator, Figma, Branding, UI/UX', 3),
(6, 'Professional content writer and translator with multilingual skills', 'Jerusalem, Israel', 'Content Writing, Translation, SEO, Copywriting', 4);

-- Insert Provider Categories
INSERT INTO provider_categories (user_id, category_id) VALUES 
(4, 1), -- Alice - Web Development
(4, 7), -- Alice - Programming & Tech
(5, 2), -- Bob - Graphic Design
(6, 3); -- Emma - Writing & Translation

-- Insert Sample Service Requests
INSERT INTO service_requests (title, description, category_id, seeker_id, desired_date) VALUES 
('E-commerce Website Development', 'Need a modern e-commerce website with payment integration and admin panel', 1, 2, '2025-10-15'),
('Company Logo Design', 'Looking for a professional logo design for my startup company', 2, 3, '2025-09-30'),
('Content Writing for Blog', 'Need high-quality blog posts about technology trends', 3, 2, '2025-10-01'),
('Mobile App Development', 'Require a mobile app for iOS and Android platforms', 7, 3, '2025-11-01');

-- Insert Sample Proposals
INSERT INTO proposals (request_id, provider_id, price, message) VALUES 
(1, 4, 2500.00, 'I can build a modern e-commerce website using Spring Boot and React. I have 5 years of experience in web development.'),
(2, 5, 500.00, 'I specialize in logo design and brand identity. I can create a unique and professional logo for your startup.'),
(3, 6, 300.00, 'I am an experienced content writer with expertise in technology topics. I can deliver high-quality blog posts.'),
(1, 5, 2800.00, 'I can create a beautiful and functional e-commerce website with modern design principles.');

-- Insert Provider Stats (initial data)
INSERT INTO provider_stats (provider_id, total_proposals, accepted_proposals, completed_jobs) VALUES 
(4, 1, 0, 0),
(5, 2, 0, 0),
(6, 1, 0, 0);