
package com.gateway.api.graphql;

import com.gateway.api.dto.UsageSummary;
import com.gateway.api.entity.User;
import com.gateway.api.service.UsageService;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class UsageSummaryResolver {

    private final UsageService usageService;

    public UsageSummaryResolver(UsageService usageService) {
        this.usageService = usageService;
    }

    @SchemaMapping(typeName = "UserProfile", field = "usageSummary")
    public UsageSummary usageSummary(User user) {
        return usageService.getUsageSummary(user.getId());
    }
}
