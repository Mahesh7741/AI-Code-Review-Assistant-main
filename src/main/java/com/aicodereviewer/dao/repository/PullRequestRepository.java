package com.aicodereviewer.dao.repository;

import com.aicodereviewer.dao.entity.PullRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PullRequestRepository extends JpaRepository<PullRequest, Long> {

    Optional<PullRequest> findByGithubPrIdAndRepositoryOwnerAndRepositoryName(
            Long githubPrId, String owner, String repo);

    Page<PullRequest> findByRepositoryOwnerAndRepositoryName(
            String owner, String repo, Pageable pageable);

    Page<PullRequest> findByStatus(PullRequest.PullRequestStatus status, Pageable pageable);

    @Query("SELECT pr FROM PullRequest pr WHERE pr.author = :author ORDER BY pr.createdAt DESC")
    Page<PullRequest> findByAuthor(@Param("author") String author, Pageable pageable);

    boolean existsByGithubPrIdAndRepositoryOwnerAndRepositoryName(
            Long githubPrId, String owner, String repo);
}
