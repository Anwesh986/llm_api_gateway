
package com.gateway.api.dto;

public class ProviderMetric {

    private String provider;
    private Integer tokenCount;
    private Double spendUsd;
    private Double percentageOfTotal;

    public ProviderMetric(
            String provider,
            Integer tokenCount,
            Double spendUsd,
            Double percentageOfTotal
    ) {
        this.provider = provider;
        this.tokenCount = tokenCount;
        this.spendUsd = spendUsd;
        this.percentageOfTotal = percentageOfTotal;
    }

    public String getProvider() {
        return provider;
    }

    public Integer getTokenCount() {
        return tokenCount;
    }

    public Double getSpendUsd() {
        return spendUsd;
    }

    public Double getPercentageOfTotal() {
        return percentageOfTotal;
    }
}
