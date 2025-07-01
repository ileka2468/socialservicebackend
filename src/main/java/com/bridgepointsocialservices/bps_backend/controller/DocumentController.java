package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.document.DocumentAssignmentDto;
import com.bridgepointsocialservices.bps_backend.dto.document.DocumentDto;
import com.bridgepointsocialservices.bps_backend.service.document.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping("/available")
    public ResponseEntity<List<DocumentDto>> listAvailableDocuments(
            @RequestParam(required = false) Integer difficultyLevel,
            @RequestParam(required = false) String sourceType,
            @RequestParam(required = false) List<String> tags
    ) {
        return ResponseEntity.ok(documentService.listAvailableDocuments(difficultyLevel, sourceType, tags));
    }

    @GetMapping("/next-available")
    public ResponseEntity<DocumentDto> getNextAvailableDocument(@RequestParam UUID userId) {
        DocumentDto document = documentService.getNextAvailableDocument(userId);
        if (document == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(document);
    }

    @PostMapping("/assign")
    public ResponseEntity<UUID> assignDocument(@RequestParam UUID documentId, @RequestParam UUID userId) {
        UUID assignmentId = documentService.assignDocument(documentId, userId);
        return ResponseEntity.ok(assignmentId);
    }

    @PostMapping("/release")
    public ResponseEntity<Void> releaseDocument(@RequestParam UUID documentId, @RequestParam UUID userId) {
        documentService.releaseDocument(documentId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/assignments")
    public ResponseEntity<List<DocumentAssignmentDto>> getUserAssignments(@RequestParam UUID userId) {
        return ResponseEntity.ok(documentService.getUserAssignments(userId));
    }

    @PostMapping("/{documentId}/update-completion")
    public ResponseEntity<Void> updateDocumentCompletion(
            @PathVariable UUID documentId,
            @RequestParam Integer completionPercentage
    ) {
        documentService.updateDocumentCompletion(documentId, completionPercentage);
        return ResponseEntity.ok().build();
    }
}
