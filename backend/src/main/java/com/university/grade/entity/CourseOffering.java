package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "course_offering")
public class CourseOffering {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "semester_id", nullable = false)
    private Long semesterId;

    private String schedule;
    private String location;
    @Column(nullable = false)
    private Integer capacity = 50;
    @Column(nullable = false)
    private String status = "已开课";

    @Transient
    private String courseName;
    @Transient
    private String courseCode;
    @Transient
    private Double credits;
    @Transient
    private String courseType;
    @Transient
    private String teacherName;
    @Transient
    private String teacherNo;
    @Transient
    private String className;
    @Transient
    private String semesterName;
    @Transient
    private String semesterCode;
    @Transient
    private Integer studentCount;
    @Transient
    private Integer gradeCount;
}