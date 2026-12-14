package com.example.food.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;

@Entity
public class OrderRecord {
    @Id private UUID id;
    private String customer;
    private String item;
    private double price;
    private String currency;
    private Instant createdAt;
    protected OrderRecord() {}
    public OrderRecord(UUID id, String customer, String item, double price, String currency, Instant createdAt) {
        this.id = id; this.customer = customer; this.item = item; this.price = price;
        this.currency = currency; this.createdAt = createdAt;
    }
    public UUID getId() { return id; }
    public String getCustomer() { return customer; }
    public String getItem() { return item; }
    public double getPrice() { return price; }
    public String getCurrency() { return currency; }
    public Instant getCreatedAt() { return createdAt; }
}
