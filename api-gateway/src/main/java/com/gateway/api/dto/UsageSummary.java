
package com.gateway.api.dto;

public class UsageSummary {

    private Integer totalTokensConsumed;
    private Double totalCost;

    public UsageSummary(Integer totalTokensConsumed, Double totalCost) {
        this.totalTokensConsumed = totalTokensConsumed;
        this.totalCost = totalCost;
    }

    public Integer getTotalTokensConsumed() {
        return totalTokensConsumed;
    }

    public Double getTotalCost() {
        return totalCost;
    }
}
