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
public class ServiceTierDto {
    private UUID id;
    private String name;
    private String description;
    private Integer hoursLimit;
    private BigDecimal price;
    private LocalDateTime createdAt;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ServiceTierCreateDto {
    private String name;
    private String description;
    private Integer hoursLimit;
    private BigDecimal price;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ServiceTierUpdateDto {
    private String name;
    private String description;
    private Integer hoursLimit;
    private BigDecimal price;
}
