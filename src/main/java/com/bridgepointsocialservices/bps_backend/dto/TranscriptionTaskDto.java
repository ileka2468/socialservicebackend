package com.bridgepointsocialservices.bps_backend.dto;

import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranscriptionTaskDto {
    private UUID id;
    private UUID documentId;
    private String documentTitle;
    private UUID userId;
    private String username;
    private String originalText;
    private String transcribedText;
    private String reviewerNotes;
    private TranscriptionTask.Status status;
    private Integer completionPercentage;
    private UUID reviewerId;
    private String reviewerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private Integer qualityScore;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TranscriptionTaskCreateDto {
    private UUID documentId;
    private String originalText;
    private String transcribedText;
    private Integer completionPercentage;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TranscriptionTaskUpdateDto {
    private String transcribedText;
    private Integer completionPercentage;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TranscriptionReviewDto {
    private Boolean approved;
    private String reviewerNotes;
}
