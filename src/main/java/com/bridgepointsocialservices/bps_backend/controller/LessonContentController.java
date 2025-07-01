package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.education.LessonContentDto;
import com.bridgepointsocialservices.bps_backend.service.education.LessonContentService;
import com.bridgepointsocialservices.bps_backend.service.education.UserProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lesson-contents")
@RequiredArgsConstructor
public class LessonContentController {

    private final LessonContentService lessonContentService;
    private final UserProgressService userProgressService;

    @GetMapping
    public ResponseEntity<List<LessonContentDto>> getContentsByLesson(
            @RequestParam UUID lessonId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        List<LessonContentDto> contents = lessonContentService.getContentsByLessonId(lessonId);
        
        // If authenticated, add completion status
        if (userDetails != null) {
            UUID userId = UUID.fromString(userDetails.getUsername());
            userProgressService.markContentWithCompletionStatus(contents, userId);
        }
        
        return ResponseEntity.ok(contents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonContentDto> getContentById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        LessonContentDto content = lessonContentService.getContentById(id);
        
        // If authenticated, add completion status
        if (userDetails != null) {
            UUID userId = UUID.fromString(userDetails.getUsername());
            userProgressService.markContentWithCompletionStatus(List.of(content), userId);
        }
        
        return ResponseEntity.ok(content);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LessonContentDto> createContent(@RequestBody LessonContentDto contentDto) {
        return new ResponseEntity<>(lessonContentService.createContent(contentDto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LessonContentDto> updateContent(@PathVariable UUID id, @RequestBody LessonContentDto contentDto) {
        return ResponseEntity.ok(lessonContentService.updateContent(id, contentDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteContent(@PathVariable UUID id) {
        lessonContentService.deleteContent(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{lessonId}/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reorderContents(
            @PathVariable UUID lessonId,
            @RequestBody List<UUID> contentOrder) {
        lessonContentService.reorderContents(lessonId, contentOrder);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> markContentAsCompleted(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        userProgressService.markContentAsCompleted(userId, id);
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/track-time")
    public ResponseEntity<Void> trackTimeSpent(
            @PathVariable UUID id,
            @RequestParam long seconds,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        userProgressService.updateTimeSpent(userId, id, Duration.ofSeconds(seconds));
        
        return ResponseEntity.ok().build();
    }
}
