package com.example.expirymate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Objects;

/**
 * Screen 4: Registration Screen
 * Registers a new user (Shopkeeper or Customer) with input validation.
 * Modular structure for Firebase Authentication & Firestore integration.
 */
public class RegisterActivity extends AppCompatActivity {

    private String currentRole = RoleSelectionActivity.ROLE_CUSTOMER;

    private TextInputLayout tilRegName;
    private TextInputLayout tilRegEmail;
    private TextInputLayout tilRegPassword;
    private TextInputLayout tilRegConfirmPassword;
    private TextInputEditText etRegName;
    private TextInputEditText etRegEmail;
    private TextInputEditText etRegPassword;
    private TextInputEditText etRegConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Receive role from Intent
        if (getIntent() != null && getIntent().hasExtra(RoleSelectionActivity.USER_ROLE)) {
            String passedRole = getIntent().getStringExtra(RoleSelectionActivity.USER_ROLE);
            if (passedRole != null) {
                currentRole = passedRole;
            }
        }

        // Initialize UI Views
        TextView tvRegisterSelectedRoleBadge = findViewById(R.id.tv_register_selected_role_badge);
        tilRegName = findViewById(R.id.til_reg_name);
        tilRegEmail = findViewById(R.id.til_reg_email);
        tilRegPassword = findViewById(R.id.til_reg_password);
        tilRegConfirmPassword = findViewById(R.id.til_reg_confirm_password);
        etRegName = findViewById(R.id.et_reg_name);
        etRegEmail = findViewById(R.id.et_reg_email);
        etRegPassword = findViewById(R.id.et_reg_password);
        etRegConfirmPassword = findViewById(R.id.et_reg_confirm_password);
        MaterialButton btnRegister = findViewById(R.id.btn_register);
        TextView tvLinkLogin = findViewById(R.id.tv_link_login);

        // Display current role badge
        tvRegisterSelectedRoleBadge.setText(getString(R.string.register_role_badge_format, currentRole));

        // Register button listener
        btnRegister.setOnClickListener(v -> handleRegistration());

        // Login link listener
        tvLinkLogin.setOnClickListener(v -> {
            Intent loginIntent = new Intent(RegisterActivity.this, LoginActivity.class);
            loginIntent.putExtra(RoleSelectionActivity.USER_ROLE, currentRole);
            startActivity(loginIntent);
            finish();
        });
    }

    private void handleRegistration() {
        // Reset error messages
        tilRegName.setError(null);
        tilRegEmail.setError(null);
        tilRegPassword.setError(null);
        tilRegConfirmPassword.setError(null);

        String name = etRegName.getText() != null ? etRegName.getText().toString().trim() : "";
        String email = etRegEmail.getText() != null ? etRegEmail.getText().toString().trim() : "";
        String password = etRegPassword.getText() != null ? etRegPassword.getText().toString().trim() : "";
        String confirmPassword = etRegConfirmPassword.getText() != null ? etRegConfirmPassword.getText().toString().trim() : "";

        boolean isValid = true;

        // Full Name validation
        if (name.isEmpty()) {
            tilRegName.setError("Full name is required");
            isValid = false;
        } else if (name.length() < 2) {
            tilRegName.setError("Full name must be at least 2 characters");
            isValid = false;
        }

        // Email validation
        if (email.isEmpty()) {
            tilRegEmail.setError("Email address is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilRegEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        // Password validation
        if (password.isEmpty()) {
            tilRegPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            tilRegPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }

        // Confirm Password validation
        if (confirmPassword.isEmpty()) {
            tilRegConfirmPassword.setError("Please confirm your password");
            isValid = false;
        } else if (!Objects.equals(confirmPassword, password)) {
            tilRegConfirmPassword.setError("Passwords do not match");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Perform mock registration (Modular placeholder for Firebase Auth & Firestore)
        performMockRegistration(name, email, password, currentRole);
    }

    /**
     * Modular method for registration.
     * Can easily be connected to Firebase Authentication and Firestore database.
     */
    private void performMockRegistration(String name, String email, String password, String role) {
        Toast.makeText(this, "Registration Successful! Account created for " + email, Toast.LENGTH_SHORT).show();

        Intent dashboardIntent;
        if (RoleSelectionActivity.ROLE_SHOPKEEPER.equalsIgnoreCase(role)) {
            dashboardIntent = new Intent(RegisterActivity.this, ShopkeeperDashboardActivity.class);
        } else {
            dashboardIntent = new Intent(RegisterActivity.this, CustomerDashboardActivity.class);
        }

        dashboardIntent.putExtra(RoleSelectionActivity.USER_ROLE, role);
        dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(dashboardIntent);
        finish();
    }
}
