package com.bridgepointsocialservices.bps_backend.service.education;

import com.bridgepointsocialservices.bps_backend.domain.education.Lesson;
import com.bridgepointsocialservices.bps_backend.domain.education.LessonContent;
import com.bridgepointsocialservices.bps_backend.domain.enums.LessonContentType;
import com.bridgepointsocialservices.bps_backend.dto.education.LessonContentDto;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.repository.LessonContentRepository;
import com.bridgepointsocialservices.bps_backend.repository.LessonRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonContentService {

    private final LessonContentRepository lessonContentRepository;
    private final LessonRepository lessonRepository;

    public List<LessonContentDto> getContentsByLessonId(UUID lessonId) {
        return lessonContentRepository.findByLessonIdOrderByPositionAsc(lessonId).stream()
                .map(this::mapToLessonContentDto)
                .collect(Collectors.toList());
    }

    public LessonContentDto getContentById(UUID contentId) {
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson content not found"));
        return mapToLessonContentDto(content);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public LessonContentDto createContent(LessonContentDto contentDto) {
        Lesson lesson = lessonRepository.findById(contentDto.getLessonId())
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        // Get the highest position in the lesson
        int position = getNextPosition(lesson.getId());
        
        LessonContent content = LessonContent.builder()
                .title(contentDto.getTitle())
                .content(contentDto.getContent())
                .contentType(contentDto.getContentType())
                .position(position)
                .lesson(lesson)
                .videoUrl(contentDto.getVideoUrl())
                .quizData(contentDto.getQuizData())
                .build();

        LessonContent savedContent = lessonContentRepository.save(content);
        return mapToLessonContentDto(savedContent);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public LessonContentDto updateContent(UUID contentId, LessonContentDto contentDto) {
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson content not found"));

        content.setTitle(contentDto.getTitle());
        content.setContent(contentDto.getContent());
        content.setContentType(contentDto.getContentType());
        content.setVideoUrl(contentDto.getVideoUrl());
        content.setQuizData(contentDto.getQuizData());
        content.setUpdatedAt(LocalDateTime.now());

        LessonContent updatedContent = lessonContentRepository.save(content);
        return mapToLessonContentDto(updatedContent);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteContent(UUID contentId) {
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson content not found"));
        
        // Remove content
        lessonContentRepository.delete(content);
        
        // Reorder remaining contents
        reorderContentsAfterDeletion(content.getLesson().getId(), content.getPosition());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void updateContentPosition(UUID contentId, int newPosition) {
        LessonContent content = lessonContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson content not found"));
        
        content.setPosition(newPosition);
        content.setUpdatedAt(LocalDateTime.now());
        
        lessonContentRepository.save(content);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void reorderContents(UUID lessonId, List<UUID> contentOrder) {
        for (int i = 0; i < contentOrder.size(); i++) {
            UUID contentId = contentOrder.get(i);
            updateContentPosition(contentId, i + 1);
        }
    }

    private void reorderContentsAfterDeletion(UUID lessonId, int deletedPosition) {
        List<LessonContent> contentsToReorder = lessonContentRepository.findByLessonIdOrderByPositionAsc(lessonId).stream()
                .filter(content -> content.getPosition() > deletedPosition)
                .collect(Collectors.toList());
        
        for (LessonContent content : contentsToReorder) {
            content.setPosition(content.getPosition() - 1);
            lessonContentRepository.save(content);
        }
    }
    
    private int getNextPosition(UUID lessonId) {
        List<LessonContent> contents = lessonContentRepository.findByLessonIdOrderByPositionAsc(lessonId);
        if (contents.isEmpty()) {
            return 1;
        } else {
            return contents.get(contents.size() - 1).getPosition() + 1;
        }
    }

    public LessonContentDto mapToLessonContentDto(LessonContent content) {
        return LessonContentDto.builder()
                .id(content.getId())
                .title(content.getTitle())
                .content(content.getContent())
                .contentType(content.getContentType())
                .position(content.getPosition())
                .lessonId(content.getLesson().getId())
                .videoUrl(content.getVideoUrl())
                .quizData(content.getQuizData())
                .createdAt(content.getCreatedAt())
                .updatedAt(content.getUpdatedAt())
                .build();
    }
}
