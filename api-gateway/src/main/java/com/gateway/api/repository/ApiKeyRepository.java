
package com.gateway.api.repository;

import com.gateway.api.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApiKeyRepository
        extends JpaRepository<ApiKey, UUID> {

    List<ApiKey> findByUserId(UUID userId);

    List<ApiKey> findByUserIdAndIsActiveTrue(UUID userId);

    java.util.Optional<ApiKey> findByIdAndUserId(UUID id, UUID userId);
}
