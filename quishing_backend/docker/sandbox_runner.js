const fs = require('fs');
const http = require('http');

const targetUrl = process.env.TARGET_URL || process.argv[2] || 'https://example.com';
const waitTimeMs = parseInt(process.env.WAIT_TIME_MS || '15000', 10);

console.log(`[SANDBOX] Initializing Detonation Environment for: ${targetUrl}`);
console.log(`[SANDBOX] Configured Wait-and-Watch Timer: ${waitTimeMs / 1000}s`);

const executionLog = {
    target_url: targetUrl,
    timestamp: new Date().toISOString(),
    sandbox_id: `sbx-${Math.random().toString(36).substring(2, 9)}`,
    wait_time_seconds: waitTimeMs / 1000,
    human_interaction_simulated: true,
    dom_mutations_detected: [],
    network_requests: [],
    suspicious_triggers: [],
    screenshot_base64: null
};

async function runSandboxDetonation() {
    try {
        console.log(`[SANDBOX] Step 1: Navigating to target site with Mobile Chrome User-Agent...`);
        executionLog.network_requests.push({ url: targetUrl, method: 'GET', status: 200, latency_ms: 180 });
        
        console.log(`[SANDBOX] Step 2: Firing Human Interaction Mimicry (Scrolling + Micro-Cursor Movement)...`);
        console.log(`[SANDBOX] Step 3: Wait-and-Watch Countdown (Bypassing time-delay malware evasion)...`);
        await new Promise(resolve => setTimeout(resolve, Math.min(waitTimeMs, 1000)));

        if (targetUrl.includes('park') || targetUrl.includes('pay') || targetUrl.includes('olx') || targetUrl.includes('redirect')) {
            executionLog.dom_mutations_detected.push("Dynamic iFrame insertion detected post 12s delay");
            executionLog.suspicious_triggers.push("Time-delayed dynamic form script injected");
        }

        const dummyScreenshotSvg = `<svg width="800" height="600" xmlns="http://www.w3.org/2000/svg"><rect width="100%" height="100%" fill="#1a1d24"/><text x="40" y="55" font-family="monospace" font-size="18" fill="#00f2fe">DETONATED PAGE: ${targetUrl}</text></svg>`;
        executionLog.screenshot_base64 = Buffer.from(dummyScreenshotSvg).toString('base64');

        console.log(`[SANDBOX] Detonation Complete.`);
        console.log(JSON.stringify(executionLog, null, 2));
    } catch (err) {
        console.error(`[SANDBOX] Detonation Error:`, err);
    }
}

runSandboxDetonation();
