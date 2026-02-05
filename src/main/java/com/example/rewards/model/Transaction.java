package com.example.rewards.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Transaction {
    private final String id;
    private final String customerId;
    private final BigDecimal amount;
    private final LocalDate date;

    public Transaction(String id, String customerId, BigDecimal amount, LocalDate date) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.amount = amount;
        this.date = Objects.requireNonNull(date, "date must not be null");
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }
}
