package com.example.customer;

import com.google.firebase.firestore.Exclude;

public class Product {
    private String id;
    private String name;
    private int quantity;
    private long price;
    private int buyQty = 0;

    public Product() {}

    @Exclude
    public String getId() { return id; }
    @Exclude
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }

    @Exclude
    public int getBuyQty() { return buyQty; }
    @Exclude
    public void setBuyQty(int buyQty) { this.buyQty = buyQty; }
}