package com.university.grade.repository;

import com.university.grade.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByStudentNo(String studentNo);
    List<Student> findByClassId(Long classId);
    List<Student> findByEnrollmentYear(Integer year);
    long countByClassId(Long classId);
}