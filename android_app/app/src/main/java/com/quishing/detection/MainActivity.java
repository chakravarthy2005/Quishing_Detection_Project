package com.quishing.detection;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonObject;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_GALLERY = 101;

    private Button btnStartScan;
    private Button btnGalleryUpload;
    private Button btnAnalyzeManual;
    private EditText etQrContent;
    private EditText etServerUrl;

    // Progress Dialog Overlay
    private FrameLayout progressOverlayContainer;
    private TextView tvTotalPct;
    private ProgressBar progressBarTotal;
    private TextView tvStage1Badge;
    private TextView tvStage2Badge;
    private TextView tvStage3Badge;

    private ApiClient apiClient;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        apiClient = new ApiClient();
        handler = new Handler(Looper.getMainLooper());

        btnStartScan = findViewById(R.id.btnStartScan);
        btnGalleryUpload = findViewById(R.id.btnGalleryUpload);
        btnAnalyzeManual = findViewById(R.id.btnAnalyzeManual);
        etQrContent = findViewById(R.id.etQrContent);
        etServerUrl = findViewById(R.id.etServerUrl);

        progressOverlayContainer = findViewById(R.id.progressOverlayContainer);
        tvTotalPct = findViewById(R.id.tvTotalPct);
        progressBarTotal = findViewById(R.id.progressBarTotal);
        tvStage1Badge = findViewById(R.id.tvStage1Badge);
        tvStage2Badge = findViewById(R.id.tvStage2Badge);
        tvStage3Badge = findViewById(R.id.tvStage3Badge);

        btnStartScan.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScanActivity.class);
            startActivity(intent);
        });

        btnGalleryUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, REQUEST_GALLERY);
        });

        btnAnalyzeManual.setOnClickListener(v -> {
            String input = etQrContent.getText().toString().trim();
            if (input.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter or paste QR content/URL", Toast.LENGTH_SHORT).show();
                return;
            }
            startStageProgressSequence(input);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_GALLERY && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            String mockQrData = "http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?gallery_uri=" + Uri.encode(imageUri.toString());
            etQrContent.setText(mockQrData);
            startStageProgressSequence(mockQrData);
        }
    }

    public void startStageProgressSequence(String qrContent) {
        // Update server base URL if customized
        String customUrl = etServerUrl.getText().toString().trim();
        if (!customUrl.isEmpty()) {
            apiClient.setBaseUrl(customUrl);
        }

        progressOverlayContainer.setVisibility(View.VISIBLE);
        resetProgress();

        // Stage 1 Animation (Physical Layer)
        animateStage(1, 0, 100, 400, () -> {
            // Stage 2 Animation (Network Layer)
            animateStage(2, 0, 100, 500, () -> {
                // Stage 3 Animation (Docker Cloud Sandbox)
                animateStage(3, 0, 100, 600, () -> {
                    tvTotalPct.setText("100%");
                    progressBarTotal.setProgress(100);

                    // Execute scan and navigate to 3-Tab Risk Report
                    apiClient.runFullScan(qrContent, new ApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(JsonObject response) {
                            progressOverlayContainer.setVisibility(View.GONE);
                            Intent intent = new Intent(MainActivity.this, RiskReportActivity.class);
                            intent.putExtra("SCAN_RESPONSE_JSON", response.toString());
                            startActivity(intent);
                        }

                        @Override
                        public void onError(String errorMessage) {
                            progressOverlayContainer.setVisibility(View.GONE);
                            Toast.makeText(MainActivity.this, "Analysis Error: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });
                });
            });
        });
    }

    private void resetProgress() {
        tvTotalPct.setText("0%");
        progressBarTotal.setProgress(0);
        tvStage1Badge.setText("0%");
        tvStage2Badge.setText("0%");
        tvStage3Badge.setText("0%");
    }

    private void animateStage(int stage, int start, int end, long duration, Runnable onComplete) {
        int steps = 20;
        long delay = duration / steps;
        final int[] current = {start};

        TextView badge = (stage == 1) ? tvStage1Badge : ((stage == 2) ? tvStage2Badge : tvStage3Badge);

        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                current[0] += (end - start) / steps;
                if (current[0] >= end) {
                    current[0] = end;
                    badge.setText("100% ✓");
                    badge.setBackgroundColor(0x3000E676);
                    badge.setTextColor(0xFF00E676);
                    onComplete.run();
                } else {
                    badge.setText(current[0] + "%");
                    int totalPct = (int) (((stage - 1) * 33.3) + (current[0] * 0.333));
                    tvTotalPct.setText(totalPct + "%");
                    progressBarTotal.setProgress(totalPct);
                    handler.postDelayed(this, delay);
                }
            }
        };
        handler.post(runnable);
    }
}
