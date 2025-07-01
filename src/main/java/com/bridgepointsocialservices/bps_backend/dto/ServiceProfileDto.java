package com.bridgepointsocialservices.bps_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProfileDto {
    private UUID id;
    private UUID userId;
    private String username;
    private String caseNumber;
    private Integer requiredHours;
    private BigDecimal completedHours;
    private LocalDateTime deadline;
    private String supervisorEmail;
    private String organization;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ServiceProfileCreateDto {
    private String caseNumber;
    private Integer requiredHours;
    private BigDecimal completedHours;
    private LocalDateTime deadline;
    private String supervisorEmail;
    private String organization;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ServiceProfileUpdateDto {
    private String caseNumber;
    private Integer requiredHours;
    private BigDecimal completedHours;
    private LocalDateTime deadline;
    private String supervisorEmail;
    private String organization;
}
