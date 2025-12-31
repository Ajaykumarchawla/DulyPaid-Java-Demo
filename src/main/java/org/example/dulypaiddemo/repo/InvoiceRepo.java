package org.example.dulypaiddemo.repo;

import org.example.dulypaiddemo.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InvoiceRepo extends JpaRepository<InvoiceEntity, Long> {
    Optional<InvoiceEntity> findByRealmIdAndQboId(String realmId, String qboId);
}
