package com.bridgepointsocialservices.bps_backend.dto.activity;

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
public class ActivitySessionDto {
    private UUID id;
    private UUID activityId;
    private String activityName;
    private UUID userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double hoursAccrued;
    private Boolean isCompleted;
    private String notes;
}
