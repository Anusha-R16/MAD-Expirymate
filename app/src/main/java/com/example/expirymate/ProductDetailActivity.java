package com.example.expirymate;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/**
 * Screen displaying detailed product info with quantity selector and order placement.
 */
public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "EXTRA_PRODUCT_ID";

    private Product targetProduct;
    private int selectedQty = 1;

    private TextView tvDiscountBadge;
    private TextView tvExpiryDate;
    private TextView tvProductName;
    private TextView tvDiscountedPrice;
    private TextView tvOriginalPrice;
    private TextView tvStockAvailable;
    private TextView tvOrderQty;
    private TextView tvTotalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_product_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        String productId = getIntent() != null ? getIntent().getStringExtra(EXTRA_PRODUCT_ID) : null;
        if (productId != null) {
            targetProduct = DataManager.getInstance().getProductById(productId);
        }

        if (targetProduct == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDiscountBadge = findViewById(R.id.tv_discount_badge);
        tvExpiryDate = findViewById(R.id.tv_expiry_date);
        tvProductName = findViewById(R.id.tv_product_name);
        tvDiscountedPrice = findViewById(R.id.tv_discounted_price);
        tvOriginalPrice = findViewById(R.id.tv_original_price);
        tvStockAvailable = findViewById(R.id.tv_stock_available);
        tvOrderQty = findViewById(R.id.tv_order_qty);
        tvTotalPrice = findViewById(R.id.tv_total_price);

        MaterialButton btnQtyMinus = findViewById(R.id.btn_qty_minus);
        MaterialButton btnQtyPlus = findViewById(R.id.btn_qty_plus);
        MaterialButton btnPlaceOrder = findViewById(R.id.btn_place_order);

        tvOriginalPrice.setPaintFlags(tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        populateProductDetails();

        btnQtyMinus.setOnClickListener(v -> {
            if (selectedQty > 1) {
                selectedQty--;
                updateTotals();
            }
        });

        btnQtyPlus.setOnClickListener(v -> {
            if (selectedQty < targetProduct.getQuantity()) {
                selectedQty++;
                updateTotals();
            } else {
                Toast.makeText(ProductDetailActivity.this, "Maximum available stock reached", Toast.LENGTH_SHORT).show();
            }
        });

        btnPlaceOrder.setOnClickListener(v -> handlePlaceOrder());
    }

    private void populateProductDetails() {
        tvProductName.setText(targetProduct.getName());
        tvDiscountBadge.setText(String.format(Locale.getDefault(), "%.0f%% OFF", targetProduct.getDiscount()));
        tvExpiryDate.setText(String.format("Expires: %s", targetProduct.getExpiryDate()));
        tvDiscountedPrice.setText(String.format(Locale.getDefault(), "₹%.2f", targetProduct.getDiscountedPrice()));
        tvOriginalPrice.setText(String.format(Locale.getDefault(), "₹%.2f", targetProduct.getOriginalPrice()));
        tvStockAvailable.setText(String.format(Locale.getDefault(), "Available Stock: %d items", targetProduct.getQuantity()));

        updateTotals();
    }

    private void updateTotals() {
        tvOrderQty.setText(String.valueOf(selectedQty));
        double grandTotal = targetProduct.getDiscountedPrice() * selectedQty;
        tvTotalPrice.setText(String.format(Locale.getDefault(), "₹%.2f", grandTotal));
    }

    private void handlePlaceOrder() {
        boolean success = DataManager.getInstance().placeOrder(
                targetProduct.getId(),
                "customer_202",
                selectedQty
        );

        if (success) {
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(ProductDetailActivity.this, CustomerOrdersActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to place order. Out of stock.", Toast.LENGTH_SHORT).show();
        }
    }
}
