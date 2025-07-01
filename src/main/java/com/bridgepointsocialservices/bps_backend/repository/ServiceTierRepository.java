package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.service.ServiceTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServiceTierRepository extends JpaRepository<ServiceTier, UUID> {
    
    Optional<ServiceTier> findByName(String name);
    
    List<ServiceTier> findByPriceLessThanEqual(BigDecimal price);
    
    List<ServiceTier> findByHoursLimitGreaterThanEqual(Integer hoursLimit);
    
    List<ServiceTier> findAllByOrderByPriceAsc();
}
