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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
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
    private final UserRepository userRepository;

    public List<DocumentDto> listAvailableDocuments(Integer difficultyLevel, String sourceType, List<String> tags) {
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
    
    public List<DocumentDto> getAllDocuments() {
        List<HistoricalDocument> documents = documentRepository.findAll();
        return documents.stream()
                .map(this::mapToDocumentDto)
                .collect(Collectors.toList());
    }

    public DocumentDto getDocumentById(UUID id) {
        HistoricalDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        return mapToDocumentDto(document);
    }

    @Transactional
    public DocumentDto createDocument(DocumentDto documentDto) {
        HistoricalDocument document = HistoricalDocument.builder()
                .title(documentDto.getTitle())
                .content(documentDto.getContent())
                .fileType(documentDto.getFileType())
                .fileUrl(documentDto.getFileUrl())
                .difficultyLevel(documentDto.getDifficultyLevel())
                .completionPercentage(0) // New documents start at 0%
                .sourceType(documentDto.getSourceType())
                .tags(documentDto.getTags())
                .priority(documentDto.getPriority() != null ? documentDto.getPriority() : 1)
                .build();

        HistoricalDocument savedDocument = documentRepository.save(document);
        return mapToDocumentDto(savedDocument);
    }

    @Transactional
    public DocumentDto updateDocument(UUID id, DocumentDto documentDto) {
        HistoricalDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        document.setTitle(documentDto.getTitle());
        document.setContent(documentDto.getContent());
        document.setFileType(documentDto.getFileType());
        document.setFileUrl(documentDto.getFileUrl());
        document.setDifficultyLevel(documentDto.getDifficultyLevel());
        document.setSourceType(documentDto.getSourceType());
        document.setTags(documentDto.getTags());
        if (documentDto.getPriority() != null) {
            document.setPriority(documentDto.getPriority());
        }

        HistoricalDocument updatedDocument = documentRepository.save(document);
        return mapToDocumentDto(updatedDocument);
    }

    @Transactional
    public void deleteDocument(UUID id) {
        HistoricalDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        // First deactivate any active assignments
        assignmentRepository.deactivateAssignmentsByDocumentId(id);
        
        // Then delete the document
        documentRepository.delete(document);
    }

    @Transactional
    public DocumentAssignmentDto assignDocumentToUser(UUID documentId, UUID userId) {
        UUID assignmentId = assignDocument(documentId, userId);
        DocumentAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        return mapToAssignmentDto(assignment);
    }

    public DocumentDto getNextAvailableDocumentForUser(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("User not found"));
        return getNextAvailableDocument(user.getId());
    }

    /**
     * Updates document completion percentage (Admin only).
     * 
     * Workflow:
     * 1. User completes transcription and submits work
     * 2. Submission goes to admin dashboard for review
     * 3. Admin reviews and assigns completion percentage (0-100%)
     * 4. If < 100%, document remains available for further transcription
     * 5. If = 100%, document is no longer available for assignment
     * 
     * @param id Document ID
     * @param percentage Completion percentage (0-100)
     * @param authentication Admin authentication
     * @return Updated document
     */
    @Transactional
    public DocumentDto updateDocumentCompletion(UUID id, Integer percentage, Authentication authentication) {
        HistoricalDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        // Only admins can update completion percentage
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Only administrators can update document completion percentage");
        }

        // Validate percentage range
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Completion percentage must be between 0 and 100");
        }

        document.setCompletionPercentage(percentage);
        
        // If document reaches 100% completion, it should no longer be available for assignment
        // If it's less than 100%, it remains available for further transcription work
        
        HistoricalDocument updatedDocument = documentRepository.save(document);
        return mapToDocumentDto(updatedDocument);
    }

    // Legacy method for backward compatibility
    public void updateDocumentCompletionLegacy(UUID documentId, Integer completionPercentage, Authentication authentication) {
        updateDocumentCompletion(documentId, completionPercentage, authentication);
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
