package com.bridgepointsocialservices.bps_backend.dto.education;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LessonDto {
    private UUID id;
    private String title;
    private String description;
    private Integer position;
    private UUID chapterId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<LessonContentDto> contents;
    private Boolean completed;
}
