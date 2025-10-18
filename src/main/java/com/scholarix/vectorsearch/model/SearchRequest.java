package com.scholarix.vectorsearch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {
    
    private String query;
    private Integer topK;
    private Double similarityThreshold;
    private SearchFilter filter;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchFilter {
        private String degreeLevel;
        private Double minGpa;
        private List<String> industries;
        private String country;
    }
}
