package com.example.customer;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class SummaryActivity extends AppCompatActivity {

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        TextView tvSummary = findViewById(R.id.tvSummary);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String trxId = getIntent().getStringExtra("trxId");
        if (trxId == null) {
            Toast.makeText(this, "Transaction data not found", Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseFirestore.getInstance().collection("transactions").document(trxId).get()
                .addOnSuccessListener(doc -> {
                    List<Map<String, Object>> items =
                            (List<Map<String, Object>>) doc.get("items");
                    if (items == null) {
                        tvSummary.setText("No items.");
                        return;
                    }

                    StringBuilder sb = new StringBuilder("TRANSACTION SUMMARY\n\n");
                    for (Map<String, Object> it : items) {
                        sb.append(it.get("name")).append("\n")
                                .append(((Number) it.get("qty")).longValue())
                                .append(" x Rp ")
                                .append(((Number) it.get("price")).longValue())
                                .append(" = Rp ")
                                .append(((Number) it.get("subtotal")).longValue())
                                .append("\n\n");
                    }
                    sb.append("TOTAL: Rp ").append(doc.getLong("total"));
                    tvSummary.setText(sb.toString());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load summary", Toast.LENGTH_LONG).show());
    }
}