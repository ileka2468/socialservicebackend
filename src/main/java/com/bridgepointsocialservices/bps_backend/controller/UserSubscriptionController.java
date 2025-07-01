package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.UserSubscriptionDto;
import com.bridgepointsocialservices.bps_backend.service.UserSubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class UserSubscriptionController {
    
    private final UserSubscriptionService userSubscriptionService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserSubscriptionDto>> getSubscriptionsByUserId(@PathVariable UUID userId) {
        List<UserSubscriptionDto> subscriptions = userSubscriptionService.getSubscriptionsByUserId(userId);
        return ResponseEntity.ok(subscriptions);
    }
    
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<UserSubscriptionDto> getActiveSubscription(@PathVariable UUID userId) {
        UserSubscriptionDto subscription = userSubscriptionService.getActiveSubscription(userId);
        return ResponseEntity.ok(subscription);
    }
    
    @GetMapping("/{subscriptionId}")
    public ResponseEntity<UserSubscriptionDto> getSubscriptionById(@PathVariable UUID subscriptionId) {
        UserSubscriptionDto subscription = userSubscriptionService.getSubscriptionById(subscriptionId);
        return ResponseEntity.ok(subscription);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSubscriptionDto> createSubscription(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString((String) request.get("userId"));
        UUID tierId = UUID.fromString((String) request.get("tierId"));
        LocalDateTime expiresAt = request.containsKey("expiresAt") ? LocalDateTime.parse((String) request.get("expiresAt")) : null;
        
        UserSubscriptionDto createdSubscription = userSubscriptionService.createSubscription(userId, tierId, expiresAt);
        return ResponseEntity.ok(createdSubscription);
    }
    
    @PutMapping("/{subscriptionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSubscriptionDto> updateSubscription(
            @PathVariable UUID subscriptionId,
            @RequestBody Map<String, Object> request) {
        
        UUID tierId = request.containsKey("tierId") ? UUID.fromString((String) request.get("tierId")) : null;
        Boolean active = request.containsKey("active") ? (Boolean) request.get("active") : null;
        LocalDateTime expiresAt = request.containsKey("expiresAt") ? LocalDateTime.parse((String) request.get("expiresAt")) : null;
        
        UserSubscriptionDto updatedSubscription = userSubscriptionService.updateSubscription(subscriptionId, tierId, active, expiresAt);
        return ResponseEntity.ok(updatedSubscription);
    }
    
    @PatchMapping("/{subscriptionId}/hours")
    public ResponseEntity<UserSubscriptionDto> updateHoursUsed(
            @PathVariable UUID subscriptionId,
            @RequestBody Map<String, Object> request) {
        
        BigDecimal additionalHours = new BigDecimal(request.get("additionalHours").toString());
        
        UserSubscriptionDto updatedSubscription = userSubscriptionService.updateHoursUsed(subscriptionId, additionalHours);
        return ResponseEntity.ok(updatedSubscription);
    }
    
    @PatchMapping("/{subscriptionId}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancelSubscription(@PathVariable UUID subscriptionId) {
        userSubscriptionService.cancelSubscription(subscriptionId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserSubscriptionDto>> getActiveSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<UserSubscriptionDto> subscriptions = userSubscriptionService.getActiveSubscriptions(PageRequest.of(page, size));
        return ResponseEntity.ok(subscriptions);
    }
    
    @PostMapping("/deactivate-expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserSubscriptionDto>> deactivateExpiredSubscriptions() {
        List<UserSubscriptionDto> deactivatedSubscriptions = userSubscriptionService.deactivateExpiredSubscriptions();
        return ResponseEntity.ok(deactivatedSubscriptions);
    }
}
