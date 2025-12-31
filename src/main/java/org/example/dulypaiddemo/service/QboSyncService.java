package org.example.dulypaiddemo.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.intuit.ipp.data.Invoice;
import com.intuit.ipp.exception.FMSException;
import com.intuit.ipp.services.QueryResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.entity.SyncStateEntity;
import org.example.dulypaiddemo.repo.SyncStateRepo;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QboSyncService {

    private final QboService qbo;
    private final QboToDbMapper mapper;
    private final SyncStateRepo stateRepo;

    @Transactional
    public Result syncInvoices(String realmId, Instant sinceUtc, int pageSize) throws FMSException {
        int imported = 0;
        int start = 1;
        String iso = DateTimeFormatter.ISO_INSTANT.format(sinceUtc);

        while (true) {
            String q = "SELECT * FROM Invoice WHERE MetaData.LastUpdatedTime >= '" + iso + "' " +
                    "ORDER BY MetaData.LastUpdatedTime STARTPOSITION " + start +
                    " MAXRESULTS " + Math.max(1, Math.min(pageSize, 1000));

            QueryResult qr = qbo.dataService().executeQuery(q);
            List<Invoice> list = (qr.getEntities() == null) ? List.of()
                    : qr.getEntities().stream().map(Invoice.class::cast).toList();

            if (list.isEmpty()) break;

            for (Invoice inv : list) mapper.upsertInvoice(realmId, inv);
            imported += list.size();

            if (list.size() < pageSize) break;
            start += pageSize;
        }

        // update watermark
        var state = stateRepo.findById(realmId).orElseGet(() -> {
            var s = new SyncStateEntity(); s.setRealmId(realmId); return s;
        });
        state.setLastSuccessUtc(Instant.now());
        stateRepo.save(state);

        return new Result(realmId, sinceUtc, imported);
    }

    public record Result(@JsonProperty("realmId") String realmId,
                         @JsonProperty("since") Instant since,
                         @JsonProperty("imported") int imported) {}
}
