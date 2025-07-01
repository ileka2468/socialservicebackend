package com.bridgepointsocialservices.bps_backend.dto.education;

import com.bridgepointsocialservices.bps_backend.domain.enums.LessonContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LessonContentDto {
    private UUID id;
    private String title;
    private String content;
    private LessonContentType contentType;
    private Integer position;
    private UUID lessonId;
    private String videoUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String quizData;
    private Boolean completed;
}
