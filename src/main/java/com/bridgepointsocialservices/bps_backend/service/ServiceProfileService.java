package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.service.ServiceProfile;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.ServiceProfileDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ServiceProfileRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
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
public class ServiceProfileService {
    
    private final ServiceProfileRepository serviceProfileRepository;
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public ServiceProfileDto getProfileById(UUID profileId) {
        ServiceProfile profile = serviceProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Service profile not found"));
        
        return mapToDto(profile);
    }
    
    @Transactional(readOnly = true)
    public ServiceProfileDto getProfileByUserId(UUID userId) {
        ServiceProfile profile = serviceProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Service profile not found for user"));
        
        return mapToDto(profile);
    }
    
    @Transactional
    public ServiceProfileDto createProfile(
            UUID userId,
            String caseNumber,
            Integer requiredHours,
            BigDecimal completedHours,
            LocalDateTime deadline,
            String supervisorEmail,
            String organization) {
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (serviceProfileRepository.findByUserId(userId).isPresent()) {
            throw new IllegalStateException("User already has a service profile");
        }
        
        ServiceProfile profile = ServiceProfile.builder()
                .user(user)
                .caseNumber(caseNumber)
                .requiredHours(requiredHours)
                .completedHours(completedHours != null ? completedHours : BigDecimal.ZERO)
                .deadline(deadline)
                .supervisorEmail(supervisorEmail)
                .organization(organization)
                .createdAt(LocalDateTime.now())
                .build();
        
        ServiceProfile savedProfile = serviceProfileRepository.save(profile);
        return mapToDto(savedProfile);
    }
    
    @Transactional
    public ServiceProfileDto updateProfile(
            UUID profileId,
            String caseNumber,
            Integer requiredHours,
            BigDecimal completedHours,
            LocalDateTime deadline,
            String supervisorEmail,
            String organization) {
        
        ServiceProfile profile = serviceProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Service profile not found"));
        
        if (caseNumber != null) {
            profile.setCaseNumber(caseNumber);
        }
        
        if (requiredHours != null) {
            profile.setRequiredHours(requiredHours);
        }
        
        if (completedHours != null) {
            profile.setCompletedHours(completedHours);
        }
        
        if (deadline != null) {
            profile.setDeadline(deadline);
        }
        
        if (supervisorEmail != null) {
            profile.setSupervisorEmail(supervisorEmail);
        }
        
        if (organization != null) {
            profile.setOrganization(organization);
        }
        
        ServiceProfile updatedProfile = serviceProfileRepository.save(profile);
        return mapToDto(updatedProfile);
    }
    
    @Transactional
    public ServiceProfileDto updateCompletedHours(UUID profileId, BigDecimal additionalHours) {
        ServiceProfile profile = serviceProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Service profile not found"));
        
        BigDecimal currentHours = profile.getCompletedHours() != null ? profile.getCompletedHours() : BigDecimal.ZERO;
        BigDecimal newHours = currentHours.add(additionalHours);
        
        profile.setCompletedHours(newHours);
        
        ServiceProfile updatedProfile = serviceProfileRepository.save(profile);
        return mapToDto(updatedProfile);
    }
    
    @Transactional(readOnly = true)
    public List<ServiceProfileDto> getOverdueProfiles() {
        List<ServiceProfile> profiles = serviceProfileRepository.findOverdueProfiles(LocalDateTime.now());
        return profiles.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    private ServiceProfileDto mapToDto(ServiceProfile profile) {
        return ServiceProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .username(profile.getUser().getUsername())
                .caseNumber(profile.getCaseNumber())
                .requiredHours(profile.getRequiredHours())
                .completedHours(profile.getCompletedHours())
                .deadline(profile.getDeadline())
                .supervisorEmail(profile.getSupervisorEmail())
                .organization(profile.getOrganization())
                .createdAt(profile.getCreatedAt())
                .build();
    }
}
