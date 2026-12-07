package com.aicodereviewer.dao.repository;

import com.aicodereviewer.dao.entity.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@org.springframework.stereotype.Repository
public interface RepositoryRepository extends JpaRepository<Repository, Long> {

    Optional<Repository> findByFullName(String fullName);

    Optional<Repository> findByOwnerAndName(String owner, String name);

    boolean existsByFullName(String fullName);
}
