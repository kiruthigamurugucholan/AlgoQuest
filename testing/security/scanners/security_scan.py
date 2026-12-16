import json
import os
import sys
import urllib.request
import urllib.error
from datetime import datetime, timezone

API_BASE_URL = os.environ.get("API_BASE_URL", "http://localhost/algoquest_backend")
REPORT_DIR = os.path.join(os.path.dirname(__file__), "..", "reports")


def safe_request(path, method="GET", headers=None, data=None):
    url = f"{API_BASE_URL.rstrip('/')}/{path.lstrip('/')}"
    req = urllib.request.Request(url, method=method, headers=headers or {}, data=data)
    try:
        with urllib.request.urlopen(req, timeout=5) as resp:
            return resp.status, dict(resp.headers), resp.read().decode("utf-8", errors="ignore")
    except urllib.error.HTTPError as e:
        return e.code, dict(e.headers), e.read().decode("utf-8", errors="ignore")
    except Exception as e:
        return None, {}, str(e)


def run_checks():
    os.makedirs(REPORT_DIR, exist_ok=True)
    results = []

    # SEC-001: Unauthenticated access to protected endpoint
    status, headers, body = safe_request("/api/dashboard")
    results.append({
        "id": "SEC-001",
        "check": "Unauthenticated /api/dashboard returns 401",
        "status": "PASS" if status == 401 else ("BLOCKED" if status is None else "FAIL"),
        "detail": f"HTTP {status}" if status is not None else body,
    })

    # SEC-006: Security headers check
    required_headers = ["X-Content-Type-Options", "X-Frame-Options"]
    missing = [h for h in required_headers if h not in headers]
    results.append({
        "id": "SEC-006",
        "check": "Security headers present",
        "status": "BLOCKED" if status is None else ("PASS" if not missing else "FAIL"),
        "detail": f"Missing: {missing}" if status is not None else body,
    })

    report = {
        "timestamp": datetime.now(timezone.utc).isoformat(),
        "target": API_BASE_URL,
        "results": results,
    }
    out_path = os.path.join(REPORT_DIR, "security-report.json")
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(report, f, indent=2)
    print(f"Security scan complete -> {out_path}")
    return 0


if __name__ == "__main__":
    sys.exit(run_checks())
