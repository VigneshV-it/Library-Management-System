-- ============================================
-- Library Management System - Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS books;

-- Books table
CREATE TABLE books (
    book_id     INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    author      VARCHAR(100) NOT NULL,
    isbn        VARCHAR(20)  UNIQUE,
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1
);

-- Members table
CREATE TABLE members (
    member_id   INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    phone       VARCHAR(15)
);

-- Transactions table (issue / return records)
CREATE TABLE transactions (
    txn_id      INT AUTO_INCREMENT PRIMARY KEY,
    book_id     INT NOT NULL,
    member_id   INT NOT NULL,
    issue_date  DATE NOT NULL,
    due_date    DATE NOT NULL,
    return_date DATE DEFAULT NULL,
    fine_amount DECIMAL(8,2) DEFAULT 0.00,
    FOREIGN KEY (book_id) REFERENCES books(book_id),
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

-- Sample data
INSERT INTO books (title, author, isbn, total_copies, available_copies) VALUES
('Effective Java', 'Joshua Bloch', '9780134685991', 3, 3),
('Clean Code', 'Robert C. Martin', '9780132350884', 2, 2),
('Database System Concepts', 'Silberschatz', '9780078022159', 4, 4);

INSERT INTO members (name, email, phone) VALUES
('Vignesh V', 'vignesh1632005@gmail.com', '8072714559'),
('Anita Raj', 'anita.raj@example.com', '9876543210');
