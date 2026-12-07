package com.aicodereviewer.integration.sonarqube;

import com.aicodereviewer.exception.IntegrationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class SonarQubeClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${sonarqube.api.base-url}")
    private String baseUrl;

    @Value("${sonarqube.token}")
    private String token;

    private WebClient getClient() {
        return webClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .build();
    }

    public Map<String, Object> getProjectIssues(String projectKey, String severity) {
        log.debug("Fetching SonarQube issues for project: {}", projectKey);
        try {
            return getClient().get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/issues/search")
                            .queryParam("componentKeys", projectKey)
                            .queryParam("severities", severity)
                            .queryParam("resolved", false)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .block();
        } catch (WebClientResponseException e) {
            log.warn("SonarQube unavailable: {}", e.getMessage());
            return Map.of("issues", List.of(), "total", 0);
        }
    }

    public Map<String, Object> getProjectMetrics(String projectKey) {
        log.debug("Fetching SonarQube metrics for project: {}", projectKey);
        try {
            return getClient().get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/measures/component")
                            .queryParam("component", projectKey)
                            .queryParam("metricKeys", "bugs,vulnerabilities,code_smells,coverage,duplicated_lines_density")
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .block();
        } catch (WebClientResponseException e) {
            log.warn("SonarQube metrics unavailable: {}", e.getMessage());
            return Map.of("component", Map.of("measures", List.of()));
        }
    }
}
