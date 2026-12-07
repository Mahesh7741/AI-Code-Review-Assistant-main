package com.aicodereviewer.controller;

import com.aicodereviewer.dto.request.PrAnalysisRequest;
import com.aicodereviewer.dto.response.ApiResponse;
import com.aicodereviewer.dto.response.PagedResponse;
import com.aicodereviewer.dto.response.PrAnalysisResponse;
import com.aicodereviewer.service.PullRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/pull-requests")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Pull Request Analysis", description = "Endpoints for AI-powered PR analysis")
public class PullRequestController {

    private final PullRequestService pullRequestService;

    @PostMapping("/analyze")
    @Operation(summary = "Trigger full AI analysis of a Pull Request",
            description = "Fetches PR from GitHub and runs code smell, security, optimization, and architecture analysis")
    public ResponseEntity<ApiResponse<PrAnalysisResponse>> analyzePullRequest(
            @Valid @RequestBody PrAnalysisRequest request) {
        log.info("Received analysis request for PR #{} in {}/{}",
                request.getPrNumber(), request.getOwner(), request.getRepo());
        PrAnalysisResponse response = pullRequestService.analyzePullRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("PR analysis completed successfully", response));
    }

    @PostMapping("/analyze/async")
    @Operation(summary = "Trigger asynchronous PR analysis",
            description = "Starts analysis in background and returns 202 Accepted immediately")
    public ResponseEntity<ApiResponse<String>> analyzePullRequestAsync(
            @Valid @RequestBody PrAnalysisRequest request) {
        pullRequestService.asyncAnalyze(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success("Analysis started asynchronously", "Processing..."));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get PR analysis results by ID")
    public ResponseEntity<ApiResponse<PrAnalysisResponse>> getPullRequestAnalysis(
            @Parameter(description = "Analysis record ID") @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(pullRequestService.getPullRequestAnalysis(id)));
    }

    @GetMapping
    @Operation(summary = "Get all analyzed pull requests with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<PrAnalysisResponse>>> getAllPullRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(pullRequestService.getAllPullRequests(page, size)));
    }

    @GetMapping("/repository/{owner}/{repo}")
    @Operation(summary = "Get all PRs analyzed for a specific repository")
    public ResponseEntity<ApiResponse<PagedResponse<PrAnalysisResponse>>> getPullRequestsByRepo(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(pullRequestService.getPullRequestsByRepo(owner, repo, page, size)));
    }
}
