package org.example.dulypaiddemo.analytics;

import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.analytics.dto.AnalyticsOverviewResponse;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/analytics/v")
@RequiredArgsConstructor
public class AnalyticsViewsController {

    private final AnalyticsViewsRepository repo;

    @GetMapping("/monthly-due-paid")
    public List<AnalyticsViewsRepository.DuePaidRow> monthlyDuePaid(@RequestParam String realmId) {
        return repo.monthlyDuePaid(realmId);
    }

    @GetMapping("/counts-current-last")
    public AnalyticsViewsRepository.CountsRow counts(@RequestParam String realmId) {
        return repo.countsCurrentLast(realmId);
    }

    @GetMapping("/monthly-aov")
    public List<AnalyticsViewsRepository.AovRow> monthlyAov(@RequestParam String realmId) {
        return repo.monthlyAov(realmId);
    }

    @GetMapping("/monthly-due-ratio")
    public List<AnalyticsViewsRepository.DueRatioRow> monthlyDueRatio(@RequestParam String realmId) {
        return repo.monthlyDueRatio(realmId);
    }

    @GetMapping("/monthly-dso")
    public List<AnalyticsViewsRepository.DsoRow> monthlyDso(@RequestParam String realmId) {
        return repo.monthlyDso(realmId);
    }

    @GetMapping("/monthly-cashflow")
    public List<AnalyticsViewsRepository.CashflowRow> monthlyCashflow(@RequestParam String realmId) {
        return repo.monthlyCashflow(realmId);
    }

    @GetMapping("/overview")
    public AnalyticsOverviewResponse overview(@RequestParam String realmId) {
//        System.out.println( "overview: " + realmId );
//        return null;
        List<AnalyticsViewsRepository.DuePaidRow> duePaid     = repo.monthlyDuePaid(realmId);
        AnalyticsViewsRepository.CountsRow counts             = Optional.ofNullable(repo.countsCurrentLast(realmId))
                .orElse(new AnalyticsViewsRepository.CountsRow(realmId, 0, 0));
        List<AnalyticsViewsRepository.AovRow> aov             = repo.monthlyAov(realmId);
        List<AnalyticsViewsRepository.DueRatioRow> dueRatio    = repo.monthlyDueRatio(realmId);
        List<AnalyticsViewsRepository.DsoRow> dso              = repo.monthlyDso(realmId);
        List<AnalyticsViewsRepository.CashflowRow> cashflow    = repo.monthlyCashflow(realmId);

        LocalDate periodStart = duePaid.isEmpty() ? null : duePaid.get(0).monthStart();
        LocalDate periodEnd   = duePaid.isEmpty() ? null : duePaid.get(duePaid.size() - 1).monthStart();

        return new AnalyticsOverviewResponse(
                realmId,
                Instant.now(),
                periodStart,
                periodEnd,
                duePaid,
                counts,
                aov,
                dueRatio,
                dso,
                cashflow
        );
    }
}
