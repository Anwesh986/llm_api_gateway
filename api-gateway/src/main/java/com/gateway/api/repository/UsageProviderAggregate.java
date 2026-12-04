
package com.gateway.api.repository;

import java.math.BigDecimal;
import java.util.UUID;

public interface UsageProviderAggregate {

    UUID getUserId();

    String getProvider();

    Long getTokenCount();

    BigDecimal getSpendUsd();
}
