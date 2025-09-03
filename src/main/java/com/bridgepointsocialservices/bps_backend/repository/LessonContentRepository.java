package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.LessonContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LessonContentRepository extends JpaRepository<LessonContent, UUID> {
    List<LessonContent> findByLessonIdOrderByPositionAsc(UUID lessonId);
    
    @Query("SELECT lc FROM LessonContent lc JOIN lc.lesson l JOIN l.chapter c WHERE c.course.id = :courseId")
    List<LessonContent> findAllContentsByCourseId(UUID courseId);
    
    @Query("SELECT lc.id FROM LessonContent lc JOIN lc.lesson l JOIN l.chapter c WHERE c.course.id = :courseId")
    List<UUID> findAllContentIdsByCourseId(UUID courseId);
    
    List<LessonContent> findByLessonIdOrderByPosition(UUID lessonId);
    
    Optional<LessonContent> findByLessonIdAndPosition(UUID lessonId, Integer position);
}
