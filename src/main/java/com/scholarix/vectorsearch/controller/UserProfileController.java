package com.scholarix.vectorsearch.controller;

import com.scholarix.vectorsearch.model.UserProfileDocument;
import com.scholarix.vectorsearch.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "User Profile Management", description = "APIs for ingesting and managing user profiles")
public class UserProfileController {

    private final UserProfileService userProfileService;

    @PostMapping("/ingest")
    @Operation(summary = "Ingest a single user profile", description = "Add or update a user profile in the vector store")
    public ResponseEntity<Map<String, String>> ingestProfile(@RequestBody UserProfileDocument profile) {
        log.info("Received request to ingest user profile: userId={}", profile.getUserId());
        userProfileService.ingestUserProfile(profile);
        return ResponseEntity.ok(Map.of(
                "message", "User profile ingested successfully",
                "userId", String.valueOf(profile.getUserId())
        ));
    }

    @PostMapping("/ingest/batch")
    @Operation(summary = "Ingest multiple user profiles", description = "Add or update multiple user profiles in batch")
    public ResponseEntity<Map<String, Object>> ingestProfiles(@RequestBody List<UserProfileDocument> profiles) {
        log.info("Received request to ingest {} user profiles", profiles.size());
        userProfileService.ingestUserProfiles(profiles);
        return ResponseEntity.ok(Map.of(
                "message", "User profiles ingested successfully",
                "count", profiles.size()
        ));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete a user profile", description = "Remove a user profile from the vector store")
    public ResponseEntity<Map<String, String>> deleteProfile(@PathVariable Long userId) {
        log.info("Received request to delete user profile: userId={}", userId);
        userProfileService.deleteUserProfile(userId);
        return ResponseEntity.ok(Map.of(
                "message", "User profile deleted successfully",
                "userId", String.valueOf(userId)
        ));
    }
}
