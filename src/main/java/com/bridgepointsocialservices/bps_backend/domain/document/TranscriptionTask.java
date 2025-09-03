package com.bridgepointsocialservices.bps_backend.domain.document;

import com.bridgepointsocialservices.bps_backend.domain.user.User;
import jakarta.persistence.*;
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
@Entity
@Table(name = "transcription_tasks")
public class TranscriptionTask {
    
    public enum Status {
        PENDING, IN_PROGRESS, COMPLETE, APPROVED, REJECTED
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private HistoricalDocument document;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "original_text")
    @Lob
    private String originalText;
    
    @Column(name = "transcribed_text")
    @Lob
    private String transcribedText;
    
    @Column(name = "reviewer_notes")
    private String reviewerNotes;
    
    @Enumerated(EnumType.STRING)
    private Status status;
    
    @Column(name = "completion_percentage")
    private Integer completionPercentage;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "submitted_at") 
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "quality_score")
    private Integer qualityScore; // 0-100 score from admin review
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = Status.PENDING;
        }
        if (completionPercentage == null) {
            completionPercentage = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
