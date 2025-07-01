package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.Chapter;
import com.bridgepointsocialservices.bps_backend.domain.education.Lesson;
import com.bridgepointsocialservices.bps_backend.dto.education.LessonDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ChapterRepository;
import com.bridgepointsocialservices.bps_backend.repository.LessonRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ChapterRepository chapterRepository;
    private final LessonContentService lessonContentService;

    public List<LessonDto> getLessonsByChapterId(UUID chapterId) {
        return lessonRepository.findByChapterIdOrderByPositionAsc(chapterId).stream()
                .map(this::mapToLessonDto)
                .collect(Collectors.toList());
    }

    public LessonDto getLessonById(UUID lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));
        return mapToLessonDto(lesson);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public LessonDto createLesson(LessonDto lessonDto) {
        Chapter chapter = chapterRepository.findById(lessonDto.getChapterId())
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));

        // Get the highest position in the chapter
        int position = getNextPosition(chapter.getId());
        
        Lesson lesson = Lesson.builder()
                .title(lessonDto.getTitle())
                .description(lessonDto.getDescription())
                .position(position)
                .chapter(chapter)
                .contents(new ArrayList<>())
                .build();

        Lesson savedLesson = lessonRepository.save(lesson);
        return mapToLessonDto(savedLesson);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public LessonDto updateLesson(UUID lessonId, LessonDto lessonDto) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        lesson.setTitle(lessonDto.getTitle());
        lesson.setDescription(lessonDto.getDescription());
        lesson.setUpdatedAt(LocalDateTime.now());

        Lesson updatedLesson = lessonRepository.save(lesson);
        return mapToLessonDto(updatedLesson);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteLesson(UUID lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));
        
        // Remove lesson (will cascade to content)
        lessonRepository.delete(lesson);
        
        // Reorder remaining lessons
        reorderLessonsAfterDeletion(lesson.getChapter().getId(), lesson.getPosition());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void updateLessonPosition(UUID lessonId, int newPosition) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));
        
        lesson.setPosition(newPosition);
        lesson.setUpdatedAt(LocalDateTime.now());
        
        lessonRepository.save(lesson);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void reorderLessons(UUID chapterId, List<UUID> lessonOrder) {
        for (int i = 0; i < lessonOrder.size(); i++) {
            UUID lessonId = lessonOrder.get(i);
            updateLessonPosition(lessonId, i + 1);
        }
    }

    private void reorderLessonsAfterDeletion(UUID chapterId, int deletedPosition) {
        List<Lesson> lessonsToReorder = lessonRepository.findByChapterIdOrderByPositionAsc(chapterId).stream()
                .filter(lesson -> lesson.getPosition() > deletedPosition)
                .collect(Collectors.toList());
        
        for (Lesson lesson : lessonsToReorder) {
            lesson.setPosition(lesson.getPosition() - 1);
            lessonRepository.save(lesson);
        }
    }
    
    private int getNextPosition(UUID chapterId) {
        List<Lesson> lessons = lessonRepository.findByChapterIdOrderByPositionAsc(chapterId);
        if (lessons.isEmpty()) {
            return 1;
        } else {
            return lessons.get(lessons.size() - 1).getPosition() + 1;
        }
    }

    public LessonDto mapToLessonDto(Lesson lesson) {
        return LessonDto.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .description(lesson.getDescription())
                .position(lesson.getPosition())
                .chapterId(lesson.getChapter().getId())
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .contents(lesson.getContents().stream()
                        .map(lessonContentService::mapToLessonContentDto)
                        .collect(Collectors.toList()))
                .build();
    }
}
