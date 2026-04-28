-- ========================================================================
-- Version 2: Add Performance Indexes for Analytics Endpoint
-- ========================================================================
-- Feature Branch: feature/optimize-analytics-indexes
-- Author: Performance Assessment Report Part 2
-- Date: 2026-04-28
-- ========================================================================

-- Composite index for author_id filtering with time sorting
-- Purpose: Optimize author-based result retrieval for analytics calculations
-- Supports query pattern: SELECT * FROM results WHERE author_id = ? ORDER BY time DESC LIMIT 100
CREATE INDEX IF NOT EXISTS idx_results_author_id_time
ON results(author_id, time DESC);

-- Covering index to avoid table lookup (eliminate secondary index lookup)
-- Purpose: Enable covering index optimization where MySQL can serve entire query from index alone
-- Includes all columns needed by typical analytics queries
CREATE INDEX IF NOT EXISTS idx_results_author_covering
ON results(author_id, time, complexity, id);

-- ========================================================================
-- Verification Queries (for testing in database console)
-- ========================================================================

-- Check if indexes exist
SELECT
    table_name,
    index_name,
    column_name,
    seq_in_index,
    cardinality
FROM information_schema.statistics
WHERE table_schema = DATABASE()
  AND table_name = 'results'
ORDER BY table_name, index_name;

-- Analyze query plan with new index (expected output: "Using where" not "Using filesort")
EXPLAIN ANALYZE
SELECT id, complexity
FROM results
WHERE author_id = 1
ORDER BY time DESC
LIMIT 100;

-- Expected result before optimization:
--   Type: ALL
--   rows: ~500 (full table scan)
--   Extra: Using where; Using filesort
--
-- Expected result after optimization:
--   Type: range
--   rows: <10 (only recent records needed)
--   Extra: Using where

-- ========================================================================
-- Rollback script (execute only if indexes cause issues)
-- DROP INDEX idx_results_author_id_time ON results;
-- DROP INDEX idx_results_author_covering ON results;
-- ========================================================================
