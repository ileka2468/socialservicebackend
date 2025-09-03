package com.bridgepointsocialservices.bps_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranscriptionHistoryDto {
    private List<TranscriptionTaskDto> tasks;
    private Long totalTimeSpentMinutes;
    private Double averageQualityScore;
    private Integer totalCompletedTasks;
    private Integer totalApprovedTasks;
    private LocalDateTime firstTaskDate;
    private LocalDateTime lastTaskDate;
}
