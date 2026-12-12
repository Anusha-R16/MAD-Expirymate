package com.example.expirymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Screen 6: Customer Dashboard Activity
 * Displays available discounted products, stats, and navigation to Orders.
 */
public class CustomerDashboardActivity extends AppCompatActivity {

    private TextView tvStatDealsCount;
    private TextView tvStatOrdersCount;
    private RecyclerView rvDeals;
    private TextView tvEmptyDeals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_customer_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvStatDealsCount = findViewById(R.id.tv_customer_stat_deals_count);
        tvStatOrdersCount = findViewById(R.id.tv_customer_stat_orders_count);
        rvDeals = findViewById(R.id.rv_customer_deals);
        tvEmptyDeals = findViewById(R.id.tv_empty_deals);

        MaterialButton btnLogout = findViewById(R.id.btn_customer_logout);
        MaterialButton btnMyOrders = findViewById(R.id.btn_my_orders);

        btnLogout.setOnClickListener(v -> handleLogout());

        btnMyOrders.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerDashboardActivity.this, CustomerOrdersActivity.class);
            startActivity(intent);
        });

        rvDeals.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomerDashboard();
    }

    private void loadCustomerDashboard() {
        List<Product> products = DataManager.getInstance().getAllProducts();
        List<Order> orders = DataManager.getInstance().getAllOrders();

        tvStatDealsCount.setText(String.valueOf(products.size()));
        tvStatOrdersCount.setText(String.valueOf(orders.size()));

        if (products.isEmpty()) {
            tvEmptyDeals.setVisibility(View.VISIBLE);
            rvDeals.setVisibility(View.GONE);
        } else {
            tvEmptyDeals.setVisibility(View.GONE);
            rvDeals.setVisibility(View.VISIBLE);

            ProductAdapter adapter = new ProductAdapter(products, false, new ProductAdapter.OnProductClickListener() {
                @Override
                public void onProductClick(Product product) {
                    Intent intent = new Intent(CustomerDashboardActivity.this, ProductDetailActivity.class);
                    intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.getId());
                    startActivity(intent);
                }

                @Override
                public void onDeleteClick(Product product) {
                    // Not applicable for customer
                }
            });
            rvDeals.setAdapter(adapter);
        }
    }

    private void handleLogout() {
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(CustomerDashboardActivity.this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
