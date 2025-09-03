package com.bridgepointsocialservices.bps_backend.service.compatibility;

import com.bridgepointsocialservices.bps_backend.domain.document.HistoricalDocument;
import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ActivitySessionRepository;
import com.bridgepointsocialservices.bps_backend.repository.HistoricalDocumentRepository;
import com.bridgepointsocialservices.bps_backend.repository.TranscriptionTaskRepository;
import com.bridgepointsocialservices.bps_backend.service.activity.ActivityService;
import com.bridgepointsocialservices.bps_backend.service.document.DocumentService;
import com.bridgepointsocialservices.bps_backend.service.education.ChapterService;
import com.bridgepointsocialservices.bps_backend.service.education.CourseService;
import com.bridgepointsocialservices.bps_backend.service.education.LessonService;
import com.bridgepointsocialservices.bps_backend.service.education.QuizService;
import com.bridgepointsocialservices.bps_backend.service.education.UserProgressService;
import com.bridgepointsocialservices.bps_backend.service.TranscriptionTaskService;
import com.bridgepointsocialservices.bps_backend.service.user.UserService;
import com.bridgepointsocialservices.bps_backend.dto.education.QuizSubmissionDto;
import com.bridgepointsocialservices.bps_backend.domain.activity.ActivitySession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service providing compatibility layer for Supabase RPC functions
 * This ensures the frontend can continue using the same RPC-style calls
 */
@Service
@RequiredArgsConstructor
public class RpcCompatibilityService {

    private final UserService userService;
    private final TranscriptionTaskService transcriptionTaskService;
    private final CourseService courseService;
    private final UserProgressService userProgressService;
    private final QuizService quizService;
    private final ActivityService activityService;
    private final ChapterService chapterService;
    private final LessonService lessonService;
    private final DocumentService documentService;
    private final HistoricalDocumentRepository documentRepository;
    private final TranscriptionTaskRepository transcriptionTaskRepository;
    private final ActivitySessionRepository activitySessionRepository;

    public String normalizePdfUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return null;
        }
        
        // Simple URL normalization - remove extra whitespace and ensure proper protocol
        String normalized = url.trim();
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "https://" + normalized;
        }
        
        return normalized;
    }

    public void updateServiceHours(UUID userId) {
        // This would recalculate service hours for a user
        // For now, we'll just log it as it's not critical for core functionality
        System.out.println("Updating service hours for user: " + userId);
    }

    public boolean isAdmin(Authentication authentication) {
        return userService.isUserAdmin(authentication);
    }

    public void setUserAdmin(String userEmail, Boolean adminStatus) {
        userService.setUserAdmin(userEmail, adminStatus != null ? adminStatus : false);
    }

    public UUID assignDocument(UUID documentId) {
        // Get current authenticated user 
        // Since this is called without authentication parameter, we need to get it from SecurityContext
        Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RuntimeException("No authentication found");
        }
        
        UUID userId = getUserIdFromAuth(authentication);
        return documentService.assignDocument(documentId, userId);
    }

    @Transactional
    public UUID createTranscriptionTask(UUID sessionId, UUID documentId) {
        // Verify the session exists and get user from it
        ActivitySession session = activitySessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        
        // Get the document
        HistoricalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        
        // Get the latest approved transcription or original content
        String originalText = getLatestApprovedTranscription(documentId);
        
        // Create new transcription task
        TranscriptionTask task = TranscriptionTask.builder()
                .document(document)
                .user(session.getUser())
                .originalText(originalText)
                .status(TranscriptionTask.Status.IN_PROGRESS)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        TranscriptionTask savedTask = transcriptionTaskRepository.save(task);
        return savedTask.getId();
    }
    
    private String getLatestApprovedTranscription(UUID documentId) {
        // Try to get the latest approved transcription
        Optional<TranscriptionTask> latestApproved = transcriptionTaskRepository
                .findTopByDocumentIdOrderByApprovedAtDesc(documentId);
        
        if (latestApproved.isPresent() && latestApproved.get().getTranscribedText() != null) {
            return latestApproved.get().getTranscribedText();
        }
        
        // If no approved transcription, get the original document content
        HistoricalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        
        return document.getContent();
    }

    public void reviewTranscription(UUID taskId, boolean approved, Integer completionPercentage, 
                                   String adminNotes, Authentication authentication) {
        // Delegate to the transcription service
        UUID reviewerId = transcriptionTaskService.getUserIdFromAuthentication(authentication);
        transcriptionTaskService.reviewTaskWithScore(taskId, reviewerId, approved, adminNotes, 
                                                    completionPercentage != null ? completionPercentage : 0);
    }

    public void enrollInCourse(UUID courseId, Authentication authentication) {
        courseService.enrollInCourse(courseId, authentication);
    }

    public Map<String, Object> getCourseProgress(UUID courseId, UUID userId) {
        var progress = userProgressService.getCourseProgress(courseId, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("courseId", courseId);
        result.put("userId", userId);
        result.put("completionPercentage", progress.getPercentageCompleted());
        result.put("completedChapters", progress.getCompletedChapters());
        result.put("totalChapters", progress.getTotalChapters());
        result.put("completedLessons", progress.getCompletedLessons());
        result.put("totalLessons", progress.getTotalLessons());
        result.put("completedContents", progress.getCompletedContents());
        result.put("totalContents", progress.getTotalContents());
        return result;
    }

    public Map<String, Object> getCourseStats(UUID courseId) {
        return courseService.getCourseStats(courseId);
    }

    public String generateCertificate(UUID courseId, UUID userId) {
        return userProgressService.generateCertificate(courseId, userId);
    }

    public Map<String, Object> submitQuizAttempt(UUID contentId, Map<String, Object> answers, 
                                               Authentication authentication) {
        // Convert to proper submission format
        QuizSubmissionDto submission = new QuizSubmissionDto();
        submission.setContentId(contentId);
        submission.setAnswers(answers);
        
        var result = quizService.submitQuiz(getUserIdFromAuth(authentication), submission);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", result.getId());
        response.put("score", result.getScore());
        response.put("maxScore", 100); // Default max score - adjust as needed
        response.put("passed", result.getPassed());
        response.put("submittedAt", result.getCompletedAt());
        
        return response;
    }

    public void updateUserProgress(UUID contentId, UUID userId, boolean completed) {
        userProgressService.updateUserProgress(contentId, userId, completed);
    }

    public void updateSessionTime(UUID sessionId) {
        activityService.updateSessionTime(sessionId);
    }

    public double completeSession(UUID sessionId) {
        return activityService.completeSession(sessionId, null);
    }

    public void reorderChapters(UUID courseId, Map<String, Object> orderData) {
        // Extract order from the data - this would depend on the frontend format
        @SuppressWarnings("unchecked")
        List<UUID> chapterOrder = (List<UUID>) orderData.get("order");
        chapterService.reorderChapters(courseId, chapterOrder);
    }

    public void reorderLessons(UUID chapterId, Map<String, Object> orderData) {
        // Extract order from the data
        @SuppressWarnings("unchecked")
        List<UUID> lessonOrder = (List<UUID>) orderData.get("order");
        lessonService.reorderLessons(chapterId, lessonOrder);
    }

    public boolean hasCompletedPrerequisites(UUID userId, UUID contentId) {
        return userProgressService.hasCompletedPrerequisites(contentId, userId);
    }

    public boolean isContentCompleted(UUID userId, UUID contentId) {
        return userProgressService.isContentCompleted(contentId, userId);
    }

    private UUID getUserIdFromAuth(Authentication authentication) {
        return transcriptionTaskService.getUserIdFromAuthentication(authentication);
    }
}
