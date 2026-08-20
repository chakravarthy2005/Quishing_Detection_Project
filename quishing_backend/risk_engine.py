"""
Risk Assessment Engine
Aggregates Stage 1 (Physical), Stage 2 (Network), and Stage 3 (Cloud Sandbox) metrics
into a unified 0-100 Risk Score and generates Zero-Trust Verdicts.
"""

def calculate_unified_risk_score(stage1_res: dict, stage2_res: dict, stage3_res: dict) -> dict:
    p_score = 0
    if stage1_res.get("is_tampered_overlay"):
        p_score += int(stage1_res.get("tamper_confidence", 0.8) * 100)
    else:
        p_score += int(stage1_res.get("dct_high_freq_ratio", 0) * 300)
    p_score = min(100, max(0, p_score))

    n_score = 0
    if stage2_res.get("exceeds_hop_limit"):
        n_score += 45
    else:
        n_score += (stage2_res.get("hop_count", 1) - 1) * 15
        
    n_score += stage2_res.get("tld_risk_score", 0)
    if stage2_res.get("is_recently_registered"):
        n_score += 35
    n_score = min(100, max(0, n_score))

    s_score = 0
    if stage3_res.get("is_cloaked_attack"):
        s_score += 90
    triggers = stage3_res.get("suspicious_triggers", [])
    s_score += len(triggers) * 30
    s_score = min(100, max(0, s_score))

    total_risk_score = int(round((p_score * 0.30) + (n_score * 0.35) + (s_score * 0.35)))
    total_risk_score = min(100, max(0, total_risk_score))

    if total_risk_score >= 70:
        verdict = "CRITICAL MALICIOUS"
        recommendation = "DANGER: Do not open link or make payment. High confidence quishing threat."
        color_hex = "#FF3D00"
    elif total_risk_score >= 30:
        verdict = "SUSPICIOUS"
        recommendation = "WARNING: Suspicious anomalies detected (unusual redirect chain or recent domain registration)."
        color_hex = "#FFD600"
    else:
        verdict = "SAFE"
        recommendation = "VERIFIED SAFE: All zero-trust checks passed clean."
        color_hex = "#00E676"

    all_issues = []
    if stage1_res.get("is_tampered_overlay"):
        all_issues.append("Physical QR sticker overlay detected (DCT spectral anomaly)")
    if stage2_res.get("exceeds_hop_limit"):
        all_issues.append(f"Redirect Abyss: {stage2_res.get('hop_count')} HTTP hops detected (> 3 limit)")
    if stage2_res.get("is_recently_registered"):
        all_issues.append(f"Domain registered only {stage2_res.get('domain_age_days')} days ago (< 30 days threshold)")
    if stage2_res.get("tld_risk_score", 0) > 30:
        all_issues.append("Suspicious Top-Level Domain (TLD)")
    if stage3_res.get("is_cloaked_attack"):
        all_issues.append("Time-delayed cloaked malware/phishing site disarmed in sandbox")
        
    for trig in stage3_res.get("suspicious_triggers", []):
        if trig not in all_issues:
            all_issues.append(trig)

    return {
        "risk_score": total_risk_score,
        "verdict": verdict,
        "color_hex": color_hex,
        "recommendation": recommendation,
        "breakdown_scores": {
            "physical_layer_score": p_score,
            "network_layer_score": n_score,
            "sandbox_behavioral_score": s_score
        },
        "issues_detected": all_issues,
        "stage1_physical": stage1_res,
        "stage2_network": stage2_res,
        "stage3_sandbox": stage3_res
    }
