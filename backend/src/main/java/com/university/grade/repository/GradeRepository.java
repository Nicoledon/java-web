package com.university.grade.repository;

import com.university.grade.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentId(Long studentId);
    List<Grade> findByOfferingId(Long offeringId);
    Optional<Grade> findByOfferingIdAndStudentId(Long offeringId, Long studentId);
    long countByOfferingId(Long offeringId);
}