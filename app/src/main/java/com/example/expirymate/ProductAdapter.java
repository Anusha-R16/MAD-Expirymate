package com.example.expirymate;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying products in Shopkeeper & Customer views.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onDeleteClick(Product product);
    }

    private final List<Product> productList;
    private final boolean isShopkeeperView;
    private final OnProductClickListener listener;

    public ProductAdapter(List<Product> productList, boolean isShopkeeperView, OnProductClickListener listener) {
        this.productList = productList;
        this.isShopkeeperView = isShopkeeperView;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product, isShopkeeperView, listener);
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvDiscountBadge;
        private final TextView tvExpiry;
        private final TextView tvName;
        private final TextView tvDiscountedPrice;
        private final TextView tvOriginalPrice;
        private final TextView tvStock;
        private final MaterialButton btnDelete;
        private final MaterialButton btnBuy;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDiscountBadge = itemView.findViewById(R.id.tv_item_discount_badge);
            tvExpiry = itemView.findViewById(R.id.tv_item_expiry);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvDiscountedPrice = itemView.findViewById(R.id.tv_item_discounted_price);
            tvOriginalPrice = itemView.findViewById(R.id.tv_item_original_price);
            tvStock = itemView.findViewById(R.id.tv_item_stock);
            btnDelete = itemView.findViewById(R.id.btn_item_delete);
            btnBuy = itemView.findViewById(R.id.btn_item_buy);

            // Add strikethrough to original price
            tvOriginalPrice.setPaintFlags(tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        public void bind(Product product, boolean isShopkeeperView, OnProductClickListener listener) {
            tvName.setText(product.getName());
            tvDiscountBadge.setText(String.format(Locale.getDefault(), "%.0f%% OFF", product.getDiscount()));
            tvExpiry.setText(String.format("Expires: %s", product.getExpiryDate()));
            tvDiscountedPrice.setText(String.format(Locale.getDefault(), "$%.2f", product.getDiscountedPrice()));
            tvOriginalPrice.setText(String.format(Locale.getDefault(), "$%.2f", product.getOriginalPrice()));
            tvStock.setText(String.format(Locale.getDefault(), "Stock: %d items", product.getQuantity()));

            if (isShopkeeperView) {
                btnDelete.setVisibility(View.VISIBLE);
                btnBuy.setVisibility(View.GONE);
                btnDelete.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteClick(product);
                });
                itemView.setOnClickListener(v -> {
                    if (listener != null) listener.onProductClick(product);
                });
            } else {
                btnDelete.setVisibility(View.GONE);
                btnBuy.setVisibility(View.VISIBLE);
                btnBuy.setOnClickListener(v -> {
                    if (listener != null) listener.onProductClick(product);
                });
                itemView.setOnClickListener(v -> {
                    if (listener != null) listener.onProductClick(product);
                });
            }
        }
    }
}
