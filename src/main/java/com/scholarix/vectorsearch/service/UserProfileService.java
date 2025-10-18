package com.scholarix.vectorsearch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarix.vectorsearch.model.ScholarshipDocument;
import com.scholarix.vectorsearch.model.UserProfileDocument;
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
public class UserProfileService {

    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;

    public void ingestUserProfile(UserProfileDocument profile) {
        log.info("Ingesting user profile: userId={}", profile.getUserId());
        
        String searchableText = profile.toSearchableText();
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("type", "user_profile");
        metadata.put("userId", profile.getUserId());
        metadata.put("email", profile.getEmail());
        metadata.put("degreeLevel", profile.getDegreeLevel());
        metadata.put("gpa", profile.getGpa());
        metadata.put("country", profile.getCountry());
        
        try {
            metadata.put("profileJson", objectMapper.writeValueAsString(profile));
        } catch (Exception e) {
            log.error("Error serializing profile", e);
        }
        
        Document document = new Document(searchableText, metadata);
        vectorStore.add(List.of(document));
        
        log.info("Successfully ingested user profile: userId={}", profile.getUserId());
    }

    public void ingestUserProfiles(List<UserProfileDocument> profiles) {
        log.info("Ingesting {} user profiles", profiles.size());
        profiles.forEach(this::ingestUserProfile);
    }

    public void deleteUserProfile(Long userId) {
        log.info("Deleting user profile: userId={}", userId);
        vectorStore.delete(List.of(String.valueOf(userId)));
    }
}
