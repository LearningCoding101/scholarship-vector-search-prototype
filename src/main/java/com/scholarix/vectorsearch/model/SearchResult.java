package com.scholarix.vectorsearch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult<T> {
    
    private T document;
    private Double similarityScore;
    private String matchReason;
    
    public SearchResult(T document, Double similarityScore) {
        this.document = document;
        this.similarityScore = similarityScore;
    }
}
