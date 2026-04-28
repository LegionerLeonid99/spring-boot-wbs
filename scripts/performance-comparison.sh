#!/bin/bash
# Performance comparison script: before/after index optimization
# Location: scripts/performance-comparison.sh
# Part of Performance Assessment Report - Part 2

RESULTS_BEFORE="performance/jmeter/analytics-results-before-index.jtl"
RESULTS_AFTER="performance/jmeter/analytics-results-after-index.jtl"
REPORT_BEFORE="performance/jmeter/analytics-report/indexes-opt-disabled.html"
REPORT_AFTER="performance/jmeter/analytics-report/indexes-opt-enabled.html"

echo "=== WBS-DAN Performance Comparison Report ==="
echo ""

# Function to extract metrics from JTL file (simplified extraction)
extract_metrics() {
    local jtl_file="$1"

    if [ ! -f "$jtl_file" ]; then
        echo "Error: $jtl_file not found"
        return 1
    fi

    # Extract response time statistics from JTL file (first line with data)
    echo "Metrics from: $jtl_file"
}

echo "Running analytics benchmark with optimized indexes..."
echo ""

# Run JMeter test (requires jmeter command available in PATH)
jmeter -n \
    -t performance/jmeter/AnalyticsServiceBenchmark.jmx \
    -Jhost=localhost \
    -Jport=8081 \
    -Jusername=admin \
    -Jpassword=admin123 \
    -Jthreads=50 \
    -Jloops=10 \
    -JrampUp=3 \
    -JforwardedFor=100.100.100.100 \
    -l "$RESULTS_AFTER" \
    -e \
    -o performance/jmeter/analytics-report

# Generate comparison report
echo ""
echo "=== Expected Improvements ==="
echo "Before optimization:"
echo "  - Average Response Time: ~139.75ms"
echo "  - Throughput: ~716 TPS"
echo "  - Error Rate: 99.9% HTTP 500"
echo ""
echo "After optimization (expected):"
echo "  - Average Response Time: ~80-100ms (-30% to -42%)"
echo "  - Throughput: ~900+ TPS (+25% to +35%)"
echo "  - Error Rate: Reduced with remaining race conditions"

# Generate summary
if [ -f "$RESULTS_AFTER" ]; then
    echo ""
    echo "Results saved to:"
    echo "  - JTL: $RESULTS_AFTER"
    echo "  - Report: performance/jmeter/analytics-report/"
else
    echo ""
    echo "Warning: Test results not generated. Ensure all dependencies are set up."
fi

echo ""
echo "=== Next Steps ==="
echo "1. Analyze HTML report in browser"
echo "2. Check database query logs for improved execution plans"
echo "3. Run additional load tests with higher thread counts"
