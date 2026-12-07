package com.aicodereviewer.service;

import com.aicodereviewer.dao.entity.PullRequest;
import com.aicodereviewer.dao.entity.ReviewComment;
import com.aicodereviewer.dao.entity.ReviewResult;
import com.aicodereviewer.dao.repository.PullRequestRepository;
import com.aicodereviewer.dao.repository.ReviewResultRepository;
import com.aicodereviewer.dto.request.PrAnalysisRequest;
import com.aicodereviewer.dto.response.PagedResponse;
import com.aicodereviewer.dto.response.PrAnalysisResponse;
import com.aicodereviewer.dto.response.ReviewResultResponse;
import com.aicodereviewer.exception.ResourceNotFoundException;
import com.aicodereviewer.integration.github.GitHubApiClient;
import com.aicodereviewer.integration.openai.OpenAiClient;
import com.aicodereviewer.integration.openai.PromptBuilder;
import com.aicodereviewer.integration.sonarqube.SonarQubeClient;
import com.aicodereviewer.util.ReviewResponseParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PullRequestService {

    private final PullRequestRepository pullRequestRepository;
    private final ReviewResultRepository reviewResultRepository;
    private final GitHubApiClient gitHubApiClient;
    private final OpenAiClient openAiClient;
    private final SonarQubeClient sonarQubeClient;
    private final PromptBuilder promptBuilder;
    private final ReviewResponseParser reviewResponseParser;

    @Transactional
    public PrAnalysisResponse analyzePullRequest(PrAnalysisRequest request) {
        log.info("Analyzing PR #{} for {}/{}", request.getPrNumber(), request.getOwner(), request.getRepo());

        // Fetch PR data from GitHub
        Map<String, Object> prData = gitHubApiClient.getPullRequest(
                request.getOwner(), request.getRepo(), request.getPrNumber());

        // Get PR diff
        Map<String, Object> diffData = gitHubApiClient.getPullRequestDiff(
                request.getOwner(), request.getRepo(), request.getPrNumber());

        // Persist or update PR entity
        PullRequest pullRequest = getOrCreatePullRequest(request, prData);
        pullRequest = pullRequestRepository.save(pullRequest);

        String diff = (String) diffData.get("diff");
        String prTitle = (String) prData.get("title");
        String prBody = (String) prData.getOrDefault("body", "");
        String userContent = promptBuilder.buildPrContentPrompt(prTitle, prBody, diff);

        List<ReviewResult> reviewResults = new ArrayList<>();
        List<String> types = request.getAnalysisTypes() != null
                ? request.getAnalysisTypes()
                : List.of("CODE_SMELL", "SECURITY", "OPTIMIZATION", "ARCHITECTURE");

        for (String type : types) {
            ReviewResult result = performAnalysis(type, userContent, pullRequest);
            reviewResults.add(result);
        }

        pullRequest.getReviewResults().addAll(reviewResults);
        pullRequestRepository.save(pullRequest);

        return buildAnalysisResponse(pullRequest, reviewResults);
    }

    private ReviewResult performAnalysis(String type, String userContent, PullRequest pr) {
        String systemPrompt = switch (type.toUpperCase()) {
            case "CODE_SMELL" -> promptBuilder.buildCodeSmellSystemPrompt();
            case "SECURITY" -> promptBuilder.buildSecuritySystemPrompt();
            case "OPTIMIZATION" -> promptBuilder.buildOptimizationSystemPrompt();
            case "ARCHITECTURE" -> promptBuilder.buildArchitectureSystemPrompt();
            default -> promptBuilder.buildCodeSmellSystemPrompt();
        };

        String aiResponse = openAiClient.analyzeCode(systemPrompt, userContent);
        return reviewResponseParser.parseAndPersist(aiResponse, type, pr);
    }

    @Transactional(readOnly = true)
    public PrAnalysisResponse getPullRequestAnalysis(Long id) {
        PullRequest pr = pullRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PullRequest", id));
        List<ReviewResult> results = reviewResultRepository.findByPullRequestId(id);
        return buildAnalysisResponse(pr, results);
    }

    @Transactional(readOnly = true)
    public PagedResponse<PrAnalysisResponse> getAllPullRequests(int page, int size) {
        Page<PullRequest> prPage = pullRequestRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        List<PrAnalysisResponse> content = prPage.getContent().stream()
                .map(pr -> buildAnalysisResponse(pr, reviewResultRepository.findByPullRequestId(pr.getId())))
                .collect(Collectors.toList());
        return PagedResponse.<PrAnalysisResponse>builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(prPage.getTotalElements())
                .totalPages(prPage.getTotalPages())
                .last(prPage.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PagedResponse<PrAnalysisResponse> getPullRequestsByRepo(
            String owner, String repo, int page, int size) {
        Page<PullRequest> prPage = pullRequestRepository.findByRepositoryOwnerAndRepositoryName(
                owner, repo, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        List<PrAnalysisResponse> content = prPage.getContent().stream()
                .map(pr -> buildAnalysisResponse(pr, reviewResultRepository.findByPullRequestId(pr.getId())))
                .collect(Collectors.toList());
        return PagedResponse.<PrAnalysisResponse>builder()
                .content(content).page(page).size(size)
                .totalElements(prPage.getTotalElements())
                .totalPages(prPage.getTotalPages())
                .last(prPage.isLast())
                .build();
    }

    @Async
    public void asyncAnalyze(PrAnalysisRequest request) {
        try {
            analyzePullRequest(request);
        } catch (Exception e) {
            log.error("Async PR analysis failed for PR #{}", request.getPrNumber(), e);
        }
    }

    private PullRequest getOrCreatePullRequest(PrAnalysisRequest request, Map<String, Object> prData) {
        return pullRequestRepository
                .findByGithubPrIdAndRepositoryOwnerAndRepositoryName(
                        request.getPrNumber(), request.getOwner(), request.getRepo())
                .orElseGet(() -> {
                    Map<String, Object> user = (Map<String, Object>) prData.get("user");
                    Map<String, Object> base = (Map<String, Object>) prData.get("base");
                    Map<String, Object> head = (Map<String, Object>) prData.get("head");
                    return PullRequest.builder()
                            .githubPrId(request.getPrNumber())
                            .repositoryOwner(request.getOwner())
                            .repositoryName(request.getRepo())
                            .title((String) prData.get("title"))
                            .description((String) prData.getOrDefault("body", ""))
                            .author(user != null ? (String) user.get("login") : "unknown")
                            .baseBranch(base != null ? (String) ((Map<?, ?>) base).get("ref") : "main")
                            .headBranch(head != null ? (String) ((Map<?, ?>) head).get("ref") : "feature")
                            .status(PullRequest.PullRequestStatus.OPEN)
                            .htmlUrl((String) prData.getOrDefault("html_url", ""))
                            .build();
                });
    }

    private PrAnalysisResponse buildAnalysisResponse(PullRequest pr, List<ReviewResult> results) {
        List<ReviewResultResponse> resultResponses = results.stream()
                .map(this::toResultResponse)
                .collect(Collectors.toList());

        int totalIssues = results.stream().mapToInt(r -> r.getComments().size()).sum();
        long critical = results.stream().filter(r -> ReviewResult.ReviewSeverity.CRITICAL.equals(r.getSeverity())).count();
        long high = results.stream().filter(r -> ReviewResult.ReviewSeverity.HIGH.equals(r.getSeverity())).count();
        long medium = results.stream().filter(r -> ReviewResult.ReviewSeverity.MEDIUM.equals(r.getSeverity())).count();
        int avgScore = results.stream().mapToInt(r -> r.getOverallScore() != null ? r.getOverallScore() : 0).sum()
                / Math.max(results.size(), 1);

        PrAnalysisResponse.AnalysisSummary summary = PrAnalysisResponse.AnalysisSummary.builder()
                .totalIssues(totalIssues)
                .criticalIssues((int) critical)
                .highIssues((int) high)
                .mediumIssues((int) medium)
                .lowIssues(totalIssues - (int)(critical + high + medium))
                .overallScore(avgScore)
                .recommendation(avgScore >= 80 ? "APPROVE" : avgScore >= 60 ? "REQUEST_CHANGES" : "REJECT")
                .build();

        return PrAnalysisResponse.builder()
                .id(pr.getId())
                .githubPrId(pr.getGithubPrId())
                .repositoryFullName(pr.getRepositoryOwner() + "/" + pr.getRepositoryName())
                .title(pr.getTitle())
                .author(pr.getAuthor())
                .status(pr.getStatus().name())
                .htmlUrl(pr.getHtmlUrl())
                .reviewResults(resultResponses)
                .analysisSummary(summary)
                .analyzedAt(pr.getUpdatedAt())
                .build();
    }

    private ReviewResultResponse toResultResponse(ReviewResult result) {
        List<ReviewResultResponse.ReviewCommentResponse> comments = result.getComments().stream()
                .map(c -> ReviewResultResponse.ReviewCommentResponse.builder()
                        .id(c.getId())
                        .filePath(c.getFilePath())
                        .lineNumber(c.getLineNumber())
                        .comment(c.getComment())
                        .severity(c.getSeverity().name())
                        .suggestion(c.getSuggestion())
                        .category(c.getCategory())
                        .build())
                .collect(Collectors.toList());

        return ReviewResultResponse.builder()
                .id(result.getId())
                .reviewType(result.getReviewType().name())
                .summary(result.getSummary())
                .overallScore(result.getOverallScore())
                .severity(result.getSeverity() != null ? result.getSeverity().name() : null)
                .comments(comments)
                .createdAt(result.getCreatedAt())
                .build();
    }
}
