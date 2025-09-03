package com.bridgepointsocialservices.bps_backend.controller.compatibility;

import com.bridgepointsocialservices.bps_backend.service.compatibility.RpcCompatibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Controller providing RPC-style endpoints for Supabase compatibility
 * This allows the frontend to continue using the same RPC calls
 */
@RestController
@RequestMapping("/api/rpc")
@RequiredArgsConstructor
public class RpcCompatibilityController {

    private final RpcCompatibilityService rpcService;

    @PostMapping("/is_admin")
    public ResponseEntity<Boolean> isAdmin(Authentication authentication) {
        return ResponseEntity.ok(rpcService.isAdmin(authentication));
    }


    @PostMapping("/assign_document")
    public ResponseEntity<UUID> assignDocument(@RequestBody Map<String, Object> request) {
        UUID documentId = UUID.fromString((String) request.get("p_document_id"));
        UUID assignmentId = rpcService.assignDocument(documentId);
        return ResponseEntity.ok(assignmentId);
    }

    @PostMapping("/create_transcription_task")
    public ResponseEntity<UUID> createTranscriptionTask(@RequestBody Map<String, Object> request) {
        UUID sessionId = UUID.fromString((String) request.get("p_session_id"));
        UUID documentId = UUID.fromString((String) request.get("p_document_id"));
        UUID taskId = rpcService.createTranscriptionTask(sessionId, documentId);
        return ResponseEntity.ok(taskId);
    }

    @PostMapping("/review_transcription")
    public ResponseEntity<Void> reviewTranscription(@RequestBody Map<String, Object> request, 
                                                    Authentication authentication) {
        UUID taskId = UUID.fromString((String) request.get("p_task_id"));
        Boolean approved = (Boolean) request.get("p_approved");
        Integer completionPercentage = (Integer) request.get("p_completion_percentage");
        String adminNotes = (String) request.get("p_admin_notes");
        
        rpcService.reviewTranscription(taskId, approved, completionPercentage, adminNotes, authentication);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/enroll_in_course")
    public ResponseEntity<Void> enrollInCourse(@RequestBody Map<String, Object> request, 
                                              Authentication authentication) {
        UUID courseId = UUID.fromString((String) request.get("p_course_id"));
        rpcService.enrollInCourse(courseId, authentication);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/get_course_progress")
    public ResponseEntity<Map<String, Object>> getCourseProgress(@RequestBody Map<String, Object> request) {
        UUID courseId = UUID.fromString((String) request.get("p_course_id"));
        UUID userId = UUID.fromString((String) request.get("p_user_id"));
        return ResponseEntity.ok(rpcService.getCourseProgress(courseId, userId));
    }

    @PostMapping("/get_course_stats")
    public ResponseEntity<Map<String, Object>> getCourseStats(@RequestBody Map<String, Object> request) {
        UUID courseId = UUID.fromString((String) request.get("p_course_id"));
        return ResponseEntity.ok(rpcService.getCourseStats(courseId));
    }

    @PostMapping("/generate_certificate")
    public ResponseEntity<String> generateCertificate(@RequestBody Map<String, Object> request) {
        UUID courseId = UUID.fromString((String) request.get("p_course_id"));
        UUID userId = UUID.fromString((String) request.get("p_user_id"));
        String certificateUrl = rpcService.generateCertificate(courseId, userId);
        return ResponseEntity.ok(certificateUrl);
    }

    @PostMapping("/submit_quiz_attempt")
    public ResponseEntity<Map<String, Object>> submitQuizAttempt(@RequestBody Map<String, Object> request, 
                                                               Authentication authentication) {
        UUID contentId = UUID.fromString((String) request.get("p_content_id"));
        @SuppressWarnings("unchecked")
        Map<String, Object> answers = (Map<String, Object>) request.get("p_answers");
        
        return ResponseEntity.ok(rpcService.submitQuizAttempt(contentId, answers, authentication));
    }

    @PostMapping("/update_user_progress")
    public ResponseEntity<Void> updateUserProgress(@RequestBody Map<String, Object> request) {
        UUID contentId = UUID.fromString((String) request.get("p_content_id"));
        UUID userId = UUID.fromString((String) request.get("p_user_id"));
        Boolean completed = (Boolean) request.get("p_completed");
        
        rpcService.updateUserProgress(contentId, userId, completed);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/update_session_time")
    public ResponseEntity<Void> updateSessionTime(@RequestBody Map<String, Object> request) {
        UUID sessionId = UUID.fromString((String) request.get("session_id"));
        rpcService.updateSessionTime(sessionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/complete_session")
    public ResponseEntity<Double> completeSession(@RequestBody Map<String, Object> request) {
        UUID sessionId = UUID.fromString((String) request.get("session_id"));
        double hours = rpcService.completeSession(sessionId);
        return ResponseEntity.ok(hours);
    }

    @PostMapping("/reorder_chapters")
    public ResponseEntity<Void> reorderChapters(@RequestBody Map<String, Object> request) {
        UUID courseId = UUID.fromString((String) request.get("p_course_id"));
        request.put("order", request.get("p_order")); // Map to expected format
        rpcService.reorderChapters(courseId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reorder_lessons")
    public ResponseEntity<Void> reorderLessons(@RequestBody Map<String, Object> request) {
        UUID chapterId = UUID.fromString((String) request.get("p_chapter_id"));
        request.put("order", request.get("p_order")); // Map to expected format
        rpcService.reorderLessons(chapterId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reorder_lesson_content")
    public ResponseEntity<Void> reorderLessonContent(@RequestBody Map<String, Object> request) {
        // This would need to be implemented in the service
        // For now, return success
        return ResponseEntity.ok().build();
    }

    @PostMapping("/has_completed_prerequisites")
    public ResponseEntity<Boolean> hasCompletedPrerequisites(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString((String) request.get("p_user_id"));
        UUID contentId = UUID.fromString((String) request.get("p_content_id"));
        boolean result = rpcService.hasCompletedPrerequisites(userId, contentId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/is_content_completed")
    public ResponseEntity<Boolean> isContentCompleted(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString((String) request.get("p_user_id"));
        UUID contentId = UUID.fromString((String) request.get("p_content_id"));
        boolean result = rpcService.isContentCompleted(userId, contentId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/normalize_pdf_url")
    public ResponseEntity<String> normalizePdfUrl(@RequestBody Map<String, Object> request) {
        String url = (String) request.get("url");
        String normalized = rpcService.normalizePdfUrl(url);
        return ResponseEntity.ok(normalized);
    }

    @PostMapping("/update_service_hours")
    public ResponseEntity<Void> updateServiceHours(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString((String) request.get("user_id"));
        rpcService.updateServiceHours(userId);
        return ResponseEntity.ok().build();
    }
}
