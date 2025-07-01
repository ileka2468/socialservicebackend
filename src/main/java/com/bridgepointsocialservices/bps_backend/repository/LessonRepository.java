package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    List<Lesson> findByChapterIdOrderByPositionAsc(UUID chapterId);
}
