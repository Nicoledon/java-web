package com.university.grade.dto;

import com.university.grade.entity.Grade;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    // 概览
    private long totalStudents;
    private long totalTeachers;
    private long totalCourses;
    private long totalClasses;
    private long currentSemesterOfferings;

    // 角色专用
    private Map<String, Object> roleSpecific;

    // 学生-本学期课程
    private List<Grade> currentGrades;
}