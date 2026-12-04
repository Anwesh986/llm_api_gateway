
package com.gateway.api.dto;

public class ApiKeyCreatedResponse {

    private ApiKeyInfo apiKeyInfo;
    private String rawSecretKey;

    public ApiKeyCreatedResponse() {}

    public ApiKeyCreatedResponse(
            ApiKeyInfo apiKeyInfo,
            String rawSecretKey) {
        this.apiKeyInfo = apiKeyInfo;
        this.rawSecretKey = rawSecretKey;
    }

    public ApiKeyInfo getApiKeyInfo() {
        return apiKeyInfo;
    }

    public String getRawSecretKey() {
        return rawSecretKey;
    }
}
