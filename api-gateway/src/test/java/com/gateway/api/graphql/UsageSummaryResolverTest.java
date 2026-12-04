package com.gateway.api.graphql;

import com.gateway.api.dto.UsageSummary;
import com.gateway.api.entity.User;
import com.gateway.api.service.UsageService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsageSummaryResolverTest {

    @Test
    void batchesUsersIntoOneUsageLookup() {
        UsageService usageService = mock(UsageService.class);
        UsageSummaryResolver resolver = new UsageSummaryResolver(usageService);

        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        User first = user(firstId);
        User second = user(secondId);

        UsageSummary firstUsage = new UsageSummary(12, List.of());
        UsageSummary secondUsage = new UsageSummary(34, List.of());
        when(usageService.getUsageSummaries(List.of(firstId, secondId)))
                .thenReturn(Map.of(firstId, firstUsage, secondId, secondUsage));

        Map<User, UsageSummary> result =
                resolver.usageSummaries(List.of(first, second));

        assertEquals(firstUsage, result.get(first));
        assertEquals(secondUsage, result.get(second));
        verify(usageService).getUsageSummaries(anyList());
    }

    private User user(UUID id) {
        User user = new User();
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return user;
    }
}
