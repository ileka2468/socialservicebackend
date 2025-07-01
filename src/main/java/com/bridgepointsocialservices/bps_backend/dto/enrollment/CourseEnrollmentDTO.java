package com.bridgepointsocialservices.bps_backend.dto.enrollment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseEnrollmentDTO {
    private UUID id;
    private UUID userId;
    private String username;
    private UUID courseId;
    private String courseTitle;
    private String courseDescription;
    private String courseImage;
    private LocalDateTime enrolledAt;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
    private boolean isCompleted;
    private Integer completedLessons;
    private Integer totalLessons;
    private Double progressPercentage;
}
