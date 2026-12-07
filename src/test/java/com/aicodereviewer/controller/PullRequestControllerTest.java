package com.aicodereviewer.controller;

import com.aicodereviewer.dto.request.PrAnalysisRequest;
import com.aicodereviewer.dto.response.PrAnalysisResponse;
import com.aicodereviewer.service.PullRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PullRequestController.class)
class PullRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PullRequestService pullRequestService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void analyzePullRequest_validRequest_returns201() throws Exception {
        PrAnalysisRequest request = PrAnalysisRequest.builder()
                .owner("octocat")
                .repo("hello-world")
                .prNumber(1L)
                .analysisTypes(List.of("CODE_SMELL", "SECURITY"))
                .build();

        PrAnalysisResponse response = PrAnalysisResponse.builder()
                .id(1L)
                .githubPrId(1L)
                .title("Test PR")
                .author("octocat")
                .status("OPEN")
                .build();

        when(pullRequestService.analyzePullRequest(any())).thenReturn(response);

        mockMvc.perform(post("/v1/pull-requests/analyze")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.githubPrId").value(1));
    }

    @Test
    @WithMockUser
    void analyzePullRequest_missingOwner_returns400() throws Exception {
        PrAnalysisRequest request = PrAnalysisRequest.builder()
                .repo("hello-world")
                .prNumber(1L)
                .build();

        mockMvc.perform(post("/v1/pull-requests/analyze")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getAllPullRequests_returnsPagedResponse() throws Exception {
        when(pullRequestService.getAllPullRequests(0, 10))
                .thenReturn(com.aicodereviewer.dto.response.PagedResponse.<PrAnalysisResponse>builder()
                        .content(List.of())
                        .page(0).size(10).totalElements(0).totalPages(0).last(true)
                        .build());

        mockMvc.perform(get("/v1/pull-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
