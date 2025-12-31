package org.example.dulypaiddemo.analytics;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class AnalyticsViewsRepository {
    private final NamedParameterJdbcTemplate jdbc;
    public AnalyticsViewsRepository(NamedParameterJdbcTemplate jdbc){ this.jdbc = jdbc; }

//     1) due/paid monthly
    public List<DuePaidRow> monthlyDuePaid(String realmId){
        String sql = """
      SELECT realm_id, month_start, due_amount, paid_to_date_amount
      FROM qbo_v_monthly_due_paid
      WHERE realm_id = :realmId
      ORDER BY month_start
    """;
        return jdbc.query(sql, Map.of("realmId", realmId), (rs, i) -> new DuePaidRow(
                rs.getString("realm_id"),
                rs.getDate("month_start").toLocalDate(),
                rs.getBigDecimal("due_amount"),
                rs.getBigDecimal("paid_to_date_amount")
        ));
    }
//    public List<DuePaidRow> monthlyDuePaid(String realmId){
//        String sql = """
//      SELECT realm_id, month_start, due_amount, paid_to_date_amount
//      FROM qbo_v_monthly_due_paid
//      WHERE realm_id = :realmId
//      ORDER BY month_start
//    """;
//
//        List<DuePaidRow> query = jdbc.query(sql, Map.of("realmId", realmId), (rs, i) -> new DuePaidRow(
//                    rs.getString("realm_id"),
//                    rs.getDate("month_start").toLocalDate(),
//                    rs.getBigDecimal("due_amount"),
//                    rs.getBigDecimal("paid_to_date_amount")
//            )
//        );
//        System.out.println(query);
//        System.out.println(query.get(0).realmId());
//        return query;
//    }

    // 2) counts current/last month
    public CountsRow countsCurrentLast(String realmId){
        String sql = """
      SELECT realm_id, invoice_count_current_month, invoice_count_last_month
      FROM qbo_v_invoice_counts_current_last
      WHERE realm_id = :realmId
    """;
        return jdbc.query(sql, Map.of("realmId", realmId), rs -> rs.next() ? new CountsRow(
                rs.getString("realm_id"),
                rs.getInt("invoice_count_current_month"),
                rs.getInt("invoice_count_last_month")
        ) : null);
    }

    // 3) AOV monthly
    public List<AovRow> monthlyAov(String realmId){
        String sql = """
      SELECT realm_id, month_start, avg_order_value
      FROM qbo_v_monthly_aov
      WHERE realm_id = :realmId
      ORDER BY month_start
    """;
        return jdbc.query(sql, Map.of("realmId", realmId), (rs, i) -> new AovRow(
                rs.getString("realm_id"),
                rs.getDate("month_start").toLocalDate(),
                rs.getBigDecimal("avg_order_value")
        ));
    }

    // 4) due ratio monthly
    public List<DueRatioRow> monthlyDueRatio(String realmId){
        String sql = """
      SELECT realm_id, month_start, invoice_count, due_invoice_count, due_ratio
      FROM qbo_v_monthly_due_ratio
      WHERE realm_id = :realmId
      ORDER BY month_start
    """;
        return jdbc.query(sql, Map.of("realmId", realmId), (rs, i) -> new DueRatioRow(
                rs.getString("realm_id"),
                rs.getDate("month_start").toLocalDate(),
                rs.getInt("invoice_count"),
                rs.getInt("due_invoice_count"),
                rs.getBigDecimal("due_ratio")
        ));
    }

    // 5) DSO monthly
    public List<DsoRow> monthlyDso(String realmId){
        String sql = """
      SELECT realm_id, month_start, dso_days
      FROM qbo_v_monthly_dso
      WHERE realm_id = :realmId
      ORDER BY month_start
    """;
        return jdbc.query(sql, Map.of("realmId", realmId), (rs, i) -> new DsoRow(
                rs.getString("realm_id"),
                rs.getDate("month_start").toLocalDate(),
                (BigDecimal) rs.getObject("dso_days")  // can be NULL
        ));
    }

    // 6) Cashflow monthly (indirect)
    public List<CashflowRow> monthlyCashflow(String realmId){
        String sql = """
      SELECT realm_id, month_start, cash_collected_est
      FROM qbo_v_monthly_cashflow_indirect
      WHERE realm_id = :realmId
      ORDER BY month_start
    """;
        return jdbc.query(sql, Map.of("realmId", realmId), (rs, i) -> new CashflowRow(
                rs.getString("realm_id"),
                rs.getDate("month_start").toLocalDate(),
                rs.getBigDecimal("cash_collected_est")
        ));
    }

    // DTO records
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    public static record DuePaidRow(String realmId, LocalDate monthStart, BigDecimal dueAmount, BigDecimal paidToDateAmount) {}
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    public record CountsRow(String realmId, int currentMonth, int lastMonth) {}
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    public record AovRow(String realmId, LocalDate monthStart, BigDecimal avgOrderValue) {}
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    public record DueRatioRow(String realmId, LocalDate monthStart, int invoiceCount, int dueInvoiceCount, BigDecimal dueRatio) {}
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    public record DsoRow(String realmId, LocalDate monthStart, BigDecimal dsoDays) {}
    @JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
    public record CashflowRow(String realmId, LocalDate monthStart, BigDecimal cashCollectedEst) {}
}
