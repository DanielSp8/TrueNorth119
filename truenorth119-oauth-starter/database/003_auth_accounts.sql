-- Run ONCE in MySQL Workbench using an administrative MySQL connection.
-- Plain SQL scripts; no migration framework required.
-- Do not execute the earlier 001_initial_schema.sql again.
CREATE DATABASE IF NOT EXISTS truenorth119_auth
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE truenorth119_auth;

CREATE TABLE IF NOT EXISTS auth_accounts (
    subject_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL PRIMARY KEY,
    username VARCHAR(30) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_auth_accounts_username UNIQUE (username),
    CONSTRAINT uq_auth_accounts_email UNIQUE (email)
) ENGINE=InnoDB;

-- Create a separate database login in Workbench using a strong password.
-- Run these with your password substituted, do NOT commit that SQL to Git:
-- CREATE USER 'truenorth_auth'@'localhost' IDENTIFIED BY 'YOUR-STRONG-PASSWORD';
-- GRANT SELECT, INSERT, UPDATE ON truenorth119_auth.* TO 'truenorth_auth'@'localhost';
