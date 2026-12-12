package com.example.expirymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * Screen 2: Role Selection Screen
 * Allows user to select their role (Shopkeeper or Customer).
 * Passes selected role to LoginActivity via Intent extra KEY_USER_ROLE.
 */
public class RoleSelectionActivity extends AppCompatActivity {

    public static final String USER_ROLE = "USER_ROLE";
    public static final String ROLE_SHOPKEEPER = "Shopkeeper";
    public static final String ROLE_CUSTOMER = "Customer";

    private MaterialCardView cardShopkeeper;
    private MaterialCardView cardCustomer;
    private ImageView ivCheckShopkeeper;
    private ImageView ivCheckCustomer;
    private MaterialButton btnContinue;

    private String selectedRole = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_role_selection);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        cardShopkeeper = findViewById(R.id.card_shopkeeper);
        cardCustomer = findViewById(R.id.card_customer);
        ivCheckShopkeeper = findViewById(R.id.iv_check_shopkeeper);
        ivCheckCustomer = findViewById(R.id.iv_check_customer);
        btnContinue = findViewById(R.id.btn_continue);

        // Click listeners for role cards
        cardShopkeeper.setOnClickListener(v -> selectRole(ROLE_SHOPKEEPER));
        cardCustomer.setOnClickListener(v -> selectRole(ROLE_CUSTOMER));

        // Continue button navigation
        btnContinue.setOnClickListener(v -> {
            if (selectedRole != null) {
                Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
                intent.putExtra(USER_ROLE, selectedRole);
                startActivity(intent);
            }
        });
    }

    private void selectRole(String role) {
        selectedRole = role;
        btnContinue.setEnabled(true);

        if (ROLE_SHOPKEEPER.equals(role)) {
            // Select Shopkeeper
            cardShopkeeper.setStrokeColor(getColor(R.color.accent_emerald));
            cardShopkeeper.setStrokeWidth(6);
            cardShopkeeper.setCardBackgroundColor(getColor(R.color.light_green));
            ivCheckShopkeeper.setVisibility(View.VISIBLE);

            // Deselect Customer
            cardCustomer.setStrokeColor(getColor(R.color.border_color));
            cardCustomer.setStrokeWidth(3);
            cardCustomer.setCardBackgroundColor(getColor(R.color.white_card));
            ivCheckCustomer.setVisibility(View.GONE);
        } else if (ROLE_CUSTOMER.equals(role)) {
            // Select Customer
            cardCustomer.setStrokeColor(getColor(R.color.accent_emerald));
            cardCustomer.setStrokeWidth(6);
            cardCustomer.setCardBackgroundColor(getColor(R.color.light_green));
            ivCheckCustomer.setVisibility(View.VISIBLE);

            // Deselect Shopkeeper
            cardShopkeeper.setStrokeColor(getColor(R.color.border_color));
            cardShopkeeper.setStrokeWidth(3);
            cardShopkeeper.setCardBackgroundColor(getColor(R.color.white_card));
            ivCheckShopkeeper.setVisibility(View.GONE);
        }
    }
}
