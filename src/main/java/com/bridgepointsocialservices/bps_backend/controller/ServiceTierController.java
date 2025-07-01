package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.ServiceTierDto;
import com.bridgepointsocialservices.bps_backend.service.ServiceTierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-tiers")
@RequiredArgsConstructor
public class ServiceTierController {
    
    private final ServiceTierService serviceTierService;
    
    @GetMapping
    public ResponseEntity<List<ServiceTierDto>> getAllTiers() {
        List<ServiceTierDto> tiers = serviceTierService.getAllTiers();
        return ResponseEntity.ok(tiers);
    }
    
    @GetMapping("/{tierId}")
    public ResponseEntity<ServiceTierDto> getTierById(@PathVariable UUID tierId) {
        ServiceTierDto tier = serviceTierService.getTierById(tierId);
        return ResponseEntity.ok(tier);
    }
    
    @GetMapping("/name/{name}")
    public ResponseEntity<ServiceTierDto> getTierByName(@PathVariable String name) {
        ServiceTierDto tier = serviceTierService.getTierByName(name);
        return ResponseEntity.ok(tier);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceTierDto> createTier(@RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        Integer hoursLimit = Integer.valueOf(request.get("hoursLimit").toString());
        BigDecimal price = new BigDecimal(request.get("price").toString());
        
        ServiceTierDto createdTier = serviceTierService.createTier(name, description, hoursLimit, price);
        return ResponseEntity.ok(createdTier);
    }
    
    @PutMapping("/{tierId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceTierDto> updateTier(
            @PathVariable UUID tierId,
            @RequestBody Map<String, Object> request) {
        
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        Integer hoursLimit = request.containsKey("hoursLimit") ? Integer.valueOf(request.get("hoursLimit").toString()) : null;
        BigDecimal price = request.containsKey("price") ? new BigDecimal(request.get("price").toString()) : null;
        
        ServiceTierDto updatedTier = serviceTierService.updateTier(tierId, name, description, hoursLimit, price);
        return ResponseEntity.ok(updatedTier);
    }
    
    @DeleteMapping("/{tierId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTier(@PathVariable UUID tierId) {
        serviceTierService.deleteTier(tierId);
        return ResponseEntity.noContent().build();
    }
}
