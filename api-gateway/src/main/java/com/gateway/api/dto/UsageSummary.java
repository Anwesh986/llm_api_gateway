
package com.gateway.api.dto;

import java.util.List;

public class UsageSummary {

    private Integer totalTokensConsumed;
    private List<ProviderMetric> providerBreakdown;

    public UsageSummary(
            Integer totalTokensConsumed,
            List<ProviderMetric> providerBreakdown
    ) {
        this.totalTokensConsumed = totalTokensConsumed;
        this.providerBreakdown = providerBreakdown;
    }

    public Integer getTotalTokensConsumed() {
        return totalTokensConsumed;
    }

    public List<ProviderMetric> getProviderBreakdown() {
        return providerBreakdown;
    }
}
