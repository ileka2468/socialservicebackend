package com.bridgepointsocialservices.bps_backend.domain.activity;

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
@Table(name = "activity_photos")
public class ActivityPhoto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "activity_session_id", nullable = false)
    private ActivitySession session;
    
    @Column(name = "photo_url", nullable = false)
    private String photoUrl;
    
    @Column(name = "photo_type", nullable = false)
    private String photoType; // "before" or "after"
    
    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;
    
    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}
