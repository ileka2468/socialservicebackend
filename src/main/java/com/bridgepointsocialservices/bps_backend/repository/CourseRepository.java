package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.Course;
import com.bridgepointsocialservices.bps_backend.domain.enums.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {
    
    List<Course> findByStatus(CourseStatus status);
    
    @Query("SELECT DISTINCT c FROM Course c " +
           "LEFT JOIN FETCH c.chapters ch " +
           "WHERE c.status = :status ORDER BY c.createdAt DESC")
    List<Course> findPublishedCoursesWithChapters(@Param("status") CourseStatus status);
}
