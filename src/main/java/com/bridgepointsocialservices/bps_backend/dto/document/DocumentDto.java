package com.bridgepointsocialservices.bps_backend.dto.document;

import com.bridgepointsocialservices.bps_backend.domain.enums.DocumentFileType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentDto {
    private UUID id;
    private String title;
    private String content;
    private DocumentFileType fileType;
    private String fileUrl;
    private Integer difficultyLevel;
    private Integer completionPercentage;
    private String sourceType;
    private List<String> tags;
    private Integer priority;
}
