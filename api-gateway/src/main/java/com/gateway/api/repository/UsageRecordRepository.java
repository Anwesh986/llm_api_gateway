
package com.gateway.api.repository;

import com.gateway.api.entity.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface UsageRecordRepository
        extends JpaRepository<UsageRecord, UUID> {

    List<UsageRecord> findByUserId(UUID userId);

    @Query("""
                SELECT COALESCE(SUM(u.estimatedCostUsd), 0)
                FROM UsageRecord u
                WHERE u.userId = :userId
                  AND u.createdAt >= :start
                  AND u.createdAt < :end
            """)
    BigDecimal calculateSpendBetween(
            @Param("userId") UUID userId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end);

    @Query("""
                SELECT
                    u.userId AS userId,
                    u.provider AS provider,
                    SUM(u.totalTokens) AS tokenCount,
                    SUM(u.estimatedCostUsd) AS spendUsd
                FROM UsageRecord u
                WHERE u.userId IN :userIds
                GROUP BY u.userId, u.provider
            """)
    List<UsageProviderAggregate> findUsageAggregatesByUserIds(
            @Param("userIds") List<UUID> userIds);

}
