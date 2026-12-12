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

/**
 * Screen 3: Login Screen
 * Authenticates user credentials with role-aware navigation.
 * Validates inputs and routes to ShopkeeperDashboardActivity or CustomerDashboardActivity.
 */
public class LoginActivity extends AppCompatActivity {

    private String currentRole = RoleSelectionActivity.ROLE_CUSTOMER;

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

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
        TextView tvSelectedRoleBadge = findViewById(R.id.tv_selected_role_badge);
        TextView tvChangeRole = findViewById(R.id.tv_change_role);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        MaterialButton btnLogin = findViewById(R.id.btn_login);
        TextView tvLinkRegister = findViewById(R.id.tv_link_register);

        // Display current role badge
        tvSelectedRoleBadge.setText(getString(R.string.role_badge_format, currentRole));

        // Change role button listener
        tvChangeRole.setOnClickListener(v -> {
            Intent roleIntent = new Intent(LoginActivity.this, RoleSelectionActivity.class);
            startActivity(roleIntent);
            finish();
        });

        // Login button listener
        btnLogin.setOnClickListener(v -> handleLogin());

        // Register link listener
        tvLinkRegister.setOnClickListener(v -> {
            Intent regIntent = new Intent(LoginActivity.this, RegisterActivity.class);
            regIntent.putExtra(RoleSelectionActivity.USER_ROLE, currentRole);
            startActivity(regIntent);
        });
    }

    private void handleLogin() {
        // Reset errors
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean isValid = true;

        // Email validation
        if (email.isEmpty()) {
            tilEmail.setError("Email address is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        // Password validation
        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Sample authentication logic (Modular placeholder for Firebase Auth integration)
        performMockAuthentication(email, password, currentRole);
    }

    /**
     * Modular method for authentication.
     * Can easily be replaced with Firebase Authentication.
     */
    private void performMockAuthentication(String email, String password, String role) {
        // Log/notify for development feedback
        Toast.makeText(this, "Sign-in successful for " + email + " as " + role, Toast.LENGTH_SHORT).show();

        Intent dashboardIntent;
        if (RoleSelectionActivity.ROLE_SHOPKEEPER.equalsIgnoreCase(role)) {
            dashboardIntent = new Intent(LoginActivity.this, ShopkeeperDashboardActivity.class);
        } else {
            dashboardIntent = new Intent(LoginActivity.this, CustomerDashboardActivity.class);
        }

        dashboardIntent.putExtra(RoleSelectionActivity.USER_ROLE, role);
        dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(dashboardIntent);
        finish();
    }
}
