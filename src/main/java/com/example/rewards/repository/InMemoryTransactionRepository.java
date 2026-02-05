package com.example.rewards.repository;

import com.example.rewards.model.Transaction;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

@Repository
public class InMemoryTransactionRepository implements TransactionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<Transaction> findAll() {
        return jdbcTemplate.query("SELECT * FROM transactions", (rs, rowNum) ->
                new Transaction(
                        rs.getString("id"),
                        rs.getString("customer_id"),
                        rs.getBigDecimal("amount"),
                        rs.getDate("transaction_date").toLocalDate()
                )
        );
    }

    @Override
    public List<Transaction> findByCustomerId(String customerId) {
        String sql = "SELECT * FROM transactions WHERE customer_id = ?";
        return jdbcTemplate.query(sql,
            ps -> ps.setString(1, customerId),
            (rs, rowNum) -> new Transaction(
                    rs.getString("id"),
                    rs.getString("customer_id"),
                    rs.getBigDecimal("amount"),
                    rs.getDate("transaction_date").toLocalDate()
            )
        );
    }
}
