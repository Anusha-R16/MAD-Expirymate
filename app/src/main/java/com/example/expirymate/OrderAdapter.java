package com.example.expirymate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying orders in Customer and Shopkeeper views.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvOrderId;
        private final TextView tvStatus;
        private final TextView tvProductName;
        private final TextView tvQuantity;
        private final TextView tvTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvStatus = itemView.findViewById(R.id.tv_order_status);
            tvProductName = itemView.findViewById(R.id.tv_order_product_name);
            tvQuantity = itemView.findViewById(R.id.tv_order_qty);
            tvTotal = itemView.findViewById(R.id.tv_order_total);
        }

        public void bind(Order order) {
            tvOrderId.setText(String.format("Order #%s", order.getId()));
            tvStatus.setText(String.format("STATUS: %s", order.getStatus()));
            tvProductName.setText(order.getProductName());
            tvQuantity.setText(String.format(Locale.getDefault(), "Quantity: %d items", order.getQuantity()));
            tvTotal.setText(String.format(Locale.getDefault(), "Total: $%.2f", order.getTotalPrice()));
        }
    }
}
