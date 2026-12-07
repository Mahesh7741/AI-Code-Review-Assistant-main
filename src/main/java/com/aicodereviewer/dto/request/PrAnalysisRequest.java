package com.aicodereviewer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrAnalysisRequest {

    @NotBlank(message = "Repository owner is required")
    private String owner;

    @NotBlank(message = "Repository name is required")
    private String repo;

    @NotNull(message = "PR number is required")
    private Long prNumber;

    private List<String> analysisTypes; // CODE_SMELL, SECURITY, OPTIMIZATION, ARCHITECTURE
    private boolean includeArchitectureSuggestions;
    private boolean includeSonarQubeAnalysis;
}
