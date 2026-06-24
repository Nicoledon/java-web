package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "teacher")
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "teacher_no", nullable = false, unique = true)
    private String teacherNo;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @Column(nullable = false)
    private String title;

    private String education;
    @Column(name = "research_dir")
    private String researchDir;
    @Column(name = "entry_date")
    private String entryDate;

    @Transient
    private String realName;
    @Transient
    private String username;
    @Transient
    private String email;
    @Transient
    private String phone;
    @Transient
    private String departmentName;
}