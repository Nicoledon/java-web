package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "student_no", nullable = false, unique = true)
    private String studentNo;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    private String gender;
    @Column(name = "birth_date")
    private String birthDate;
    @Column(name = "id_card")
    private String idCard;
    @Column(name = "enrollment_year", nullable = false)
    private Integer enrollmentYear;
    @Column(nullable = false)
    private String status = "在读";

    @Transient
    private String realName;
    @Transient
    private String username;
    @Transient
    private String email;
    @Transient
    private String phone;
    @Transient
    private String className;
    @Transient
    private String majorName;
    @Transient
    private Long majorId;
    @Transient
    private Integer gradeYear;
}