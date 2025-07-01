package com.bridgepointsocialservices.bps_backend.dto.activity;

import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CleanupActivityDto {
    private UUID id;
    private UUID userId;
    private String userName;
    private String locationName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private Status status;
    private String verificationNotes;
    private BigDecimal trashWeightKg;
    private Set<String> trashTypes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
