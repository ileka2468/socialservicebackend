package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.service.ServiceTier;
import com.bridgepointsocialservices.bps_backend.dto.ServiceTierDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ServiceTierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceTierService {
    
    private final ServiceTierRepository serviceTierRepository;
    
    @Transactional(readOnly = true)
    public List<ServiceTierDto> getAllTiers() {
        List<ServiceTier> tiers = serviceTierRepository.findAllByOrderByPriceAsc();
        return tiers.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ServiceTierDto getTierById(UUID tierId) {
        ServiceTier tier = serviceTierRepository.findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        
        return mapToDto(tier);
    }
    
    @Transactional(readOnly = true)
    public ServiceTierDto getTierByName(String name) {
        ServiceTier tier = serviceTierRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        
        return mapToDto(tier);
    }
    
    @Transactional
    public ServiceTierDto createTier(String name, String description, Integer hoursLimit, BigDecimal price) {
        if (serviceTierRepository.findByName(name).isPresent()) {
            throw new IllegalStateException("Service tier with this name already exists");
        }
        
        ServiceTier tier = ServiceTier.builder()
                .name(name)
                .description(description)
                .hoursLimit(hoursLimit)
                .price(price)
                .createdAt(LocalDateTime.now())
                .build();
        
        ServiceTier savedTier = serviceTierRepository.save(tier);
        return mapToDto(savedTier);
    }
    
    @Transactional
    public ServiceTierDto updateTier(UUID tierId, String name, String description, Integer hoursLimit, BigDecimal price) {
        ServiceTier tier = serviceTierRepository.findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        
        if (name != null) {
            // Check if updated name conflicts with an existing tier
            serviceTierRepository.findByName(name)
                    .ifPresent(existingTier -> {
                        if (!existingTier.getId().equals(tierId)) {
                            throw new IllegalStateException("Another service tier with this name already exists");
                        }
                    });
            tier.setName(name);
        }
        
        if (description != null) {
            tier.setDescription(description);
        }
        
        if (hoursLimit != null) {
            tier.setHoursLimit(hoursLimit);
        }
        
        if (price != null) {
            tier.setPrice(price);
        }
        
        ServiceTier updatedTier = serviceTierRepository.save(tier);
        return mapToDto(updatedTier);
    }
    
    @Transactional
    public void deleteTier(UUID tierId) {
        if (!serviceTierRepository.existsById(tierId)) {
            throw new ResourceNotFoundException("Service tier not found");
        }
        
        serviceTierRepository.deleteById(tierId);
    }
    
    private ServiceTierDto mapToDto(ServiceTier tier) {
        return ServiceTierDto.builder()
                .id(tier.getId())
                .name(tier.getName())
                .description(tier.getDescription())
                .hoursLimit(tier.getHoursLimit())
                .price(tier.getPrice())
                .createdAt(tier.getCreatedAt())
                .build();
    }
}
