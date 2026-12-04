package com.gateway.api.service;

import com.gateway.api.entity.ApiKey;
import com.gateway.api.repository.ApiKeyRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiKeyServiceTest {

    @Test
    void revokesOnlyAnApiKeyOwnedByTheUser() {
        ApiKeyRepository repository = mock(ApiKeyRepository.class);
        ApiKeyService service = new ApiKeyService(repository);
        UUID userId = UUID.randomUUID();
        UUID keyId = UUID.randomUUID();
        ApiKey apiKey = new ApiKey();

        when(repository.findByIdAndUserId(keyId, userId))
                .thenReturn(Optional.of(apiKey));

        assertTrue(service.revokeApiKey(userId, keyId));
        assertFalse(apiKey.getIsActive());
        verify(repository).save(apiKey);

        when(repository.findByIdAndUserId(keyId, UUID.randomUUID()))
                .thenReturn(Optional.empty());
        assertFalse(service.revokeApiKey(UUID.randomUUID(), keyId));
    }
}
