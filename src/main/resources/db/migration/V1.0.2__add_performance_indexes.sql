-- v1.0.2 - Add indexes for performance optimization
-- Created: 2026-05-22

-- Composite index for transaction filtering by user and type
CREATE INDEX IF NOT EXISTS idx_transactions_user_type ON transactions(user_id, type);

-- Composite index for transaction filtering by user, type and date range
CREATE INDEX IF NOT EXISTS idx_transactions_user_type_date ON transactions(user_id, type, date DESC);

-- Partial index for active refresh tokens only
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_active ON refresh_tokens(user_id, expires_at) 
WHERE revoked_at IS NULL;

-- Index for rate limiting queries
CREATE INDEX IF NOT EXISTS idx_rate_limit_window ON rate_limit_logs(ip_address, window_start);