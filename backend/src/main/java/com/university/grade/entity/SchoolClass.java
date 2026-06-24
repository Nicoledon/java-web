package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "school_class")
public class SchoolClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "major_id", nullable = false)
    private Long majorId;

    @Column(name = "grade_year", nullable = false)
    private Integer gradeYear;

    @Column(name = "counselor_id")
    private Long counselorId;

    @Column(name = "head_count", nullable = false)
    private Integer headCount = 0;

    @Transient
    private String majorName;
    @Transient
    private String counselorName;
}