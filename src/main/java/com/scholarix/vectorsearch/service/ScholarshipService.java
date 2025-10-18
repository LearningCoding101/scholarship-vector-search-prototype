package com.scholarix.vectorsearch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarix.vectorsearch.model.ScholarshipDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScholarshipService {

    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;

    public void ingestScholarship(ScholarshipDocument scholarship) {
        log.info("Ingesting scholarship: scholarshipId={}", scholarship.getScholarshipId());
        
        String searchableText = scholarship.toSearchableText();
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("type", "scholarship");
        metadata.put("scholarshipId", scholarship.getScholarshipId());
        metadata.put("title", scholarship.getTitle());
        metadata.put("organizationName", scholarship.getOrganizationName());
        metadata.put("scholarshipType", scholarship.getScholarshipType());
        metadata.put("status", scholarship.getStatus());
        
        if (scholarship.getDeadline() != null) {
            metadata.put("deadline", scholarship.getDeadline().toString());
        }
        
        try {
            metadata.put("scholarshipJson", objectMapper.writeValueAsString(scholarship));
        } catch (Exception e) {
            log.error("Error serializing scholarship", e);
        }
        
        Document document = new Document(searchableText, metadata);
        vectorStore.add(List.of(document));
        
        log.info("Successfully ingested scholarship: scholarshipId={}", scholarship.getScholarshipId());
    }

    public void ingestScholarships(List<ScholarshipDocument> scholarships) {
        log.info("Ingesting {} scholarships", scholarships.size());
        scholarships.forEach(this::ingestScholarship);
    }

    public void deleteScholarship(Long scholarshipId) {
        log.info("Deleting scholarship: scholarshipId={}", scholarshipId);
        vectorStore.delete(List.of(String.valueOf(scholarshipId)));
    }
}
