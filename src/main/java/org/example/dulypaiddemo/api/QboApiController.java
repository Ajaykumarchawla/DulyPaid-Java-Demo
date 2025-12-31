package org.example.dulypaiddemo.api;

import com.intuit.ipp.data.CompanyInfo;
import com.intuit.ipp.data.Customer;
import com.intuit.ipp.data.Invoice;
import com.intuit.ipp.exception.FMSException;
import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.service.QboService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/qbo")
@RequiredArgsConstructor
public class QboApiController {
    private final QboService qbo;

    @GetMapping("/company")
    public CompanyInfo company() throws FMSException {
        return qbo.getCompanyInfo();
    }

    @GetMapping("/customers")
    public List<Customer> customers() throws FMSException {
        return qbo.listCustomers();
    }

    @PostMapping("/invoices/demo")
    public Invoice makeInvoice(@RequestParam long customerId,
                               @RequestParam long itemId,
                               @RequestParam BigDecimal amount) throws FMSException {
        return qbo.createInvoice(customerId, itemId, amount);
    }


    @GetMapping("/invoices")
    public List<Invoice> invoices(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "50") int max
    ) throws FMSException {
        return qbo.listInvoices(start, max);
    }

    @GetMapping("/invoices/since")
    public List<Invoice> invoicesSince(@RequestParam String sinceUtc) throws FMSException {
        // sinceUtc like 2025-09-01T00:00:00Z
        return qbo.listInvoicesSince(Instant.parse(sinceUtc));
    }

    @GetMapping("/invoices/search")
    public List<Invoice> invoicesSearch(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String fromDate,   // YYYY-MM-DD
            @RequestParam(required = false) String toDate,     // YYYY-MM-DD
            @RequestParam(defaultValue = "false") boolean onlyOpen,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "50") int max
    ) throws FMSException {
        return qbo.searchInvoices(customerId, fromDate, toDate, onlyOpen, start, max);
    }

    @GetMapping("/invoices/{id}")
    public Invoice invoiceById(@PathVariable String id) throws FMSException {
        return qbo.getInvoiceById(id);
    }
}
