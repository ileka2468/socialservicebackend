package com.bridgepointsocialservices.bps_backend.payment.dto;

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
public class SubscriptionDto {
    private UUID id;
    private UUID userId;
    private UUID tierId;
    private String tierName;
    private String tierDescription;
    private Integer hoursLimit;
    private BigDecimal hoursUsed;
    private BigDecimal price;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String stripeSubscriptionId;
    private String stripeCustomerId;
}
