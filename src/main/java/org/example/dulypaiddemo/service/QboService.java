package org.example.dulypaiddemo.service;

import com.intuit.ipp.core.Context;
import com.intuit.ipp.core.ServiceType;
import com.intuit.ipp.data.*;
import com.intuit.ipp.exception.FMSException;
import com.intuit.ipp.security.OAuth2Authorizer;
import com.intuit.ipp.services.DataService;
import com.intuit.ipp.services.QueryResult;
import com.intuit.ipp.util.Config;
import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.config.QboProps;
import org.example.dulypaiddemo.token.TokenStore;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;



@Service
@RequiredArgsConstructor
public class QboService {
    private final TokenStore tokenStore;
    private final QboProps props;

    public DataService dataService() throws FMSException {
        var tokens = tokenStore.getTokens("default");
        var realmId = tokenStore.getRealmId("default");
        System.out.println( "tokens: " + tokens + ", realmId: " + realmId);
        if (tokens == null || realmId == null) {
            throw new IllegalStateException("Not connected to QuickBooks.");
        }

        Config.setProperty(Config.BASE_URL_QBO,props.getApiHost() + "/v3/company/");

        var authorizer = new OAuth2Authorizer(tokens.getAccessToken());
        var context = new Context(authorizer, ServiceType.QBO, realmId);
        return new DataService(context);
    }

    public CompanyInfo getCompanyInfo() throws FMSException {
        var qr = dataService().executeQuery("SELECT * FROM CompanyInfo");
        return (qr.getEntities() == null || qr.getEntities().isEmpty())
                ? null
                : (CompanyInfo) qr.getEntities().get(0);
    }


    public List<Customer> listCustomers() throws FMSException {
        QueryResult qr = dataService().executeQuery("SELECT * FROM Customer");

        // safe here because the query focuses on Customer

        return (qr.getEntities() == null)
                ? List.of()
                : qr.getEntities().stream()
                .map(Customer.class::cast)   // safe here because the query focuses on Customer
                .toList();
    }

    public Invoice createInvoice(long customerId, long itemId, BigDecimal amount) throws FMSException {
        var ds = dataService();

        var custRef = new ReferenceType(); custRef.setValue(String.valueOf(customerId));
        var itemRef = new ReferenceType(); itemRef.setValue(String.valueOf(itemId));

        var detail = new SalesItemLineDetail(); detail.setItemRef(itemRef);

        var line = new Line();
        line.setDetailType(LineDetailTypeEnum.SALES_ITEM_LINE_DETAIL);
        line.setSalesItemLineDetail(detail);
        line.setAmount(amount);

        var inv = new Invoice();
        inv.setCustomerRef(custRef);
        inv.setLine(Collections.singletonList(line));

        return ds.add(inv);
    }

    public List<Invoice> listInvoices(int start, int max) throws FMSException {
        // STARTPOSITION is 1-based; MAXRESULTS typical range 1..1000
//        String q = "SELECT * FROM Invoice STARTPOSITION " + Math.max(1, start) +
//                " MAXRESULTS " + Math.max(1, Math.min(max, 1000));
        String q = "SELECT * FROM Invoice ORDER BY MetaData.LastUpdatedTime DESC";
        QueryResult qr = dataService().executeQuery(q);
        return (qr.getEntities() == null) ? List.of()
                : qr.getEntities().stream().map(Invoice.class::cast).toList();
    }

    /** List invoices updated since an Instant (UTC). */
    public List<Invoice> listInvoicesSince(Instant since) throws FMSException {
        String iso = DateTimeFormatter.ISO_INSTANT.format(since); // e.g. 2025-09-05T13:00:00Z
        String q = "SELECT * FROM Invoice WHERE MetaData.LastUpdatedTime >= '" + iso + "' ORDER BY MetaData.LastUpdatedTime";
        QueryResult qr = dataService().executeQuery(q);
        return (qr.getEntities() == null) ? List.of()
                : qr.getEntities().stream().map(Invoice.class::cast).toList();
    }

    /** Filter examples: by customer, only “open” (balance > 0), by date window. */
    public List<Invoice> searchInvoices(Long customerId, String fromDate, String toDate, boolean onlyOpen,
                                        int start, int max) throws FMSException {
        List<String> where = new ArrayList<>();
        if (customerId != null) where.add("CustomerRef = '" + customerId + "'");
        if (fromDate != null)   where.add("TxnDate >= '" + fromDate + "'"); // YYYY-MM-DD
        if (toDate != null)     where.add("TxnDate <= '" + toDate + "'");
        if (onlyOpen)           where.add("Balance > '0'");

        String whereClause = where.isEmpty() ? "" : " WHERE " + String.join(" AND ", where);
        String q = "SELECT * FROM Invoice" + whereClause +
                " ORDER BY TxnDate DESC STARTPOSITION " + Math.max(1, start) +
                " MAXRESULTS " + Math.max(1, Math.min(max, 1000));

        QueryResult qr = dataService().executeQuery(q);
        return (qr.getEntities() == null) ? List.of()
                : qr.getEntities().stream().map(Invoice.class::cast).toList();
    }

    /** Get a single invoice by Id. */
    public Invoice getInvoiceById(String id) throws FMSException {
        String q = "SELECT * FROM Invoice WHERE Id = '" + id + "'";
        QueryResult qr = dataService().executeQuery(q);
        return (qr.getEntities() == null || qr.getEntities().isEmpty())
                ? null
                : (Invoice) qr.getEntities().get(0);
    }
}
