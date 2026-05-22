-- v1.0.1 - Add default categories seed data
-- Created: 2026-05-22

-- This migration will be run after users are created
-- Default categories will be created programmatically in the UserService

-- Add unique constraint to prevent duplicate category names per user
ALTER TABLE categories 
ADD CONSTRAINT uk_categories_user_name UNIQUE (user_id, name);

-- Add check constraint for category type
ALTER TABLE categories 
ADD CONSTRAINT chk_categories_type CHECK (type IN ('INCOME', 'EXPENSE'));

-- Add check constraint for transaction type
ALTER TABLE transactions 
ADD CONSTRAINT chk_transactions_type CHECK (type IN ('INCOME', 'EXPENSE'));

-- Add check constraint for user role
ALTER TABLE users 
ADD CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER'));