package com.example.customer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    private final Context ctx;
    private final List<Product> products;

    public ProductAdapter(Context ctx, List<Product> products) {
        this.ctx = ctx;
        this.products = products;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = products.get(position);
        h.tvName.setText(p.getName());
        h.tvStock.setText("Stock: " + p.getQuantity());
        h.tvPrice.setText("Rp " + p.getPrice());
        h.tvQty.setText(String.valueOf(p.getBuyQty()));

        h.btnPlus.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            if (p.getBuyQty() < p.getQuantity()) {
                p.setBuyQty(p.getBuyQty() + 1);
                notifyItemChanged(pos);
            } else {
                Toast.makeText(ctx,
                        "Only " + p.getQuantity() + " " + p.getName() + " available",
                        Toast.LENGTH_SHORT).show();
            }
        });

        h.btnMinus.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            if (p.getBuyQty() > 0) {
                p.setBuyQty(p.getBuyQty() - 1);
                notifyItemChanged(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvStock, tvPrice, tvQty;
        Button btnMinus, btnPlus;

        VH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvStock = v.findViewById(R.id.tvStock);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvQty = v.findViewById(R.id.tvQty);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnPlus = v.findViewById(R.id.btnPlus);
        }
    }
}