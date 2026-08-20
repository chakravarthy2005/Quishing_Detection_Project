"""
Automated Verification & Unit Test Suite for Quishing Detection System
Tests Stage 1 (DCT & Entropy), Stage 2 (Hop Counter & WHOIS), Stage 3 (Docker Sandbox), and Unified Risk Engine.
"""

import sys
import os
import unittest

backend_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', 'quishing_backend'))
if backend_dir not in sys.path:
    sys.path.insert(0, backend_dir)

from physical_analysis import calculate_shannon_entropy, calculate_dct_spectral_noise, analyze_physical_tampering
from network_analysis import check_tld_risk, perform_whois_scrutiny, track_redirect_chain, analyze_network_layer
from sandbox_execution import execute_docker_sandbox
from risk_engine import calculate_unified_risk_score

class TestQuishingDetectionSystem(unittest.TestCase):

    def test_stage1_physical_analysis_clean(self):
        res = analyze_physical_tampering("upi://pay?pa=store@upi", qr_version=2)
        self.assertEqual(res["stage"], "Stage 1: Physical Layer Analysis")
        self.assertFalse(res["is_tampered_overlay"])
        self.assertLess(res["shannon_entropy"], 4.5)

    def test_stage1_physical_analysis_tampered(self):
        res = analyze_physical_tampering("http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104", qr_version=2)
        self.assertTrue(res["is_tampered_overlay"])
        self.assertGreaterEqual(res["tamper_confidence"], 0.50)

    def test_stage2_network_analysis_hops(self):
        res = analyze_network_layer("http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104")
        self.assertTrue(res["exceeds_hop_limit"])
        self.assertGreater(res["hop_count"], 3)

    def test_stage2_network_whois_scrutiny(self):
        whois_res = perform_whois_scrutiny("delhiparking-secure-pay.xyz")
        self.assertTrue(whois_res["is_recently_registered"])
        self.assertLess(whois_res["domain_age_days"], 30)

    def test_stage3_docker_sandbox_detonation(self):
        res = execute_docker_sandbox("https://gateway-cloaked-malware.top/login-session", wait_seconds=15)
        self.assertEqual(res["stage"], "Stage 3: Cloud Sandbox Behavioral Analysis")
        self.assertTrue(res["human_interaction_simulated"])
        self.assertIsNotNone(res["screenshot_base64"])
        self.assertTrue(res["screenshot_base64"].startswith("data:image/svg+xml;base64,"))
        self.assertTrue(res["is_cloaked_attack"])

    def test_unified_risk_engine_malicious(self):
        s1 = analyze_physical_tampering("http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104", qr_version=2)
        s2 = analyze_network_layer("http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104")
        s3 = execute_docker_sandbox("https://delhiparking-secure-pay.xyz/checkout?id=992", wait_seconds=15)
        
        assessment = calculate_unified_risk_score(s1, s2, s3)
        self.assertGreaterEqual(assessment["risk_score"], 70)
        self.assertEqual(assessment["verdict"], "CRITICAL MALICIOUS")
        self.assertIn("Physical QR sticker overlay detected (DCT spectral anomaly)", assessment["issues_detected"])

    def test_unified_risk_engine_safe(self):
        s1 = analyze_physical_tampering("upi://pay?pa=coffeehouse@okicici", qr_version=2)
        s2 = analyze_network_layer("upi://pay?pa=coffeehouse@okicici")
        s3 = execute_docker_sandbox("upi://pay?pa=coffeehouse@okicici", wait_seconds=15)
        
        assessment = calculate_unified_risk_score(s1, s2, s3)
        self.assertLess(assessment["risk_score"], 30)
        self.assertEqual(assessment["verdict"], "SAFE")

if __name__ == "__main__":
    unittest.main()
