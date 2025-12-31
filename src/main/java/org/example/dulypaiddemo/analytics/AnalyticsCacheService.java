package org.example.dulypaiddemo.analytics;

import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.analytics.AnalyticsViewsRepository.*;
import org.example.dulypaiddemo.analytics.dto.*;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnalyticsCacheService {

    public static final String CACHE_OVERVIEW            = "analytics:overview";
    public static final String CACHE_MONTHLY_DUE_PAID    = "analytics:monthly-due-paid";
    public static final String CACHE_COUNTS              = "analytics:counts-current-last";
    public static final String CACHE_MONTHLY_AOV         = "analytics:monthly-aov";
    public static final String CACHE_MONTHLY_DUE_RATIO   = "analytics:monthly-due-ratio";
    public static final String CACHE_MONTHLY_DSO         = "analytics:monthly-dso";
    public static final String CACHE_MONTHLY_CASHFLOW    = "analytics:monthly-cashflow";

    private final AnalyticsViewsRepository repo;

    /* ===== Overview ===== */

    @Cacheable(cacheNames = CACHE_OVERVIEW, key = "#realmId", sync = true)
    public AnalyticsOverviewResponse getOverview(String realmId) {
        return buildOverview(realmId);
    }

    // Used to actively refresh the cache (pre-warm)
    @CachePut(cacheNames = CACHE_OVERVIEW, key = "#realmId")
    public AnalyticsOverviewResponse rebuildOverview(String realmId) {
        return buildOverview(realmId);
    }

    private AnalyticsOverviewResponse buildOverview(String realmId) {
        List<DuePaidRow> duePaid  = repo.monthlyDuePaid(realmId);
        CountsRow counts          = Optional.ofNullable(repo.countsCurrentLast(realmId))
                .orElse(new CountsRow(realmId, 0, 0));
        List<AovRow> aov          = repo.monthlyAov(realmId);
        List<DueRatioRow> ratio   = repo.monthlyDueRatio(realmId);
        List<DsoRow> dso          = repo.monthlyDso(realmId);
        List<CashflowRow> cash    = repo.monthlyCashflow(realmId);

        LocalDate start = duePaid.isEmpty() ? null : duePaid.get(0).monthStart();
        LocalDate end   = duePaid.isEmpty() ? null : duePaid.get(duePaid.size()-1).monthStart();

        return new AnalyticsOverviewResponse(realmId, Instant.now(), start, end,
                duePaid, counts, aov, ratio, dso, cash);
    }

    /* ===== Optional: cache each series individually (prewarm-friendly) ===== */

    @Cacheable(cacheNames = CACHE_MONTHLY_DUE_PAID, key = "#realmId", sync = true)
    public List<DuePaidRow> cachedMonthlyDuePaid(String realmId){ return repo.monthlyDuePaid(realmId); }

    @Cacheable(cacheNames = CACHE_COUNTS, key = "#realmId", sync = true)
    public CountsRow cachedCounts(String realmId){ return repo.countsCurrentLast(realmId); }

    @Cacheable(cacheNames = CACHE_MONTHLY_AOV, key = "#realmId", sync = true)
    public List<AovRow> cachedMonthlyAov(String realmId){ return repo.monthlyAov(realmId); }

    @Cacheable(cacheNames = CACHE_MONTHLY_DUE_RATIO, key = "#realmId", sync = true)
    public List<DueRatioRow> cachedMonthlyDueRatio(String realmId){ return repo.monthlyDueRatio(realmId); }

    @Cacheable(cacheNames = CACHE_MONTHLY_DSO, key = "#realmId", sync = true)
    public List<DsoRow> cachedMonthlyDso(String realmId){ return repo.monthlyDso(realmId); }

    @Cacheable(cacheNames = CACHE_MONTHLY_CASHFLOW, key = "#realmId", sync = true)
    public List<CashflowRow> cachedMonthlyCashflow(String realmId){ return repo.monthlyCashflow(realmId); }
}
