package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.document.HistoricalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HistoricalDocumentRepository extends JpaRepository<HistoricalDocument, UUID> {
      @Query(value = "SELECT d.* FROM historical_documents d WHERE " +
           "(:difficultyLevel IS NULL OR d.difficulty_level = :difficultyLevel) AND " +
           "(:sourceType IS NULL OR d.source_type = :sourceType) AND " +
           "(d.completion_percentage IS NULL OR d.completion_percentage < 100) AND " +
           "(:tagsIsNull = true OR EXISTS (SELECT 1 FROM document_tags dt WHERE dt.document_id = d.id AND dt.tag IN :tags))",
           nativeQuery = true)
    List<HistoricalDocument> findAvailableDocuments(
            @Param("difficultyLevel") Integer difficultyLevel,
            @Param("sourceType") String sourceType,
            @Param("tags") List<String> tags,
            @Param("tagsIsNull") boolean tagsIsNull);
    
    @Query("SELECT d FROM HistoricalDocument d " +
           "LEFT JOIN DocumentAssignment a ON d.id = a.document.id AND a.isActive = true " +
           "WHERE (a IS NULL OR (a.user.id != :userId)) AND " +
           "(d.completionPercentage IS NULL OR d.completionPercentage < 100) " +
           "ORDER BY d.priority DESC, d.createdAt ASC")
    List<HistoricalDocument> findUnassignedDocuments(@Param("userId") UUID userId);
}
