package com.aicodereviewer.dao.repository;

import com.aicodereviewer.dao.entity.ReviewResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewResultRepository extends JpaRepository<ReviewResult, Long> {

    List<ReviewResult> findByPullRequestId(Long pullRequestId);

    List<ReviewResult> findByPullRequestIdAndReviewType(
            Long pullRequestId, ReviewResult.ReviewType reviewType);

    @Query("SELECT r FROM ReviewResult r WHERE r.severity IN ('HIGH', 'CRITICAL') AND r.pullRequest.id = :prId")
    List<ReviewResult> findCriticalReviews(@Param("prId") Long prId);
}
