package com.bridgepointsocialservices.bps_backend.dto.enrollment;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentRequest {
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotNull(message = "Course ID is required")
    private UUID courseId;
}
