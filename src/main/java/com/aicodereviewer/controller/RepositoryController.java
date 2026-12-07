package com.aicodereviewer.controller;

import com.aicodereviewer.dao.entity.Repository;
import com.aicodereviewer.dto.request.RegisterRepositoryRequest;
import com.aicodereviewer.dto.response.ApiResponse;
import com.aicodereviewer.service.RepositoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/repositories")
@RequiredArgsConstructor
@Tag(name = "Repository Management", description = "Register and manage repositories for auto-review")
public class RepositoryController {

    private final RepositoryService repositoryService;

    @PostMapping
    @Operation(summary = "Register a GitHub repository for automated PR review")
    public ResponseEntity<ApiResponse<Repository>> registerRepository(
            @Valid @RequestBody RegisterRepositoryRequest request) {
        Repository repo = repositoryService.registerRepository(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Repository registered successfully", repo));
    }

    @GetMapping
    @Operation(summary = "List all registered repositories")
    public ResponseEntity<ApiResponse<List<Repository>>> getAllRepositories() {
        return ResponseEntity.ok(ApiResponse.success(repositoryService.getAllRepositories()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a registered repository by ID")
    public ResponseEntity<ApiResponse<Repository>> getRepository(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(repositoryService.getRepository(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a registered repository")
    public ResponseEntity<ApiResponse<Void>> deleteRepository(@PathVariable Long id) {
        repositoryService.deleteRepository(id);
        return ResponseEntity.ok(ApiResponse.success("Repository removed", null));
    }
}
