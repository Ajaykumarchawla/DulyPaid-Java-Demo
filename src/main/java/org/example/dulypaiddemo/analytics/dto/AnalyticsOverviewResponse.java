package org.example.dulypaiddemo.analytics.dto;


import com.fasterxml.jackson.annotation.JsonAutoDetect;
import org.example.dulypaiddemo.analytics.AnalyticsViewsRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;


@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public record AnalyticsOverviewResponse(
        String realmId,
        Instant generatedAt,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<AnalyticsViewsRepository.DuePaidRow> monthlyDuePaid,
        AnalyticsViewsRepository.CountsRow countsCurrentLast,
        List<AnalyticsViewsRepository.AovRow> monthlyAov,
        List<AnalyticsViewsRepository.DueRatioRow> monthlyDueRatio,
        List<AnalyticsViewsRepository.DsoRow> monthlyDso,
        List<AnalyticsViewsRepository.CashflowRow> monthlyCashflow
) {}
