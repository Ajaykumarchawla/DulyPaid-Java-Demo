-- Case-insensitive lookups for UI/search
CREATE INDEX IF NOT EXISTS ix_customers_display_name_lower ON customers ((lower(display_name)));
CREATE INDEX IF NOT EXISTS ix_items_name_lower          ON items     ((lower(name)));

-- Common reporting filters
CREATE INDEX IF NOT EXISTS ix_invoices_txn_date ON invoices (txn_date);
CREATE INDEX IF NOT EXISTS ix_invoices_status   ON invoices (status);
CREATE INDEX IF NOT EXISTS ix_invoices_currency ON invoices (currency);

-- Join helpers
CREATE INDEX IF NOT EXISTS ix_invoice_lines_item ON invoice_lines (item_id);

-- Optional: tighten numeric nullability for amounts if you prefer defaults
-- ALTER TABLE invoices ALTER COLUMN total_amt SET NOT NULL;
-- ALTER TABLE invoices ALTER COLUMN balance   SET NOT NULL;
