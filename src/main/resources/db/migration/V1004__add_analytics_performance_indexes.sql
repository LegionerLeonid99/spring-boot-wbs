-- ========================================================================
-- Version 4: Add Performance Indexes for Analytics Endpoint
-- ========================================================================
-- Feature Branch: performance-optimizations
-- Author: Part 2 Performance Assessment Report - FIXING THE ANALYTICS BOTTLENECK
-- Date: 2026-04-29
-- ========================================================================

-- These indexes are CRITICAL for the /api/analytics/location endpoint performance
-- under concurrent load. They optimize the author_id-based result retrieval query.

-- Composite index for filtering by author_id and ordering by time (descending)
-- Purpose: Optimize author-based result retrieval for analytics calculations
-- Supports query pattern: SELECT * FROM results WHERE author_id = ? ORDER BY time DESC LIMIT 100
-- Using this composite index, MySQL can avoid filesort and use index scan directly
CREATE INDEX IF NOT EXISTS idx_results_author_id_time
ON results(author_id, time DESC);

-- Covering index that includes all columns needed by analytics queries
-- Purpose: Enable covering index optimization where MySQL can serve entire query from index alone
-- Includes all columns needed for analytics endpoint to avoid table lookup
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

-- Expected result BEFORE optimization:
--   Type: ALL
--   rows: ~500 (full table scan)
--   Extra: Using where; Using filesort
--
-- Expected result AFTER optimization:
--   Type: range
--   rows: <10 (only recent records needed)
--   Extra: Using where

-- ========================================================================
-- Rollback script (execute only if indexes cause issues)
-- DROP INDEX idx_results_author_id_time ON results;
-- DROP INDEX idx_results_author_covering ON results;
-- ========================================================================
