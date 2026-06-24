package com.university.grade.repository;

import com.university.grade.entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MajorRepository extends JpaRepository<Major, Long> {
    Optional<Major> findByCode(String code);
    List<Major> findByDepartmentId(Long departmentId);
}