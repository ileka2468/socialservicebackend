package com.bridgepointsocialservices.bps_backend.dto.activity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityDto {
    private UUID id;
    private String name;
    private String type;
    private String description;
    private Boolean active;
    private Integer hoursRequired;
}
