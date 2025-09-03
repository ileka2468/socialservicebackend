package com.bridgepointsocialservices.bps_backend.service.activity;

import com.bridgepointsocialservices.bps_backend.domain.activity.Activity;
import com.bridgepointsocialservices.bps_backend.domain.activity.ActivitySession;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.activity.ActivityDto;
import com.bridgepointsocialservices.bps_backend.dto.activity.ActivitySessionDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ActivityRepository;
import com.bridgepointsocialservices.bps_backend.repository.ActivitySessionRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivitySessionRepository sessionRepository;
    private final UserRepository userRepository;

    public List<ActivityDto> getAllActivities() {
        List<Activity> activities = activityRepository.findByActiveTrue();
        return activities.stream()
                .map(this::mapToActivityDto)
                .collect(Collectors.toList());
    }

    public ActivityDto getActivity(UUID activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        return mapToActivityDto(activity);
    }

    public ActivityDto getActivityByType(String type) {
        Activity activity = activityRepository.findByType(type)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found for type: " + type));
        return mapToActivityDto(activity);
    }

    @Transactional
    public UUID startSession(UUID activityId, UUID userId, String notes) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Check if there are any active sessions
        LocalDateTime activeSince = LocalDateTime.now().minusHours(24);
        List<ActivitySession> activeSessions = sessionRepository.findActiveSessions(userId, activeSince);
        
        // Only create a new session if there are no active ones
        if (activeSessions.isEmpty()) {
            ActivitySession session = ActivitySession.builder()
                    .activity(activity)
                    .user(user)
                    .notes(notes)
                    .build();
            
            ActivitySession savedSession = sessionRepository.save(session);
            return savedSession.getId();
        } else {
            return activeSessions.get(0).getId();
        }
    }
    
    @Transactional
    public void updateSessionTime(UUID sessionId) {
        ActivitySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
                
        if (!session.getIsCompleted()) {
            session.updateLastPing();
            sessionRepository.save(session);
        }
    }
    
    @Transactional
    public boolean isSessionValid(UUID sessionId) {
        ActivitySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
                
        return !session.getIsCompleted() && session.isActive();
    }
    
    @Transactional
    public boolean resumeSession(UUID sessionId) {
        ActivitySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
                
        if (session.getIsCompleted()) {
            return false;
        }
        
        session.updateLastPing();
        sessionRepository.save(session);
        return true;
    }
    
    @Transactional
    public double completeSession(UUID sessionId, String notes) {
        ActivitySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
                
        if (session.getIsCompleted()) {
            return session.getHoursAccrued() != null ? session.getHoursAccrued() : 0.0;
        }
        
        if (notes != null) {
            session.setNotes(notes);
        }
        
        session.complete();
        sessionRepository.save(session);
        
        return session.getHoursAccrued() != null ? session.getHoursAccrued() : 0.0;
    }
    
    public List<ActivitySessionDto> getUserSessions(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                
        List<ActivitySession> sessions = sessionRepository.findByUser(user);
        return sessions.stream()
                .map(this::mapToSessionDto)
                .collect(Collectors.toList());
    }
    
    public Double getUserTotalHours(UUID userId) {
        Double totalHours = sessionRepository.getTotalHoursForUser(userId);
        return totalHours != null ? totalHours : 0.0;
    }
    
    @Transactional
    public ActivitySessionDto createSession(UUID activityId, String status, Authentication authentication) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        ActivitySession session = ActivitySession.builder()
                .activity(activity)
                .user(user)
                .build();
        
        ActivitySession savedSession = sessionRepository.save(session);
        return mapToSessionDto(savedSession);
    }

    private ActivityDto mapToActivityDto(Activity activity) {
        return ActivityDto.builder()
                .id(activity.getId())
                .name(activity.getName())
                .type(activity.getType())
                .description(activity.getDescription())
                .active(activity.getActive())
                .hoursRequired(activity.getHoursRequired())
                .build();
    }
    
    private ActivitySessionDto mapToSessionDto(ActivitySession session) {
        return ActivitySessionDto.builder()
                .id(session.getId())
                .activityId(session.getActivity().getId())
                .activityName(session.getActivity().getName())
                .userId(session.getUser().getId())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .hoursAccrued(session.getHoursAccrued())
                .isCompleted(session.getIsCompleted())
                .notes(session.getNotes())
                .build();
    }
}
