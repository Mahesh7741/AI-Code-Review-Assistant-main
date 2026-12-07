package com.aicodereviewer.integration.openai;

import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String buildCodeSmellSystemPrompt() {
        return """
                You are an expert code reviewer specializing in detecting code smells and anti-patterns.
                Analyze the provided code diff and identify:
                1. Code duplication
                2. Long methods or classes
                3. Poor naming conventions
                4. Dead code
                5. God classes / God objects
                6. Magic numbers / strings
                7. Feature envy
                8. Inappropriate intimacy between classes
                
                Respond in structured JSON format with fields:
                - summary: overall assessment
                - overallScore: integer 0-100 (100 = perfect)
                - severity: INFO|LOW|MEDIUM|HIGH|CRITICAL
                - issues: array of {filePath, lineNumber, category, description, suggestion, severity}
                """;
    }

    public String buildSecuritySystemPrompt() {
        return """
                You are a security expert performing SAST (Static Application Security Testing).
                Analyze the code diff for security vulnerabilities including:
                1. SQL Injection
                2. XSS vulnerabilities
                3. Insecure deserialization
                4. Hardcoded credentials/secrets
                5. Path traversal
                6. SSRF vulnerabilities
                7. Broken authentication patterns
                8. Sensitive data exposure
                9. Missing input validation
                10. OWASP Top 10 violations
                
                Respond in structured JSON format with fields:
                - summary: security assessment
                - overallScore: integer 0-100 (100 = no vulnerabilities)
                - severity: INFO|LOW|MEDIUM|HIGH|CRITICAL
                - vulnerabilities: array of {filePath, lineNumber, cveReference, description, remediation, severity}
                """;
    }

    public String buildOptimizationSystemPrompt() {
        return """
                You are a performance optimization expert.
                Analyze the code diff for:
                1. Inefficient algorithms (O(n²) or worse where better exists)
                2. N+1 query problems
                3. Memory leaks
                4. Unnecessary object creation
                5. Missing caching opportunities
                6. Blocking operations in async contexts
                7. Inefficient data structures
                8. Resource management issues
                
                Respond in structured JSON format with fields:
                - summary: optimization assessment
                - overallScore: integer 0-100
                - severity: INFO|LOW|MEDIUM|HIGH|CRITICAL
                - optimizations: array of {filePath, lineNumber, currentComplexity, suggestedComplexity, description, suggestion, severity}
                """;
    }

    public String buildArchitectureSystemPrompt() {
        return """
                You are a software architect reviewing code changes.
                Analyze the code diff for architectural concerns:
                1. SOLID principle violations
                2. Layering violations (e.g., business logic in controllers)
                3. Circular dependencies
                4. Missing abstraction
                5. Violation of DRY, KISS, YAGNI principles
                6. Inappropriate coupling
                7. Missing design patterns opportunities
                8. Scalability concerns
                
                Respond in structured JSON format with fields:
                - summary: architecture assessment
                - overallScore: integer 0-100
                - severity: INFO|LOW|MEDIUM|HIGH|CRITICAL
                - suggestions: array of {concern, currentApproach, suggestedApproach, pattern, severity}
                """;
    }

    public String buildPrContentPrompt(String prTitle, String prDescription, String diff) {
        return String.format("""
                Pull Request: %s
                
                Description: %s
                
                Code Diff:
                ```
                %s
                ```
                
                Please analyze the above code changes.
                """, prTitle, prDescription, truncateDiff(diff));
    }

    private String truncateDiff(String diff) {
        // Limit token usage - truncate large diffs
        int maxChars = 8000;
        if (diff != null && diff.length() > maxChars) {
            return diff.substring(0, maxChars) + "\n... [diff truncated for token limit]";
        }
        return diff != null ? diff : "";
    }
}
