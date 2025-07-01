package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity;
import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity.Status;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.CleanupActivityDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.CleanupActivityRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service("legacyCleanupActivityService")
@RequiredArgsConstructor
public class CleanupActivityService {
    
    private final CleanupActivityRepository cleanupActivityRepository;
    private final UserRepository userRepository;
    private final ServiceProfileService serviceProfileService;
      @Transactional
    public CleanupActivityDto createCleanupActivity(
            UUID userId, 
            String locationName, 
            BigDecimal latitude, 
            BigDecimal longitude, 
            LocalDateTime startTime,
            BigDecimal trashWeightKg,
            String[] trashTypes,
            String verificationNotes) {
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        CleanupActivity activity = CleanupActivity.builder()
                .user(user)
                .locationName(locationName)
                .latitude(latitude)
                .longitude(longitude)
                .startTime(startTime)
                .trashWeightKg(trashWeightKg)
                .verificationNotes(verificationNotes)
                .status(Status.PENDING)
                .build();
        
        if (trashTypes != null) {
            activity.setTrashTypesFromArray(trashTypes);
        }
        
        CleanupActivity savedActivity = cleanupActivityRepository.save(activity);
        return mapToDto(savedActivity);
    }
    
    @Transactional(readOnly = true)
    public CleanupActivityDto getCleanupActivityById(UUID activityId) {
        CleanupActivity activity = cleanupActivityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Cleanup activity not found"));
        
        return mapToDto(activity);
    }
    
    @Transactional(readOnly = true)
    public List<CleanupActivityDto> getCleanupActivitiesByUserId(UUID userId) {
        List<CleanupActivity> activities = cleanupActivityRepository.findByUserId(userId);
        return activities.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<CleanupActivityDto> getCleanupActivitiesByStatus(Status status, Pageable pageable) {
        Page<CleanupActivity> activities = cleanupActivityRepository.findByStatus(status, pageable);
        return activities.map(this::mapToDto);
    }
    
    @Transactional(readOnly = true)
    public List<CleanupActivityDto> getCleanupActivitiesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<CleanupActivity> activities = cleanupActivityRepository.findByDateRange(startDate, endDate);
        return activities.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
      @Transactional
    public CleanupActivityDto updateCleanupActivity(
            UUID activityId,
            LocalDateTime endTime,
            BigDecimal trashWeightKg,
            String verificationNotes,
            String[] trashTypes) {
        
        CleanupActivity activity = cleanupActivityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Cleanup activity not found"));
        
        if (activity.getStatus() != Status.PENDING) {
            throw new IllegalStateException("Cannot update a verified or rejected cleanup activity");
        }
        
        if (endTime != null) {
            activity.setEndTime(endTime);
            activity.calculateDuration();
        }
        
        if (trashWeightKg != null) {
            activity.setTrashWeightKg(trashWeightKg);
        }
        
        if (verificationNotes != null) {
            activity.setVerificationNotes(verificationNotes);
        }
        
        if (trashTypes != null) {
            activity.setTrashTypesFromArray(trashTypes);
        }
        
        CleanupActivity updatedActivity = cleanupActivityRepository.save(activity);
        return mapToDto(updatedActivity);
    }
      @Transactional
    public CleanupActivityDto reviewCleanupActivity(UUID activityId, UUID reviewerId, Status status, String verificationNotes) {
        CleanupActivity activity = cleanupActivityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Cleanup activity not found"));
        
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found"));
        
        if (!reviewer.isAdmin()) {
            throw new IllegalArgumentException("Only admins can review cleanup activities");
        }
        
        activity.setStatus(status);
        activity.setVerificationNotes(verificationNotes);
        // We don't have reviewer and reviewedAt fields in the entity,
        // so we'll just update the activity and save the changes
        
        if (status == Status.VERIFIED) {
            // Calculate service hours based on the activity duration
            if (activity.getEndTime() != null && activity.getStartTime() != null) {
                try {
                    // Try to update the user's service profile with the verified hours
                    BigDecimal hoursSpent = calculateHoursSpent(activity.getStartTime(), activity.getEndTime());
                    serviceProfileService.updateCompletedHours(activity.getUser().getId(), hoursSpent);
                } catch (Exception e) {
                    // If no service profile exists, just continue
                }
            }
        }
        
        CleanupActivity updatedActivity = cleanupActivityRepository.save(activity);
        return mapToDto(updatedActivity);
    }
    
    private BigDecimal calculateHoursSpent(LocalDateTime start, LocalDateTime end) {
        long seconds = java.time.Duration.between(start, end).getSeconds();
        double hours = seconds / 3600.0;
        // Round to 2 decimal places
        return new BigDecimal(String.format("%.2f", hours));
    }
      private CleanupActivityDto mapToDto(CleanupActivity activity) {
        List<String> trashTypesList = new ArrayList<>(activity.getTrashTypes());
        
        return CleanupActivityDto.builder()
                .id(activity.getId())
                .userId(activity.getUser().getId())
                .username(activity.getUser().getUsername())
                .locationName(activity.getLocationName())
                .latitude(activity.getLatitude())
                .longitude(activity.getLongitude())
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .weightInKg(activity.getTrashWeightKg())
                .notes(activity.getVerificationNotes())
                .photoUrls(trashTypesList) // Using trash types as photo URLs for now
                .status(activity.getStatus())
                .createdAt(activity.getCreatedAt())
                .build();
    }
}
