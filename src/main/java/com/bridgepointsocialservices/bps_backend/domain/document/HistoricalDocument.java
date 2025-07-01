package com.bridgepointsocialservices.bps_backend.domain.document;

import com.bridgepointsocialservices.bps_backend.domain.enums.DocumentFileType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "historical_documents")
public class HistoricalDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String title;
    
    private String content;
    
    @Enumerated(EnumType.STRING)
    private DocumentFileType fileType;
    
    @Column(name = "file_url")
    @Pattern(regexp = "^https?://.+\\.pdf$", message = "PDF URL must be valid and end with .pdf")
    private String fileUrl;
    
    @Column(name = "difficulty_level")
    private Integer difficultyLevel;
    
    @Column(name = "completion_percentage")
    private Integer completionPercentage;
    
    @Column(name = "source_type")
    private String sourceType;
      @ElementCollection
    @CollectionTable(name = "document_tags", joinColumns = @JoinColumn(name = "document_id"))
    @Column(name = "tag")
    @Builder.Default
    private List<String> tags = new ArrayList<>();
    
    private Integer priority;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
