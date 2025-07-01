package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity;
import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CleanupActivityRepository extends JpaRepository<CleanupActivity, UUID> {
    
    List<CleanupActivity> findByUserId(UUID userId);
    
    Page<CleanupActivity> findByUserId(UUID userId, Pageable pageable);
    
    List<CleanupActivity> findByStatus(Status status);
    
    Page<CleanupActivity> findByStatus(Status status, Pageable pageable);
    
    @Query("SELECT ca FROM CleanupActivity ca WHERE ca.status = :status AND ca.user.id = :userId")
    List<CleanupActivity> findByStatusAndUserId(Status status, UUID userId);
    
    @Query("SELECT ca FROM CleanupActivity ca WHERE ca.startTime >= :startDate AND ca.startTime <= :endDate")
    List<CleanupActivity> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT SUM(ca.trashWeightKg) FROM CleanupActivity ca WHERE ca.status = 'VERIFIED'")
    Double getTotalTrashCollected();
    
    @Query("SELECT SUM(ca.durationMinutes) FROM CleanupActivity ca WHERE ca.status = 'VERIFIED'")
    Integer getTotalCleanupMinutes();
    
    @Query("SELECT COUNT(DISTINCT ca.user.id) FROM CleanupActivity ca WHERE ca.status = 'VERIFIED'")
    Long getNumberOfActiveCleanupUsers();
}
