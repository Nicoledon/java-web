package com.university.grade.repository;

import com.university.grade.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {
    Optional<SchoolClass> findByCode(String code);
    List<SchoolClass> findByMajorId(Long majorId);
    List<SchoolClass> findByGradeYear(Integer gradeYear);
}