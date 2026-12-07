package com.aicodereviewer.service;

import com.aicodereviewer.dao.entity.PullRequest;
import com.aicodereviewer.dao.repository.PullRequestRepository;
import com.aicodereviewer.dao.repository.ReviewResultRepository;
import com.aicodereviewer.dto.request.PrAnalysisRequest;
import com.aicodereviewer.dto.response.PrAnalysisResponse;
import com.aicodereviewer.exception.ResourceNotFoundException;
import com.aicodereviewer.integration.github.GitHubApiClient;
import com.aicodereviewer.integration.openai.OpenAiClient;
import com.aicodereviewer.integration.openai.PromptBuilder;
import com.aicodereviewer.integration.sonarqube.SonarQubeClient;
import com.aicodereviewer.util.ReviewResponseParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PullRequestServiceTest {

    @Mock private PullRequestRepository pullRequestRepository;
    @Mock private ReviewResultRepository reviewResultRepository;
    @Mock private GitHubApiClient gitHubApiClient;
    @Mock private OpenAiClient openAiClient;
    @Mock private PromptBuilder promptBuilder;
    @Mock private SonarQubeClient sonarQubeClient;
    @Mock private ReviewResponseParser reviewResponseParser;

    @InjectMocks
    private PullRequestService pullRequestService;

    @Test
    void getPullRequestAnalysis_notFound_throwsException() {
        when(pullRequestRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> pullRequestService.getPullRequestAnalysis(999L));
    }

    @Test
    void getPullRequestAnalysis_found_returnsResponse() {
        PullRequest pr = PullRequest.builder()
                .id(1L)
                .githubPrId(42L)
                .repositoryOwner("octocat")
                .repositoryName("hello-world")
                .title("Test PR")
                .author("octocat")
                .status(PullRequest.PullRequestStatus.OPEN)
                .htmlUrl("https://github.com/octocat/hello-world/pull/42")
                .build();

        when(pullRequestRepository.findById(1L)).thenReturn(Optional.of(pr));
        when(reviewResultRepository.findByPullRequestId(1L)).thenReturn(java.util.List.of());

        PrAnalysisResponse response = pullRequestService.getPullRequestAnalysis(1L);
        assertNotNull(response);
        assertEquals(42L, response.getGithubPrId());
        assertEquals("octocat/hello-world", response.getRepositoryFullName());
    }
}
