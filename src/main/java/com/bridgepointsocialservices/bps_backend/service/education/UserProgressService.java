package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.*;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.education.CourseProgressDto;
import com.bridgepointsocialservices.bps_backend.dto.education.LessonContentDto;
import com.bridgepointsocialservices.bps_backend.dto.education.LessonDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProgressService {

    private final UserProgressRepository userProgressRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final LessonRepository lessonRepository;
    private final LessonContentRepository lessonContentRepository;
      public CourseProgressDto getCourseProgress(UUID courseId, UUID userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        
        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Get course totals
        int totalChapters = course.getChapters().size();
        int totalLessons = course.getChapters().stream()
                .mapToInt(chapter -> chapter.getLessons().size())
                .sum();
        int totalContents = course.getChapters().stream()
                .flatMap(chapter -> chapter.getLessons().stream())
                .mapToInt(lesson -> lesson.getContents().size())
                .sum();
        
        // Get completed counts
        int completedChapters = userProgressRepository.countCompletedChaptersByUserAndCourse(userId, courseId);
        int completedLessons = userProgressRepository.countCompletedLessonsByUserAndCourse(userId, courseId);
        int completedContents = userProgressRepository.countCompletedContentsByUserAndCourse(userId, courseId);
        
        // Calculate percentage
        int percentageCompleted = totalContents > 0 ? (completedContents * 100) / totalContents : 0;
        
        return CourseProgressDto.builder()
                .totalChapters(totalChapters)
                .completedChapters(completedChapters)
                .totalLessons(totalLessons)
                .completedLessons(completedLessons)
                .totalContents(totalContents)
                .completedContents(completedContents)
                .percentageCompleted(percentageCompleted)
                .build();
    }
    
    @Transactional
    public void markContentAsCompleted(UUID userId, UUID contentId) {
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Find or create progress record
        Optional<UserProgress> existingProgress = userProgressRepository.findByUserIdAndContentId(userId, contentId);
        
        if (existingProgress.isPresent()) {
            UserProgress progress = existingProgress.get();
            if (progress.getCompletedAt() == null) {
                progress.setCompletedAt(LocalDateTime.now());
                progress.setLastActive(LocalDateTime.now());
                userProgressRepository.save(progress);
            }
        } else {
            UserProgress progress = UserProgress.builder()
                    .user(user)
                    .course(content.getLesson().getChapter().getCourse())
                    .chapter(content.getLesson().getChapter())
                    .lesson(content.getLesson())
                    .content(content)
                    .completedAt(LocalDateTime.now())
                    .timeSpent(Duration.ZERO)
                    .lastActive(LocalDateTime.now())
                    .build();
            
            userProgressRepository.save(progress);
        }
        
        // Check if all lesson content is completed to mark lesson as completed
        checkAndMarkLessonCompleted(userId, content.getLesson().getId());
    }
    
    private void checkAndMarkLessonCompleted(UUID userId, UUID lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));
        
        List<LessonContent> contents = lesson.getContents();
        boolean allContentsCompleted = contents.stream()
                .allMatch(content -> userProgressRepository.isContentCompletedByUser(userId, content.getId()));
        
        if (allContentsCompleted && !contents.isEmpty()) {
            // Mark lesson as completed if all contents are completed
            UserProgress lessonProgress = UserProgress.builder()
                    .user(userRepository.findById(userId).orElseThrow())
                    .course(lesson.getChapter().getCourse())
                    .chapter(lesson.getChapter())
                    .lesson(lesson)
                    .completedAt(LocalDateTime.now())
                    .lastActive(LocalDateTime.now())
                    .build();
            
            userProgressRepository.save(lessonProgress);
            
            // Check if all lessons in chapter are completed
            checkAndMarkChapterCompleted(userId, lesson.getChapter().getId());
        }
    }
    
    private void checkAndMarkChapterCompleted(UUID userId, UUID chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        List<Lesson> lessons = chapter.getLessons();
        boolean allLessonsCompleted = lessons.stream()
                .allMatch(lesson -> {
                    // A lesson is considered completed if all its contents are completed
                    List<LessonContent> contents = lesson.getContents();
                    return contents.stream()
                            .allMatch(content -> userProgressRepository.isContentCompletedByUser(userId, content.getId()));
                });
        
        if (allLessonsCompleted && !lessons.isEmpty()) {
            // Mark chapter as completed if all lessons are completed
            UserProgress chapterProgress = UserProgress.builder()
                    .user(userRepository.findById(userId).orElseThrow())
                    .course(chapter.getCourse())
                    .chapter(chapter)
                    .completedAt(LocalDateTime.now())
                    .lastActive(LocalDateTime.now())
                    .build();
            
            userProgressRepository.save(chapterProgress);
        }
    }
    
    @Transactional
    public void updateTimeSpent(UUID userId, UUID contentId, Duration timeSpent) {
        // Find or create progress record
        Optional<UserProgress> existingProgress = userProgressRepository.findByUserIdAndContentId(userId, contentId);
        
        if (existingProgress.isPresent()) {
            UserProgress progress = existingProgress.get();
            progress.setTimeSpent(progress.getTimeSpent() != null ? 
                    progress.getTimeSpent().plus(timeSpent) : timeSpent);
            progress.setLastActive(LocalDateTime.now());
            userProgressRepository.save(progress);
        } else {
            LessonContent content = lessonContentRepository.findById(contentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Content not found"));
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            UserProgress progress = UserProgress.builder()
                    .user(user)
                    .course(content.getLesson().getChapter().getCourse())
                    .chapter(content.getLesson().getChapter())
                    .lesson(content.getLesson())
                    .content(content)
                    .timeSpent(timeSpent)
                    .lastActive(LocalDateTime.now())
                    .build();
            
            userProgressRepository.save(progress);
        }
    }
    
    public void markContentWithCompletionStatus(List<LessonContentDto> contentDtos, UUID userId) {
        if (userId == null) return;
        
        for (LessonContentDto dto : contentDtos) {
            dto.setCompleted(userProgressRepository.isContentCompletedByUser(userId, dto.getId()));
        }
    }
    
    public void markLessonsWithCompletionStatus(List<LessonDto> lessonDtos, UUID userId) {
        if (userId == null) return;
        
        for (LessonDto lessonDto : lessonDtos) {
            // Mark content with completion status
            markContentWithCompletionStatus(lessonDto.getContents(), userId);
            
            // A lesson is completed if all its contents are completed
            boolean lessonCompleted = !lessonDto.getContents().isEmpty() && 
                    lessonDto.getContents().stream()
                            .allMatch(content -> Boolean.TRUE.equals(content.getCompleted()));
            
            // This is just for UI display, not storing in database
            lessonDto.setCompleted(lessonCompleted);
        }
    }

    @Transactional
    public void updateUserProgress(UUID contentId, UUID userId, boolean completed) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));
        
        if (completed) {
            markContentAsCompleted(userId, contentId);
        } else {
            // Remove completion if exists
            Optional<UserProgress> progress = userProgressRepository
                    .findByUserIdAndContentId(userId, contentId);
            progress.ifPresent(userProgressRepository::delete);
        }
    }

    public boolean isContentCompleted(UUID contentId, UUID userId) {
        return userProgressRepository.isContentCompletedByUser(userId, contentId);
    }

    public boolean hasCompletedPrerequisites(UUID contentId, UUID userId) {
        // Get the content item with its lesson and sequence information
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));
        
        // If this is the first content item (position 1), no prerequisites
        if (content.getPosition() == 1) {
            return true;
        }
        
        // Check if previous content in lesson is completed (position - 1)
        int previousPosition = content.getPosition() - 1;
        Optional<LessonContent> previousContent = lessonContentRepository
                .findByLessonIdAndPosition(content.getLesson().getId(), previousPosition);
        
        if (previousContent.isEmpty()) {
            return true; // No previous content found, allow access
        }
        
        // Check if user has completed the previous content
        Optional<UserProgress> progress = userProgressRepository
                .findByUserIdAndContentId(userId, previousContent.get().getId());
        
        return progress.isPresent() && progress.get().getCompletedAt() != null;
    }

    private boolean isLessonCompleted(UUID lessonId, UUID userId) {
        List<LessonContent> contents = lessonContentRepository.findByLessonIdOrderByPositionAsc(lessonId);
        return contents.stream()
                .allMatch(content -> isContentCompleted(content.getId(), userId));
    }

    private boolean isChapterCompleted(UUID chapterId, UUID userId) {
        List<Lesson> lessons = lessonRepository.findByChapterIdOrderByPositionAsc(chapterId);
        return lessons.stream()
                .allMatch(lesson -> isLessonCompleted(lesson.getId(), userId));
    }

    public String generateCertificate(UUID courseId, UUID userId) {
        // Verify user has completed the course
        CourseProgressDto progress = getCourseProgress(courseId, userId);
        
        if (progress.getPercentageCompleted() < 100) {
            throw new IllegalStateException("Cannot generate certificate: Course not completed");
        }
        
        // Generate a simple certificate ID - in practice this would create a proper certificate
        String certificateId = "CERT-" + courseId.toString().substring(0, 8) + "-" + 
                              userId.toString().substring(0, 8) + "-" + 
                              System.currentTimeMillis();
        
        return certificateId;
    }
}
