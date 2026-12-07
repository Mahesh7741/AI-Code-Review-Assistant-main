package com.aicodereviewer.integration.github;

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
public class GitHubApiClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${github.api.base-url}")
    private String baseUrl;

    @Value("${github.token}")
    private String token;


    private WebClient getClient() {
        return webClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }

    public Map<String, Object> getPullRequest(String owner, String repo, Long prNumber) {
        log.debug("Fetching PR #{} from {}/{}", prNumber, owner, repo);
        try {
            return getClient().get()
                    .uri("/repos/{owner}/{repo}/pulls/{prNumber}", owner, repo, prNumber)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .block();
        } catch (WebClientResponseException e) {
            throw new IntegrationException("GitHub API error: " + e.getResponseBodyAsString(), e);
        }
    }

    public List<Map<String, Object>> getPullRequestFiles(String owner, String repo, Long prNumber) {
        log.debug("Fetching files for PR #{} from {}/{}", prNumber, owner, repo);
        try {
            return getClient().get()
                    .uri("/repos/{owner}/{repo}/pulls/{prNumber}/files", owner, repo, prNumber)
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .collectList()
                    .block();
        } catch (WebClientResponseException e) {
            throw new IntegrationException("GitHub API error fetching PR files: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> getPullRequestDiff(String owner, String repo, Long prNumber) {
        log.debug("Fetching diff for PR #{}", prNumber);
        try {
            return getClient().get()
                    .uri("/repos/{owner}/{repo}/pulls/{prNumber}", owner, repo, prNumber)
                    .header("Accept", "application/vnd.github.diff")
                    .retrieve()
                    .bodyToMono(String.class)
                    .map(diff -> Map.<String, Object>of("diff", diff))
                    .block();
        } catch (WebClientResponseException e) {
            throw new IntegrationException("GitHub API error fetching diff: " + e.getMessage(), e);
        }
    }

    public void createPullRequestComment(String owner, String repo, Long prNumber, String body) {
        log.debug("Creating comment on PR #{}", prNumber);
        try {
            getClient().post()
                    .uri("/repos/{owner}/{repo}/issues/{prNumber}/comments", owner, repo, prNumber)
                    .bodyValue(Map.of("body", body))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw new IntegrationException("Failed to create PR comment: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> createWebhook(String owner, String repo, String webhookUrl, String secret) {
        log.debug("Registering webhook for {}/{}", owner, repo);
        Map<String, Object> config = Map.of(
                "url", webhookUrl,
                "content_type", "json",
                "secret", secret,
                "insecure_ssl", "0"
        );
        Map<String, Object> body = Map.of(
                "name", "web",
                "active", true,
                "events", List.of("pull_request"),
                "config", config
        );
        try {
            return getClient().post()
                    .uri("/repos/{owner}/{repo}/hooks", owner, repo)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .block();
        } catch (WebClientResponseException e) {
            throw new IntegrationException("Failed to create webhook: " + e.getMessage(), e);
        }
    }
}
