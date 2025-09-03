package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.Course;
import com.bridgepointsocialservices.bps_backend.domain.enums.CourseStatus;
import com.bridgepointsocialservices.bps_backend.dto.education.CourseDto;
import com.bridgepointsocialservices.bps_backend.dto.education.CourseProgressDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.CourseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final ChapterService chapterService;
    private final UserProgressService userProgressService;

    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::mapToCourseDto)
                .collect(Collectors.toList());
    }

    public List<CourseDto> getPublishedCourses() {
        return courseRepository.findByStatus(CourseStatus.ARCHIVED).stream()
                .map(this::mapToCourseDto)
                .collect(Collectors.toList());
    }

    public CourseDto getCourseById(UUID courseId, UUID userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        CourseDto courseDto = mapToCourseDto(course);
        
        // Add progress information for the user
        if (userId != null) {
            CourseProgressDto progress = userProgressService.getCourseProgress(courseId, userId);
            courseDto.setProgress(progress);
        }
        
        return courseDto;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CourseDto createCourse(CourseDto courseDto, UUID createdBy) {
        Course course = Course.builder()
                .title(courseDto.getTitle())
                .description(courseDto.getDescription())
                .status(CourseStatus.DRAFT)
                .createdBy(createdBy)
                .chapters(new ArrayList<>())
                .build();

        Course savedCourse = courseRepository.save(course);
        return mapToCourseDto(savedCourse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CourseDto updateCourse(UUID courseId, CourseDto courseDto) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        course.setStatus(courseDto.getStatus());
        course.setUpdatedAt(LocalDateTime.now());

        Course updatedCourse = courseRepository.save(course);
        return mapToCourseDto(updatedCourse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteCourse(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        
        // Delete all chapters, which will cascade to lessons and content
        courseRepository.delete(course);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CourseDto publishCourse(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        course.setStatus(CourseStatus.ARCHIVED);
        course.setUpdatedAt(LocalDateTime.now());

        Course updatedCourse = courseRepository.save(course);
        return mapToCourseDto(updatedCourse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CourseDto archiveCourse(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        course.setStatus(CourseStatus.DRAFT);
        course.setUpdatedAt(LocalDateTime.now());

        Course updatedCourse = courseRepository.save(course);
        return mapToCourseDto(updatedCourse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void reorderChapters(UUID courseId, List<UUID> chapterOrder) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        for (int i = 0; i < chapterOrder.size(); i++) {
            UUID chapterId = chapterOrder.get(i);
            chapterService.updateChapterPosition(chapterId, i + 1);
        }
    }

    public void enrollInCourse(UUID courseId, Authentication authentication) {
        // This will delegate to the enrollment service
        // For now, we'll implement basic enrollment logic
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        
        // Extract user from authentication and enroll them
        // This is a simplified implementation - in reality you'd use CourseEnrollmentService
        System.out.println("Enrolling user in course: " + course.getTitle());
    }

    public Map<String, Object> getCourseStats(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        
        // Basic stats - expand this as needed
        Map<String, Object> stats = new HashMap<>();
        stats.put("id", course.getId());
        stats.put("title", course.getTitle());
        stats.put("status", course.getStatus());
        stats.put("totalChapters", course.getChapters() != null ? course.getChapters().size() : 0);
        
        return stats;
    }

    private CourseDto mapToCourseDto(Course course) {
        return CourseDto.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .createdBy(course.getCreatedBy())
                .chapters(course.getChapters().stream()
                        .map(chapterService::mapToChapterDto)
                        .collect(Collectors.toList()))
                .build();
    }
}
