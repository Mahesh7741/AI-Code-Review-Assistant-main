package com.aicodereviewer.webhook;

import com.aicodereviewer.dto.request.PrAnalysisRequest;
import com.aicodereviewer.service.PullRequestService;
import com.aicodereviewer.util.WebhookSignatureValidator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/webhooks")
@Slf4j
@RequiredArgsConstructor
public class GitHubWebhookController {

    private final WebhookSignatureValidator signatureValidator;
    private final PullRequestService pullRequestService;
    private final ObjectMapper objectMapper;

    @PostMapping("/github")
    public ResponseEntity<String> handleGitHubWebhook(
            @RequestHeader("X-GitHub-Event") String event,
            @RequestHeader("X-Hub-Signature-256") String signature,
            @RequestBody String payload) {

        log.info("Received GitHub webhook event: {}", event);

        if (!signatureValidator.isValid(payload, signature)) {
            log.warn("Invalid webhook signature");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
        }

        if (!"pull_request".equals(event)) {
            return ResponseEntity.ok("Event ignored");
        }

        try {
            Map<String, Object> body = objectMapper.readValue(payload, new TypeReference<>() {});
            String action = (String) body.get("action");

            if (!List.of("opened", "synchronize", "reopened").contains(action)) {
                return ResponseEntity.ok("Action ignored: " + action);
            }

            Map<String, Object> pr = (Map<String, Object>) body.get("pull_request");
            Map<String, Object> repository = (Map<String, Object>) body.get("repository");
            Map<String, Object> owner = (Map<String, Object>) repository.get("owner");

            Number prNumber = (Number) pr.get("number");
            String repoName = (String) repository.get("name");
            String ownerLogin = (String) owner.get("login");

            PrAnalysisRequest request = PrAnalysisRequest.builder()
                    .owner(ownerLogin)
                    .repo(repoName)
                    .prNumber(prNumber.longValue())
                    .analysisTypes(List.of("CODE_SMELL", "SECURITY", "OPTIMIZATION", "ARCHITECTURE"))
                    .build();

            pullRequestService.asyncAnalyze(request);
            log.info("Async analysis triggered for PR #{} in {}/{}", prNumber, ownerLogin, repoName);

            return ResponseEntity.ok("Webhook processed - analysis started");

        } catch (Exception e) {
            log.error("Error processing GitHub webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook");
        }
    }
}
