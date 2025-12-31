package org.example.dulypaiddemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intuit.ipp.data.Invoice;
import com.intuit.ipp.data.Line;
import com.intuit.ipp.data.SalesItemLineDetail;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.entity.CustomerEntity;
import org.example.dulypaiddemo.entity.InvoiceEntity;
import org.example.dulypaiddemo.entity.InvoiceLineEntity;
import org.example.dulypaiddemo.entity.ItemEntity;
import org.example.dulypaiddemo.repo.CustomerRepo;
import org.example.dulypaiddemo.repo.InvoiceLineRepo;
import org.example.dulypaiddemo.repo.InvoiceRepo;
import org.example.dulypaiddemo.repo.ItemRepo;
import org.springframework.stereotype.Service;


import java.time.Instant;
import java.time.LocalDate;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QboToDbMapper {
    private final CustomerRepo customers;
    private final ItemRepo items;
    private final InvoiceRepo invoices;
    private final InvoiceLineRepo lines;
    private final ObjectMapper om; // Spring auto-configured

    @Transactional
    public void upsertInvoice(String realmId, Invoice inv) {
        // 1) Upsert Customer (minimal)
        Long customerId = null;
        if (inv.getCustomerRef() != null) {
            String qboCustId = inv.getCustomerRef().getValue();
            var cust = customers.findByRealmIdAndQboId(realmId, qboCustId)
                    .orElseGet(() -> {
                        var c = new CustomerEntity();
                        c.setRealmId(realmId);
                        c.setQboId(qboCustId);
                        return customers.save(c);
                    });
            customerId = cust.getId();
        }

        // 2) Invoice upsert with lastUpdated guard
        String qboInvId = inv.getId();
        Instant lastUpdated = inv.getMetaData() != null ? inv.getMetaData().getLastUpdatedTime().toInstant() : null;

        var entity = invoices.findByRealmIdAndQboId(realmId, qboInvId).orElse(null);
        if (entity != null && lastUpdated != null && entity.getQboLastUpdated() != null &&
                !lastUpdated.isAfter(entity.getQboLastUpdated())) {
            return; // local is the same / newer → skip
        }
        if (entity == null) {
            entity = new InvoiceEntity();
            entity.setRealmId(realmId);
            entity.setQboId(qboInvId);
        }

        entity.setDocNumber(inv.getDocNumber());
        entity.setCustomerId(customerId);
        entity.setTxnDate(LocalDate.ofInstant(inv.getTxnDate().toInstant(), ZoneId.of("UTC") ));
        entity.setDueDate(LocalDate.ofInstant(inv.getDueDate().toInstant(), ZoneId.of("UTC")));
        entity.setTotalAmt(inv.getTotalAmt());
        entity.setBalance(inv.getBalance());
        entity.setCurrency(inv.getCurrencyRef() != null ? inv.getCurrencyRef().getValue() : null);
        // simple status heuristic: Open if balance > 0
        entity.setStatus(inv.getBalance() != null && inv.getBalance().signum() > 0 ? "Open" : "Paid");

        entity.setQboSyncToken(inv.getSyncToken());
        entity.setQboLastUpdated(lastUpdated);

        entity = invoices.save(entity);

        // 3) Replace lines
        List<InvoiceLineEntity> existing = lines.findByInvoiceId(entity.getId());
        if (!existing.isEmpty()) lines.deleteAll(existing);

        if (inv.getLine() != null) {
            int idx = 0;
            for (Line ln : inv.getLine()) {
                var le = new InvoiceLineEntity();
                le.setInvoiceId(entity.getId());
                le.setLineNum(++idx);
                le.setLineType(ln.getDetailType() != null ? ln.getDetailType().name() : null);
                le.setDescription(ln.getDescription());
                le.setAmount(ln.getAmount());

                SalesItemLineDetail s = ln.getSalesItemLineDetail();
                if (s != null) {
                    le.setQty(s.getQty());
                    le.setUnitPrice(s.getUnitPrice());
                    le.setTaxCode(s.getTaxCodeRef() != null ? s.getTaxCodeRef().getValue() : null);

                    if (s.getItemRef() != null && s.getItemRef().getValue() != null) {
                        String qboItemId = s.getItemRef().getValue();
                        var item = items.findByRealmIdAndQboId(realmId, qboItemId)
                                .orElseGet(() -> {
                                    var it = new ItemEntity();
                                    it.setRealmId(realmId);
                                    it.setQboId(qboItemId);
                                    return items.save(it);
                                });
                        le.setItemId(item.getId());
                    }
                }

                lines.save(le);
            }
        }
    }

    private Instant toInstant(XMLGregorianCalendar x) {
        return x == null ? null : x.toGregorianCalendar().toInstant();
    }
    private LocalDate toLocalDate(XMLGregorianCalendar x) {
        return x == null ? null : x.toGregorianCalendar().toZonedDateTime().toLocalDate();
    }
    private String toJson(Object o) {
        try { return (o == null) ? null : om.writeValueAsString(o); }
        catch (Exception e) { return null; }
    }
}
