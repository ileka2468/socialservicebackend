package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.education.CourseEnrollment;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.DashboardStatsDto;
import com.bridgepointsocialservices.bps_backend.dto.UserActivitySummaryDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ActivitySessionRepository;
import com.bridgepointsocialservices.bps_backend.repository.CourseEnrollmentRepository;
import com.bridgepointsocialservices.bps_backend.repository.CourseRepository;
import com.bridgepointsocialservices.bps_backend.repository.DocumentAssignmentRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserProgressRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final ActivitySessionRepository activitySessionRepository;
    private final DocumentAssignmentRepository documentAssignmentRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final UserProgressRepository userProgressRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final CourseRepository courseRepository;

    /**
     * Get comprehensive dashboard statistics for a user
     */
    @Transactional(readOnly = true)
    public DashboardStatsDto getUserDashboardStats(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Build dashboard stats
        DashboardStatsDto.DashboardStatsDtoBuilder statsBuilder = DashboardStatsDto.builder();
        
        // Basic subscription stats
        userSubscriptionRepository.findByUserIdAndActive(userId, true).ifPresent(subscription -> {
            statsBuilder
                .subscriptionTier(subscription.getTier().getName())
                .hoursLimit(subscription.getTier().getHoursLimit())
                .hoursUsed(subscription.getHoursUsed())
                .hoursRemaining(BigDecimal.valueOf(subscription.getTier().getHoursLimit()).subtract(subscription.getHoursUsed()))
                .subscriptionStatus(subscription.getActive() ? "Active" : "Inactive")
                .subscriptionExpiry(subscription.getExpiresAt())
                .subscriptionPercentUsed(
                    calculatePercentage(
                        subscription.getHoursUsed().doubleValue(), 
                        subscription.getTier().getHoursLimit().doubleValue()
                    )
                );
        });
        
        // Basic course stats
        List<CourseEnrollment> enrollments = courseEnrollmentRepository.findByUserId(userId);
        int totalEnrolled = enrollments.size();
        int completed = 0;
        int inProgress = 0;
        
        for (CourseEnrollment enrollment : enrollments) {
            if (enrollment.isCompleted()) {
                completed++;
            } else {
                inProgress++;
            }
        }
        
        statsBuilder
            .totalEnrolledCourses(totalEnrolled)
            .completedCourses(completed)
            .inProgressCourses(inProgress)
            .overallCourseProgress(calculateOverallCourseProgress(enrollments));
        
        // Add other stats 
        statsBuilder
            .totalActivitiesCompleted(0) // Placeholder
            .activitiesThisMonth(0)      // Placeholder
            .activitiesLastMonth(0)      // Placeholder
            .totalDocumentsAssigned(0)   // Placeholder 
            .documentsCompleted(0)       // Placeholder
            .pendingDocuments(0)         // Placeholder
            .lastLogin(user.getLastLoginAt());
        
        return statsBuilder.build();
    }

    /**
     * Get recent user activities across all activity types
     */
    @Transactional(readOnly = true)
    public List<UserActivitySummaryDto> getUserRecentActivities(UUID userId, int limit) {
        // Return a placeholder list for now
        List<UserActivitySummaryDto> activities = new ArrayList<>();
        
        // Add a placeholder activity
        activities.add(UserActivitySummaryDto.builder()
                .id(UUID.randomUUID())
                .activityType("PLACEHOLDER")
                .title("Recent Activity")
                .description("Dashboard feature is under development")
                .timestamp(LocalDateTime.now())
                .status("IN_PROGRESS")
                .build());
        
        return activities;
    }
    
    /**
     * Get upcoming (assigned but not started) courses for a user
     */
    @Transactional(readOnly = true)
    public List<UserActivitySummaryDto> getUpcomingCourses(UUID userId, int limit) {
        List<CourseEnrollment> enrollments = courseEnrollmentRepository.findByUserId(userId);
        List<UserActivitySummaryDto> upcomingCourses = new ArrayList<>();
        
        // Find courses that have no progress yet
        for (CourseEnrollment enrollment : enrollments) {
            if (!enrollment.isCompleted() && enrollment.getLastAccessedAt() == null) {
                upcomingCourses.add(UserActivitySummaryDto.builder()
                        .id(enrollment.getId())
                        .activityType("UPCOMING_COURSE")
                        .title(enrollment.getCourse().getTitle())
                        .description("Upcoming enrolled course")
                        .timestamp(enrollment.getEnrolledAt())
                        .relatedEntityId(enrollment.getCourse().getId())
                        .status("UPCOMING")
                        .build());
                
                if (upcomingCourses.size() >= limit) {
                    break;
                }
            }
        }
        
        return upcomingCourses;
    }
    
    /**
     * Get admin dashboard statistics (system-wide)
     */
    @Transactional(readOnly = true)
    public DashboardStatsDto getAdminDashboardStats() {
        DashboardStatsDto.DashboardStatsDtoBuilder statsBuilder = DashboardStatsDto.builder();
          // Total users count
        long totalUsers = userRepository.count();
        
        // Active subscriptions count - using a countable approach instead of a custom method
        long activeSubscriptions = userSubscriptionRepository.findAll().stream()
                .filter(sub -> sub.getActive() != null && sub.getActive())
                .count();
        
        // Total courses and enrollments - using course repository
        long totalCourses = courseRepository.count(); // Assuming we have a courseRepository
        long totalEnrollments = courseEnrollmentRepository.count();
        
        // Build admin stats
        statsBuilder
            .totalUsers((int)totalUsers)
            .activeSubscriptions((int)activeSubscriptions)
            .totalCourses((int)totalCourses)
            .totalEnrollments((int)totalEnrollments);
        
        return statsBuilder.build();
    }

    /**
     * Helper method to calculate percentage
     */
    private Double calculatePercentage(Double part, Double whole) {
        if (whole == 0) {
            return 0.0;
        }
        return Math.min(100.0, (part / whole) * 100.0);
    }
    
    /**
     * Calculate overall progress across all courses
     */
    private Double calculateOverallCourseProgress(List<CourseEnrollment> enrollments) {
        if (enrollments.isEmpty()) {
            return 0.0;
        }
        
        int completed = 0;
        for (CourseEnrollment enrollment : enrollments) {
            if (enrollment.isCompleted()) {
                completed++;
            }
        }
        
        return calculatePercentage((double) completed, (double) enrollments.size());
    }
}
