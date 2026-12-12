package com.example.expirymate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

/**
 * Screen 5: Shopkeeper Dashboard Activity
 * Displays active stock statistics and provides navigation to Add Product,
 * Inventory Management, and Incoming Orders.
 */
public class ShopkeeperDashboardActivity extends AppCompatActivity {

    private TextView tvActiveCount;
    private TextView tvNearExpiryCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_shopkeeper_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvActiveCount = findViewById(R.id.tv_stat_active_count);
        tvNearExpiryCount = findViewById(R.id.tv_stat_near_expiry_count);

        MaterialButton btnLogout = findViewById(R.id.btn_logout);
        MaterialButton btnAddProduct = findViewById(R.id.btn_add_product);
        MaterialButton btnViewInventory = findViewById(R.id.btn_view_inventory);
        MaterialButton btnViewOrders = findViewById(R.id.btn_view_orders);

        btnLogout.setOnClickListener(v -> handleLogout());

        btnAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(ShopkeeperDashboardActivity.this, AddProductActivity.class);
            startActivity(intent);
        });

        btnViewInventory.setOnClickListener(v -> {
            Intent intent = new Intent(ShopkeeperDashboardActivity.this, InventoryActivity.class);
            startActivity(intent);
        });

        btnViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(ShopkeeperDashboardActivity.this, ShopkeeperOrdersActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboardMetrics();
    }

    private void updateDashboardMetrics() {
        int activeCount = DataManager.getInstance().getActiveProductsCount();
        int nearExpiryCount = DataManager.getInstance().getNearExpiryCount();

        tvActiveCount.setText(String.valueOf(activeCount));
        tvNearExpiryCount.setText(String.valueOf(nearExpiryCount));
    }

    private void handleLogout() {
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ShopkeeperDashboardActivity.this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
