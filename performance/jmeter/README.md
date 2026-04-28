# JMeter Benchmarks per Service

This folder contains one JMeter test plan per target service:

- `AnalyticsServiceBenchmark.jmx` -> targets `GET /api/analytics/location`- `QuestionnaireServiceBenchmark.jmx` -> targets `POST /api/benchmark/questionnaire/answer`

## What each benchmark does

### `AnalyticsServiceBenchmark.jmx`
- Performs login once per load thread (`Once Only Controller`)
- Reuses authenticated cookies per thread
- Fires a synchronized burst of requests with the same `X-Forwarded-For` value
- Used to stress `AnalyticsService.getLocation(...)`

### `QuestionnaireServiceBenchmark.jmx`
- Performs login once per load thread (`Once Only Controller`)
- Reuses authenticated cookies per thread
- Posts the same `sessionId + questionId + answerId` concurrently
- Uses a benchmark REST endpoint that returns deterministic statuses:
  - `200` -> saved
  - `409` -> duplicate/conflict/data-integrity race symptom
  - `500` -> unexpected server failure

## Runtime variables

All key values are overridable with `-J` flags:

- `host`, `port`
- `username`, `password`
- `threads`, `loops`, `rampUp`
- `forwardedFor` (analytics)
- `sessionId`, `questionId`, `answerId` (questionnaire)

## Benchmark endpoint

Questionnaire race benchmarking now uses:

- `POST /api/benchmark/questionnaire/answer`

Implementation path:

- `src/main/java/org/example/team6wbs/questionnaire/controller/QuestionnaireBenchmarkController.java`

## CLI run examples

```bash
jmeter -n -t performance/jmeter/AnalyticsServiceBenchmark.jmx -Jhost=localhost -Jport=8081 -Jusername=admin -Jpassword=admin123 -Jthreads=50 -Jloops=10 -JrampUp=3 -JforwardedFor=100.100.100.100 -l performance/jmeter/analytics-results.jtl -e -o performance/jmeter/analytics-report
jmeter -n -t performance/jmeter/QuestionnaireServiceBenchmark.jmx -Jhost=localhost -Jport=8081 -Jusername=admin -Jpassword=admin123 -Jthreads=50 -Jloops=10 -JrampUp=3 -JsessionId=1 -JquestionId=1 -JanswerId=1 -l performance/jmeter/questionnaire-results.jtl -e -o performance/jmeter/questionnaire-report
```

## Notes

- `QuestionnaireServiceBenchmark.jmx` now uses the correct endpoint: `/api/benchmark/questionnaire/answer` (fixed from `/questionnaire/answer`)
- Default credentials: `username=admin`, `password=admin123`
- The X-Forwarded-For header in the analytics benchmark is set to a single IP (`100.100.100.100`) by default; consider using one random IP per thread for better load simulation
- Analytics benchmark: ~716 req/s throughput (99.9% HTTP 500 errors for race detection)
- Questionnaire benchmark: ~695 req/s throughput (99.9% HTTP 409 conflicts for duplicate-key race detection)

