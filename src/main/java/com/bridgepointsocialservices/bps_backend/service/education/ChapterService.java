package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.Chapter;
import com.bridgepointsocialservices.bps_backend.domain.education.Course;
import com.bridgepointsocialservices.bps_backend.dto.education.ChapterDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.ChapterRepository;
import com.bridgepointsocialservices.bps_backend.repository.CourseRepository;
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
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final CourseRepository courseRepository;
    private final LessonService lessonService;

    public List<ChapterDto> getChaptersByCourseId(UUID courseId) {
        return chapterRepository.findByCourseIdOrderByPositionAsc(courseId).stream()
                .map(this::mapToChapterDto)
                .collect(Collectors.toList());
    }

    public ChapterDto getChapterById(UUID chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        return mapToChapterDto(chapter);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ChapterDto createChapter(ChapterDto chapterDto) {
        Course course = courseRepository.findById(chapterDto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // Get the highest position in the course
        int position = getNextPosition(course.getId());
        
        Chapter chapter = Chapter.builder()
                .title(chapterDto.getTitle())
                .description(chapterDto.getDescription())
                .position(position)
                .course(course)
                .lessons(new ArrayList<>())
                .build();

        Chapter savedChapter = chapterRepository.save(chapter);
        return mapToChapterDto(savedChapter);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ChapterDto updateChapter(UUID chapterId, ChapterDto chapterDto) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));

        chapter.setTitle(chapterDto.getTitle());
        chapter.setDescription(chapterDto.getDescription());
        chapter.setUpdatedAt(LocalDateTime.now());

        Chapter updatedChapter = chapterRepository.save(chapter);
        return mapToChapterDto(updatedChapter);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteChapter(UUID chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        // Remove chapter (will cascade to lessons and content)
        chapterRepository.delete(chapter);
        
        // Reorder remaining chapters
        reorderChaptersAfterDeletion(chapter.getCourse().getId(), chapter.getPosition());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void updateChapterPosition(UUID chapterId, int newPosition) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        chapter.setPosition(newPosition);
        chapter.setUpdatedAt(LocalDateTime.now());
        
        chapterRepository.save(chapter);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void reorderChapters(UUID courseId, List<UUID> chapterOrder) {
        for (int i = 0; i < chapterOrder.size(); i++) {
            UUID chapterId = chapterOrder.get(i);
            updateChapterPosition(chapterId, i + 1);
        }
    }

    private void reorderChaptersAfterDeletion(UUID courseId, int deletedPosition) {
        List<Chapter> chaptersToReorder = chapterRepository.findByCourseIdOrderByPositionAsc(courseId).stream()
                .filter(chapter -> chapter.getPosition() > deletedPosition)
                .collect(Collectors.toList());
        
        for (Chapter chapter : chaptersToReorder) {
            chapter.setPosition(chapter.getPosition() - 1);
            chapterRepository.save(chapter);
        }
    }
    
    private int getNextPosition(UUID courseId) {
        List<Chapter> chapters = chapterRepository.findByCourseIdOrderByPositionAsc(courseId);
        if (chapters.isEmpty()) {
            return 1;
        } else {
            return chapters.get(chapters.size() - 1).getPosition() + 1;
        }
    }

    public ChapterDto mapToChapterDto(Chapter chapter) {
        return ChapterDto.builder()
                .id(chapter.getId())
                .title(chapter.getTitle())
                .description(chapter.getDescription())
                .position(chapter.getPosition())
                .courseId(chapter.getCourse().getId())
                .createdAt(chapter.getCreatedAt())
                .updatedAt(chapter.getUpdatedAt())
                .lessons(chapter.getLessons().stream()
                        .map(lessonService::mapToLessonDto)
                        .collect(Collectors.toList()))
                .build();
    }
}
