package com.university.grade.dto;

import com.university.grade.entity.Grade;
import lombok.Data;

import java.util.List;

@Data
public class TranscriptVO {
    private StatisticsVO statistics;
    private List<Grade> grades;            // 按学期分组
    private List<SemesterGroup> semesterGroups;

    @Data
    public static class SemesterGroup {
        private String semesterName;
        private String semesterCode;
        private List<Grade> grades = new java.util.ArrayList<>();
        private Double semesterGpa;
        private Double semesterCredits;
    }
}