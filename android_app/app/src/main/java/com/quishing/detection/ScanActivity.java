package com.quishing.detection;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.JsonObject;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import java.nio.ByteBuffer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class ScanActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;

    private PreviewView viewFinder;
    private Button btnSimulateScan;
    private ApiClient apiClient;
    private ExecutorService cameraExecutor;

    // Prevent multiple simultaneous scans
    private final AtomicBoolean isProcessing = new AtomicBoolean(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        apiClient = new ApiClient();
        viewFinder = findViewById(R.id.viewFinder);
        btnSimulateScan = findViewById(R.id.btnSimulateScan);
        cameraExecutor = Executors.newSingleThreadExecutor();

        // Check & request camera permission at runtime
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE
            );
        }

        btnSimulateScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String simulatedQr = "http://parking-pay-delhi-2025.sticker-tamper.xyz/meter?id=104";
                processScannedQr(simulatedQr);
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this,
                        "Camera permission is required to scan QR codes",
                        Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(new Runnable() {
            @Override
            public void run() {
                try {
                    ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                    // Camera preview
                    Preview preview = new Preview.Builder().build();
                    preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                    // QR code image analyser
                    ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build();

                    imageAnalysis.setAnalyzer(cameraExecutor, new ImageAnalysis.Analyzer() {
                        @Override
                        public void analyze(@NonNull ImageProxy image) {
                            // Only analyse if not already processing a QR
                            if (!isProcessing.get()) {
                                String result = decodeQr(image);
                                if (result != null) {
                                    // Set flag immediately to avoid duplicate triggers
                                    if (isProcessing.compareAndSet(false, true)) {
                                        final String qrContent = result;
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                processScannedQr(qrContent);
                                            }
                                        });
                                    }
                                }
                            }
                            image.close();
                        }
                    });

                    CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                    cameraProvider.unbindAll();
                    cameraProvider.bindToLifecycle(
                            ScanActivity.this, cameraSelector, preview, imageAnalysis);

                } catch (ExecutionException | InterruptedException e) {
                    Toast.makeText(ScanActivity.this,
                            "Camera error: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /**
     * Decodes a QR code from the camera frame using ZXing.
     * Returns the decoded string, or null if no QR was found.
     */
    private String decodeQr(ImageProxy image) {
        ImageProxy.PlaneProxy[] planes = image.getPlanes();
        if (planes.length == 0) return null;

        ByteBuffer buffer = planes[0].getBuffer();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);

        int width = image.getWidth();
        int height = image.getHeight();

        PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                bytes, width, height, 0, 0, width, height, false);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        try {
            Result result = new MultiFormatReader().decode(bitmap);
            return result.getText();
        } catch (NotFoundException e) {
            return null;
        }
    }

    private void processScannedQr(String qrContent) {
        Toast.makeText(this,
                "QR Detected! Initiating 3-Stage Protection Pipeline...",
                Toast.LENGTH_SHORT).show();

        apiClient.runFullScan(qrContent, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(JsonObject response) {
                Intent intent = new Intent(ScanActivity.this, RiskReportActivity.class);
                intent.putExtra("SCAN_RESPONSE_JSON", response.toString());
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                // Allow scanning again on error
                isProcessing.set(false);
                Toast.makeText(ScanActivity.this,
                        "Scan Analysis Error: " + errorMessage,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
