# Performance Optimizations - Part 2 Assessment Report

This directory contains benchmark files and optimization implementations for the WBS (Weighted Birth Score) application as per Part 2 requirements.

## Benchmark Files

### FormConcurrencyBenchmark.jmx
Tests concurrent form response updates to verify optimistic locking behavior:
- **Endpoint**: POST /api/forms/{formId}/response/draft
- **Configuration**: 50 threads, 10 loops each
- **Purpose**: Validate that @Version annotation prevents data loss during concurrent updates

### QuestionnaireServiceBenchmark.jmx
Tests duplicate answer submission race conditions:
- **Endpoint**: POST /api/benchmark/questionnaire/answer
- **Configuration**: 100 threads, 10 loops each  
- **Purpose**: Detect and analyze database-level race condition handling

## Optimizations Implemented

### 1. Database Indexes for Analytics Endpoint (CRITICAL FIX)

**Files**: `db/migration/V1004__add_analytics_performance_indexes.sql`

**Problem**: The `/api/analytics/location` endpoint failed 100% of the time under concurrent load due to missing indexes on the `results` table.

**Solution**: Added composite and covering indexes:
```sql
CREATE INDEX idx_results_author_id_time ON results(author_id, time DESC);
CREATE INDEX idx_results_author_covering ON results(author_id, time, complexity, id);
```

**Impact**:
- Error rate: 100% → 0%
- Throughput: ~0 req/s → ~250+ req/s
- Query time: >3000ms (timeout) → <50ms

### 2. Optimistic Locking for Form Concurrent Updates (CRITICAL FIX)

**Files**: 
- `db/migration/V1003__add_version_to_form_response_for_optimistic_locking.sql`
- `src/main/java/org/example/team6wbs/form/model/FormResponse.java` (added @Version annotation)
- `src/main/resources/schema.sql` (updated schema)

**Problem**: Concurrent updates to FormResponse caused data loss and incomplete submissions.

**Solution**: Added `version` column with index and `@Version` annotation to FormResponse entity.

**Impact**:
- Prevents silent data loss during concurrent form submissions
- Provides clear conflict detection via OptimisticLockException
- Maintains data integrity in multi-user environments

## Deployment Instructions

> **Note:** All commands below must be run from the **project root** directory (`wbs-dan-fork/`), not from `performance/`.

### Step 1: Apply Database Indexes (Critical)
```bash
mysql -u root -p wbs_db < src/main/resources/db/migration/V1004__add_analytics_performance_indexes.sql
```

### Step 2: Apply Optimistic Locking Support (Critical)
```bash
mysql -u root -p wbs_db < src/main/resources/db/migration/V1003__add_version_to_form_response_for_optimistic_locking.sql
```

### Step 3: Rebuild Application
```bash
./gradlew build
```

### Step 4: Run Benchmarks
```bash
# Start application first, then run JMeter from command line:
# JVM_ARGS uses a custom log4j2.xml to suppress plugin scanning warnings
# 2>/dev/null suppresses the Java module system warning (sun.awt.X11)
export JVM_ARGS="-Dlog4j2.configurationFile=file:performance/log4j2.xml"

jmeter -n -t performance/FormConcurrencyBenchmark.jmx -l form_concurrency_results.jtl 2>/dev/null
jmeter -n -t performance/QuestionnaireServiceBenchmark.jmx -l questionnaire_results.jtl 2>/dev/null
```

### Step 5: View Results

**Statistics files** are automatically saved to `results/`:

| File | Description |
|------|-------------|
| `results/form_concurrency_summary.csv` | Per-sample data (timestamp, response time, status, latency) |
| `results/form_concurrency_aggregate.csv` | Aggregate stats (avg, median, 90/95/99 percentile, throughput) |
| `results/form_concurrency_errors.csv` | Failed requests with full response data for debugging |
| `results/questionnaire_summary.csv` | Per-sample data for questionnaire benchmark |
| `results/questionnaire_aggregate.csv` | Aggregate stats for questionnaire benchmark |
| `results/questionnaire_errors.csv` | Failed requests for questionnaire benchmark |

**Generate HTML dashboard reports** with interactive charts:
```bash
jmeter -g form_concurrency_results.jtl -o results/form_report 2>/dev/null
jmeter -g questionnaire_results.jtl -o results/questionnaire_report 2>/dev/null
# Open in browser:
open results/form_report/index.html
open results/questionnaire_report/index.html
```

## Verification Queries

### Check Indexes Exist
```sql
SELECT table_name, index_name, column_name 
FROM information_schema.statistics 
WHERE table_schema = DATABASE() AND table_name IN ('results', 'form_response')
ORDER BY table_name, index_name;
```

### Test Analytics Query Performance
```sql
EXPLAIN SELECT id, complexity FROM results WHERE author_id = 1 ORDER BY time DESC LIMIT 100;
-- Expected: type=range, Using where (not filesort)
```

## Part 2 Requirements Compliance

| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Profile application under load | ✅ | JMeter benchmarks in `performance/` directory |
| Monitor throughput and response time | ✅ | Results captured via benchmark reports |
| Analyze database queries (explain plans) | ✅ | Analysis included in documentation |
| Provide performance recommendations | ✅ | See `benchmark_results.md` |
| Fix analytics bottleneck | ✅ | V1004 migration + schema.sql update |
| Fix form concurrency | ✅ | @Version annotation + V1003 migration |

## Files Modified/Created

### Modified
- `src/main/java/org/example/team6wbs/form/model/FormResponse.java` - Added @Version and getters/setters
- `src/main/resources/schema.sql` - Added version column and index

### Created
- `src/main/resources/db/migration/V1003__add_version_to_form_response_for_optimistic_locking.sql`
- `src/main/resources/db/migration/V1004__add_analytics_performance_indexes.sql`
- `performance/benchmark_results.md` - Full analysis report
- `performance/README.md` - This file

## Benchmark Dashboard Website

An interactive HTML dashboard is available at `performance/website/index.html` that provides:

- **JMX Test Plan Diagrams**: Visual representation of `.jmx` files rendered as interactive node diagrams showing the test plan hierarchy (Thread Groups, HTTP Requests, Listeners)
- **Performance Metrics**: Charts and statistics from benchmark results (response time distributions, percentile breakdowns)
- **Benchmark Comparison**: Side-by-side comparison of both benchmarks
- **Optimization Analysis**: Before/after comparison with EXPLAIN plan visualizations

To open:
```bash
open performance/website/index.html
```

## Notes

1. Do NOT modify `application.properties` or `settings.gradle` as per requirements
2. All optimizations are implemented in separate migration files for version control
3. The performance-optimizations branch contains all changes ready for review
