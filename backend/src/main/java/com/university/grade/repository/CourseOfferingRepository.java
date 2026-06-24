package com.university.grade.repository;

import com.university.grade.entity.CourseOffering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseOfferingRepository extends JpaRepository<CourseOffering, Long> {
    List<CourseOffering> findByTeacherId(Long teacherId);
    List<CourseOffering> findByClassId(Long classId);
    List<CourseOffering> findBySemesterId(Long semesterId);
    List<CourseOffering> findByCourseId(Long courseId);
}