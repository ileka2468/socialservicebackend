package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, UUID> {
    List<QuizAttempt> findByUserIdAndContentIdOrderByCompletedAtDesc(UUID userId, UUID contentId);
    
    Optional<QuizAttempt> findTopByUserIdAndContentIdOrderByCompletedAtDesc(UUID userId, UUID contentId);
    
    List<QuizAttempt> findByUserIdOrderByCompletedAtDesc(UUID userId);
    
    List<QuizAttempt> findByContentIdOrderByCompletedAtDesc(UUID contentId);
    
    long countByUserIdAndContentIdAndPassedTrue(UUID userId, UUID contentId);
}
