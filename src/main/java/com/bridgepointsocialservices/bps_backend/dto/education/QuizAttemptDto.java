package com.bridgepointsocialservices.bps_backend.dto.education;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuizAttemptDto {
    private UUID id;
    private UUID userId;
    private UUID contentId;
    private Integer score;
    private Map<String, Object> answers;
    private Boolean passed;
    private LocalDateTime completedAt;
}
