package com.scholarix.vectorsearch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScholarshipDocument {
    
    private Long scholarshipId;
    private String title;
    private String description;
    private String organizationName;
    private String scholarshipType;
    private BigDecimal priceAward;
    private BigDecimal percentAward;
    private Integer totalSlots;
    private LocalDateTime deadline;
    private String status;
    
    private List<EligibilityCriteria> eligibilityCriteria;
    private List<String> requirements;
    private List<String> tags;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EligibilityCriteria {
        private String degreeLevel;
        private String industry;
        private String industryArea;
        private BigDecimal minGpa;
        private Integer gpaScale;
        private String additionalNotes;
    }
    
    public String toSearchableText() {
        StringBuilder text = new StringBuilder();
        
        if (title != null) text.append("Title: ").append(title).append(". ");
        if (description != null) text.append("Description: ").append(description).append(". ");
        if (organizationName != null) text.append("Organization: ").append(organizationName).append(". ");
        if (scholarshipType != null) text.append("Type: ").append(scholarshipType).append(". ");
        
        if (priceAward != null) {
            text.append("Award Amount: $").append(priceAward).append(". ");
        } else if (percentAward != null) {
            text.append("Award Coverage: ").append(percentAward).append("%. ");
        }
        
        if (eligibilityCriteria != null && !eligibilityCriteria.isEmpty()) {
            text.append("Eligibility: ");
            for (EligibilityCriteria criteria : eligibilityCriteria) {
                if (criteria.getDegreeLevel() != null) {
                    text.append("Degree Level ").append(criteria.getDegreeLevel()).append(", ");
                }
                if (criteria.getMinGpa() != null) {
                    text.append("Minimum GPA ").append(criteria.getMinGpa()).append(", ");
                }
                if (criteria.getIndustry() != null) {
                    text.append("Industry ").append(criteria.getIndustry()).append(", ");
                }
                if (criteria.getIndustryArea() != null) {
                    text.append("Field ").append(criteria.getIndustryArea()).append(", ");
                }
            }
            text.append(". ");
        }
        
        if (requirements != null && !requirements.isEmpty()) {
            text.append("Requirements: ").append(String.join(", ", requirements)).append(". ");
        }
        
        if (tags != null && !tags.isEmpty()) {
            text.append("Tags: ").append(String.join(", ", tags)).append(". ");
        }
        
        return text.toString().trim();
    }
}
