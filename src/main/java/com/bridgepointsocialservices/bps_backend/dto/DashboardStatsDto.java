package com.bridgepointsocialservices.bps_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    // User subscription stats
    private String subscriptionTier;
    private Integer hoursLimit;
    private BigDecimal hoursUsed;
    private BigDecimal hoursRemaining;
    private String subscriptionStatus;
    private LocalDateTime subscriptionExpiry;
    private Double subscriptionPercentUsed;
    
    // Course stats
    private Integer totalEnrolledCourses;
    private Integer completedCourses;
    private Integer inProgressCourses;
    private Double overallCourseProgress;
    
    // Admin stats (used for admin dashboards only)
    private Integer totalUsers;
    private Integer activeSubscriptions;
    private Integer totalCourses; 
    private Integer totalEnrollments;
    
    // Activity stats
    private Integer totalActivitiesCompleted;
    private Integer activitiesThisMonth;
    private Integer activitiesLastMonth;
    private Integer cleanupActivities;
    
    // Document stats
    private Integer totalDocumentsAssigned;
    private Integer documentsCompleted;
    private Integer pendingDocuments;
    
    // Recent stats
    private LocalDateTime lastLogin;
    private LocalDateTime lastActivity;
    private LocalDateTime lastCourseAccess;
}
