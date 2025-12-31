package org.example.dulypaiddemo.repo;

import org.example.dulypaiddemo.entity.InvoiceLineEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvoiceLineRepo extends JpaRepository<InvoiceLineEntity, Long> {
    List<InvoiceLineEntity> findByInvoiceId(Long invoiceId);
}