package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.activity.CleanupActivityDto;
import com.bridgepointsocialservices.bps_backend.service.activity.CleanupActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/cleanup")
@RequiredArgsConstructor
public class CleanupActivityController {

    private final CleanupActivityService cleanupService;

    @GetMapping("/user")
    public ResponseEntity<List<CleanupActivityDto>> getUserActivities(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(cleanupService.getUserCleanupActivities(userId));
    }
    
    @GetMapping("/user/page")
    public ResponseEntity<Page<CleanupActivityDto>> getUserActivitiesPaged(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(cleanupService.getUserCleanupActivities(userId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CleanupActivityDto> getActivity(@PathVariable UUID id) {
        return ResponseEntity.ok(cleanupService.getCleanupActivityById(id));
    }

    @PostMapping
    public ResponseEntity<CleanupActivityDto> createActivity(
            @RequestBody CleanupActivityDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        CleanupActivityDto createdActivity = cleanupService.createCleanupActivity(dto, userId);
        return new ResponseEntity<>(createdActivity, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<CleanupActivityDto> completeActivity(
            @PathVariable UUID id,
            @RequestBody CleanupActivityDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(cleanupService.completeCleanupActivity(id, dto, userId));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CleanupActivityDto>> getPendingVerifications() {
        return ResponseEntity.ok(cleanupService.getPendingVerifications());
    }
    
    @GetMapping("/pending/page")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CleanupActivityDto>> getPendingVerificationsPaged(Pageable pageable) {
        return ResponseEntity.ok(cleanupService.getPendingVerifications(pageable));
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CleanupActivityDto> verifyActivity(
            @PathVariable UUID id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(cleanupService.verifyCleanupActivity(id, notes, approved));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(cleanupService.getCleanupStatistics());
    }
}
