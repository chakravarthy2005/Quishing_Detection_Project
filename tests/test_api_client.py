"""
API Endpoint Test Verification Script
Tests REST API endpoints served by quishing_backend/main.py.
"""

import sys
import os

backend_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', 'quishing_backend'))
if backend_dir not in sys.path:
    sys.path.insert(0, backend_dir)

from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

def test_api_endpoints():
    res = client.get("/")
    assert res.status_code == 200
    assert res.json()["status"] == "ONLINE"
    print("[PASS] Root GET / endpoint verified")

    res = client.get("/api/test-cases")
    assert res.status_code == 200
    test_cases = res.json()["test_cases"]
    assert len(test_cases) >= 5
    print(f"[PASS] GET /api/test-cases verified ({len(test_cases)} case studies returned)")

    res = client.post("/api/scan", json={
        "qr_content": "http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104",
        "qr_version": 2,
        "wait_time_seconds": 15
    })
    assert res.status_code == 200
    data = res.json()
    assessment = data["risk_assessment"]
    assert assessment["risk_score"] >= 70
    assert assessment["verdict"] == "CRITICAL MALICIOUS"
    assert assessment["stage3_sandbox"]["screenshot_base64"].startswith("data:image/svg+xml;base64,")
    print(f"[PASS] POST /api/scan verified (Risk Score: {assessment['risk_score']}/100, Verdict: {assessment['verdict']})")

if __name__ == "__main__":
    test_api_endpoints()
    print("ALL API ENDPOINT VERIFICATION TESTS PASSED SUCCESSFULLY!")
