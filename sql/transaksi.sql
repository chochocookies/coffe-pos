USE coffee_pos;
ALTER TABLE orders ADD INDEX idx_orders_date (tanggal_order), ADD INDEX idx_orders_status (status_order);
ALTER TABLE pembayaran ADD INDEX idx_payment_date (tanggal_bayar);
