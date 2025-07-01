package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.CourseEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, UUID> {
    
    List<CourseEnrollment> findByUserId(UUID userId);
    
    Page<CourseEnrollment> findByUserId(UUID userId, Pageable pageable);
    
    List<CourseEnrollment> findByCourseId(UUID courseId);
    
    Page<CourseEnrollment> findByCourseId(UUID courseId, Pageable pageable);
    
    Optional<CourseEnrollment> findByUserIdAndCourseId(UUID userId, UUID courseId);
    
    @Query("SELECT COUNT(ce) FROM CourseEnrollment ce WHERE ce.course.id = ?1")
    long countEnrollmentsByCourseId(UUID courseId);
    
    @Query("SELECT COUNT(ce) FROM CourseEnrollment ce WHERE ce.course.id = ?1 AND ce.completedAt IS NOT NULL")
    long countCompletedEnrollmentsByCourseId(UUID courseId);
    
    boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);
    
    @Query("SELECT ce FROM CourseEnrollment ce WHERE ce.user.id = :userId AND ce.completedAt IS NULL")
    List<CourseEnrollment> findActiveEnrollmentsByUserId(UUID userId);
    
    @Query("SELECT ce FROM CourseEnrollment ce WHERE ce.user.id = :userId AND ce.completedAt IS NOT NULL")
    List<CourseEnrollment> findCompletedEnrollmentsByUserId(UUID userId);
    
    @Query("SELECT ce FROM CourseEnrollment ce WHERE ce.enrolledAt BETWEEN :startDate AND :endDate")
    List<CourseEnrollment> findByEnrollmentDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT ce FROM CourseEnrollment ce WHERE ce.course.id = :courseId ORDER BY ce.enrolledAt DESC")
    Page<CourseEnrollment> findLatestEnrollmentsByCourseId(UUID courseId, Pageable pageable);
}
