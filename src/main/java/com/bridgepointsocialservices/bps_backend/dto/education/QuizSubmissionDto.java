package com.bridgepointsocialservices.bps_backend.dto.education;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuizSubmissionDto {
    private UUID contentId;
    private Map<String, Object> answers;
}
