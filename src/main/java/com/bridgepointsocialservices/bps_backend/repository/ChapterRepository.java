package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, UUID> {
    List<Chapter> findByCourseIdOrderByPositionAsc(UUID courseId);
}
