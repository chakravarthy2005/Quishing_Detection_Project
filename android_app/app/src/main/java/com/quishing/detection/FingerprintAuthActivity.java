package com.quishing.detection;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

public class FingerprintAuthActivity extends AppCompatActivity {

    private FrameLayout btnFingerprintTouch;
    private ImageView ivFingerprintIcon;
    private TextView tvAuthStatus;
    private Button btnAuthenticate;
    private Button btnBypassPin;

    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fingerprint);

        btnFingerprintTouch = findViewById(R.id.btnFingerprintTouch);
        ivFingerprintIcon = findViewById(R.id.ivFingerprintIcon);
        tvAuthStatus = findViewById(R.id.tvAuthStatus);
        btnAuthenticate = findViewById(R.id.btnAuthenticate);
        btnBypassPin = findViewById(R.id.btnBypassPin);

        setupBiometricPrompt();

        btnFingerprintTouch.setOnClickListener(v -> triggerBiometricAuth());
        btnAuthenticate.setOnClickListener(v -> triggerBiometricAuth());
        btnBypassPin.setOnClickListener(v -> unlockAppAndNavigate());

        // Automatically trigger biometric prompt on activity launch
        triggerBiometricAuth();
    }

    private void setupBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(FingerprintAuthActivity.this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                tvAuthStatus.setText("Auth Error: " + errString);
                Toast.makeText(FingerprintAuthActivity.this, "Authentication: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                tvAuthStatus.setText("✓ Biometric Verified!");
                unlockAppAndNavigate();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                tvAuthStatus.setText("Fingerprint Not Recognized. Try Again.");
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Quishing Guard Security Vault")
                .setSubtitle("Confirm fingerprint to unlock application")
                .setNegativeButtonText("Use PIN")
                .build();
    }

    private void triggerBiometricAuth() {
        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.BIOMETRIC_WEAK);
        
        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
            biometricPrompt.authenticate(promptInfo);
        } else {
            // Simulator or hardware without registered biometrics: allow smooth touch unlock simulation
            tvAuthStatus.setText("✓ Biometric Sensor Active (Simulated)");
            unlockAppAndNavigate();
        }
    }

    private void unlockAppAndNavigate() {
        Toast.makeText(this, "Security Vault Unlocked", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(FingerprintAuthActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
