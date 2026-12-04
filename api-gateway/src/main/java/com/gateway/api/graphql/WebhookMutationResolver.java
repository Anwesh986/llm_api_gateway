package com.gateway.api.graphql;

import com.gateway.api.entity.WebhookSubscription;
import com.gateway.api.repository.WebhookSubscriptionRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import java.net.URI;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Controller
public class WebhookMutationResolver {

    private final WebhookSubscriptionRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    public WebhookMutationResolver(WebhookSubscriptionRepository repository) {
        this.repository = repository;
    }

    @MutationMapping
    public WebhookSubscription updateWebhook(@Argument String url) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new IllegalStateException("User is not authenticated");
        }

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Webhook URL is required");
        }

        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Webhook URL is invalid");
        }

        if (!("http".equalsIgnoreCase(uri.getScheme())
                || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null) {
            throw new IllegalArgumentException("Webhook URL must use HTTP or HTTPS");
        }

        WebhookSubscription subscription = repository.findByUserId(userId)
                .orElseGet(WebhookSubscription::new);

        subscription.setUserId(userId);
        subscription.setTargetUrl(url);
        subscription.setIsActive(true);

        if (subscription.getSecretKey() == null) {
            byte[] secret = new byte[32];
            secureRandom.nextBytes(secret);
            subscription.setSecretKey(Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(secret));
        }

        return repository.save(subscription);
    }
}
