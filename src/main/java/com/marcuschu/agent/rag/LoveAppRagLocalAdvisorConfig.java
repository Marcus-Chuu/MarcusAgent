package com.marcuschu.agent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;

@Configuration
@Slf4j
public class LoveAppRagLocalAdvisorConfig {

    @Bean("localRagAdvisor")
    public Advisor loadLocalRagAdvisor(VectorStore vectorStore) {

        DocumentRetriever retriever =
                VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .similarityThreshold(0.7)
                        .topK(5)
                        .build();


        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retriever)
                .queryAugmenter(LoveAppContextualQueryAugmenterFactoty.createInstance())
                .build();
    }

}
