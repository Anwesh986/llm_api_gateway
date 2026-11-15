
package com.gateway.api.dto;

import java.util.UUID;

public class ApiKeyInfo {

    private UUID id;
    private String name;
    private String keyPrefix;
    private String createdAt;
    private String lastUsedAt;

    public ApiKeyInfo() {}

    public ApiKeyInfo(
            UUID id,
            String name,
            String keyPrefix,
            String createdAt,
            String lastUsedAt) {
        this.id = id;
        this.name = name;
        this.keyPrefix = keyPrefix;
        this.createdAt = createdAt;
        this.lastUsedAt = lastUsedAt;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getKeyPrefix() { return keyPrefix; }
    public String getCreatedAt() { return createdAt; }
    public String getLastUsedAt() { return lastUsedAt; }
}
