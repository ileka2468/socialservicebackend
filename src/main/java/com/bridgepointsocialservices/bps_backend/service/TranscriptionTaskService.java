package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import com.bridgepointsocialservices.bps_backend.domain.document.HistoricalDocument;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.TranscriptionTaskDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.HistoricalDocumentRepository;
import com.bridgepointsocialservices.bps_backend.repository.TranscriptionTaskRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TranscriptionTaskService {
    
    private final TranscriptionTaskRepository transcriptionTaskRepository;
    private final HistoricalDocumentRepository documentRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public TranscriptionTaskDto createTask(UUID documentId, UUID userId, String originalText, String transcribedText, Integer completionPercentage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        HistoricalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        
        TranscriptionTask task = TranscriptionTask.builder()
                .document(document)
                .user(user)
                .originalText(originalText)
                .transcribedText(transcribedText)
                .completionPercentage(completionPercentage)
                .status(TranscriptionTask.Status.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        TranscriptionTask savedTask = transcriptionTaskRepository.save(task);
        return mapToDto(savedTask);
    }
    
    @Transactional(readOnly = true)
    public TranscriptionTaskDto getTaskById(UUID taskId) {
        TranscriptionTask task = transcriptionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Transcription task not found"));
        
        return mapToDto(task);
    }
    
    @Transactional(readOnly = true)
    public List<TranscriptionTaskDto> getTasksByUserId(UUID userId) {
        List<TranscriptionTask> tasks = transcriptionTaskRepository.findByUserId(userId);
        return tasks.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<TranscriptionTaskDto> getTasksByStatus(TranscriptionTask.Status status, Pageable pageable) {
        Page<TranscriptionTask> tasks = transcriptionTaskRepository.findByStatus(status, pageable);
        return tasks.map(this::mapToDto);
    }
    
    @Transactional(readOnly = true)
    public TranscriptionTaskDto getLatestApprovedTaskForDocument(UUID documentId) {
        return transcriptionTaskRepository.findTopByDocumentIdOrderByApprovedAtDesc(documentId)
                .map(this::mapToDto)
                .orElseThrow(() -> new ResourceNotFoundException("No approved transcriptions found for this document"));
    }
    
    @Transactional
    public TranscriptionTaskDto updateTask(UUID taskId, String transcribedText, Integer completionPercentage) {
        TranscriptionTask task = transcriptionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Transcription task not found"));
        
        if (transcribedText != null) {
            task.setTranscribedText(transcribedText);
        }
        
        if (completionPercentage != null) {
            task.setCompletionPercentage(completionPercentage);
        }
        
        task.setUpdatedAt(LocalDateTime.now());
        
        TranscriptionTask updatedTask = transcriptionTaskRepository.save(task);
        return mapToDto(updatedTask);
    }
    
    @Transactional
    public TranscriptionTaskDto reviewTask(UUID taskId, UUID reviewerId, boolean approved, String reviewerNotes) {
        TranscriptionTask task = transcriptionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Transcription task not found"));
        
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found"));
        
        task.setReviewer(reviewer);
        task.setReviewerNotes(reviewerNotes);
        
        if (approved) {
            task.setStatus(TranscriptionTask.Status.APPROVED);
            task.setApprovedAt(LocalDateTime.now());
        } else {
            task.setStatus(TranscriptionTask.Status.REJECTED);
        }
        
        task.setUpdatedAt(LocalDateTime.now());
        
        TranscriptionTask reviewedTask = transcriptionTaskRepository.save(task);
        return mapToDto(reviewedTask);
    }
    
    private TranscriptionTaskDto mapToDto(TranscriptionTask task) {
        return TranscriptionTaskDto.builder()
                .id(task.getId())
                .documentId(task.getDocument().getId())
                .documentTitle(task.getDocument().getTitle())
                .userId(task.getUser().getId())                .username(task.getUser().getUsername())
                .originalText(task.getOriginalText())
                .transcribedText(task.getTranscribedText())
                .reviewerNotes(task.getReviewerNotes())
                .status(task.getStatus())
                .completionPercentage(task.getCompletionPercentage())
                .reviewerId(task.getReviewer() != null ? task.getReviewer().getId() : null)
                .reviewerName(task.getReviewer() != null ? task.getReviewer().getUsername() : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .approvedAt(task.getApprovedAt())
                .build();
    }
}
