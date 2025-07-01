package com.bridgepointsocialservices.bps_backend.dto.education;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CourseProgressDto {
    private int totalChapters;
    private int completedChapters;
    private int totalLessons;
    private int completedLessons;
    private int totalContents;
    private int completedContents;
    private int percentageCompleted;
}
