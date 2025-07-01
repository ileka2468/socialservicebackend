package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.service.UserSubscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, UUID> {
    
    List<UserSubscription> findByUserId(UUID userId);
    
    Optional<UserSubscription> findByUserIdAndActive(UUID userId, boolean active);
    
    Page<UserSubscription> findByActive(boolean active, Pageable pageable);
    
    @Query("SELECT COUNT(us) FROM UserSubscription us WHERE us.active = true")
    Long countActive();
    
    @Query("SELECT COUNT(us) FROM UserSubscription us WHERE us.user.id = :userId AND us.active = true")
    Long countActiveByUserId(UUID userId);
    
    @Query("SELECT us FROM UserSubscription us WHERE us.expiresAt < :currentDate AND us.active = true")
    List<UserSubscription> findExpiredSubscriptions(LocalDateTime currentDate);
    
    @Query("SELECT us FROM UserSubscription us WHERE us.expiresAt BETWEEN :startDate AND :endDate AND us.active = true")
    List<UserSubscription> findSubscriptionsExpiringBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT us FROM UserSubscription us WHERE us.user.id = :userId AND us.tier.id = :tierId")
    List<UserSubscription> findByUserIdAndTierId(UUID userId, UUID tierId);
    
    @Query("SELECT us FROM UserSubscription us WHERE us.stripeSubscriptionId = :stripeSubscriptionId")
    Optional<UserSubscription> findByStripeSubscriptionId(String stripeSubscriptionId);
}
