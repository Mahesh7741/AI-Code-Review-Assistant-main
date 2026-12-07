package com.aicodereviewer.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrAnalysisResponse {

    private Long id;
    private Long githubPrId;
    private String repositoryFullName;
    private String title;
    private String author;
    private String status;
    private String htmlUrl;
    private List<ReviewResultResponse> reviewResults;
    private AnalysisSummary analysisSummary;
    private LocalDateTime analyzedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnalysisSummary {
        private int totalIssues;
        private int criticalIssues;
        private int highIssues;
        private int mediumIssues;
        private int lowIssues;
        private int overallScore;
        private String recommendation;
    }
}
