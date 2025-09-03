package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.document.DocumentAssignment;
import com.bridgepointsocialservices.bps_backend.domain.document.HistoricalDocument;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentAssignmentRepository extends JpaRepository<DocumentAssignment, UUID> {
    
    List<DocumentAssignment> findByUserAndIsActiveTrue(User user);
    
    Optional<DocumentAssignment> findByDocumentAndUserAndIsActiveTrue(HistoricalDocument document, User user);
    
    @Modifying
    @Query("UPDATE DocumentAssignment a SET a.isActive = false WHERE a.user.id = :userId AND a.document.id = :documentId")
    void deactivateAssignment(@Param("userId") UUID userId, @Param("documentId") UUID documentId);
    
    @Modifying
    @Query("UPDATE DocumentAssignment a SET a.isActive = false " +
           "WHERE a.isActive = true AND a.assignedAt < :expirationDate")
    int releaseExpiredAssignments(@Param("expirationDate") LocalDateTime expirationDate);
    
    @Modifying
    @Query("UPDATE DocumentAssignment a SET a.isActive = false WHERE a.document.id = :documentId")
    void deactivateAssignmentsByDocumentId(@Param("documentId") UUID documentId);
    
    boolean existsByDocumentAndIsActiveTrue(HistoricalDocument document);
}
