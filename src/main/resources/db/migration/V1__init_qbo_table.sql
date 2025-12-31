-- Customers
CREATE TABLE customers (
                           id              BIGSERIAL PRIMARY KEY,
                           realm_id        TEXT       NOT NULL,          -- QBO company
                           qbo_id          TEXT       NOT NULL,          -- QBO Customer.Id (string)
                           display_name    TEXT,
                           given_name      TEXT,
                           family_name     TEXT,
                           email           TEXT,
                           phone           TEXT,
                           bill_addr       JSONB,
                           ship_addr       JSONB,
                           active          BOOLEAN,
                           qbo_sync_token  TEXT,                         -- for optimistic concurrency
                           qbo_last_updated TIMESTAMPTZ,                 -- MetaData.LastUpdatedTime
                           raw_json        JSONB,                        -- optional: full raw for audit
                           created_at      TIMESTAMPTZ DEFAULT now(),
                           updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE UNIQUE INDEX ux_customers_realm_qbo ON customers(realm_id, qbo_id);

-- Items
CREATE TABLE items (
                       id              BIGSERIAL PRIMARY KEY,
                       realm_id        TEXT       NOT NULL,
                       qbo_id          TEXT       NOT NULL,
                       name            TEXT,
                       sku             TEXT,
                       item_type       TEXT,                          -- Inventory/Service/...
                       unit_price      NUMERIC(18,2),
                       active          BOOLEAN,
                       qbo_sync_token  TEXT,
                       qbo_last_updated TIMESTAMPTZ,
                       raw_json        JSONB,
                       created_at      TIMESTAMPTZ DEFAULT now(),
                       updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE UNIQUE INDEX ux_items_realm_qbo ON items(realm_id, qbo_id);

-- Invoices
CREATE TABLE invoices (
                          id              BIGSERIAL PRIMARY KEY,
                          realm_id        TEXT       NOT NULL,
                          qbo_id          TEXT       NOT NULL,
                          doc_number      TEXT,
                          customer_id     BIGINT REFERENCES customers(id) ON DELETE SET NULL,
                          txn_date        DATE,
                          due_date        DATE,
                          total_amt       NUMERIC(18,2),
                          balance         NUMERIC(18,2),
                          currency        TEXT,
                          status          TEXT,                          -- e.g., "Open/Paid/Void"
                          bill_addr       JSONB,
                          ship_addr       JSONB,
                          qbo_sync_token  TEXT,
                          qbo_last_updated TIMESTAMPTZ,
                          raw_json        JSONB,
                          created_at      TIMESTAMPTZ DEFAULT now(),
                          updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE UNIQUE INDEX ux_invoices_realm_qbo ON invoices(realm_id, qbo_id);
CREATE INDEX ix_invoices_updated ON invoices(qbo_last_updated);
CREATE INDEX ix_invoices_customer ON invoices(customer_id);

-- Invoice lines
CREATE TABLE invoice_lines (
                               id              BIGSERIAL PRIMARY KEY,
                               invoice_id      BIGINT     NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
                               line_num        INT,
                               line_type       TEXT,                          -- SalesItem/Discount/...
                               item_id         BIGINT REFERENCES items(id) ON DELETE SET NULL,
                               description     TEXT,
                               qty             NUMERIC(18,4),
                               unit_price      NUMERIC(18,4),
                               amount          NUMERIC(18,2),
                               tax_code        TEXT,
                               raw_json        JSONB
);
CREATE INDEX ix_invoice_lines_invoice ON invoice_lines(invoice_id);

-- Sync state per realm for incremental pulls
CREATE TABLE sync_state (
                            realm_id        TEXT PRIMARY KEY,
                            last_success_utc TIMESTAMPTZ
);
