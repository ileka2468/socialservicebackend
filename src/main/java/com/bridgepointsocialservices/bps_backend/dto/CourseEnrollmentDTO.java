package com.bridgepointsocialservices.bps_backend.dto;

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
    private String courseImage;
    private LocalDateTime enrolledAt;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
    private Integer completedLessons;
    private Integer totalLessons;
    private Double progressPercentage;
    private Boolean isCompleted;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class EnrollmentRequest {
    private UUID userId;
    private UUID courseId;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class EnrollmentUpdateRequest {
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
}
