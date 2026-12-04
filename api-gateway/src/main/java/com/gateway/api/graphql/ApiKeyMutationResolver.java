
package com.gateway.api.graphql;

import com.gateway.api.dto.ApiKeyCreatedResponse;
import com.gateway.api.dto.ApiKeyInfo;
import com.gateway.api.entity.ApiKey;
import com.gateway.api.service.ApiKeyService;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
public class ApiKeyMutationResolver {

    private final ApiKeyService apiKeyService;

    public ApiKeyMutationResolver(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @MutationMapping
    public ApiKeyCreatedResponse generateApiKey(@Argument String name) {

        // Retrieve authenticated user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new IllegalStateException("User is not authenticated");
        }

        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException(
                    "API key name must be between 1 and 100 characters"
            );
        }

        // Generate and persist API key
        ApiKeyService.GeneratedApiKey generated =
                apiKeyService.generateApiKey(userId, name);

        ApiKey savedKey = generated.apiKey();

        // Convert entity into GraphQL response DTO
        ApiKeyInfo apiKeyInfo = new ApiKeyInfo(
                savedKey.getId(),
                savedKey.getName(),
                savedKey.getKeyPrefix(),
                savedKey.getCreatedAt() == null
                        ? null : savedKey.getCreatedAt().toString(),
                savedKey.getLastUsedAt() == null
                        ? null : savedKey.getLastUsedAt().toString()
        );

        return new ApiKeyCreatedResponse(
                apiKeyInfo,
                generated.rawSecretKey()
        );
    }

    @MutationMapping
    public Boolean revokeApiKey(@Argument UUID keyId) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new IllegalStateException("User is not authenticated");
        }

        if (keyId == null) {
            throw new IllegalArgumentException("API key ID is required");
        }

        return apiKeyService.revokeApiKey(userId, keyId);
    }
}
