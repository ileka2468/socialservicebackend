package com.bridgepointsocialservices.bps_backend.dto.education;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CourseEnrollmentDto {
    private UUID id;
    private UUID userId;
    private String userName;
    private UUID courseId;
    private String courseName;
    private LocalDateTime enrolledAt;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
    private boolean completed;
}
