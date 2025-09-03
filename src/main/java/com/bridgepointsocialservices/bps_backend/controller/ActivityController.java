package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.activity.ActivityDto;
import com.bridgepointsocialservices.bps_backend.dto.activity.ActivitySessionDto;
import com.bridgepointsocialservices.bps_backend.service.activity.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    public ResponseEntity<List<ActivityDto>> getAllActivities() {
        return ResponseEntity.ok(activityService.getAllActivities());
    }

    // New endpoint: Get activities by type (for frontend flow)
    @GetMapping("/type/{type}")
    public ResponseEntity<ActivityDto> getActivityByType(@PathVariable String type) {
        return ResponseEntity.ok(activityService.getActivityByType(type));
    }

    @GetMapping("/{activityId}")
    public ResponseEntity<ActivityDto> getActivity(@PathVariable UUID activityId) {
        return ResponseEntity.ok(activityService.getActivity(activityId));
    }

    // New endpoint: Create activity session (for frontend flow)
    @PostMapping("/sessions")
    public ResponseEntity<ActivitySessionDto> createSession(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        
        UUID activityId = UUID.fromString((String) request.get("activity_id"));
        String status = (String) request.get("status");
        
        ActivitySessionDto session = activityService.createSession(activityId, status, authentication);
        return ResponseEntity.ok(session);
    }

    @PostMapping("/sessions/start")
    public ResponseEntity<UUID> startSession(
            @RequestParam UUID activityId,
            @RequestParam UUID userId,
            @RequestParam(required = false) String notes
    ) {
        UUID sessionId = activityService.startSession(activityId, userId, notes);
        return ResponseEntity.ok(sessionId);
    }

    @PostMapping("/sessions/{sessionId}/ping")
    public ResponseEntity<Void> updateSessionTime(@PathVariable UUID sessionId) {
        activityService.updateSessionTime(sessionId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/sessions/{sessionId}/valid")
    public ResponseEntity<Boolean> isSessionValid(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(activityService.isSessionValid(sessionId));
    }

    @PostMapping("/sessions/{sessionId}/resume")
    public ResponseEntity<Boolean> resumeSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(activityService.resumeSession(sessionId));
    }

    @PostMapping("/sessions/{sessionId}/complete")
    public ResponseEntity<Double> completeSession(
            @PathVariable UUID sessionId,
            @RequestParam(required = false) String notes
    ) {
        double hours = activityService.completeSession(sessionId, notes);
        return ResponseEntity.ok(hours);
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<ActivitySessionDto>> getUserSessions(@RequestParam UUID userId) {
        return ResponseEntity.ok(activityService.getUserSessions(userId));
    }

    @GetMapping("/hours")
    public ResponseEntity<Double> getUserTotalHours(@RequestParam UUID userId) {
        return ResponseEntity.ok(activityService.getUserTotalHours(userId));
    }
}
