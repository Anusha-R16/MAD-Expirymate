package com.example.expirymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
 * Screen displaying the shopkeeper's active product inventory with delete capabilities.
 */
public class InventoryActivity extends AppCompatActivity {

    private RecyclerView rvInventory;
    private TextView tvEmpty;
    private ProductAdapter adapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_inventory);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btn_back);
        MaterialButton btnAddNew = findViewById(R.id.btn_add_new);
        rvInventory = findViewById(R.id.rv_inventory);
        tvEmpty = findViewById(R.id.tv_empty_inventory);

        btnBack.setOnClickListener(v -> finish());
        btnAddNew.setOnClickListener(v -> {
            Intent intent = new Intent(InventoryActivity.this, AddProductActivity.class);
            startActivity(intent);
        });

        rvInventory.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInventory();
    }

    private void loadInventory() {
        productList = DataManager.getInstance().getAllProducts();
        if (productList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvInventory.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvInventory.setVisibility(View.VISIBLE);

            adapter = new ProductAdapter(productList, true, new ProductAdapter.OnProductClickListener() {
                @Override
                public void onProductClick(Product product) {
                    // Optional view action
                }

                @Override
                public void onDeleteClick(Product product) {
                    confirmDelete(product);
                }
            });
            rvInventory.setAdapter(adapter);
        }
    }

    private void confirmDelete(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete '" + product.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    DataManager.getInstance().deleteProduct(product.getId());
                    Toast.makeText(InventoryActivity.this, "Product deleted", Toast.LENGTH_SHORT).show();
                    loadInventory();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
