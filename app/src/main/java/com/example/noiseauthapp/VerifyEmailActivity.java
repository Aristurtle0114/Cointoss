package com.example.noiseauthapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class VerifyEmailActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseUser user;
    private TextView tvVerifyMsg;
    private Button btnResendEmail, btnCheckVerification, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_email);

        mAuth = FirebaseAuth.getInstance();
        user = mAuth.getCurrentUser();

        tvVerifyMsg = findViewById(R.id.tvVerifyMsg);
        btnResendEmail = findViewById(R.id.btnResendEmail);
        btnCheckVerification = findViewById(R.id.btnCheckVerification);
        btnLogout = findViewById(R.id.btnLogout);

        if (user != null) {
            tvVerifyMsg.setText("A verification link has been sent to:\n\n" + user.getEmail());
        }

        // Resend verification email
        btnResendEmail.setOnClickListener(v -> {
            if (user != null) {
                user.sendEmailVerification()
                        .addOnSuccessListener(aVoid -> Toast.makeText(this, "Verification email resent.", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        // Check if user verified
        btnCheckVerification.setOnClickListener(v -> {
            user.reload().addOnSuccessListener(unused -> {
                if (user.isEmailVerified()) {
                    Toast.makeText(this, "Email verified!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(VerifyEmailActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Email not verified yet.", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(VerifyEmailActivity.this, LoginActivity.class));
            finish();
        });
    }
}
