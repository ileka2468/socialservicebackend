package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TranscriptionTaskRepository extends JpaRepository<TranscriptionTask, UUID> {
    
    List<TranscriptionTask> findByUserId(UUID userId);
    
    Page<TranscriptionTask> findByUserId(UUID userId, Pageable pageable);
    
    List<TranscriptionTask> findByDocumentId(UUID documentId);
    
    Optional<TranscriptionTask> findTopByDocumentIdOrderByApprovedAtDesc(UUID documentId);
    
    List<TranscriptionTask> findByStatus(Status status);
    
    Page<TranscriptionTask> findByStatus(Status status, Pageable pageable);
    
    @Query("SELECT t FROM TranscriptionTask t WHERE t.status = :status AND t.user.id = :userId")
    List<TranscriptionTask> findByStatusAndUserId(Status status, UUID userId);
    
    @Query("SELECT t FROM TranscriptionTask t WHERE t.document.id = :documentId AND t.status = :status")
    List<TranscriptionTask> findByDocumentIdAndStatus(UUID documentId, Status status);
}
