# Quishing (QR Phishing) Threat Detection & Verification System

A complete zero-trust security platform preventing QR code phishing, physical sticker tampering, and cloaked web attacks.

---

## Folder Structure

```
Quishing_Detection_Project/
├── android_app/           # Android Studio Mobile App (Java 11, CameraX, OpenCV DCT/Entropy UI)
│   ├── app/
│   │   ├── src/main/java/com/quishing/detection/
│   │   │   ├── MainActivity.java        # Dashboard launcher
│   │   │   ├── ScanActivity.java        # CameraX Live QR Scanner
│   │   │   ├── RiskReportActivity.java  # Threat Assessment & Sandbox Preview
│   │   │   ├── TestCasesActivity.java   # Benchmark Case Studies
│   │   │   ├── PhysicalAnalyzer.java    # Native Java DCT & Entropy Engine
│   │   │   ├── RiskGaugeView.java       # Custom Animated Risk Gauge View
│   │   │   └── ApiClient.java           # OkHttp API Manager
│   │   └── src/main/res/                # Material 3 Layouts & Colors
│   └── build.gradle.kts
│
├── quishing_backend/      # FastAPI Cloud Sandbox Backend Engine (Python 3.13)
│   ├── main.py            # FastAPI REST API Gateway
│   ├── physical_analysis.py  # Stage 1 2D DCT & Shannon Entropy
│   ├── network_analysis.py   # Stage 2 Hop Counter & WHOIS Scrutiny
│   ├── sandbox_execution.py  # Stage 3 Docker Sandbox Execution (15s wait timer, human mimicry)
│   ├── risk_engine.py        # Unified 0-100 Risk Score Aggregator
│   └── docker/
│       ├── Dockerfile.sandbox   # Ephemeral Headless Chromium Container
│       └── sandbox_runner.js    # Node.js Detonation Script
│
├── quishing_frontend/     # Web Companion Security Dashboard
│   ├── index.html         # Live Visualizer UI
│   ├── style.css          # Glassmorphism Dark Mode Palette
│   └── app.js             # Client API Communicator & Screenshot Renderer
│
└── tests/                 # Automated Verification Suite
    ├── test_quishing_system.py  # Stage 1, 2, 3 Unit Tests (7/7 PASS)
    └── test_api_client.py       # REST API Verification Tests
```

---

## Quick Start & Execution

### 1. Launch FastAPI Backend
```bash
cd quishing_backend
python main.py
```
*(Server listens at http://localhost:8000)*

### 2. Run Automated Verification Tests
```bash
python tests/test_quishing_system.py
python tests/test_api_client.py
```

### 3. Open Android App in Android Studio
1. Open the `Quishing_Detection_Project/android_app` folder in **Android Studio**.
2. Build and run on an Android Emulator or connected physical device.
3. Scan QR codes or launch real-world benchmark case studies!

### 4. Open Web Companion Dashboard
- Open `quishing_frontend/index.html` in your browser.
