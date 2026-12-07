package com.aicodereviewer.dao.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "review_comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_result_id", nullable = false)
    private ReviewResult reviewResult;

    @Column(nullable = false)
    private String filePath;

    private Integer lineNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewResult.ReviewSeverity severity;

    @Column(columnDefinition = "TEXT")
    private String suggestion;

    @Column(nullable = false)
    private String category;
}
