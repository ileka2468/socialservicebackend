package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask;
import com.bridgepointsocialservices.bps_backend.domain.document.TranscriptionTask.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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
    
    // Add time-based queries
    @Query("SELECT t FROM TranscriptionTask t WHERE t.user.id = :userId ORDER BY t.submittedAt DESC")
    List<TranscriptionTask> findByUserIdOrderBySubmittedAtDesc(@Param("userId") UUID userId);

    @Query("SELECT t FROM TranscriptionTask t WHERE t.status = 'COMPLETE' ORDER BY t.submittedAt DESC")
    List<TranscriptionTask> findRecentSubmissions(Pageable pageable);

    // Calculate time spent
    @Query("SELECT SUM(FUNCTION('TIMESTAMPDIFF', MINUTE, t.startedAt, t.submittedAt)) " +
           "FROM TranscriptionTask t WHERE t.user.id = :userId AND t.submittedAt IS NOT NULL")
    Long calculateTotalTimeSpentByUser(@Param("userId") UUID userId);

    // Quality score analytics
    @Query("SELECT AVG(t.qualityScore) FROM TranscriptionTask t WHERE t.user.id = :userId AND t.qualityScore IS NOT NULL")
    Double getAverageQualityScoreByUser(@Param("userId") UUID userId);

    // Performance queries
    @Query("SELECT COUNT(t) FROM TranscriptionTask t WHERE t.user.id = :userId AND (:status IS NULL OR t.status = :status)")
    Integer countTasksByUserAndStatus(@Param("userId") UUID userId, @Param("status") Status status);

    @Query("SELECT t FROM TranscriptionTask t WHERE t.status = 'COMPLETE' AND t.reviewedAt IS NULL ORDER BY t.submittedAt ASC")
    List<TranscriptionTask> findTasksPendingReview();
    
    @Query("SELECT t FROM TranscriptionTask t WHERE t.submittedAt >= :startOfDay AND t.submittedAt < :endOfDay AND t.status = 'COMPLETE'")
    List<TranscriptionTask> findTasksCompletedToday(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    // Helper method to get today's tasks without parameters (used by service)
    default List<TranscriptionTask> findTasksCompletedToday() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return findTasksCompletedToday(startOfDay, endOfDay);
    }
    
    @Query("SELECT COUNT(DISTINCT t.user.id) FROM TranscriptionTask t WHERE t.status IN ('IN_PROGRESS', 'COMPLETE')")
    Integer countActiveUsers();
}
