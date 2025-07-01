package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.education.LessonDto;
import com.bridgepointsocialservices.bps_backend.service.education.LessonService;
import com.bridgepointsocialservices.bps_backend.service.education.UserProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;
    private final UserProgressService userProgressService;

    @GetMapping
    public ResponseEntity<List<LessonDto>> getLessonsByChapter(
            @RequestParam UUID chapterId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        List<LessonDto> lessons = lessonService.getLessonsByChapterId(chapterId);
        
        // If authenticated, add completion status
        if (userDetails != null) {
            UUID userId = UUID.fromString(userDetails.getUsername());
            userProgressService.markLessonsWithCompletionStatus(lessons, userId);
        }
        
        return ResponseEntity.ok(lessons);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonDto> getLessonById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        LessonDto lesson = lessonService.getLessonById(id);
        
        // If authenticated, add completion status
        if (userDetails != null) {
            UUID userId = UUID.fromString(userDetails.getUsername());
            userProgressService.markLessonsWithCompletionStatus(List.of(lesson), userId);
        }
        
        return ResponseEntity.ok(lesson);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LessonDto> createLesson(@RequestBody LessonDto lessonDto) {
        return new ResponseEntity<>(lessonService.createLesson(lessonDto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LessonDto> updateLesson(@PathVariable UUID id, @RequestBody LessonDto lessonDto) {
        return ResponseEntity.ok(lessonService.updateLesson(id, lessonDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLesson(@PathVariable UUID id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{chapterId}/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reorderLessons(
            @PathVariable UUID chapterId,
            @RequestBody List<UUID> lessonOrder) {
        lessonService.reorderLessons(chapterId, lessonOrder);
        return ResponseEntity.ok().build();
    }
}
