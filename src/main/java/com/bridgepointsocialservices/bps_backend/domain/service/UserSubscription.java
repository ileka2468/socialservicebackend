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
@Table(name = "user_subscriptions")
public class UserSubscription {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id")
    private ServiceTier tier;
    
    @Column(name = "hours_used", precision = 10, scale = 2)
    private BigDecimal hoursUsed;
    
    private Boolean active;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "stripe_subscription_id")
    private String stripeSubscriptionId;
    
    @Column(name = "stripe_customer_id")
    private String stripeCustomerId;
    
    @Column(name = "payment_failed")
    private Boolean paymentFailed;
    
    @Column(name = "renewal_scheduled")
    private Boolean renewalScheduled;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (hoursUsed == null) {
            hoursUsed = BigDecimal.ZERO;
        }
        if (active == null) {
            active = true;
        }
        if (paymentFailed == null) {
            paymentFailed = false;
        }
        if (renewalScheduled == null) {
            renewalScheduled = true;
        }
    }
    
    public void addUsedHours(BigDecimal hours) {
        if (this.hoursUsed == null) {
            this.hoursUsed = hours;
        } else {
            this.hoursUsed = this.hoursUsed.add(hours);
        }
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean hasAvailableHours(BigDecimal requestedHours) {
        if (!active || isExpired()) {
            return false;
        }
        
        if (tier == null || tier.getHoursLimit() == null) {
            return false;
        }
        
        BigDecimal remainingHours = BigDecimal.valueOf(tier.getHoursLimit()).subtract(hoursUsed);
        return remainingHours.compareTo(requestedHours) >= 0;
    }
}
