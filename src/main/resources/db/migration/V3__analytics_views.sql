-- Helper CTEs used in multiple views (copy where needed inside each view)
-- We'll materialize months (last 12 months incl. current) × realm_ids (all companies in your DB)

-- 1) Monthly DUE and PAID-to-date amounts (by issue month)
CREATE OR REPLACE VIEW qbo_v_monthly_due_paid AS
WITH months AS (
    SELECT (date_trunc('month', current_date) - INTERVAL '11 months'
        + gs * INTERVAL '1 month')::date AS month_start
    FROM generate_series(0, 11) AS gs
),
     realm_ids AS ( SELECT DISTINCT realm_id FROM invoices ),
     realm_months AS ( SELECT r.realm_id, m.month_start FROM realm_ids r CROSS JOIN months m ),
     m_agg AS (
         SELECT i.realm_id,
                date_trunc('month', i.txn_date)::date AS month_start,
                SUM(COALESCE(i.balance,0))                                        AS due_amount,
                SUM(COALESCE(i.total_amt,0) - COALESCE(i.balance,0))              AS paid_to_date_amount
         FROM invoices i
         WHERE i.txn_date >= date_trunc('month', current_date) - INTERVAL '12 months'
           AND i.txn_date <  date_trunc('month', current_date) + INTERVAL '1 month'
         GROUP BY i.realm_id, date_trunc('month', i.txn_date)
     )
SELECT rm.realm_id, rm.month_start,
       COALESCE(a.due_amount,0)           AS due_amount,
       COALESCE(a.paid_to_date_amount,0)  AS paid_to_date_amount
FROM realm_months rm
         LEFT JOIN m_agg a
                   ON a.realm_id = rm.realm_id AND a.month_start = rm.month_start
;

-- 2) Invoice counts: current vs last month (per realm)
CREATE OR REPLACE VIEW qbo_v_invoice_counts_current_last AS
WITH curr_m AS ( SELECT date_trunc('month', current_date) AS m_start ),
     last_m AS ( SELECT date_trunc('month', current_date) - INTERVAL '1 month' AS m_start )
SELECT r.realm_id,
       (SELECT COUNT(*) FROM invoices i, curr_m cm
        WHERE i.realm_id=r.realm_id AND i.txn_date >= cm.m_start AND i.txn_date < cm.m_start + INTERVAL '1 month')
           AS invoice_count_current_month,
       (SELECT COUNT(*) FROM invoices i, last_m lm
        WHERE i.realm_id=r.realm_id AND i.txn_date >= lm.m_start AND i.txn_date < lm.m_start + INTERVAL '1 month')
           AS invoice_count_last_month
FROM (SELECT DISTINCT realm_id FROM invoices) r
;

-- 3) Monthly Average Order Value (AOV)
CREATE OR REPLACE VIEW qbo_v_monthly_aov AS
WITH months AS (
    SELECT (date_trunc('month', current_date) - INTERVAL '11 months'
        + gs * INTERVAL '1 month')::date AS month_start
    FROM generate_series(0, 11) AS gs
),
     realm_ids AS ( SELECT DISTINCT realm_id FROM invoices ),
     realm_months AS ( SELECT r.realm_id, m.month_start FROM realm_ids r CROSS JOIN months m ),
     m_agg AS (
         SELECT i.realm_id,
                date_trunc('month', i.txn_date)::date AS month_start,
                AVG(NULLIF(i.total_amt,0)) AS avg_order_value
         FROM invoices i
         WHERE i.txn_date >= date_trunc('month', current_date) - INTERVAL '12 months'
           AND i.txn_date <  date_trunc('month', current_date) + INTERVAL '1 month'
         GROUP BY i.realm_id, date_trunc('month', i.txn_date)
     )
SELECT rm.realm_id, rm.month_start, COALESCE(a.avg_order_value,0) AS avg_order_value
FROM realm_months rm
         LEFT JOIN m_agg a
                   ON a.realm_id = rm.realm_id AND a.month_start = rm.month_start
;

-- 4) Monthly Due-invoice ratio (due / total)
CREATE OR REPLACE VIEW qbo_v_monthly_due_ratio AS
WITH months AS (
    SELECT (date_trunc('month', current_date) - INTERVAL '11 months'
        + gs * INTERVAL '1 month')::date AS month_start
    FROM generate_series(0, 11) AS gs
),
     realm_ids AS ( SELECT DISTINCT realm_id FROM invoices ),
     realm_months AS ( SELECT r.realm_id, m.month_start FROM realm_ids r CROSS JOIN months m ),
     m_agg AS (
         SELECT i.realm_id,
                date_trunc('month', i.txn_date)::date AS month_start,
                COUNT(*) AS invoice_count,
                SUM(CASE WHEN COALESCE(i.balance,0) > 0 THEN 1 ELSE 0 END) AS due_invoice_count
         FROM invoices i
         WHERE i.txn_date >= date_trunc('month', current_date) - INTERVAL '12 months'
           AND i.txn_date <  date_trunc('month', current_date) + INTERVAL '1 month'
         GROUP BY i.realm_id, date_trunc('month', i.txn_date)
     )
