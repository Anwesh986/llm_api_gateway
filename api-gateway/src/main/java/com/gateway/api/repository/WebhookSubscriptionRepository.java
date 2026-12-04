package com.gateway.api.repository;

import com.gateway.api.entity.WebhookSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WebhookSubscriptionRepository
        extends JpaRepository<WebhookSubscription, UUID> {

    Optional<WebhookSubscription> findByUserId(UUID userId);
}
