package com.university.grade.dto;

import lombok.Data;

@Data
public class StatisticsVO {
    // 学生端: 累计学分、必修学分、选修学分、平均绩点
    private Double totalCredits;
    private Double requiredCredits;
    private Double electiveCredits;
    private Double averageGpa;
    private long courseCount;
    private long passedCount;
    private long failedCount;
}