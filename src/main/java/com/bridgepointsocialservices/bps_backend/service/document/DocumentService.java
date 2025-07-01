package com.bridgepointsocialservices.bps_backend.service.document;

import com.bridgepointsocialservices.bps_backend.domain.document.DocumentAssignment;
import com.bridgepointsocialservices.bps_backend.domain.document.HistoricalDocument;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.document.DocumentAssignmentDto;
import com.bridgepointsocialservices.bps_backend.dto.document.DocumentDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.DocumentAssignmentRepository;
import com.bridgepointsocialservices.bps_backend.repository.HistoricalDocumentRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final HistoricalDocumentRepository documentRepository;
    private final DocumentAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;    public List<DocumentDto> listAvailableDocuments(Integer difficultyLevel, String sourceType, List<String> tags) {
        boolean tagsIsNull = tags == null || tags.isEmpty();
        List<HistoricalDocument> documents = documentRepository.findAvailableDocuments(difficultyLevel, sourceType, tags, tagsIsNull);
        return documents.stream()
                .map(this::mapToDocumentDto)
                .collect(Collectors.toList());
    }
    
    public DocumentDto getNextAvailableDocument(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                
        // Check if the user already has active assignments
        List<DocumentAssignment> activeAssignments = assignmentRepository.findByUserAndIsActiveTrue(user);
        if (!activeAssignments.isEmpty()) {
            // Return the first active assignment
            return mapToDocumentDto(activeAssignments.get(0).getDocument());
        }
        
        // Find an unassigned document
        List<HistoricalDocument> unassignedDocuments = documentRepository.findUnassignedDocuments(userId);
        if (unassignedDocuments.isEmpty()) {
            return null; // No available documents
        }
        
        // Get the highest priority document
        HistoricalDocument nextDocument = unassignedDocuments.get(0);
        
        // Assign the document to the user
        assignDocument(nextDocument.getId(), userId);
        
        return mapToDocumentDto(nextDocument);
    }
    
    @Transactional
    public UUID assignDocument(UUID documentId, UUID userId) {
        HistoricalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
                
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                
        // Check if the document is already assigned to the user
        Optional<DocumentAssignment> existingAssignment = assignmentRepository.findByDocumentAndUserAndIsActiveTrue(document, user);
        if (existingAssignment.isPresent()) {
            return existingAssignment.get().getId();
        }
        
        // Create new assignment
        DocumentAssignment assignment = DocumentAssignment.builder()
                .document(document)
                .user(user)
                .assignedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(7)) // Default 7-day assignment
                .isActive(true)
                .build();
        
        DocumentAssignment savedAssignment = assignmentRepository.save(assignment);
        return savedAssignment.getId();
    }
    
    @Transactional
    public void releaseDocument(UUID documentId, UUID userId) {
        assignmentRepository.deactivateAssignment(userId, documentId);
    }
    
    @Scheduled(cron = "0 0 * * * *") // Run every hour
    @Transactional
    public void releaseExpiredAssignments() {
        LocalDateTime expirationThreshold = LocalDateTime.now().minusDays(7);
        assignmentRepository.releaseExpiredAssignments(expirationThreshold);
    }
    
    public List<DocumentAssignmentDto> getUserAssignments(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                
        List<DocumentAssignment> assignments = assignmentRepository.findByUserAndIsActiveTrue(user);
        return assignments.stream()
                .map(this::mapToAssignmentDto)
                .collect(Collectors.toList());
    }
    
    public void updateDocumentCompletion(UUID documentId, Integer completionPercentage) {
        HistoricalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
                
        document.setCompletionPercentage(completionPercentage);
        documentRepository.save(document);
    }
    
    private DocumentDto mapToDocumentDto(HistoricalDocument document) {
        return DocumentDto.builder()
                .id(document.getId())
                .title(document.getTitle())
                .content(document.getContent())
                .fileType(document.getFileType())
                .fileUrl(document.getFileUrl())
                .difficultyLevel(document.getDifficultyLevel())
                .completionPercentage(document.getCompletionPercentage())
                .sourceType(document.getSourceType())
                .tags(document.getTags())
                .priority(document.getPriority())
                .build();
    }
    
    private DocumentAssignmentDto mapToAssignmentDto(DocumentAssignment assignment) {
        return DocumentAssignmentDto.builder()
                .id(assignment.getId())
                .documentId(assignment.getDocument().getId())
                .userId(assignment.getUser().getId())
                .documentTitle(assignment.getDocument().getTitle())
                .isActive(assignment.getIsActive())
                .build();
    }
}
