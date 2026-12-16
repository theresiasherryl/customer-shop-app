package com.example.customer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductListActivity extends AppCompatActivity {

    private final List<Product> products = new ArrayList<>();
    private ProductAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        db = FirebaseFirestore.getInstance();

        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this, products);
        rv.setAdapter(adapter);

        findViewById(R.id.btnCheckout).setOnClickListener(v -> checkout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts(); // refresh stock every time this screen is shown
    }

    private void loadProducts() {
        db.collection("products").get()
                .addOnSuccessListener(snap -> {
                    products.clear();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Product p = d.toObject(Product.class);
                        if (p != null) {
                            p.setId(d.getId());
                            products.add(p);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load products: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void checkout() {
        List<Product> selected = new ArrayList<>();
        for (Product p : products) {
            if (p.getBuyQty() > 0) selected.add(p);
        }
        if (selected.isEmpty()) {
            Toast.makeText(this, "Select at least 1 product", Toast.LENGTH_SHORT).show();
            return;
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Session expired, please log in again", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.runTransaction((Transaction.Function<String>) transaction -> {
                    // 1) All READS first (Firestore rule: reads must come before writes)
                    List<DocumentSnapshot> snaps = new ArrayList<>();
                    for (Product p : selected) {
                        DocumentSnapshot s = transaction.get(
                                db.collection("products").document(p.getId()));
                        Long q = s.getLong("quantity");
                        long stock = (q == null) ? 0 : q;
                        if (p.getBuyQty() > stock) {
                            throw new FirebaseFirestoreException(
                                    "Not enough stock for " + p.getName() + " (only " + stock + " left)",
                                    FirebaseFirestoreException.Code.ABORTED);
                        }
                        snaps.add(s);
                    }

                    // 2) Then WRITES: reduce stock + build the transaction summary
                    List<Map<String, Object>> items = new ArrayList<>();
                    long total = 0;
                    for (int i = 0; i < selected.size(); i++) {
                        Product p = selected.get(i);
                        Long pr = snaps.get(i).getLong("price"); // price taken from the server
                        long price = (pr == null) ? 0 : pr;
                        long subtotal = price * p.getBuyQty();
                        total += subtotal;

                        transaction.update(snaps.get(i).getReference(),
                                "quantity", FieldValue.increment(-p.getBuyQty()));

                        Map<String, Object> item = new HashMap<>();
                        item.put("name", p.getName());
                        item.put("qty", p.getBuyQty());
                        item.put("price", price);
                        item.put("subtotal", subtotal);
                        items.add(item);
                    }

                    DocumentReference trxRef = db.collection("transactions").document();
                    Map<String, Object> trx = new HashMap<>();
                    trx.put("userId", uid);
                    trx.put("items", items);
                    trx.put("total", total);
                    trx.put("createdAt", Timestamp.now());
                    transaction.set(trxRef, trx);

                    return trxRef.getId();
                })
                .addOnSuccessListener(trxId -> {
                    Intent i = new Intent(this, SummaryActivity.class);
                    i.putExtra("trxId", trxId);
                    startActivity(i);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }
}