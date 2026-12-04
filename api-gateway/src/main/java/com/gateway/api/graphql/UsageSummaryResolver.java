
package com.gateway.api.graphql;

import com.gateway.api.dto.UsageSummary;
import com.gateway.api.entity.User;
import com.gateway.api.service.UsageService;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class UsageSummaryResolver {

    private final UsageService usageService;

    public UsageSummaryResolver(UsageService usageService) {
        this.usageService = usageService;
    }

    @BatchMapping(typeName = "UserProfile", field = "usageSummary")
    public Map<User, UsageSummary> usageSummaries(List<User> users) {
        List<UUID> userIds = users.stream()
                .map(User::getId)
                .toList();

        Map<UUID, UsageSummary> summaries =
                usageService.getUsageSummaries(userIds);

        return users.stream()
                .collect(java.util.stream.Collectors.toMap(
                        user -> user,
                        user -> summaries.getOrDefault(
                                user.getId(),
                                new UsageSummary(0, List.of()))
                ));
    }
}
