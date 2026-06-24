package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "major")
public class Major {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @Column(nullable = false)
    private Integer duration = 4;

    @Column(nullable = false)
    private String degree;

    private String description;

    // 关联(非持久化字段, 用于展示)
    @Transient
    private String departmentName;
}