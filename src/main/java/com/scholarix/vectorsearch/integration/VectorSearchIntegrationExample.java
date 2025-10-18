package com.scholarix.vectorsearch.integration;

import com.scholarix.vectorsearch.model.ScholarshipDocument;
import com.scholarix.vectorsearch.model.SearchResponse;
import com.scholarix.vectorsearch.model.UserProfileDocument;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Example integration code showing how to call the vector search service from the main backend.
 * 
 * This class demonstrates:
 * 1. Converting backend entities to vector search documents
 * 2. Making REST API calls to the vector search service
 * 3. Processing search results
 * 
 * Add this to your main backend project for integration.
 */
public class VectorSearchIntegrationExample {

    private static final String VECTOR_SEARCH_BASE_URL = "http://localhost:8089/api";
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Example 1: Ingest a user profile when created/updated in the main backend
     */
    public void ingestUserProfileWhenCreated(Long userId, String email, String fullName, 
                                              String school, String major, Double gpa, String degreeLevel) {
        
        // Convert your backend entity to VectorSearch document
        UserProfileDocument document = UserProfileDocument.builder()
                .userId(userId)
                .email(email)
                .fullName(fullName)
                .school(school)
                .major(major)
                .gpa(gpa)
                .degreeLevel(degreeLevel)
                .build();
        
        // Send to vector search service
        String url = VECTOR_SEARCH_BASE_URL + "/profiles/ingest";
        ResponseEntity<Map> response = restTemplate.postForEntity(url, document, Map.class);
        
        System.out.println("Profile ingested: " + response.getBody());
    }

    /**
     * Example 2: Find matching scholarships for a user
     */
    public List<ScholarshipDocument> findMatchingScholarships(UserProfileDocument userProfile, int topK) {
        
        String url = VECTOR_SEARCH_BASE_URL + "/search/scholarships-for-user?topK=" + topK;
        
        ResponseEntity<SearchResponse> response = restTemplate.postForEntity(
                url,
                userProfile,
                SearchResponse.class
        );
        
        SearchResponse<ScholarshipDocument> searchResponse = response.getBody();
        
        if (searchResponse != null && searchResponse.getResults() != null) {
            System.out.println("Found " + searchResponse.getTotalResults() + " matches in " + 
                             searchResponse.getSearchTimeMs() + "ms");
            
            // Extract just the scholarship documents
            return searchResponse.getResults().stream()
                    .map(result -> {
                        System.out.println("Match score: " + result.getSimilarityScore());
                        return (ScholarshipDocument) result.getDocument();
                    })
                    .toList();
        }
        
        return List.of();
    }

    /**
     * Example 3: Get AI-enhanced search results with match explanations
     */
    public SearchResponse<ScholarshipDocument> getEnhancedRecommendations(UserProfileDocument userProfile) {
        
        String url = VECTOR_SEARCH_BASE_URL + "/search/enhanced?topK=5";
        
        ResponseEntity<SearchResponse> response = restTemplate.postForEntity(
                url,
                userProfile,
                SearchResponse.class
        );
        
        SearchResponse<ScholarshipDocument> searchResponse = response.getBody();
        
        if (searchResponse != null) {
            System.out.println("AI Explanation: " + searchResponse.getEnhancedDescription());
            return searchResponse;
        }
        
        return null;
    }

    /**
     * Example 4: Batch sync profiles from main database
     * Call this from a scheduled job to keep vector store in sync
     */
    public void batchSyncProfiles(List<UserProfileDocument> profiles) {
        
        String url = VECTOR_SEARCH_BASE_URL + "/profiles/ingest/batch";
        
        ResponseEntity<Map> response = restTemplate.postForEntity(url, profiles, Map.class);
        
        System.out.println("Synced " + profiles.size() + " profiles: " + response.getBody());
    }

    /**
     * Example 5: Delete a profile when user is removed
     */
    public void deleteUserProfile(Long userId) {
        
        String url = VECTOR_SEARCH_BASE_URL + "/profiles/" + userId;
        
        restTemplate.delete(url);
        
        System.out.println("Deleted profile for user: " + userId);
    }

    /**
     * Example 6: Search by natural language query
     */
    public List<ScholarshipDocument> searchByQuery(String query, int topK) {
        
        String url = VECTOR_SEARCH_BASE_URL + "/search/query?topK=" + topK;
        
        Map<String, String> requestBody = Map.of("query", query);
        
        ResponseEntity<SearchResponse> response = restTemplate.postForEntity(
                url,
                requestBody,
                SearchResponse.class
        );
        
        SearchResponse<ScholarshipDocument> searchResponse = response.getBody();
        
        if (searchResponse != null && searchResponse.getResults() != null) {
            return searchResponse.getResults().stream()
                    .map(result -> (ScholarshipDocument) result.getDocument())
                    .toList();
        }
        
        return List.of();
    }

    /**
     * Example usage in a Spring Service
     */
    public static class ScholarshipRecommendationService {
        
        private final VectorSearchIntegrationExample vectorSearch;
        
        public ScholarshipRecommendationService() {
            this.vectorSearch = new VectorSearchIntegrationExample();
        }
        
        // When a user views their dashboard, show personalized recommendations
        public List<ScholarshipDocument> getUserRecommendations(Long userId) {
            // 1. Get user profile from your database
            // UserProfile profile = userRepository.findById(userId);
            
            // 2. Convert to vector search document
            UserProfileDocument document = convertToDocument(userId);
            
            // 3. Get recommendations
            return vectorSearch.findMatchingScholarships(document, 10);
        }
        
        // When a new scholarship is created, find potential applicants
        public void notifyPotentialApplicants(ScholarshipDocument scholarship) {
            String url = VECTOR_SEARCH_BASE_URL + "/search/users-for-scholarship?topK=50";
            RestTemplate restTemplate = new RestTemplate();
            
            ResponseEntity<SearchResponse> response = restTemplate.postForEntity(
                    url,
                    scholarship,
                    SearchResponse.class
            );
            
            SearchResponse<UserProfileDocument> searchResponse = response.getBody();
            
            if (searchResponse != null && searchResponse.getResults() != null) {
                // Send notifications to top matching users
                searchResponse.getResults().forEach(result -> {
                    UserProfileDocument user = (UserProfileDocument) result.getDocument();
                    System.out.println("Notify user " + user.getUserId() + 
                                     " about scholarship (match score: " + result.getSimilarityScore() + ")");
                    // sendNotification(user.getUserId(), scholarship);
                });
            }
        }
        
        private UserProfileDocument convertToDocument(Long userId) {
            // Convert your User and ApplicantProfile entities to UserProfileDocument
            return UserProfileDocument.builder()
                    .userId(userId)
                    // ... map other fields
                    .build();
        }
        
        private static final String VECTOR_SEARCH_BASE_URL = "http://localhost:8089/api";
    }
}
