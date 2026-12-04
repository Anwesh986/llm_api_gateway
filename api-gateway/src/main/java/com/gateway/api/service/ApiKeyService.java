
package com.gateway.api.service;

import com.gateway.api.entity.ApiKey;
import com.gateway.api.repository.ApiKeyRepository;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    public GeneratedApiKey generateApiKey(UUID userId, String name) {

        // Generate 256 bits of cryptographically secure randomness
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String randomPart = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Construct the API key
        String rawKey = "gw_live_" + randomPart;

        // Store only a short identifying prefix
        String keyPrefix = rawKey.substring(0, 16);

        // Hash the complete API key using SHA-256
        String keyHash = sha256(rawKey);

        ApiKey apiKey = new ApiKey();
        apiKey.setUserId(userId);
        apiKey.setKeyPrefix(keyPrefix);
        apiKey.setKeyHash(keyHash);
        apiKey.setName(name);
        apiKey.setIsActive(true);

        ApiKey savedKey = apiKeyRepository.save(apiKey);

        // Return the raw key only once
        return new GeneratedApiKey(savedKey, rawKey);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to generate API key hash", exception
            );
        }
    }

    public List<ApiKey> getActiveKeys(UUID userId) {
        return apiKeyRepository.findByUserIdAndIsActiveTrue(userId);
    }

    public boolean revokeApiKey(UUID userId, UUID keyId) {
        return apiKeyRepository.findByIdAndUserId(keyId, userId)
                .map(apiKey -> {
                    apiKey.setIsActive(false);
                    apiKeyRepository.save(apiKey);
                    return true;
                })
                .orElse(false);
    }

    public record GeneratedApiKey(ApiKey apiKey, String rawSecretKey) {}
}
