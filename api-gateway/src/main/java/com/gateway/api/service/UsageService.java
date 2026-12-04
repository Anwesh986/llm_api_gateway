
package com.gateway.api.service;

import com.gateway.api.dto.ProviderMetric;
import com.gateway.api.dto.UsageSummary;
import com.gateway.api.repository.UsageProviderAggregate;
import com.gateway.api.repository.UsageRecordRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class UsageService {

    private final UsageRecordRepository usageRecordRepository;

    public UsageService(UsageRecordRepository usageRecordRepository) {
        this.usageRecordRepository = usageRecordRepository;
    }

    // Single-user method retained for the naive resolver.
    public UsageSummary getUsageSummary(UUID userId) {
        return getUsageSummaries(List.of(userId)).get(userId);
    }

    // Batch aggregation method for DataLoader.
    public Map<UUID, UsageSummary> getUsageSummaries(List<UUID> userIds) {

        Map<UUID, UsageSummary> result = new LinkedHashMap<>();

        if (userIds == null || userIds.isEmpty()) {
            return result;
        }

        // Initialize every requested user, including users with no usage.
        Map<UUID, List<UsageProviderAggregate>> grouped =
                new LinkedHashMap<>();

        userIds.stream().distinct().forEach(
                userId -> grouped.put(userId, new ArrayList<>())
        );

        List<UsageProviderAggregate> aggregates =
                usageRecordRepository.findUsageAggregatesByUserIds(
                        new ArrayList<>(grouped.keySet())
                );

        for (UsageProviderAggregate aggregate : aggregates) {
            grouped.computeIfAbsent(
                    aggregate.getUserId(),
                    ignored -> new ArrayList<>()
            ).add(aggregate);
        }

        for (Map.Entry<UUID, List<UsageProviderAggregate>> entry
                : grouped.entrySet()) {

            List<UsageProviderAggregate> userAggregates = entry.getValue();

            long totalTokens = 0;
            BigDecimal totalSpend = BigDecimal.ZERO;

            for (UsageProviderAggregate aggregate : userAggregates) {
                totalTokens += aggregate.getTokenCount();
                totalSpend = totalSpend.add(aggregate.getSpendUsd());
            }

            List<ProviderMetric> providerMetrics = new ArrayList<>();

            for (UsageProviderAggregate aggregate : userAggregates) {

                double spend = aggregate.getSpendUsd().doubleValue();

                double percentage = totalSpend.compareTo(BigDecimal.ZERO) == 0
                        ? 0.0
                        : aggregate.getSpendUsd()
                                .multiply(BigDecimal.valueOf(100))
                                .divide(totalSpend, 2,
                                        java.math.RoundingMode.HALF_UP)
                                .doubleValue();

                providerMetrics.add(
                        new ProviderMetric(
                                aggregate.getProvider(),
                                Math.toIntExact(aggregate.getTokenCount()),
                                spend,
                                percentage
                        )
                );
            }

            result.put(
                    entry.getKey(),
                    new UsageSummary(
                            Math.toIntExact(totalTokens),
                            providerMetrics
                    )
            );
        }

        return result;
    }

    public BigDecimal getCurrentMonthSpend(UUID userId) {

        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);

        OffsetDateTime start = currentMonth
                .atDay(1)
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);

        OffsetDateTime end = currentMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);

        return usageRecordRepository.calculateSpendBetween(
                userId,
                start,
                end
        );
    }
}
