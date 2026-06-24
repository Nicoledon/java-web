package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "course")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double credits;

    @Column(nullable = false)
    private Integer hours;

    @Column(name = "course_type", nullable = false)
    private String courseType;     // 必修/选修/实践

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    private String description;

    @Transient
    private String departmentName;
}