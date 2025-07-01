package com.bridgepointsocialservices.bps_backend.repository;

import com.bridgepointsocialservices.bps_backend.domain.education.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserProgressRepository extends JpaRepository<UserProgress, UUID> {
    List<UserProgress> findByUserId(UUID userId);
    
    List<UserProgress> findByUserIdAndCourseId(UUID userId, UUID courseId);
    
    Optional<UserProgress> findByUserIdAndContentId(UUID userId, UUID contentId);
    
    @Query("SELECT CASE WHEN COUNT(up) > 0 THEN true ELSE false END FROM UserProgress up " +
           "WHERE up.user.id = ?1 AND up.content.id = ?2 AND up.completedAt IS NOT NULL")
    boolean isContentCompletedByUser(UUID userId, UUID contentId);
    
    @Query("SELECT COUNT(DISTINCT up.chapter.id) FROM UserProgress up " +
           "WHERE up.user.id = ?1 AND up.course.id = ?2 AND up.completedAt IS NOT NULL")
    int countCompletedChaptersByUserAndCourse(UUID userId, UUID courseId);
    
    @Query("SELECT COUNT(DISTINCT up.lesson.id) FROM UserProgress up " +
           "WHERE up.user.id = ?1 AND up.course.id = ?2 AND up.completedAt IS NOT NULL")
    int countCompletedLessonsByUserAndCourse(UUID userId, UUID courseId);
    
    @Query("SELECT COUNT(up) FROM UserProgress up " +
           "WHERE up.user.id = ?1 AND up.course.id = ?2 AND up.completedAt IS NOT NULL")
    int countCompletedContentsByUserAndCourse(UUID userId, UUID courseId);
    
    @Query("SELECT COUNT(up) FROM UserProgress up " +
           "WHERE up.user.id = :userId AND up.content.id IN :contentIds AND up.completedAt IS NOT NULL")
    long countCompletedContentsByUserIdAndContentIds(@Param("userId") UUID userId, @Param("contentIds") List<UUID> contentIds);
    
    @Query("SELECT up.content.lesson.chapter.course.id, " +
           "SUM(CASE WHEN up.completedAt IS NOT NULL THEN 1 ELSE 0 END) * 100.0 / COUNT(up) " +
           "FROM UserProgress up " +
           "WHERE up.user.id = :userId " +
           "GROUP BY up.content.lesson.chapter.course.id")
    List<Object[]> getCourseProgressForUser(@Param("userId") UUID userId);
}
