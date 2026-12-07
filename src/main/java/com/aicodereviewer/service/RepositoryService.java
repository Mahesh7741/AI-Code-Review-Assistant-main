package com.aicodereviewer.service;

import com.aicodereviewer.dao.entity.Repository;
import com.aicodereviewer.dao.repository.RepositoryRepository;
import com.aicodereviewer.dto.request.RegisterRepositoryRequest;
import com.aicodereviewer.exception.DuplicateResourceException;
import com.aicodereviewer.exception.ResourceNotFoundException;
import com.aicodereviewer.integration.github.GitHubApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class RepositoryService {

    private final RepositoryRepository repositoryRepository;
    private final GitHubApiClient gitHubApiClient;

    @Value("${github.webhook.secret}")
    private String webhookSecret;

    @Transactional
    public Repository registerRepository(RegisterRepositoryRequest request) {
        String fullName = request.getOwner() + "/" + request.getRepo();
        if (repositoryRepository.existsByFullName(fullName)) {
            throw new DuplicateResourceException("Repository already registered: " + fullName);
        }

        log.info("Registering repository: {}", fullName);

        // Register webhook with GitHub
        String webhookUrl = "https://your-app-domain.com/api/webhooks/github";
        Map<String, Object> webhookData = gitHubApiClient.createWebhook(
                request.getOwner(), request.getRepo(), webhookUrl, webhookSecret);

        Long webhookId = webhookData.get("id") instanceof Number
                ? ((Number) webhookData.get("id")).longValue() : null;

        Repository repo = Repository.builder()
                .owner(request.getOwner())
                .name(request.getRepo())
                .fullName(fullName)
                .webhookRegistered(true)
                .webhookId(webhookId)
                .build();

        return repositoryRepository.save(repo);
    }

    @Transactional(readOnly = true)
    public List<Repository> getAllRepositories() {
        return repositoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Repository getRepository(Long id) {
        return repositoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repository", id));
    }

    @Transactional
    public void deleteRepository(Long id) {
        Repository repo = getRepository(id);
        repositoryRepository.delete(repo);
        log.info("Deleted repository: {}", repo.getFullName());
    }
}
