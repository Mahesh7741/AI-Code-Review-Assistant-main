package com.aicodereviewer.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResultResponse {

    private Long id;
    private String reviewType;
    private String summary;
    private Integer overallScore;
    private String severity;
    private List<ReviewCommentResponse> comments;
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReviewCommentResponse {
        private Long id;
        private String filePath;
        private Integer lineNumber;
        private String comment;
        private String severity;
        private String suggestion;
        private String category;
    }
}
