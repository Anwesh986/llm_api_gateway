
package com.gateway.api.graphql;

import com.gateway.api.entity.User;
import com.gateway.api.service.UsageService;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class CurrentSpendResolver {

    private final UsageService usageService;

    public CurrentSpendResolver(UsageService usageService) {
        this.usageService = usageService;
    }

    @SchemaMapping(
        typeName = "UserProfile",
        field = "currentSpendUsd"
    )
    public Double currentSpendUsd(User user) {

        return usageService
                .getCurrentMonthSpend(user.getId())
                .doubleValue();
    }
}
