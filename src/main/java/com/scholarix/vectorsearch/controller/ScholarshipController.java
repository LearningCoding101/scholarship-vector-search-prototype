package com.scholarix.vectorsearch.controller;

import com.scholarix.vectorsearch.model.ScholarshipDocument;
import com.scholarix.vectorsearch.service.ScholarshipService;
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
@RequestMapping("/api/scholarships")
@RequiredArgsConstructor
@Tag(name = "Scholarship Management", description = "APIs for ingesting and managing scholarships")
public class ScholarshipController {

    private final ScholarshipService scholarshipService;

    @PostMapping("/ingest")
    @Operation(summary = "Ingest a single scholarship", description = "Add or update a scholarship in the vector store")
    public ResponseEntity<Map<String, String>> ingestScholarship(@RequestBody ScholarshipDocument scholarship) {
        log.info("Received request to ingest scholarship: scholarshipId={}", scholarship.getScholarshipId());
        scholarshipService.ingestScholarship(scholarship);
        return ResponseEntity.ok(Map.of(
                "message", "Scholarship ingested successfully",
                "scholarshipId", String.valueOf(scholarship.getScholarshipId())
        ));
    }

    @PostMapping("/ingest/batch")
    @Operation(summary = "Ingest multiple scholarships", description = "Add or update multiple scholarships in batch")
    public ResponseEntity<Map<String, Object>> ingestScholarships(@RequestBody List<ScholarshipDocument> scholarships) {
        log.info("Received request to ingest {} scholarships", scholarships.size());
        scholarshipService.ingestScholarships(scholarships);
        return ResponseEntity.ok(Map.of(
                "message", "Scholarships ingested successfully",
                "count", scholarships.size()
        ));
    }

    @DeleteMapping("/{scholarshipId}")
    @Operation(summary = "Delete a scholarship", description = "Remove a scholarship from the vector store")
    public ResponseEntity<Map<String, String>> deleteScholarship(@PathVariable Long scholarshipId) {
        log.info("Received request to delete scholarship: scholarshipId={}", scholarshipId);
        scholarshipService.deleteScholarship(scholarshipId);
        return ResponseEntity.ok(Map.of(
                "message", "Scholarship deleted successfully",
                "scholarshipId", String.valueOf(scholarshipId)
        ));
    }
}
