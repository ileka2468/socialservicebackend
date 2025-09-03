package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.document.DocumentAssignmentDto;
import com.bridgepointsocialservices.bps_backend.dto.document.DocumentDto;
import com.bridgepointsocialservices.bps_backend.service.document.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    // GET /api/documents - Get all documents
    @GetMapping
    public ResponseEntity<List<DocumentDto>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    // GET /api/documents/{id} - Get a specific document
    @GetMapping("/{id}")
    public ResponseEntity<DocumentDto> getDocumentById(@PathVariable UUID id) {
        DocumentDto document = documentService.getDocumentById(id);
        return ResponseEntity.ok(document);
    }

    // POST /api/documents - Create a document (admin only)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DocumentDto> createDocument(@RequestBody DocumentDto documentDto) {
        DocumentDto createdDocument = documentService.createDocument(documentDto);
        return ResponseEntity.ok(createdDocument);
    }

    // PUT /api/documents/{id} - Update a document (admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DocumentDto> updateDocument(
            @PathVariable UUID id,
            @RequestBody DocumentDto documentDto
    ) {
        DocumentDto updatedDocument = documentService.updateDocument(id, documentDto);
        return ResponseEntity.ok(updatedDocument);
    }

    // DELETE /api/documents/{id} - Delete a document (admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/documents/{id}/assign - Assign document to user
    @PostMapping("/{id}/assign")
    public ResponseEntity<DocumentAssignmentDto> assignDocumentToUser(
            @PathVariable UUID id,
            @RequestBody Map<String, UUID> request
    ) {
        UUID userId = request.get("userId");
        DocumentAssignmentDto assignment = documentService.assignDocumentToUser(id, userId);
        return ResponseEntity.ok(assignment);
    }

    // GET /api/documents/next - Get next available document for user
    @GetMapping("/next")
    public ResponseEntity<DocumentDto> getNextAvailableDocument(Authentication authentication) {
        DocumentDto document = documentService.getNextAvailableDocumentForUser(authentication);
        if (document == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(document);
    }

    // GET /api/documents/available - List all available documents
    @GetMapping("/available")
    public ResponseEntity<List<DocumentDto>> getAvailableDocuments(
            @RequestParam(required = false) Integer difficultyLevel,
            @RequestParam(required = false) String sourceType,
            @RequestParam(required = false) List<String> tags
    ) {
        return ResponseEntity.ok(documentService.listAvailableDocuments(difficultyLevel, sourceType, tags));
    }

    // PUT /api/documents/{id}/completion - Update document completion percentage (admin only)
    @PutMapping("/{id}/completion")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DocumentDto> updateDocumentCompletion(
            @PathVariable UUID id,
            @RequestBody Map<String, Integer> request,
            Authentication authentication
    ) {
        Integer percentage = request.get("percentage");
        DocumentDto updatedDocument = documentService.updateDocumentCompletion(id, percentage, authentication);
        return ResponseEntity.ok(updatedDocument);
    } 
}
