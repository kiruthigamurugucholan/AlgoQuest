# AlgoQuest – Complete Software Testing, Security & Performance Framework

## Architecture
- `testing/mobile/` — Android unit & UI test configuration (`gradlew.bat testDebugUnitTest assembleDebug`)
- `testing/website/` — Playwright automated E2E suite (`algoquest.spec.js`)
- `testing/security/` — Python OWASP API & header security scanner (`security_scan.py`)
- `testing/performance/` — k6 gradual VU load test (`load_test.js`)
- `testing/test-data/` — Shared JSON test fixtures
- `testing/test-cases/Complete_Software_Testing_Suite.xlsx` — 1,200 unique test cases (`MOB-001`..`MOB-300`, `WEB-001`..`WEB-300`, `SEC-001`..`SEC-300`, `PERF-001`..`PERF-300`) + formula-driven Summary Dashboard

## Running Tests Locally
- **Mobile (Android):** `gradlew.bat testDebugUnitTest assembleDebug`
- **Website (Playwright):** `cd testing/website && npm install && npx playwright test`
- **Security Scanner:** `python testing/security/scanners/security_scan.py`
- **Performance (k6):** `k6 run testing/performance/scripts/load_test.js`
- **Regenerate Excel Suite:** `python testing/test-cases/generate_test_suite.py`

## GitHub Actions Workflows
- `.github/workflows/mobile-testing.yml`
- `.github/workflows/website-testing.yml`
- `.github/workflows/security-testing.yml`
- `.github/workflows/performance-testing.yml`
