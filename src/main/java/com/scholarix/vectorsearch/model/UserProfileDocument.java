package com.scholarix.vectorsearch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDocument {
    
    private Long userId;
    private String email;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String city;
    private String country;
    
    private String school;
    private String major;
    private Double gpa;
    private String degreeLevel;
    private String incomeBand;
    private String portfolioUrl;
    
    private String additionalInfo;
    
    public String toSearchableText() {
        StringBuilder text = new StringBuilder();
        
        if (fullName != null) text.append("Name: ").append(fullName).append(". ");
        if (school != null) text.append("School: ").append(school).append(". ");
        if (major != null) text.append("Major: ").append(major).append(". ");
        if (gpa != null) text.append("GPA: ").append(gpa).append(". ");
        if (degreeLevel != null) text.append("Degree Level: ").append(degreeLevel).append(". ");
        if (incomeBand != null) text.append("Income Level: ").append(incomeBand).append(". ");
        if (city != null && country != null) text.append("Location: ").append(city).append(", ").append(country).append(". ");
        if (additionalInfo != null) text.append("Additional: ").append(additionalInfo).append(". ");
        
        return text.toString().trim();
    }
}
