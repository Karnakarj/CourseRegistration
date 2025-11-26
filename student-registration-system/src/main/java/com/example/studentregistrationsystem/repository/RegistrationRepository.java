package com.example.studentregistrationsystem.repository;

import com.example.studentregistrationsystem.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    @Query("SELECT r FROM Registration r WHERE r.student.id = :studentId")
    List<Registration> findByStudentId(Long studentId);

    @Query("SELECT r FROM Registration r WHERE r.student.id = :studentId AND r.course.id = :courseId")
    Registration findByStudentIdAndCourseId(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
}