
package com.insurance.identity.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class FirmRegistrationClient {
    private final RestClient restClient;

    public FirmRegistrationClient(
            RestClient.Builder builder,
            @Value("${app.firm-service.base-url}") String baseUrl,
            @Value("${app.firm-service.api-key}") String serviceKey
    ) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultHeader("X-Internal-Service-Key", serviceKey)
                .build();
    }

    public boolean isApproved(UUID firmId) {
        ApprovalStatus result = restClient.get()
                .uri("/internal/firms/{id}/approval-status", firmId)
                .retrieve()
                .body(ApprovalStatus.class);

        return result != null && "APPROVED".equals(result.status());
    }

    public record ApprovalStatus(UUID id, String status) {}
}
