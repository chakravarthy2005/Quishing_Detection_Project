package com.quishing.detection;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.gson.JsonObject;

public class TestCasesActivity extends AppCompatActivity {

    private LinearLayout llTestCasesContainer;
    private ApiClient apiClient;

    private static class TestCase {
        String title;
        String description;
        String qrContent;
        String category;
        String colorHex;

        TestCase(String title, String description, String qrContent, String category, String colorHex) {
            this.title = title;
            this.description = description;
            this.qrContent = qrContent;
            this.category = category;
            this.colorHex = colorHex;
        }
    }

    private final TestCase[] testCases = new TestCase[]{
            new TestCase(
                    "Delhi (2025) – Parking QR Fraud",
                    "Physical sticker overlay placed on public parking meter. Uses shortened link with 4 redirect hops leading to a recent .xyz phishing site.",
                    "http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104",
                    "CRITICAL MALICIOUS",
                    "#FF3D00"
            ),
            new TestCase(
                    "Bengaluru (2025) – OLX Payment Scam",
                    "Malicious UPI QR requesting money approval disguised as an incoming payment credit.",
                    "upi://pay?pa=scammer99@ybl&pn=OLX_Verify_Store&am=5000&cu=INR&tn=Approve_Receive_Credit",
                    "SUSPICIOUS",
                    "#FFD600"
            ),
            new TestCase(
                    "Cloaked Time-Delay Malware URL",
                    "Exploits 12-second time delay before injecting malicious credential harvesting form. Disarmed during Docker sandbox 15s wait timer.",
                    "https://gateway-cloaked-malware.top/login-session",
                    "CRITICAL MALICIOUS",
                    "#FF3D00"
            ),
            new TestCase(
                    "Physical Sticker Overlay QR",
                    "High-frequency DCT noise anomaly detected on physical QR code matrix.",
                    "https://merchant-sticker-tampered.xyz/pay",
                    "CRITICAL MALICIOUS",
                    "#FF3D00"
            ),
            new TestCase(
                    "Legitimate Merchant UPI Payment QR",
                    "Clean spectral print distribution, verified domain age, no redirects, clean sandbox execution.",
                    "upi://pay?pa=coffeehouse@okicici&pn=City_Coffee_House&cu=INR",
                    "SAFE",
                    "#00E676"
            )
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_cases);

        apiClient = new ApiClient();
        llTestCasesContainer = findViewById(R.id.llTestCasesContainer);

        renderTestCasesCards();
    }

    private void renderTestCasesCards() {
        for (final TestCase tc : testCases) {
            CardView card = new CardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 16);
            card.setLayoutParams(cardParams);
            card.setCardBackgroundColor(Color.parseColor("#161B22"));
            card.setRadius(12f);

            LinearLayout innerLayout = new LinearLayout(this);
            innerLayout.setOrientation(LinearLayout.VERTICAL);
            innerLayout.setPadding(16, 16, 16, 16);

            TextView tvCategory = new TextView(this);
            tvCategory.setText(tc.category);
            tvCategory.setTextColor(Color.parseColor(tc.colorHex));
            tvCategory.setTextSize(11f);
            tvCategory.setTypeface(null, android.graphics.Typeface.BOLD);
            innerLayout.addView(tvCategory);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(tc.title);
            tvTitle.setTextColor(Color.parseColor("#F0F6FC"));
            tvTitle.setTextSize(15f);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvTitle.setPadding(0, 4, 0, 4);
            innerLayout.addView(tvTitle);

            TextView tvDesc = new TextView(this);
            tvDesc.setText(tc.description);
            tvDesc.setTextColor(Color.parseColor("#8B949E"));
            tvDesc.setTextSize(12f);
            innerLayout.addView(tvDesc);

            Button btnRun = new Button(this);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            btnParams.setMargins(0, 12, 0, 0);
            btnRun.setLayoutParams(btnParams);
            btnRun.setText("RUN 3-STAGE DETONATION TEST");
            btnRun.setTextColor(Color.parseColor("#0D1117"));
            btnRun.setBackgroundColor(Color.parseColor("#00F2FE"));
            btnRun.setTextSize(12f);
            btnRun.setTypeface(null, android.graphics.Typeface.BOLD);

            btnRun.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(TestCasesActivity.this, "Executing 3-stage sandbox test for: " + tc.title, Toast.LENGTH_SHORT).show();
                    apiClient.runFullScan(tc.qrContent, new ApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(JsonObject response) {
                            Intent intent = new Intent(TestCasesActivity.this, RiskReportActivity.class);
                            intent.putExtra("SCAN_RESPONSE_JSON", response.toString());
                            startActivity(intent);
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(TestCasesActivity.this, "Error: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });

            innerLayout.addView(btnRun);
            card.addView(innerLayout);
            llTestCasesContainer.addView(card);
        }
    }
}
