package com.bridgepointsocialservices.bps_backend.dto.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentAssignmentDto {
    private UUID id;
    private UUID documentId;
    private UUID userId;
    private String documentTitle;
    private boolean isActive;
}
