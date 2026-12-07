package com.aicodereviewer.util;

import com.aicodereviewer.dao.entity.PullRequest;
import com.aicodereviewer.dao.entity.ReviewComment;
import com.aicodereviewer.dao.entity.ReviewResult;
import com.aicodereviewer.dao.repository.ReviewResultRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReviewResponseParser {

    private final ObjectMapper objectMapper;
    private final ReviewResultRepository reviewResultRepository;

    public ReviewResult parseAndPersist(String aiResponse, String type, PullRequest pr) {
        ReviewResult.ReviewType reviewType = ReviewResult.ReviewType.valueOf(type.toUpperCase());
        ReviewResult result = ReviewResult.builder()
                .pullRequest(pr)
                .reviewType(reviewType)
                .summary("Analysis completed")
                .overallScore(70)
                .severity(ReviewResult.ReviewSeverity.MEDIUM)
                .comments(new ArrayList<>())
                .build();

        try {
            // Extract JSON from AI response
            String json = extractJson(aiResponse);
            Map<String, Object> parsed = objectMapper.readValue(json, new TypeReference<>() {});

            result.setSummary((String) parsed.getOrDefault("summary", aiResponse));
            result.setOverallScore(parseScore(parsed.get("overallScore")));
            result.setSeverity(parseSeverity((String) parsed.get("severity")));

            List<ReviewComment> comments = parseComments(parsed, type, result);
            result.setComments(comments);

        } catch (Exception e) {
            log.warn("Failed to parse AI JSON response, using raw text. Error: {}", e.getMessage());
            result.setSummary(aiResponse.length() > 1000 ? aiResponse.substring(0, 1000) : aiResponse);
        }

        return reviewResultRepository.save(result);
    }

    private String extractJson(String response) {
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return response.substring(start, end + 1);
        }
        return "{}";
    }

    private Integer parseScore(Object score) {
        if (score instanceof Number) return ((Number) score).intValue();
        if (score instanceof String s) {
            try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 70; }
        }
        return 70;
    }

    private ReviewResult.ReviewSeverity parseSeverity(String severity) {
        if (severity == null) return ReviewResult.ReviewSeverity.MEDIUM;
        try { return ReviewResult.ReviewSeverity.valueOf(severity.toUpperCase()); }
        catch (IllegalArgumentException e) { return ReviewResult.ReviewSeverity.MEDIUM; }
    }

    private List<ReviewComment> parseComments(Map<String, Object> parsed, String type, ReviewResult result) {
        List<ReviewComment> comments = new ArrayList<>();
        String issueKey = switch (type.toUpperCase()) {
            case "SECURITY" -> "vulnerabilities";
            case "OPTIMIZATION" -> "optimizations";
            case "ARCHITECTURE" -> "suggestions";
            default -> "issues";
        };

        Object issues = parsed.get(issueKey);
        if (!(issues instanceof List<?> issueList)) return comments;

        for (Object item : issueList) {
            if (!(item instanceof Map<?, ?> issue)) continue;
            try {
                ReviewComment comment = ReviewComment.builder()
                        .reviewResult(result)
                        .filePath(issue.get("lineNumber") instanceof String s ? s : "unknown")
                        .lineNumber(issue.get("lineNumber") instanceof Number n ? n.intValue() : null)
                        .comment(issue.get("description") instanceof String desc ? desc :
                                issue.get("description") instanceof String concern ? concern : "Issue detected")
//                        .comment((String) issue.getOrDefault("description",
//                                issue.getOrDefault("concern", "Issue detected")))
                        .severity(parseSeverity((String) issue.get("severity")))

                        .suggestion(issue.get("suggestion") instanceof String suggestion ? suggestion :
                                issue.get("remediation") instanceof String remediation ? remediation :
                                issue.get("suggestedApproach") instanceof String suggestedApproach ? suggestedApproach : "")
//                        .suggestion((String) issue.getOrDefault("suggestion",
//                                issue.getOrDefault("remediation",
//                                        issue.getOrDefault("suggestedApproach", ""))))

                        .category(issue.get("category") instanceof String category ? category : type)
//                        .category((String) issue.getOrDefault("category", type))
                        .build();
                comments.add(comment);
            } catch (Exception e) {
                log.warn("Failed to parse comment item: {}", e.getMessage());
            }
        }
        return comments;
    }
}
