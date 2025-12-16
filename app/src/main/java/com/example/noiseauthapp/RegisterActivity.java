package com.example.noiseauthapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.ScrollView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvBackToLogin, tvPrivacyPolicy;
    CheckBox cbAgreeToPolicy;
    FirebaseAuth mAuth; // Firebase Auth instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Link UI elements
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        cbAgreeToPolicy = findViewById(R.id.cbAgreeToPolicy);
        tvPrivacyPolicy = findViewById(R.id.tvPrivacyPolicy);

        // Setup clickable privacy policy text
        setupPrivacyPolicyLink();

        // Register button click
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if privacy policy is accepted
            if (!cbAgreeToPolicy.isChecked()) {
                Toast.makeText(this, "Please accept the Privacy Policy to continue", Toast.LENGTH_LONG).show();
                return;
            }

            // Create user in Firebase
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user != null) {
                                // Send verification email
                                user.sendEmailVerification()
                                        .addOnSuccessListener(aVoid ->
                                                Toast.makeText(this,
                                                        "Verification email sent. Please check your inbox.",
                                                        Toast.LENGTH_LONG).show())
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this,
                                                        "Failed to send verification email: " + e.getMessage(),
                                                        Toast.LENGTH_LONG).show());
                            }

                            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();

                            // Auto-login and redirect to VerifyEmailActivity
                            Intent intent = new Intent(RegisterActivity.this, VerifyEmailActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this,
                                    "Registration failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        // Back to Login
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void setupPrivacyPolicyLink() {
        String text = "I agree to the Privacy Policy";
        SpannableString spannableString = new SpannableString(text);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                // Show Privacy Policy in Dialog
                showPrivacyPolicyDialog();
            }
        };

        // Make "Privacy Policy" clickable
        int start = text.indexOf("Privacy Policy");
        int end = start + "Privacy Policy".length();
        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvPrivacyPolicy.setText(spannableString);
        tvPrivacyPolicy.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void showPrivacyPolicyDialog() {
        // Create the privacy policy content
        String policyContent = "PRIVACY POLICY FOR NOISEAUTH APP\n\n" +
                "Last Updated: December 14, 2025\n\n" +
                "INTRODUCTION\n\n" +
                "Welcome to NoiseAuth. We respect your privacy and are committed to protecting your personal data. " +
                "This privacy policy explains how we collect, use, and safeguard your information when you use our application.\n\n" +
                "INFORMATION WE COLLECT\n\n" +
                "Personal Information:\n" +
                "• Name: Used for personalization within the app\n" +
                "• Email Address: Required for account creation and authentication\n" +
                "• Password: Encrypted and used solely for account security\n\n" +
                "Automatically Collected Information:\n" +
                "• Device information (model, operating system)\n" +
                "• App usage data and diagnostics\n" +
                "• Log data for troubleshooting\n\n" +
                "HOW WE USE YOUR INFORMATION\n\n" +
                "We use the collected information to:\n" +
                "• Create and manage your account\n" +
                "• Provide authentication services\n" +
                "• Send verification emails\n" +
                "• Improve app functionality and user experience\n" +
                "• Ensure security and prevent fraud\n\n" +
                "DATA STORAGE AND SECURITY\n\n" +
                "• Your data is stored securely using Firebase Authentication services\n" +
                "• Passwords are encrypted and never stored in plain text\n" +
                "• We implement industry-standard security measures to protect your information\n" +
                "• Email verification is required to ensure account authenticity\n\n" +
                "THIRD-PARTY SERVICES\n\n" +
                "We use Firebase (Google) for authentication services. Firebase has its own privacy policy which " +
                "governs the use of your data on their platform. Please review Google's privacy policy at " +
                "https://policies.google.com/privacy\n\n" +
                "YOUR RIGHTS\n\n" +
                "You have the right to:\n" +
                "• Access your personal data\n" +
                "• Request correction of inaccurate data\n" +
                "• Request deletion of your account and data\n" +
                "• Opt-out of non-essential communications\n\n" +
                "DATA RETENTION\n\n" +
                "We retain your data for as long as your account is active. You may request account deletion " +
                "at any time by contacting us.\n\n" +
                "CHILDREN'S PRIVACY\n\n" +
                "Our service is not intended for users under the age of 13. We do not knowingly collect personal " +
                "information from children under 13.\n\n" +
                "CHANGES TO THIS POLICY\n\n" +
                "We may update this privacy policy from time to time. We will notify you of any changes by posting " +
                "the new privacy policy in the app and updating the \"Last Updated\" date.\n\n" +
                "CONTACT US\n\n" +
                "If you have questions about this privacy policy or our data practices, please contact us at:\n" +
                "Email: support@noiseauth.com\n\n" +
                "By creating an account, you acknowledge that you have read and understood this privacy policy " +
                "and agree to its terms.";

        // Create a ScrollView with TextView for the dialog
        ScrollView scrollView = new ScrollView(this);
        TextView textView = new TextView(this);
        textView.setText(policyContent);
        textView.setPadding(50, 50, 50, 50);
        textView.setTextSize(14);
        scrollView.addView(textView);

        // Create and show the dialog
        new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setView(scrollView)
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }
}