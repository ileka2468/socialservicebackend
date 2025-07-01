package com.bridgepointsocialservices.bps_backend.service.activity;

import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity;
import com.bridgepointsocialservices.bps_backend.domain.activity.CleanupActivity.Status;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.activity.CleanupActivityDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.CleanupActivityRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import com.bridgepointsocialservices.bps_backend.service.user.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CleanupActivityService {

    private final CleanupActivityRepository cleanupRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public List<CleanupActivityDto> getUserCleanupActivities(UUID userId) {
        return cleanupRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Page<CleanupActivityDto> getUserCleanupActivities(UUID userId, Pageable pageable) {
        return cleanupRepository.findByUserId(userId, pageable)
                .map(this::mapToDto);
    }

    public CleanupActivityDto getCleanupActivityById(UUID id) {
        CleanupActivity activity = cleanupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cleanup activity not found"));
        return mapToDto(activity);
    }

    @Transactional
    public CleanupActivityDto createCleanupActivity(CleanupActivityDto dto, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        CleanupActivity activity = CleanupActivity.builder()
                .user(user)
                .locationName(dto.getLocationName())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .startTime(LocalDateTime.now())
                .status(Status.PENDING)
                .trashTypes(dto.getTrashTypes())
                .build();
        
        return mapToDto(cleanupRepository.save(activity));
    }
    
    @Transactional
    public CleanupActivityDto completeCleanupActivity(UUID id, CleanupActivityDto dto, UUID userId) {
        CleanupActivity activity = cleanupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cleanup activity not found"));
        
        // Verify the user owns this activity
        if (!activity.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User does not own this cleanup activity");
        }
        
        // Can only complete if in PENDING state
        if (activity.getStatus() != Status.PENDING) {
            throw new IllegalArgumentException("Cleanup activity is already completed or verified");
        }
        
        activity.setEndTime(LocalDateTime.now());
        activity.calculateDuration();
        activity.setTrashWeightKg(dto.getTrashWeightKg());
        activity.setTrashTypes(dto.getTrashTypes());
        
        return mapToDto(cleanupRepository.save(activity));
    }
    
    @Transactional
    public CleanupActivityDto verifyCleanupActivity(UUID id, String notes, boolean approved) {
        CleanupActivity activity = cleanupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cleanup activity not found"));
        
        activity.setStatus(approved ? Status.VERIFIED : Status.REJECTED);
        activity.setVerificationNotes(notes);
        
        CleanupActivity savedActivity = cleanupRepository.save(activity);
        
        // If verified, update user's service hours
        if (approved) {
            // Logic to update service hours could go here or in a separate service
        }
        
        return mapToDto(savedActivity);
    }

    public List<CleanupActivityDto> getPendingVerifications() {
        return cleanupRepository.findByStatus(Status.PENDING).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public Page<CleanupActivityDto> getPendingVerifications(Pageable pageable) {
        return cleanupRepository.findByStatus(Status.PENDING, pageable)
                .map(this::mapToDto);
    }
    
    public Map<String, Object> getCleanupStatistics() {
        Double totalTrash = cleanupRepository.getTotalTrashCollected();
        Integer totalMinutes = cleanupRepository.getTotalCleanupMinutes();
        Long activeUsers = cleanupRepository.getNumberOfActiveCleanupUsers();
        
        return Map.of(
            "totalTrashCollected", totalTrash != null ? totalTrash : 0,
            "totalCleanupMinutes", totalMinutes != null ? totalMinutes : 0,
            "activeUsers", activeUsers != null ? activeUsers : 0
        );
    }

    private CleanupActivityDto mapToDto(CleanupActivity activity) {
        return CleanupActivityDto.builder()
                .id(activity.getId())
                .userId(activity.getUser().getId())
                .userName(activity.getUser().getFirstName() + " " + activity.getUser().getLastName())
                .locationName(activity.getLocationName())
                .latitude(activity.getLatitude())
                .longitude(activity.getLongitude())
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .durationMinutes(activity.getDurationMinutes())
                .status(activity.getStatus())
                .verificationNotes(activity.getVerificationNotes())
                .trashWeightKg(activity.getTrashWeightKg())
                .trashTypes(activity.getTrashTypes())
                .createdAt(activity.getCreatedAt())
                .updatedAt(activity.getUpdatedAt())
                .build();
    }
}
