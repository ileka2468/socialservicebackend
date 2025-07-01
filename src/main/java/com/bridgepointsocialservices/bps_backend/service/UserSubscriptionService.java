package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.service.ServiceTier;
import com.bridgepointsocialservices.bps_backend.domain.service.UserSubscription;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.UserSubscriptionDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ServiceTierRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserSubscriptionService {
    
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final UserRepository userRepository;
    private final ServiceTierRepository serviceTierRepository;
    
    @Transactional(readOnly = true)
    public List<UserSubscriptionDto> getSubscriptionsByUserId(UUID userId) {
        List<UserSubscription> subscriptions = userSubscriptionRepository.findByUserId(userId);
        return subscriptions.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public UserSubscriptionDto getActiveSubscription(UUID userId) {
        UserSubscription subscription = userSubscriptionRepository.findByUserIdAndActive(userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription found for user"));
        
        return mapToDto(subscription);
    }
    
    @Transactional(readOnly = true)
    public UserSubscriptionDto getSubscriptionById(UUID subscriptionId) {
        UserSubscription subscription = userSubscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        return mapToDto(subscription);
    }
    
    @Transactional
    public UserSubscriptionDto createSubscription(UUID userId, UUID tierId, LocalDateTime expiresAt) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        ServiceTier tier = serviceTierRepository.findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        
        // Check if user already has an active subscription
        Optional<UserSubscription> existingActive = userSubscriptionRepository.findByUserIdAndActive(userId, true);
        if (existingActive.isPresent()) {
            throw new IllegalStateException("User already has an active subscription");
        }
        
        UserSubscription subscription = UserSubscription.builder()
                .user(user)
                .tier(tier)
                .hoursUsed(BigDecimal.ZERO)
                .active(true)
                .createdAt(LocalDateTime.now())
                .expiresAt(expiresAt)
                .build();
        
        UserSubscription savedSubscription = userSubscriptionRepository.save(subscription);
        return mapToDto(savedSubscription);
    }
    
    @Transactional
    public UserSubscriptionDto updateSubscription(UUID subscriptionId, UUID tierId, Boolean active, LocalDateTime expiresAt) {
        UserSubscription subscription = userSubscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        if (tierId != null) {
            ServiceTier tier = serviceTierRepository.findById(tierId)
                    .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
            subscription.setTier(tier);
        }
        
        if (active != null) {
            subscription.setActive(active);
        }
        
        if (expiresAt != null) {
            subscription.setExpiresAt(expiresAt);
        }
        
        UserSubscription updatedSubscription = userSubscriptionRepository.save(subscription);
        return mapToDto(updatedSubscription);
    }
    
    @Transactional
    public UserSubscriptionDto updateHoursUsed(UUID subscriptionId, BigDecimal additionalHours) {
        UserSubscription subscription = userSubscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        BigDecimal currentHours = subscription.getHoursUsed();
        BigDecimal newTotal = currentHours.add(additionalHours);
        
        // Check if exceeding hours limit
        if (newTotal.compareTo(BigDecimal.valueOf(subscription.getTier().getHoursLimit())) > 0) {
            throw new IllegalStateException("Adding these hours would exceed the subscription limit");
        }
        
        subscription.setHoursUsed(newTotal);
        
        UserSubscription updatedSubscription = userSubscriptionRepository.save(subscription);
        return mapToDto(updatedSubscription);
    }
    
    @Transactional
    public void cancelSubscription(UUID subscriptionId) {
        UserSubscription subscription = userSubscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        subscription.setActive(false);
        userSubscriptionRepository.save(subscription);
    }
    
    @Transactional(readOnly = true)
    public Page<UserSubscriptionDto> getActiveSubscriptions(Pageable pageable) {
        Page<UserSubscription> subscriptions = userSubscriptionRepository.findByActive(true, pageable);
        return subscriptions.map(this::mapToDto);
    }
    
    @Transactional
    public List<UserSubscriptionDto> deactivateExpiredSubscriptions() {
        List<UserSubscription> expiredSubs = userSubscriptionRepository.findExpiredSubscriptions(LocalDateTime.now());
        
        expiredSubs.forEach(subscription -> {
            subscription.setActive(false);
            userSubscriptionRepository.save(subscription);
        });
        
        return expiredSubs.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
      private UserSubscriptionDto mapToDto(UserSubscription subscription) {
        return UserSubscriptionDto.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .username(subscription.getUser().getUsername())
                .tierId(subscription.getTier().getId())
                .tierName(subscription.getTier().getName())
                .tierDescription(subscription.getTier().getDescription())
                .hoursLimit(subscription.getTier().getHoursLimit())
                .hoursUsed(subscription.getHoursUsed())
                .price(subscription.getTier().getPrice())
                .active(subscription.getActive())
                .createdAt(subscription.getCreatedAt())
                .expiresAt(subscription.getExpiresAt())
                .stripeSubscriptionId(subscription.getStripeSubscriptionId())
                .stripeCustomerId(subscription.getStripeCustomerId())
                .build();
    }
}
