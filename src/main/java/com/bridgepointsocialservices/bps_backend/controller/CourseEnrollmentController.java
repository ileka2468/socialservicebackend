package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.education.CourseEnrollmentDto;
import com.bridgepointsocialservices.bps_backend.service.education.CourseEnrollmentService;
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
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class CourseEnrollmentController {

    private final CourseEnrollmentService enrollmentService;

    @GetMapping("/user")
    public ResponseEntity<List<CourseEnrollmentDto>> getUserEnrollments(@AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(enrollmentService.getUserEnrollments(userId));
    }
    
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CourseEnrollmentDto>> getCourseEnrollments(@PathVariable UUID courseId) {
        return ResponseEntity.ok(enrollmentService.getCourseEnrollments(courseId));
    }
    
    @PostMapping("/{courseId}")
    public ResponseEntity<CourseEnrollmentDto> enrollInCourse(
            @PathVariable UUID courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        CourseEnrollmentDto enrollment = enrollmentService.enrollUserInCourse(userId, courseId);
        
        return new ResponseEntity<>(enrollment, HttpStatus.CREATED);
    }
    
    @PutMapping("/{courseId}/access")
    public ResponseEntity<CourseEnrollmentDto> updateLastAccessed(
            @PathVariable UUID courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        CourseEnrollmentDto enrollment = enrollmentService.updateLastAccessed(userId, courseId);
        
        return ResponseEntity.ok(enrollment);
    }
    
    @PutMapping("/{courseId}/complete")
    public ResponseEntity<CourseEnrollmentDto> markCourseCompleted(
            @PathVariable UUID courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        CourseEnrollmentDto enrollment = enrollmentService.markCourseAsCompleted(userId, courseId);
        
        return ResponseEntity.ok(enrollment);
    }
    
    @PostMapping("/admin/{courseId}/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseEnrollmentDto> adminEnrollUserInCourse(
            @PathVariable UUID courseId,
            @PathVariable UUID userId) {
        
        CourseEnrollmentDto enrollment = enrollmentService.enrollUserInCourse(userId, courseId);
        return new ResponseEntity<>(enrollment, HttpStatus.CREATED);
    }
}
