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
public class UserActivitySummaryDto {
    private UUID id;
    private String activityType;  // "ACTIVITY_SESSION", "COURSE_PROGRESS", "DOCUMENT", "CLEANUP"
    private String title;
    private String description;
    private LocalDateTime timestamp;
    private UUID relatedEntityId;  // ID of the related entity (activity, course, document, etc.)
    private String status;  // "COMPLETED", "IN_PROGRESS", etc.
}
