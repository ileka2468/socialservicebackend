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
public class UserTranscriptionStatsDto {
    private UUID userId;
    private String userEmail;
    private Integer totalTasks;
    private Integer approvedTasks;
    private Integer rejectedTasks;
    private Integer inProgressTasks;
    private Long totalTimeSpentMinutes;
    private Long averageTimePerTaskMinutes;
    private Double averageQualityScore;
    private Double completionRate; // approved/total
    private LocalDateTime lastActivity;
    private Integer currentStreak; // consecutive approved tasks
}
