package org.example.dulypaiddemo.api;

import org.example.dulypaiddemo.entity.SyncStateEntity;
import org.example.dulypaiddemo.repo.SyncStateRepo;
import org.example.dulypaiddemo.service.QboSyncService;
import com.intuit.ipp.exception.FMSException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/qbo/sync")
@RequiredArgsConstructor
public class QboSyncController {

    private final QboSyncService syncService;
    private final SyncStateRepo stateRepo;

    @PostMapping("/invoices")
    public QboSyncService.Result syncInvoices(@RequestParam String realmId,
                                              @RequestParam(required = false) String sinceUtc,
                                              @RequestParam(defaultValue = "500") int pageSize)
            throws FMSException {
        Instant since = (sinceUtc != null) ? Instant.parse(sinceUtc)
                : stateRepo.findById(realmId).map(SyncStateEntity::getLastSuccessUtc)
                .orElse(Instant.parse("2000-01-01T00:00:00Z"));
        return syncService.syncInvoices(realmId, since, pageSize);
    }

    @GetMapping("/state")
    public SyncStateEntity state(@RequestParam String realmId) {
        return stateRepo.findById(realmId).orElse(null);
    }
}
