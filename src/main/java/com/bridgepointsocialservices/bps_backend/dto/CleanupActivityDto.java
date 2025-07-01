package com.bridgepointsocialservices.bps_backend.dto;

import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CleanupActivityDto {
    private UUID id;
    private UUID userId;
    private String username;
    private String locationName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private BigDecimal weightInKg;
    private String notes;
    private List<String> photoUrls; // Will contain trash types
    private CleanupActivity.Status status;
    private String verificationNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class CleanupActivityCreateDto {
    private String locationName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal trashWeightKg;
    private String[] trashTypes;
    private String verificationNotes;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class CleanupActivityUpdateDto {
    private LocalDateTime endTime;
    private BigDecimal trashWeightKg;
    private String[] trashTypes;
    private String verificationNotes;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class CleanupReviewDto {
    private CleanupActivity.Status status;
    private String verificationNotes;
}
