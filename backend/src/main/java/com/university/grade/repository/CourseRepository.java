package com.university.grade.repository;

import com.university.grade.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCode(String code);
    List<Course> findByDepartmentId(Long departmentId);
    List<Course> findByCourseType(String courseType);
}