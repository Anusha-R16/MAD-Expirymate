package com.example.expirymate;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageButton;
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

import java.util.Calendar;
import java.util.Locale;

/**
 * Screen for Shopkeeper to add a new discounted product.
 * Automatically calculates discounted price in real-time.
 */
public class AddProductActivity extends AppCompatActivity {

    private TextInputLayout tilName;
    private TextInputLayout tilOriginalPrice;
    private TextInputLayout tilDiscount;
    private TextInputLayout tilQuantity;
    private TextInputLayout tilExpiryDate;

    private TextInputEditText etName;
    private TextInputEditText etOriginalPrice;
    private TextInputEditText etDiscount;
    private TextInputEditText etQuantity;
    private TextInputEditText etExpiryDate;
    private TextView tvCalculatedPrice;

    private double currentCalculatedPrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_product);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        tilName = findViewById(R.id.til_name);
        tilOriginalPrice = findViewById(R.id.til_original_price);
        tilDiscount = findViewById(R.id.til_discount);
        tilQuantity = findViewById(R.id.til_quantity);
        tilExpiryDate = findViewById(R.id.til_expiry_date);

        etName = findViewById(R.id.et_name);
        etOriginalPrice = findViewById(R.id.et_original_price);
        etDiscount = findViewById(R.id.et_discount);
        etQuantity = findViewById(R.id.et_quantity);
        etExpiryDate = findViewById(R.id.et_expiry_date);
        tvCalculatedPrice = findViewById(R.id.tv_calculated_price);

        MaterialButton btnSaveProduct = findViewById(R.id.btn_save_product);

        // Date Picker for Expiry Date
        etExpiryDate.setOnClickListener(v -> showDatePicker());

        // Real-time calculation watcher
        TextWatcher priceWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateDiscountedPrice();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etOriginalPrice.addTextChangedListener(priceWatcher);
        etDiscount.addTextChangedListener(priceWatcher);

        btnSaveProduct.setOnClickListener(v -> handleSaveProduct());
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
            etExpiryDate.setText(selectedDate);
        }, year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void calculateDiscountedPrice() {
        String origStr = etOriginalPrice.getText() != null ? etOriginalPrice.getText().toString().trim() : "";
        String discStr = etDiscount.getText() != null ? etDiscount.getText().toString().trim() : "";

        if (!origStr.isEmpty()) {
            try {
                double origPrice = Double.parseDouble(origStr);
                double discPercent = 0.0;
                if (!discStr.isEmpty()) {
                    discPercent = Double.parseDouble(discStr);
                }

                if (discPercent > 100.0) discPercent = 100.0;
                if (discPercent < 0.0) discPercent = 0.0;

                currentCalculatedPrice = origPrice * (1.0 - (discPercent / 100.0));
                tvCalculatedPrice.setText(String.format(Locale.getDefault(), "₹%.2f", currentCalculatedPrice));
            } catch (NumberFormatException e) {
                tvCalculatedPrice.setText("₹0.00");
            }
        } else {
            tvCalculatedPrice.setText("₹0.00");
        }
    }

    private void handleSaveProduct() {
        tilName.setError(null);
        tilOriginalPrice.setError(null);
        tilDiscount.setError(null);
        tilQuantity.setError(null);
        tilExpiryDate.setError(null);

        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String origStr = etOriginalPrice.getText() != null ? etOriginalPrice.getText().toString().trim() : "";
        String discStr = etDiscount.getText() != null ? etDiscount.getText().toString().trim() : "";
        String qtyStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
        String expiry = etExpiryDate.getText() != null ? etExpiryDate.getText().toString().trim() : "";

        boolean isValid = true;

        if (name.isEmpty()) {
            tilName.setError("Product name is required");
            isValid = false;
        }

        double originalPrice = 0.0;
        if (origStr.isEmpty()) {
            tilOriginalPrice.setError("Original price is required");
            isValid = false;
        } else {
            try {
                originalPrice = Double.parseDouble(origStr);
                if (originalPrice <= 0) {
                    tilOriginalPrice.setError("Price must be greater than 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilOriginalPrice.setError("Invalid price format");
                isValid = false;
            }
        }

        double discount = 0.0;
        if (!discStr.isEmpty()) {
            try {
                discount = Double.parseDouble(discStr);
                if (discount < 0 || discount > 100) {
                    tilDiscount.setError("Discount must be between 0% and 100%");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilDiscount.setError("Invalid discount format");
                isValid = false;
            }
        }

        int quantity = 0;
        if (qtyStr.isEmpty()) {
            tilQuantity.setError("Quantity is required");
            isValid = false;
        } else {
            try {
                quantity = Integer.parseInt(qtyStr);
                if (quantity <= 0) {
                    tilQuantity.setError("Quantity must be at least 1");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilQuantity.setError("Invalid quantity");
                isValid = false;
            }
        }

        if (expiry.isEmpty()) {
            tilExpiryDate.setError("Expiry date is required");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        double discountedPrice = originalPrice * (1.0 - (discount / 100.0));

        Product product = new Product(
                "",
                name,
                originalPrice,
                discount,
                discountedPrice,
                quantity,
                expiry,
                "shopkeeper_101"
        );

        DataManager.getInstance().addProduct(product);

        Toast.makeText(this, "Product Added Successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
