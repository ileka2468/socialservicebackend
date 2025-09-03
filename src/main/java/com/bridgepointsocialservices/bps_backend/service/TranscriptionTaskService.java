package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import com.bridgepointsocialservices.bps_backend.domain.document.HistoricalDocument;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.AdminDashboardDto;
import com.bridgepointsocialservices.bps_backend.dto.TranscriptionHistoryDto;
import com.bridgepointsocialservices.bps_backend.dto.TranscriptionTaskDto;
import com.bridgepointsocialservices.bps_backend.dto.UserTranscriptionStatsDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.HistoricalDocumentRepository;
import com.bridgepointsocialservices.bps_backend.repository.TranscriptionTaskRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
    
    // Add authentication helper
    public UUID getUserIdFromAuthentication(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("User not found"))
                .getId();
    }
    
    // Start task tracking
    @Transactional
    public TranscriptionTaskDto startTask(UUID taskId, Authentication authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        TranscriptionTask task = transcriptionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        
        if (!task.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        
        task.setStatus(TranscriptionTask.Status.IN_PROGRESS);
        task.setStartedAt(LocalDateTime.now());
        
        TranscriptionTask savedTask = transcriptionTaskRepository.save(task);
        return mapToDto(savedTask);
    }

    // Submit task
    @Transactional
    public TranscriptionTaskDto submitTask(UUID taskId, Authentication authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        TranscriptionTask task = transcriptionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        
        if (!task.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        
        task.setStatus(TranscriptionTask.Status.COMPLETE);
        task.setSubmittedAt(LocalDateTime.now());
        
        TranscriptionTask savedTask = transcriptionTaskRepository.save(task);
        return mapToDto(savedTask);
    }

    // User analytics
    public TranscriptionHistoryDto getUserTranscriptionHistory(Authentication authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        List<TranscriptionTask> tasks = transcriptionTaskRepository.findByUserIdOrderBySubmittedAtDesc(userId);
        Long totalTime = transcriptionTaskRepository.calculateTotalTimeSpentByUser(userId);
        Double avgScore = transcriptionTaskRepository.getAverageQualityScoreByUser(userId);
        
        LocalDateTime firstTaskDate = null;
        LocalDateTime lastTaskDate = null;
        
        if (!tasks.isEmpty()) {
            firstTaskDate = tasks.get(tasks.size() - 1).getCreatedAt();
            lastTaskDate = tasks.get(0).getSubmittedAt();
        }
        
        return TranscriptionHistoryDto.builder()
                .tasks(tasks.stream().map(this::mapToDto).collect(Collectors.toList()))
                .totalTimeSpentMinutes(totalTime != null ? totalTime : 0L)
                .averageQualityScore(avgScore != null ? avgScore : 0.0)
                .totalCompletedTasks(transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.COMPLETE))
                .totalApprovedTasks(transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.APPROVED))
                .firstTaskDate(firstTaskDate)
                .lastTaskDate(lastTaskDate)
                .build();
    }

    // User statistics
    public UserTranscriptionStatsDto getUserStats(Authentication authentication) {
        UUID userId = getUserIdFromAuthentication(authentication);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Integer totalTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, null);
        Integer approvedTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.APPROVED);
        Integer rejectedTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.REJECTED);
        Integer inProgressTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.IN_PROGRESS);
        Long totalTime = transcriptionTaskRepository.calculateTotalTimeSpentByUser(userId);
        Double avgScore = transcriptionTaskRepository.getAverageQualityScoreByUser(userId);
        
        Long avgTimePerTask = 0L;
        if (totalTasks > 0 && totalTime != null) {
            avgTimePerTask = totalTime / totalTasks;
        }
        
        Double completionRate = 0.0;
        if (totalTasks > 0) {
            completionRate = (double) approvedTasks / totalTasks;
        }
        
        // Get last activity
        List<TranscriptionTask> recentTasks = transcriptionTaskRepository.findByUserIdOrderBySubmittedAtDesc(userId);
        LocalDateTime lastActivity = recentTasks.isEmpty() ? null : recentTasks.get(0).getUpdatedAt();
        
        return UserTranscriptionStatsDto.builder()
                .userId(userId)
                .userEmail(user.getEmail())
                .totalTasks(totalTasks)
                .approvedTasks(approvedTasks)
                .rejectedTasks(rejectedTasks)
                .inProgressTasks(inProgressTasks)
                .totalTimeSpentMinutes(totalTime != null ? totalTime : 0L)
                .averageTimePerTaskMinutes(avgTimePerTask)
                .averageQualityScore(avgScore != null ? avgScore : 0.0)
                .completionRate(completionRate)
                .lastActivity(lastActivity)
                .currentStreak(calculateCurrentStreak(userId))
                .build();
    }
    
    // Admin dashboard
    public AdminDashboardDto getAdminDashboard() {
        List<TranscriptionTask> pendingTasks = transcriptionTaskRepository.findTasksPendingReview();
        List<TranscriptionTask> recentSubmissions = transcriptionTaskRepository.findRecentSubmissions(PageRequest.of(0, 10));
        List<TranscriptionTask> tasksToday = transcriptionTaskRepository.findTasksCompletedToday();
        Integer activeUsers = transcriptionTaskRepository.countActiveUsers();
        
        // Calculate average quality score across all tasks
        Double avgQualityScore = transcriptionTaskRepository.getAverageQualityScoreByUser(null);
        
        // Get top performers
        List<UserTranscriptionStatsDto> topPerformers = getAllUserStats().stream()
                .filter(stats -> stats.getAverageQualityScore() > 0)
                .sorted((a, b) -> Double.compare(b.getAverageQualityScore(), a.getAverageQualityScore()))
                .limit(5)
                .collect(Collectors.toList());
        
        return AdminDashboardDto.builder()
                .pendingReviewCount(pendingTasks.size())
                .totalActiveUsers(activeUsers)
                .tasksCompletedToday(tasksToday.size())
                .averageQualityScore(avgQualityScore != null ? avgQualityScore : 0.0)
                .recentSubmissions(recentSubmissions.stream().map(this::mapToDto).collect(Collectors.toList()))
                .topPerformers(topPerformers)
                .build();
    }

    // Enhanced review with quality score
    @Transactional
    public TranscriptionTaskDto reviewTaskWithScore(UUID taskId, UUID reviewerId, boolean approved, 
                                                   String reviewerNotes, Integer qualityScore) {
        TranscriptionTask task = transcriptionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found"));
        
        task.setStatus(approved ? TranscriptionTask.Status.APPROVED : TranscriptionTask.Status.REJECTED);
        task.setReviewer(reviewer);
        task.setReviewerNotes(reviewerNotes);
        task.setQualityScore(qualityScore);
        task.setReviewedAt(LocalDateTime.now());
        
        if (approved) {
            task.setApprovedAt(LocalDateTime.now());
        }
        
        TranscriptionTask savedTask = transcriptionTaskRepository.save(task);
        return mapToDto(savedTask);
    }
    
    // Get all pending review tasks
    public List<TranscriptionTaskDto> getTasksPendingReview() {
        List<TranscriptionTask> pendingTasks = transcriptionTaskRepository.findTasksPendingReview();
        return pendingTasks.stream().map(this::mapToDto).collect(Collectors.toList());
    }
    
    // Get all user stats
    public List<UserTranscriptionStatsDto> getAllUserStats() {
        List<User> allUsers = userRepository.findAll();
        return allUsers.stream()
                .map(user -> calculateUserStats(user.getId(), user.getEmail()))
                .collect(Collectors.toList());
    }
    
    private UserTranscriptionStatsDto calculateUserStats(UUID userId, String userEmail) {
        Integer totalTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, null);
        Integer approvedTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.APPROVED);
        Integer rejectedTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.REJECTED);
        Integer inProgressTasks = transcriptionTaskRepository.countTasksByUserAndStatus(userId, TranscriptionTask.Status.IN_PROGRESS);
        Long totalTime = transcriptionTaskRepository.calculateTotalTimeSpentByUser(userId);
        Double avgScore = transcriptionTaskRepository.getAverageQualityScoreByUser(userId);
        
        Long avgTimePerTask = 0L;
        if (totalTasks > 0 && totalTime != null) {
            avgTimePerTask = totalTime / totalTasks;
        }
        
        Double completionRate = 0.0;
        if (totalTasks > 0) {
            completionRate = (double) approvedTasks / totalTasks;
        }
        
        List<TranscriptionTask> recentTasks = transcriptionTaskRepository.findByUserIdOrderBySubmittedAtDesc(userId);
        LocalDateTime lastActivity = recentTasks.isEmpty() ? null : recentTasks.get(0).getUpdatedAt();
        
        return UserTranscriptionStatsDto.builder()
                .userId(userId)
                .userEmail(userEmail)
                .totalTasks(totalTasks)
                .approvedTasks(approvedTasks)
                .rejectedTasks(rejectedTasks)
                .inProgressTasks(inProgressTasks)
                .totalTimeSpentMinutes(totalTime != null ? totalTime : 0L)
                .averageTimePerTaskMinutes(avgTimePerTask)
                .averageQualityScore(avgScore != null ? avgScore : 0.0)
                .completionRate(completionRate)
                .lastActivity(lastActivity)
                .currentStreak(calculateCurrentStreak(userId))
                .build();
    }
    
    private Integer calculateCurrentStreak(UUID userId) {
        List<TranscriptionTask> recentTasks = transcriptionTaskRepository.findByUserIdOrderBySubmittedAtDesc(userId);
        int streak = 0;
        for (TranscriptionTask task : recentTasks) {
            if (task.getStatus() == TranscriptionTask.Status.APPROVED) {
                streak++;
            } else if (task.getStatus() == TranscriptionTask.Status.REJECTED) {
                break;
            }
        }
        return streak;
    }
    
    private TranscriptionTaskDto mapToDto(TranscriptionTask task) {
        return TranscriptionTaskDto.builder()
                .id(task.getId())
                .documentId(task.getDocument().getId())
                .documentTitle(task.getDocument().getTitle())
                .userId(task.getUser().getId())
                .username(task.getUser().getUsername())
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
                .startedAt(task.getStartedAt())
                .submittedAt(task.getSubmittedAt())
                .reviewedAt(task.getReviewedAt())
                .qualityScore(task.getQualityScore())
                .build();
    }
}
