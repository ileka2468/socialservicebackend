package com.bridgepointsocialservices.bps_backend.domain.activity;

import com.bridgepointsocialservices.bps_backend.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cleanup_activities")
public class CleanupActivity {
    
    public enum Status {
        PENDING, VERIFIED, REJECTED
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "location_name", nullable = false)
    private String locationName;
    
    @Column(nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;
    
    @Column(nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;
    
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    @Enumerated(EnumType.STRING)
    private Status status;
    
    @Column(name = "verification_notes")
    private String verificationNotes;
    
    @Column(name = "trash_weight_kg", precision = 5, scale = 2)
    private BigDecimal trashWeightKg;
    
    @ElementCollection    @CollectionTable(
        name = "cleanup_activity_trash_types", 
        joinColumns = @JoinColumn(name = "cleanup_activity_id")
    )
    @Column(name = "trash_type")
    @Builder.Default
    private Set<String> trashTypes = new HashSet<>();
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = Status.PENDING;
        }
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void calculateDuration() {
        if (startTime != null && endTime != null) {
            // Calculate duration in minutes
            long minutes = java.time.Duration.between(startTime, endTime).toMinutes();
            this.durationMinutes = (int) minutes;
        }
    }
    
    public void addTrashType(String trashType) {
        if (trashTypes == null) {
            trashTypes = new HashSet<>();
        }
        trashTypes.add(trashType);
    }
    
    public void setTrashTypesFromArray(String[] types) {
        if (types != null) {
            trashTypes = new HashSet<>(Arrays.asList(types));
        }
    }
}
