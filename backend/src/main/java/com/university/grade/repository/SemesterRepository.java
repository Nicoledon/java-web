package com.university.grade.repository;

import com.university.grade.entity.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
    Optional<Semester> findByCode(String code);
    List<Semester> findByIsCurrent(Integer isCurrent);
    Optional<Semester> findFirstByIsCurrentOrderByIdDesc(Integer isCurrent);
}