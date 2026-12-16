import os
import urllib.request
import urllib.error
import json
import pytest

API_BASE_URL = os.environ.get("API_BASE_URL", "http://localhost/algoquest_backend")


def http_call(path, method="GET", payload=None, headers=None):
    url = f"{API_BASE_URL.rstrip('/')}/{path.lstrip('/')}"
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    req_headers = {"Content-Type": "application/json", **(headers or {})}
    req = urllib.request.Request(url, method=method, data=data, headers=req_headers)
    try:
        with urllib.request.urlopen(req, timeout=5) as resp:
            return resp.status, resp.read().decode("utf-8", errors="ignore")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", errors="ignore")
    except Exception as e:
        pytest.skip(f"Backend not reachable at {API_BASE_URL}: {e}")


def test_dashboard_requires_auth():
    status, _ = http_call("/api/dashboard")
    assert status in (401, 403)


def test_login_rejects_invalid_credentials():
    status, _ = http_call("/api/auth/login", method="POST", payload={"email": "invalid@example.com", "password": "wrong"})
    assert status in (400, 401, 404)


def test_learning_complete_requires_auth():
    status, _ = http_call("/api/learning/complete", method="POST", payload={"lesson_id": 1})
    assert status in (401, 403)
