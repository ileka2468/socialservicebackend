package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.DashboardStatsDto;
import com.bridgepointsocialservices.bps_backend.dto.UserActivitySummaryDto;
import com.bridgepointsocialservices.bps_backend.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getUserDashboardStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        DashboardStatsDto stats = dashboardService.getUserDashboardStats(userId);
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/recent-activities")
    public ResponseEntity<List<UserActivitySummaryDto>> getRecentActivities(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "10") int limit) {
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        List<UserActivitySummaryDto> activities = dashboardService.getUserRecentActivities(userId, limit);
        return ResponseEntity.ok(activities);
    }
    
    @GetMapping("/upcoming-courses")
    public ResponseEntity<List<UserActivitySummaryDto>> getUpcomingCourses(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "5") int limit) {
        
        UUID userId = UUID.fromString(userDetails.getUsername());
        List<UserActivitySummaryDto> upcomingCourses = dashboardService.getUpcomingCourses(userId, limit);
        return ResponseEntity.ok(upcomingCourses);
    }
    
    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DashboardStatsDto> getAdminDashboardStats() {
        DashboardStatsDto stats = dashboardService.getAdminDashboardStats();
        return ResponseEntity.ok(stats);
    }
}
