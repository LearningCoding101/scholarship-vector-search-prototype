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
public class SearchResponse<T> {
    
    private List<SearchResult<T>> results;
    private Integer totalResults;
    private String enhancedDescription;
    private Long searchTimeMs;
}
