package com.university.grade.common;

import com.university.grade.entity.Grade;
import com.university.grade.entity.Course;

public final class GradeCalculator {
    private GradeCalculator() {}

    public static double calculateTotal(double usual, double mid, double fin, String courseType) {
        if ("必修".equals(courseType)) {
            return round1(usual * 0.2 + mid * 0.3 + fin * 0.5);
        } else {
            return round1(usual * 0.3 + mid * 0.2 + fin * 0.5);
        }
    }

    public static double gradePoint(double total) {
        if (total >= 90) return 4.0;
        if (total >= 85) return 3.7;
        if (total >= 82) return 3.3;
        if (total >= 78) return 3.0;
        if (total >= 75) return 2.7;
        if (total >= 72) return 2.3;
        if (total >= 68) return 2.0;
        if (total >= 64) return 1.5;
        if (total >= 60) return 1.0;
        return 0.0;
    }

    public static String level(double total) {
        if (total >= 90) return "优秀";
        if (total >= 80) return "良好";
        if (total >= 70) return "中等";
        if (total >= 60) return "及格";
        return "不及格";
    }

    public static boolean isPassed(double total) { return total >= 60; }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}