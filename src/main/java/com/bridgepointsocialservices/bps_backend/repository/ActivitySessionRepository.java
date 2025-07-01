package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.activity.Activity;
import com.bridgepointsocialservices.bps_backend.domain.activity.ActivitySession;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivitySessionRepository extends JpaRepository<ActivitySession, UUID> {
    
    List<ActivitySession> findByUser(User user);
    
    List<ActivitySession> findByActivity(Activity activity);
    
    @Query("SELECT s FROM ActivitySession s WHERE s.user.id = :userId AND s.isCompleted = false " +
           "AND s.lastPing > :activeSince ORDER BY s.startTime DESC")
    List<ActivitySession> findActiveSessions(@Param("userId") UUID userId, @Param("activeSince") LocalDateTime activeSince);
    
    @Query("SELECT SUM(s.hoursAccrued) FROM ActivitySession s WHERE s.user.id = :userId AND s.isCompleted = true")
    Double getTotalHoursForUser(@Param("userId") UUID userId);
    
    @Query("SELECT SUM(s.hoursAccrued) FROM ActivitySession s WHERE s.activity.id = :activityId AND s.isCompleted = true")
    Double getTotalHoursForActivity(@Param("activityId") UUID activityId);
    
    Optional<ActivitySession> findByIdAndUser(UUID id, User user);
}
