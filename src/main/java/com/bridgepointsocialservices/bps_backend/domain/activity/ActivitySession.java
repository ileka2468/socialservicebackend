package com.bridgepointsocialservices.bps_backend.domain.activity;

import com.bridgepointsocialservices.bps_backend.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "activity_sessions")
public class ActivitySession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "last_ping")
    private LocalDateTime lastPing;
    
    @Column(name = "hours_accrued")
    private Double hoursAccrued;
    
    @Column(name = "session_timeout")
    @Builder.Default
    private Integer sessionTimeoutMinutes = 24 * 60; // 24 hours in minutes
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "is_completed")
    @Builder.Default
    private Boolean isCompleted = false;
    
    public boolean isActive() {
        if (isCompleted || lastPing == null) {
            return false;
        }
        
        LocalDateTime expirationTime = lastPing.plusMinutes(sessionTimeoutMinutes);
        return LocalDateTime.now().isBefore(expirationTime);
    }
    
    public void updateLastPing() {
        this.lastPing = LocalDateTime.now();
    }
    
    public void complete() {
        this.isCompleted = true;
        this.endTime = LocalDateTime.now();
        
        if (this.startTime != null) {
            this.hoursAccrued = ChronoUnit.MINUTES.between(this.startTime, this.endTime) / 60.0;
        }
    }
    
    @PrePersist
    protected void onCreate() {
        this.startTime = LocalDateTime.now();
        this.lastPing = LocalDateTime.now();
    }
}
