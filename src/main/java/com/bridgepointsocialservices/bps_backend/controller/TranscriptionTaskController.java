package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import com.bridgepointsocialservices.bps_backend.dto.TranscriptionTaskDto;
import com.bridgepointsocialservices.bps_backend.service.TranscriptionTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/transcriptions")
@RequiredArgsConstructor
public class TranscriptionTaskController {
    
    private final TranscriptionTaskService transcriptionTaskService;
    
    @PostMapping
    public ResponseEntity<TranscriptionTaskDto> createTask(@RequestBody Map<String, Object> request, Authentication authentication) {
        UUID documentId = UUID.fromString((String) request.get("documentId"));
        String originalText = (String) request.get("originalText");
        String transcribedText = (String) request.get("transcribedText");
        Integer completionPercentage = request.containsKey("completionPercentage") ? 
                Integer.valueOf(request.get("completionPercentage").toString()) : 0;
        
        // Get userId from authenticated user
        UUID userId = UUID.fromString(authentication.getName());
        
        TranscriptionTaskDto createdTask = transcriptionTaskService.createTask(
                documentId, userId, originalText, transcribedText, completionPercentage);
        
        return ResponseEntity.ok(createdTask);
    }
    
    @GetMapping("/{taskId}")
    public ResponseEntity<TranscriptionTaskDto> getTaskById(@PathVariable UUID taskId) {
        TranscriptionTaskDto task = transcriptionTaskService.getTaskById(taskId);
        return ResponseEntity.ok(task);
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<TranscriptionTaskDto>> getUserTasks(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        List<TranscriptionTaskDto> tasks = transcriptionTaskService.getTasksByUserId(userId);
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<TranscriptionTaskDto>> getTasksByStatus(
            @PathVariable TranscriptionTask.Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<TranscriptionTaskDto> tasks = transcriptionTaskService.getTasksByStatus(status, PageRequest.of(page, size));
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/document/{documentId}/latest")
    public ResponseEntity<TranscriptionTaskDto> getLatestApprovedTaskForDocument(@PathVariable UUID documentId) {
        TranscriptionTaskDto task = transcriptionTaskService.getLatestApprovedTaskForDocument(documentId);
        return ResponseEntity.ok(task);
    }
    
    @PutMapping("/{taskId}")
    public ResponseEntity<TranscriptionTaskDto> updateTask(
            @PathVariable UUID taskId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        
        UUID userId = UUID.fromString(authentication.getName());
        
        // First get the task to verify the user owns it
        TranscriptionTaskDto existingTask = transcriptionTaskService.getTaskById(taskId);
        if (!existingTask.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        String transcribedText = (String) request.get("transcribedText");
        Integer completionPercentage = request.containsKey("completionPercentage") ? 
                Integer.valueOf(request.get("completionPercentage").toString()) : null;
        
        TranscriptionTaskDto updatedTask = transcriptionTaskService.updateTask(taskId, transcribedText, completionPercentage);
        return ResponseEntity.ok(updatedTask);
    }
    
    @PostMapping("/{taskId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TranscriptionTaskDto> reviewTask(
            @PathVariable UUID taskId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        
        UUID reviewerId = UUID.fromString(authentication.getName());
        boolean approved = (Boolean) request.get("approved");
        String reviewerNotes = (String) request.get("reviewerNotes");
        
        TranscriptionTaskDto reviewedTask = transcriptionTaskService.reviewTask(taskId, reviewerId, approved, reviewerNotes);
        return ResponseEntity.ok(reviewedTask);
    }
}
