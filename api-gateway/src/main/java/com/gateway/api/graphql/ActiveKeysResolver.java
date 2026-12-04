
package com.gateway.api.graphql;

import com.gateway.api.dto.ApiKeyInfo;
import com.gateway.api.entity.ApiKey;
import com.gateway.api.entity.User;
import com.gateway.api.service.ApiKeyService;

import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ActiveKeysResolver {

    private final ApiKeyService apiKeyService;

    public ActiveKeysResolver(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @SchemaMapping(
        typeName = "UserProfile",
        field = "activeKeys"
    )
    public List<ApiKeyInfo> activeKeys(User user) {

        List<ApiKey> activeKeys =
                apiKeyService.getActiveKeys(user.getId());

        return activeKeys.stream()
                .map(apiKey -> new ApiKeyInfo(
                        apiKey.getId(),
                        apiKey.getName(),
                        apiKey.getKeyPrefix(),
                        apiKey.getCreatedAt() == null
                                ? null
                                : apiKey.getCreatedAt().toString(),
                        apiKey.getLastUsedAt() == null
                                ? null
                                : apiKey.getLastUsedAt().toString()
                ))
                .toList();
    }
}
