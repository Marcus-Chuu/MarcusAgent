package com.marcuschu.agent.rag;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class LoveAppDocumentLoader {
    private final ResourcePatternResolver resourcePatternResolver;

    /**
     * 构造函数
     * @param resourcePatternResolver
     */
    LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }


    /**
     * 加载所有 markdown 文件
     * @return List<Document>
     */
    public List<Document> loadMarkdowns() {
         List<Document> allDocuments = new ArrayList<>();
         try {
            Resource[] resources = resourcePatternResolver.getResources("classpath:document/*.md");
            for (Resource resource : resources) {
                String fileName = resource.getFilename();
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false)
                        .withIncludeBlockquote(false)
                        .withAdditionalMetadata("fileName", fileName)
                        .build();
                MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
                allDocuments.addAll(reader.get());
            }
         } catch (IOException e) {
             log.error("load markdowns error", e);
         }
         return allDocuments;
    }



    @Value("${github.token:}")
    private String githubToken;

    public List<Document> loadGitHubRepository() {
        GitHubRepositoryDocumentReader reader =
                new GitHubRepositoryDocumentReader(
                        "spring-projects",
                        "spring-ai",
                        "main",
                        githubToken,
                        path -> path.endsWith(".md")
                                || path.endsWith(".java")
                                || path.endsWith(".yml")
                                || path.endsWith(".yaml")
                );

        return reader.get();
    }

}
