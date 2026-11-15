
package com.gateway.api.service;

import com.gateway.api.dto.UsageSummary;
import com.gateway.api.repository.UsageRecordRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UsageService {

    private final UsageRecordRepository usageRecordRepository;

    public UsageService(UsageRecordRepository usageRecordRepository) {
        this.usageRecordRepository = usageRecordRepository;
    }

    public UsageSummary getUsageSummary(UUID userId) {

        var records = usageRecordRepository.findByUserId(userId);

        int totalTokens = records.stream()
                .mapToInt(record -> record.getTotalTokens())
                .sum();

        double totalCost = records.stream()
                .map(record -> record.getEstimatedCostUsd())
                .mapToDouble(cost -> cost.doubleValue())
                .sum();

        return new UsageSummary(totalTokens, totalCost);
    }
}
