CREATE TABLE transactions (
  id VARCHAR(255) PRIMARY KEY,
  customer_id VARCHAR(255),
  amount DECIMAL(19,2),
  transaction_date DATE
);
