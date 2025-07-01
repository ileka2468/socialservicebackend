package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.Course;
import com.bridgepointsocialservices.bps_backend.domain.education.CourseEnrollment;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.education.CourseEnrollmentDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.CourseEnrollmentRepository;
import com.bridgepointsocialservices.bps_backend.repository.CourseRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseEnrollmentService {
    
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    
    public List<CourseEnrollmentDto> getUserEnrollments(UUID userId) {
        return enrollmentRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public List<CourseEnrollmentDto> getCourseEnrollments(UUID courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public CourseEnrollmentDto getEnrollment(UUID userId, UUID courseId) {
        CourseEnrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        
        return mapToDto(enrollment);
    }
    
    @Transactional
    public CourseEnrollmentDto enrollUserInCourse(UUID userId, UUID courseId) {
        // Check if user is already enrolled
        if (enrollmentRepository.existsByUserIdAndCourseId(userId, courseId)) {
            CourseEnrollment existingEnrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
            
            // Update last accessed time
            existingEnrollment.setLastAccessedAt(LocalDateTime.now());
            return mapToDto(enrollmentRepository.save(existingEnrollment));
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        
        CourseEnrollment enrollment = CourseEnrollment.builder()
                .user(user)
                .course(course)
                .build();
        
        CourseEnrollment savedEnrollment = enrollmentRepository.save(enrollment);
        return mapToDto(savedEnrollment);
    }
    
    @Transactional
    public CourseEnrollmentDto updateLastAccessed(UUID userId, UUID courseId) {
        CourseEnrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        
        enrollment.setLastAccessedAt(LocalDateTime.now());
        return mapToDto(enrollmentRepository.save(enrollment));
    }
    
    @Transactional
    public CourseEnrollmentDto markCourseAsCompleted(UUID userId, UUID courseId) {
        CourseEnrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        
        if (enrollment.getCompletedAt() == null) {
            enrollment.setCompletedAt(LocalDateTime.now());
            enrollment.setLastAccessedAt(LocalDateTime.now());
        }
        
        return mapToDto(enrollmentRepository.save(enrollment));
    }
    
    private CourseEnrollmentDto mapToDto(CourseEnrollment enrollment) {
        return CourseEnrollmentDto.builder()
                .id(enrollment.getId())
                .userId(enrollment.getUser().getId())
                .userName(enrollment.getUser().getFirstName() + " " + enrollment.getUser().getLastName())
                .courseId(enrollment.getCourse().getId())
                .courseName(enrollment.getCourse().getTitle())
                .enrolledAt(enrollment.getEnrolledAt())
                .lastAccessedAt(enrollment.getLastAccessedAt())
                .completedAt(enrollment.getCompletedAt())
                .completed(enrollment.isCompleted())
                .build();
    }
}