SELECT rm.realm_id, rm.month_start,
       COALESCE(a.invoice_count,0)    AS invoice_count,
       COALESCE(a.due_invoice_count,0) AS due_invoice_count,
       CASE WHEN COALESCE(a.invoice_count,0)=0 THEN 0
            ELSE ROUND(a.due_invoice_count::numeric / NULLIF(a.invoice_count,0), 4)
           END AS due_ratio
FROM realm_months rm
         LEFT JOIN m_agg a
                   ON a.realm_id = rm.realm_id AND a.month_start = rm.month_start
;

-- 5) Monthly DSO (AR_EOM / (MonthlySales / DaysInMonth))
CREATE OR REPLACE VIEW qbo_v_monthly_dso AS
WITH months AS (
    SELECT (date_trunc('month', current_date) - INTERVAL '11 months'
        + gs * INTERVAL '1 month')::date AS month_start
    FROM generate_series(0, 11) AS gs
),
     realm_ids AS ( SELECT DISTINCT realm_id FROM invoices ),
     realm_months AS ( SELECT r.realm_id, m.month_start FROM realm_ids r CROSS JOIN months m ),
     sales AS (
         SELECT i.realm_id,
                date_trunc('month', i.txn_date)::date AS month_start,
                SUM(COALESCE(i.total_amt,0)) AS sales_amount
         FROM invoices i
         WHERE i.txn_date >= date_trunc('month', current_date) - INTERVAL '12 months'
           AND i.txn_date <  date_trunc('month', current_date) + INTERVAL '1 month'
         GROUP BY i.realm_id, date_trunc('month', i.txn_date)
     ),
     ar_eom AS (
         SELECT rm.realm_id, rm.month_start,
                COALESCE((
                             SELECT SUM(COALESCE(i.balance,0))
                             FROM invoices i
                             WHERE i.realm_id = rm.realm_id
                               AND i.txn_date < (rm.month_start + INTERVAL '1 month')
                         ), 0) AS ar_eom
         FROM realm_months rm
     )
SELECT rm.realm_id, rm.month_start,
       CASE WHEN COALESCE(s.sales_amount,0) > 0 THEN
                ROUND(
                        ar.ar_eom /
                        (COALESCE(s.sales_amount,0) /
                         EXTRACT(day FROM (date_trunc('month', rm.month_start) + INTERVAL '1 month' - date_trunc('month', rm.month_start))))
                    , 2)
            ELSE NULL END AS dso_days
FROM realm_months rm
         LEFT JOIN sales s  ON s.realm_id = rm.realm_id AND s.month_start  = rm.month_start
         LEFT JOIN ar_eom ar ON ar.realm_id = rm.realm_id AND ar.month_start = rm.month_start
;

-- 6) Monthly cashflow (indirect): Sales − (AR_EOM − AR_prevEOM)
CREATE OR REPLACE VIEW qbo_v_monthly_cashflow_indirect AS
WITH months AS (
    SELECT (date_trunc('month', current_date) - INTERVAL '11 months'
        + gs * INTERVAL '1 month')::date AS month_start
    FROM generate_series(0, 11) AS gs
),
     realm_ids AS ( SELECT DISTINCT realm_id FROM invoices ),
     realm_months AS ( SELECT r.realm_id, m.month_start FROM realm_ids r CROSS JOIN months m ),
     sales AS (
         SELECT i.realm_id,
                date_trunc('month', i.txn_date)::date AS month_start,
                SUM(COALESCE(i.total_amt,0)) AS sales_amount
         FROM invoices i
         WHERE i.txn_date >= date_trunc('month', current_date) - INTERVAL '12 months'
           AND i.txn_date <  date_trunc('month', current_date) + INTERVAL '1 month'
         GROUP BY i.realm_id, date_trunc('month', i.txn_date)
     ),
     ar_eom AS (
         SELECT rm.realm_id, rm.month_start,
                COALESCE((
                             SELECT SUM(COALESCE(i.balance,0))
                             FROM invoices i
                             WHERE i.realm_id = rm.realm_id
                               AND i.txn_date < (rm.month_start + INTERVAL '1 month')
                         ), 0) AS ar_eom
         FROM realm_months rm
     ),
     joined AS (
         SELECT rm.realm_id, rm.month_start,
                COALESCE(s.sales_amount,0) AS sales_amount,
                COALESCE(a.ar_eom,0)      AS ar_eom,
                COALESCE(LAG(a.ar_eom) OVER (PARTITION BY rm.realm_id ORDER BY rm.month_start), 0) AS ar_prev_eom
         FROM realm_months rm
                  LEFT JOIN sales s ON s.realm_id = rm.realm_id AND s.month_start = rm.month_start
                  LEFT JOIN ar_eom a ON a.realm_id = rm.realm_id AND a.month_start = rm.month_start
     )
SELECT realm_id, month_start,
       ROUND(sales_amount - (ar_eom - ar_prev_eom), 2) AS cash_collected_est
FROM joined
;
