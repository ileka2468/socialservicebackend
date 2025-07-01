package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.service.ServiceProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServiceProfileRepository extends JpaRepository<ServiceProfile, UUID> {
    
    Optional<ServiceProfile> findByUserId(UUID userId);
    
    @Query("SELECT sp FROM ServiceProfile sp WHERE sp.deadline < :currentDate AND sp.completedHours < sp.requiredHours")
    List<ServiceProfile> findOverdueProfiles(LocalDateTime currentDate);
    
    @Query("SELECT sp FROM ServiceProfile sp WHERE sp.deadline BETWEEN :startDate AND :endDate")
    List<ServiceProfile> findByDeadlineRange(LocalDateTime startDate, LocalDateTime endDate);
}
