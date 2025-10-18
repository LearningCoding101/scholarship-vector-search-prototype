package com.scholarix.vectorsearch.controller;

import com.scholarix.vectorsearch.model.*;
import com.scholarix.vectorsearch.service.VectorSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Vector Search", description = "APIs for semantic search using vector embeddings")
public class SearchController {

    private final VectorSearchService vectorSearchService;

    @PostMapping("/scholarships-for-user")
    @Operation(summary = "Find scholarships for a user profile", 
               description = "Search for scholarships that match a user's profile using semantic similarity")
    public ResponseEntity<SearchResponse<ScholarshipDocument>> searchScholarshipsForUser(
            @RequestBody UserProfileDocument userProfile,
            @Parameter(description = "Number of top results to return") @RequestParam(required = false) Integer topK,
            @Parameter(description = "Minimum similarity threshold (0-1)") @RequestParam(required = false) Double threshold) {
        
        log.info("Searching scholarships for user: userId={}", userProfile.getUserId());
        SearchResponse<ScholarshipDocument> response = vectorSearchService.searchScholarshipsForUser(
                userProfile, topK, threshold);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/users-for-scholarship")
    @Operation(summary = "Find users for a scholarship", 
               description = "Search for user profiles that match a scholarship using semantic similarity")
    public ResponseEntity<SearchResponse<UserProfileDocument>> searchUsersForScholarship(
            @RequestBody ScholarshipDocument scholarship,
            @Parameter(description = "Number of top results to return") @RequestParam(required = false) Integer topK,
            @Parameter(description = "Minimum similarity threshold (0-1)") @RequestParam(required = false) Double threshold) {
        
        log.info("Searching users for scholarship: scholarshipId={}", scholarship.getScholarshipId());
        SearchResponse<UserProfileDocument> response = vectorSearchService.searchUsersForScholarship(
                scholarship, topK, threshold);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/enhanced")
    @Operation(summary = "Enhanced scholarship search with AI insights", 
               description = "Search for scholarships and get AI-generated match explanations")
    public ResponseEntity<SearchResponse<ScholarshipDocument>> enhancedSearch(
            @RequestBody UserProfileDocument userProfile,
            @Parameter(description = "Number of top results to return") @RequestParam(required = false) Integer topK) {
        
        log.info("Enhanced search for user: userId={}", userProfile.getUserId());
        SearchResponse<ScholarshipDocument> response = vectorSearchService.enhancedSearchForUser(
                userProfile, topK);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/query")
    @Operation(summary = "Search scholarships by text query", 
               description = "Search for scholarships using a natural language query")
    public ResponseEntity<SearchResponse<ScholarshipDocument>> searchByQuery(
            @RequestBody Map<String, String> request,
            @Parameter(description = "Number of top results to return") @RequestParam(required = false) Integer topK,
            @Parameter(description = "Minimum similarity threshold (0-1)") @RequestParam(required = false) Double threshold) {
        
        String query = request.get("query");
        log.info("Searching scholarships by query: {}", query);
        SearchResponse<ScholarshipDocument> response = vectorSearchService.searchByQuery(
                query, topK, threshold);
        return ResponseEntity.ok(response);
    }
}
