package com.university.grade.repository;

import com.university.grade.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUserId(Long userId);
    Optional<Teacher> findByTeacherNo(String teacherNo);
    List<Teacher> findByDepartmentId(Long departmentId);
}