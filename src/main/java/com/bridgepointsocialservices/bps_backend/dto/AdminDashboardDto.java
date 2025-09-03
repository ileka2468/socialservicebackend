package com.bridgepointsocialservices.bps_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDto {
    private Integer pendingReviewCount;
    private Integer totalActiveUsers;
    private Integer tasksCompletedToday;
    private Double averageQualityScore;
    private List<TranscriptionTaskDto> recentSubmissions;
    private List<UserTranscriptionStatsDto> topPerformers;
}
