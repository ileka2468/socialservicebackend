package com.bridgepointsocialservices.bps_backend.controller;

import com.bridgepointsocialservices.bps_backend.dto.ServiceProfileDto;
import com.bridgepointsocialservices.bps_backend.service.ServiceProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-profiles")
@RequiredArgsConstructor
public class ServiceProfileController {
    
    private final ServiceProfileService serviceProfileService;
    
    @GetMapping("/{profileId}")
    public ResponseEntity<ServiceProfileDto> getProfileById(@PathVariable UUID profileId) {
        ServiceProfileDto profile = serviceProfileService.getProfileById(profileId);
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ServiceProfileDto> getProfileByUserId(@PathVariable UUID userId) {
        ServiceProfileDto profile = serviceProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(profile);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceProfileDto> createProfile(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString((String) request.get("userId"));
        String caseNumber = (String) request.get("caseNumber");
        Integer requiredHours = request.containsKey("requiredHours") ? Integer.valueOf(request.get("requiredHours").toString()) : null;
        BigDecimal completedHours = request.containsKey("completedHours") ? new BigDecimal(request.get("completedHours").toString()) : null;
        LocalDateTime deadline = request.containsKey("deadline") ? LocalDateTime.parse((String) request.get("deadline")) : null;
        String supervisorEmail = (String) request.get("supervisorEmail");
        String organization = (String) request.get("organization");
        
        ServiceProfileDto createdProfile = serviceProfileService.createProfile(
                userId, caseNumber, requiredHours, completedHours, deadline, supervisorEmail, organization);
        
        return ResponseEntity.ok(createdProfile);
    }
    
    @PutMapping("/{profileId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceProfileDto> updateProfile(
            @PathVariable UUID profileId,
            @RequestBody Map<String, Object> request) {
        
        String caseNumber = (String) request.get("caseNumber");
        Integer requiredHours = request.containsKey("requiredHours") ? Integer.valueOf(request.get("requiredHours").toString()) : null;
        BigDecimal completedHours = request.containsKey("completedHours") ? new BigDecimal(request.get("completedHours").toString()) : null;
        LocalDateTime deadline = request.containsKey("deadline") ? LocalDateTime.parse((String) request.get("deadline")) : null;
        String supervisorEmail = (String) request.get("supervisorEmail");
        String organization = (String) request.get("organization");
        
        ServiceProfileDto updatedProfile = serviceProfileService.updateProfile(
                profileId, caseNumber, requiredHours, completedHours, deadline, supervisorEmail, organization);
        
        return ResponseEntity.ok(updatedProfile);
    }
    
    @PatchMapping("/{profileId}/hours")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceProfileDto> updateCompletedHours(
            @PathVariable UUID profileId,
            @RequestBody Map<String, Object> request) {
        
        BigDecimal additionalHours = new BigDecimal(request.get("additionalHours").toString());
        
        ServiceProfileDto updatedProfile = serviceProfileService.updateCompletedHours(profileId, additionalHours);
        return ResponseEntity.ok(updatedProfile);
    }
    
    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ServiceProfileDto>> getOverdueProfiles() {
        List<ServiceProfileDto> overdueProfiles = serviceProfileService.getOverdueProfiles();
        return ResponseEntity.ok(overdueProfiles);
    }
}
