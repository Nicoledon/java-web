package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "grade")
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "offering_id", nullable = false)
    private Long offeringId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "usual_score")
    private Double usualScore;
    @Column(name = "midterm_score")
    private Double midtermScore;
    @Column(name = "final_score")
    private Double finalScore;
    @Column(name = "total_score")
    private Double totalScore;
    @Column(name = "grade_point")
    private Double gradePoint;
    private String level;
    @Column(name = "makeup_score")
    private Double makeupScore;
    private String remark;
    @Column(name = "entered_by")
    private Long enteredBy;
    @Column(name = "entered_at")
    private String enteredAt;
    @Column(name = "updated_at")
    private String updatedAt;

    @Transient
    private String studentNo;
    @Transient
    private String studentName;
    @Transient
    private String className;
    @Transient
    private String courseName;
    @Transient
    private String courseCode;
    @Transient
    private Double credits;
    @Transient
    private String semesterName;
    @Transient
    private String teacherName;
}