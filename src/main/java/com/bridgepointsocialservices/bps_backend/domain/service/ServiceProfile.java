package com.bridgepointsocialservices.bps_backend.domain.service;

import com.bridgepointsocialservices.bps_backend.domain.user.User;
import jakarta.persistence.*;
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
@Entity
@Table(name = "service_profiles")
public class ServiceProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @OneToOne
    @JoinColumn(name = "id")
    @MapsId
    private User user;
    
    @Column(name = "case_number")
    private String caseNumber;
    
    @Column(name = "required_hours")
    private Integer requiredHours;
    
    @Column(name = "completed_hours", precision = 10, scale = 2)
    private BigDecimal completedHours;
    
    @Column(name = "deadline")
    private LocalDateTime deadline;
    
    @Column(name = "supervisor_email")
    private String supervisorEmail;
    
    private String organization;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (completedHours == null) {
            completedHours = BigDecimal.ZERO;
        }
        if (requiredHours == null) {
            requiredHours = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void addCompletedHours(BigDecimal hours) {
        if (this.completedHours == null) {
            this.completedHours = hours;
        } else {
            this.completedHours = this.completedHours.add(hours);
        }
    }
    
    public boolean isServiceCompleted() {
        if (requiredHours == null || requiredHours <= 0 || completedHours == null) {
            return false;
        }
        return completedHours.compareTo(BigDecimal.valueOf(requiredHours)) >= 0;
    }
}
