package com.scholarix.vectorsearch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarix.vectorsearch.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VectorSearchService {

    private final VectorStore vectorStore;
    private final ChatClient.Builder chatClientBuilder;
    private final ObjectMapper objectMapper;

    public VectorSearchService(VectorStore vectorStore, 
                              @Autowired(required = false) ChatClient.Builder chatClientBuilder,
                              ObjectMapper objectMapper) {
        this.vectorStore = vectorStore;
        this.chatClientBuilder = chatClientBuilder;
        this.objectMapper = objectMapper;
    }

    @Value("${vector-search.default-top-k:5}")
    private int defaultTopK;

    @Value("${vector-search.similarity-threshold:0.7}")
    private double similarityThreshold;

    public SearchResponse<ScholarshipDocument> searchScholarshipsForUser(
            UserProfileDocument userProfile,
            Integer topK,
            Double threshold) {
        
        long startTime = System.currentTimeMillis();
        log.info("Searching scholarships for user: userId={}", userProfile.getUserId());
        
        String query = userProfile.toSearchableText();
        int k = topK != null ? topK : defaultTopK;
        double minScore = threshold != null ? threshold : similarityThreshold;
        
        log.info("Search query: '{}', topK: {}, threshold: {}", query, k, minScore);
        
        var searchRequest = SearchRequest.query(query)
                .withTopK(k)
                .withFilterExpression("type == 'scholarship'");
        if (minScore > 0) {
            searchRequest = searchRequest.withSimilarityThreshold(minScore);
        }
        
        var documents = vectorStore.similaritySearch(searchRequest);
        
        log.info("Vector store returned {} documents", documents.size());
        
        List<com.scholarix.vectorsearch.model.SearchResult<ScholarshipDocument>> results = new ArrayList<>();
        
        for (var doc : documents) {
            String type = (String) doc.getMetadata().get("type");
            log.info("Processing document with type: {}, metadata keys: {}", type, doc.getMetadata().keySet());
            if ("scholarship".equals(type)) {
                try {
                    String json = (String) doc.getMetadata().get("scholarshipJson");
                    ScholarshipDocument scholarship = objectMapper.readValue(json, ScholarshipDocument.class);
                    
                    Object distanceObj = doc.getMetadata().get("distance");
                    double score = distanceObj instanceof Number ? ((Number) distanceObj).doubleValue() : 0.0;
                    
                    double similarity = 1.0 - score;
                    
                    results.add(new com.scholarix.vectorsearch.model.SearchResult<>(scholarship, similarity));
                } catch (Exception e) {
                    log.error("Error deserializing scholarship", e);
                }
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        return SearchResponse.<ScholarshipDocument>builder()
                .results(results)
                .totalResults(results.size())
                .searchTimeMs(endTime - startTime)
                .build();
    }

    public SearchResponse<UserProfileDocument> searchUsersForScholarship(
            ScholarshipDocument scholarship,
            Integer topK,
            Double threshold) {
        
        long startTime = System.currentTimeMillis();
        log.info("Searching users for scholarship: scholarshipId={}", scholarship.getScholarshipId());
        
        String query = scholarship.toSearchableText();
        int k = topK != null ? topK : defaultTopK;
        double minScore = threshold != null ? threshold : similarityThreshold;
        
        var searchRequest = SearchRequest.query(query)
                .withTopK(k)
                .withFilterExpression("type == 'user_profile'");
        if (minScore > 0) {
            searchRequest = searchRequest.withSimilarityThreshold(minScore);
        }
        
        var documents = vectorStore.similaritySearch(searchRequest);
        
        List<com.scholarix.vectorsearch.model.SearchResult<UserProfileDocument>> results = new ArrayList<>();
        
        for (var doc : documents) {
            String type = (String) doc.getMetadata().get("type");
            if ("user_profile".equals(type)) {
                try {
                    String json = (String) doc.getMetadata().get("profileJson");
                    UserProfileDocument profile = objectMapper.readValue(json, UserProfileDocument.class);
                    
                    Object distanceObj = doc.getMetadata().get("distance");
                    double score = distanceObj instanceof Number ? ((Number) distanceObj).doubleValue() : 0.0;
                    
                    double similarity = 1.0 - score;
                    
                    results.add(new com.scholarix.vectorsearch.model.SearchResult<>(profile, similarity));
                } catch (Exception e) {
                    log.error("Error deserializing user profile", e);
                }
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        return SearchResponse.<UserProfileDocument>builder()
                .results(results)
                .totalResults(results.size())
                .searchTimeMs(endTime - startTime)
                .build();
    }

    public SearchResponse<ScholarshipDocument> enhancedSearchForUser(
            UserProfileDocument userProfile,
            Integer topK) {
        
        SearchResponse<ScholarshipDocument> basicSearch = searchScholarshipsForUser(
                userProfile, topK, null);
        
        if (basicSearch.getResults().isEmpty()) {
            return basicSearch;
        }
        
        // Check if chat client is available
        if (chatClientBuilder == null) {
            log.warn("ChatClient not available. Returning basic search results without AI enhancement.");
            basicSearch.setEnhancedDescription("AI enhancement unavailable. Chat model not configured.");
            return basicSearch;
        }
        
        try {
            String context = basicSearch.getResults().stream()
                    .map(result -> result.getDocument().toSearchableText())
                    .collect(Collectors.joining("\n"));
            
            String userQuery = String.format(
                    "Based on this student profile: %s\nProvide a brief summary of why these scholarships match.",
                    userProfile.toSearchableText()
            );
            
            ChatClient chatClient = chatClientBuilder.build();
            
            String enhancedDescription = chatClient.prompt()
                    .system(context)
                    .user(userQuery)
                    .call()
                    .content();
            
            basicSearch.setEnhancedDescription(enhancedDescription);
        } catch (Exception e) {
            log.error("Error generating enhanced description", e);
            basicSearch.setEnhancedDescription("Error generating AI insights: " + e.getMessage());
        }
        
        return basicSearch;
    }

    public SearchResponse<ScholarshipDocument> searchByQuery(String queryText, Integer topK, Double threshold) {
        long startTime = System.currentTimeMillis();
        log.info("Searching scholarships by query: {}", queryText);
        
        int k = topK != null ? topK : defaultTopK;
        double minScore = threshold != null ? threshold : similarityThreshold;
        
        var searchRequest = SearchRequest.query(queryText)
                .withTopK(k)
                .withFilterExpression("type == 'scholarship'");
        if (minScore > 0) {
            searchRequest = searchRequest.withSimilarityThreshold(minScore);
        }
        
        var documents = vectorStore.similaritySearch(searchRequest);
        
        List<com.scholarix.vectorsearch.model.SearchResult<ScholarshipDocument>> results = new ArrayList<>();
        
        for (var doc : documents) {
            String type = (String) doc.getMetadata().get("type");
            if ("scholarship".equals(type)) {
                try {
                    String json = (String) doc.getMetadata().get("scholarshipJson");
                    ScholarshipDocument scholarship = objectMapper.readValue(json, ScholarshipDocument.class);
                    
                    Object distanceObj = doc.getMetadata().get("distance");
                    double score = distanceObj instanceof Number ? ((Number) distanceObj).doubleValue() : 0.0;
                    
                    double similarity = 1.0 - score;
                    
                    results.add(new com.scholarix.vectorsearch.model.SearchResult<>(scholarship, similarity));
                } catch (Exception e) {
                    log.error("Error deserializing scholarship", e);
                }
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        return SearchResponse.<ScholarshipDocument>builder()
                .results(results)
                .totalResults(results.size())
                .searchTimeMs(endTime - startTime)
                .build();
    }
}
