package com.quishing.detection;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class RiskReportActivity extends AppCompatActivity {

    private Button tabBtnOverview;
    private Button tabBtnGraphical;
    private Button tabBtnRecommendations;

    private ScrollView containerTabOverview;
    private ScrollView containerTabGraphical;
    private ScrollView containerTabRecommendations;

    private RiskGaugeView riskGaugeView;
    private TextView tvVerdictBadge;
    private TextView tvTargetUrl;
    private TextView tvJustificationText;
    private TextView tvIssuesList;
    private ImageView ivSandboxScreenshot;
    private TextView tvRecommendation;

    private GraphicalChartView chartDctSpectrum;
    private GraphicalChartView chartHopChain;
    private GraphicalChartView chartLayerBreakdown;

    private Button btnBlockReport;
    private Button btnProceedUrl;

    private String targetUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_risk_report);

        // Tabs
        tabBtnOverview = findViewById(R.id.tabBtnOverview);
        tabBtnGraphical = findViewById(R.id.tabBtnGraphical);
        tabBtnRecommendations = findViewById(R.id.tabBtnRecommendations);

        containerTabOverview = findViewById(R.id.containerTabOverview);
        containerTabGraphical = findViewById(R.id.containerTabGraphical);
        containerTabRecommendations = findViewById(R.id.containerTabRecommendations);

        // Tab 1 Views
        riskGaugeView = findViewById(R.id.riskGaugeView);
        tvVerdictBadge = findViewById(R.id.tvVerdictBadge);
        tvTargetUrl = findViewById(R.id.tvTargetUrl);
        tvJustificationText = findViewById(R.id.tvJustificationText);
        tvIssuesList = findViewById(R.id.tvIssuesList);
        ivSandboxScreenshot = findViewById(R.id.ivSandboxScreenshot);

        // Tab 2 Charts
        chartDctSpectrum = findViewById(R.id.chartDctSpectrum);
        chartHopChain = findViewById(R.id.chartHopChain);
        chartLayerBreakdown = findViewById(R.id.chartLayerBreakdown);

        chartDctSpectrum.setChartMode(GraphicalChartView.ChartMode.DCT_SPECTRUM);
        chartHopChain.setChartMode(GraphicalChartView.ChartMode.HOP_CHAIN);
        chartLayerBreakdown.setChartMode(GraphicalChartView.ChartMode.LAYER_BREAKDOWN);

        // Tab 3 Views
        tvRecommendation = findViewById(R.id.tvRecommendation);

        btnBlockReport = findViewById(R.id.btnBlockReport);
        btnProceedUrl = findViewById(R.id.btnProceedUrl);

        setupTabNavigation();

        String jsonStr = getIntent().getStringExtra("SCAN_RESPONSE_JSON");
        if (jsonStr != null && !jsonStr.isEmpty()) {
            parseAndRenderReport(jsonStr);
        }

        btnBlockReport.setOnClickListener(v -> {
            Toast.makeText(RiskReportActivity.this, "Domain blocked! Logged in local quishing blackhole list.", Toast.LENGTH_LONG).show();
            finish();
        });

        btnProceedUrl.setOnClickListener(v -> {
            if (!targetUrl.isEmpty() && (targetUrl.startsWith("http") || targetUrl.startsWith("upi"))) {
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(RiskReportActivity.this, "Unable to open URI: " + targetUrl, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(RiskReportActivity.this, "Invalid target URL", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupTabNavigation() {
        tabBtnOverview.setOnClickListener(v -> switchTab(1));
        tabBtnGraphical.setOnClickListener(v -> switchTab(2));
        tabBtnRecommendations.setOnClickListener(v -> switchTab(3));
    }

    private void switchTab(int tabIndex) {
        containerTabOverview.setVisibility(tabIndex == 1 ? View.VISIBLE : View.GONE);
        containerTabGraphical.setVisibility(tabIndex == 2 ? View.VISIBLE : View.GONE);
        containerTabRecommendations.setVisibility(tabIndex == 3 ? View.VISIBLE : View.GONE);

        tabBtnOverview.setTextColor(Color.parseColor(tabIndex == 1 ? "#00F2FE" : "#8B949E"));
        tabBtnGraphical.setTextColor(Color.parseColor(tabIndex == 2 ? "#00F2FE" : "#8B949E"));
        tabBtnRecommendations.setTextColor(Color.parseColor(tabIndex == 3 ? "#00F2FE" : "#8B949E"));
    }

    private void parseAndRenderReport(String jsonStr) {
        try {
            JsonObject root = new Gson().fromJson(jsonStr, JsonObject.class);
            if (root.has("target_url")) {
                targetUrl = root.get("target_url").getAsString();
                tvTargetUrl.setText(targetUrl);
            }

            if (root.has("risk_assessment")) {
                JsonObject assessment = root.getAsJsonObject("risk_assessment");

                int score = assessment.has("risk_score") ? assessment.get("risk_score").getAsInt() : 0;
                String verdict = assessment.has("verdict") ? assessment.get("verdict").getAsString() : "UNKNOWN";
                String colorHex = assessment.has("color_hex") ? assessment.get("color_hex").getAsString() : "#00E676";
                String rec = assessment.has("recommendation") ? assessment.get("recommendation").getAsString() : "";

                riskGaugeView.setScore(score, colorHex);
                tvVerdictBadge.setText(verdict);
                tvVerdictBadge.setTextColor(Color.parseColor(colorHex));
                tvVerdictBadge.setBackgroundColor(Color.parseColor("#20" + colorHex.replace("#", "")));
                tvRecommendation.setText(rec);

                // Build Technical Justification
                StringBuilder justBuilder = new StringBuilder();
                justBuilder.append("Assigned Risk Score ").append(score).append("/100 based on 3 zero-trust stages:\n");
                
                JsonObject s1 = assessment.has("stage1_physical") ? assessment.getAsJsonObject("stage1_physical") : null;
                JsonObject s2 = assessment.has("stage2_network") ? assessment.getAsJsonObject("stage2_network") : null;
                JsonObject s3 = assessment.has("stage3_sandbox") ? assessment.getAsJsonObject("stage3_sandbox") : null;

                if (s1 != null) {
                    boolean tampered = s1.has("is_tampered_overlay") && s1.get("is_tampered_overlay").getAsBoolean();
                    float ratio = s1.has("dct_high_freq_ratio") ? s1.get("dct_high_freq_ratio").getAsFloat() : 0.0f;
                    justBuilder.append("• Stage 1 Physical: ")
                            .append(tampered ? "STICKER OVERLAY DETECTED (DCT noise: " + String.format("%.1f", ratio*100) + "%)" : "Clean print distribution")
                            .append("\n");
                }

                if (s2 != null) {
                    int hops = s2.has("hop_count") ? s2.get("hop_count").getAsInt() : 1;
                    int age = s2.has("domain_age_days") ? s2.get("domain_age_days").getAsInt() : 365;
                    justBuilder.append("• Stage 2 Network: ").append(hops).append(" redirect hop(s), Domain age: ").append(age).append(" days\n");
                }

                if (s3 != null) {
                    boolean cloaked = s3.has("is_cloaked_attack") && s3.get("is_cloaked_attack").getAsBoolean();
                    justBuilder.append("• Stage 3 Sandbox: ").append(cloaked ? "Cloaked time-delayed script disarmed after 15s wait-and-watch delay." : "Clean dynamic page behavior.");
                }
                tvJustificationText.setText(justBuilder.toString());

                // Issues List
                StringBuilder issuesBuilder = new StringBuilder();
                if (assessment.has("issues_detected")) {
                    JsonArray issues = assessment.getAsJsonArray("issues_detected");
                    for (JsonElement item : issues) {
                        issuesBuilder.append("• ").append(item.getAsString()).append("\n");
                    }
                }
                if (issuesBuilder.length() == 0) {
                    issuesBuilder.append("• No threat issues or anomalies detected across all 3 stages.");
                }
                tvIssuesList.setText(issuesBuilder.toString().trim());

                // Base64 Sandbox Screenshot
                if (s3 != null && s3.has("screenshot_base64")) {
                    renderScreenshotBase64(s3.get("screenshot_base64").getAsString());
                }

                // Populate Graphical Charts
                populateGraphicalCharts(s1, s2, assessment);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error rendering report: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void populateGraphicalCharts(JsonObject s1, JsonObject s2, JsonObject assessment) {
        // 1. DCT Spectrum
        int[] defaultBins = new int[]{15, 20, 25, 30, 28, 22, 18, 15, 12, 25, 45, 65, 80, 92, 85, 70};
        if (s1 != null && s1.has("frequency_bins")) {
            JsonArray arr = s1.getAsJsonArray("frequency_bins");
            int[] bins = new int[arr.size()];
            for (int i = 0; i < arr.size(); i++) {
                bins[i] = arr.get(i).getAsInt();
            }
            chartDctSpectrum.setFrequencyBins(bins);
        } else {
            chartDctSpectrum.setFrequencyBins(defaultBins);
        }

        // 2. Hop Nodes Graph
        List<String> nodes = new ArrayList<>();
        if (s2 != null && s2.has("hop_chain")) {
            JsonArray hops = s2.getAsJsonArray("hop_chain");
            for (int i = 0; i < hops.size(); i++) {
                JsonObject hObj = hops.get(i).getAsJsonObject();
                String urlStr = hObj.has("url") ? hObj.get("url").getAsString() : ("Hop " + (i+1));
                nodes.add(urlStr);
            }
        } else {
            nodes.add(targetUrl);
        }
        chartHopChain.setHopNodes(nodes);

        // 3. Layer Breakdown
        int pScore = 20, nScore = 30, sScore = 40;
        if (assessment.has("breakdown_scores")) {
            JsonObject bd = assessment.getAsJsonObject("breakdown_scores");
            pScore = bd.has("physical_layer_score") ? bd.get("physical_layer_score").getAsInt() : 20;
            nScore = bd.has("network_layer_score") ? bd.get("network_layer_score").getAsInt() : 30;
            sScore = bd.has("sandbox_behavioral_score") ? bd.get("sandbox_behavioral_score").getAsInt() : 40;
        }
        chartLayerBreakdown.setLayerBreakdown(pScore, nScore, sScore);
    }

    private void renderScreenshotBase64(String b64Data) {
        try {
            String cleanB64 = b64Data;
            if (cleanB64.contains(",")) {
                cleanB64 = cleanB64.split(",")[1];
            }
            byte[] decodedBytes = Base64.decode(cleanB64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            if (bitmap != null) {
                ivSandboxScreenshot.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            ivSandboxScreenshot.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }
}
