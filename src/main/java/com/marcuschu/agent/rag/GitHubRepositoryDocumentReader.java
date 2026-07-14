package com.marcuschu.agent.rag;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;


import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Slf4j
public class GitHubRepositoryDocumentReader implements DocumentReader {

    private final RestClient restClient;

    private final String owner;

    private final String repository;

    private final String branch;

    private final Predicate<String> filter;

    public GitHubRepositoryDocumentReader(String owner, String repository, String branch, String token, Predicate<String> filter) {
        this.owner = owner;
        this.repository = repository;
        this.branch = branch;
        this.filter = filter;
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28");
        if (token != null && !token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        this.restClient = builder.build();
    }


    @Override
    public List<Document> get() {
        GitTreeResponse gitTreeResponse = restClient.get()
                .uri("/repos/{owner}/{repository}/git/trees/{branch}?recursive=1",
                        owner, repository, branch)
                .retrieve()
                .body(GitTreeResponse.class);
        if (gitTreeResponse == null || gitTreeResponse.tree == null) {
            return List.of();
        }
        List<Document> documents = new ArrayList<>();
        for (GitTreeItem gitTreeItem : gitTreeResponse.tree) {
            if (!"blob".equals(gitTreeItem.type)) {
                continue;
            }
            if (!filter.test(gitTreeItem.path)) {
                continue;
            }
            try {
                String content = downloadFile(gitTreeItem.path);
                if (content == null || content.isBlank()) {
                    continue;
                }
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("source", "github");
                metadata.put("owner", owner);
                metadata.put("repository", repository);
                metadata.put("branch", branch);
                metadata.put("path", gitTreeItem.path);
                metadata.put("url", "https://github.com/%s/%s/blob/%s/%s".formatted(owner, repository, branch, gitTreeItem.path));
                documents.add(new Document(content, metadata));
            } catch (Exception e) {
                log.error("Failed to read document from github: {}", gitTreeItem.path, e);
            }
        }
        return documents;
    }


    private String downloadFile(String path) {
        byte[] content = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repository}/contents/{path}")
                        .queryParam("ref", branch)
                        .build(owner, repository, path))
                .accept(MediaType.parseMediaType("application/vnd.github.raw+json"))
                .retrieve()
                .body(byte[].class);
        return content == null ? null : new String(content, StandardCharsets.UTF_8);
    }


    private record GitTreeResponse(String sha, boolean truncated, List<GitTreeItem> tree) { };

    private record GitTreeItem(String path, String mode, String type, String sha, Long size, String url) { }

}
