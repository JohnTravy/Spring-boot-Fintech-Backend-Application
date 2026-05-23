-- 0. Clean slate setup (Drop in reverse dependency order)
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS wallets;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS users;

-- 1. Users Table
CREATE TABLE users (
    id BINARY(16) NOT NULL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    bvn_or_nin VARCHAR(255) NOT NULL,
    account_status INT NOT NULL,
    otp_code VARCHAR(255),
    otp_expiry_time DATETIME,
    created_date DATETIME,
    updated_at DATETIME
);

-- 1b. User Roles Table (For @ElementCollection Set<String> roles)
CREATE TABLE user_roles (
    user_id BINARY(16) NOT NULL,
    roles VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 2. Wallets Table
CREATE TABLE wallets (
    wallet_id BINARY(16) NOT NULL PRIMARY KEY,
    user_id BINARY(16) NOT NULL UNIQUE,
    wallet_balance DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    wallet_status INT NOT NULL,
    created_date DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Loans Table
CREATE TABLE loans (
    loan_id BINARY(16) NOT NULL PRIMARY KEY,
    user_id BINARY(16) NOT NULL,
    loan_amount DECIMAL(15, 2) NOT NULL,
    interest_rate DECIMAL(5, 2) NOT NULL,
    loan_duration INT NOT NULL,
    loan_status INT NOT NULL,
    repayment_schedule JSON,
    created_date DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Transactions Table
CREATE TABLE transactions (
    transaction_id BINARY(16) NOT NULL PRIMARY KEY,
    user_id BINARY(16) NOT NULL,
    wallet_id BINARY(16) NOT NULL,
    transaction_type VARCHAR(255) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    transaction_status INT NOT NULL,
    reference_number VARCHAR(255) NOT NULL,
    timestamp DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (wallet_id) REFERENCES wallets(wallet_id) ON DELETE CASCADE
);

-- Explicit indexing to handle Transaction's unique reference_number requirement cleanly
CREATE UNIQUE INDEX idx_txn_reference ON transactions (reference_number);
