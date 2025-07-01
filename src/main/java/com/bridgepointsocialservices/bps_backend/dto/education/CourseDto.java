package com.bridgepointsocialservices.bps_backend.dto.education;

import com.bridgepointsocialservices.bps_backend.domain.enums.CourseStatus;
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
public class CourseDto {
    private UUID id;
    private String title;
    private String description;
    private CourseStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
    private List<ChapterDto> chapters;
    private CourseProgressDto progress;
}
