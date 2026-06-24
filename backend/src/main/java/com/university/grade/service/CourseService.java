package com.university.grade.service;

import com.university.grade.common.BizException;
import com.university.grade.common.GradeCalculator;
import com.university.grade.entity.*;
import com.university.grade.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class CourseService {

    @Autowired private CourseRepository courseRepo;
    @Autowired private CourseOfferingRepository offeringRepo;
    @Autowired private SemesterRepository semRepo;
    @Autowired private TeacherRepository teacherRepo;
    @Autowired private SchoolClassRepository classRepo;
    @Autowired private GradeRepository gradeRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private JdbcTemplate jdbc;

    public List<Map<String, Object>> listOfferings(Long teacherId, Long classId, Long semesterId, String keyword) {
        StringBuilder sql = new StringBuilder(
                "SELECT o.id, o.course_id, o.teacher_id, o.class_id, o.semester_id, o.schedule, o.location, " +
                "o.capacity, o.status, c.code AS course_code, c.name AS course_name, c.credits, c.course_type, " +
                "t.teacher_no, u.real_name AS teacher_name, cl.name AS class_name, cl.head_count, " +
                "s.code AS semester_code, s.name AS semester_name, s.is_current, " +
                "(SELECT COUNT(*) FROM grade g WHERE g.offering_id=o.id) AS grade_count, " +
                "(SELECT COUNT(*) FROM student st WHERE st.class_id=o.class_id) AS student_count " +
                "FROM course_offering o " +
                "JOIN course c ON c.id=o.course_id " +
                "JOIN teacher t ON t.id=o.teacher_id " +
                "JOIN sys_user u ON u.id=t.user_id " +
                "JOIN school_class cl ON cl.id=o.class_id " +
                "JOIN semester s ON s.id=o.semester_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (teacherId != null) { sql.append(" AND o.teacher_id=?"); args.add(teacherId); }
        if (classId != null) { sql.append(" AND o.class_id=?"); args.add(classId); }
        if (semesterId != null) { sql.append(" AND o.semester_id=?"); args.add(semesterId); }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (c.name LIKE ? OR c.code LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        sql.append(" ORDER BY s.start_date DESC, o.id ASC");
        return jdbc.queryForList(sql.toString(), args.toArray());
    }

    @Transactional
    public CourseOffering createOffering(CourseOffering o) {
        // 唯一约束由DB保证
        return offeringRepo.save(o);
    }

    @Transactional
    public void deleteOffering(Long id) {
        jdbc.update("DELETE FROM grade WHERE offering_id=?", id);
        offeringRepo.deleteById(id);
    }

    public Map<String, Object> offeringRoster(Long offeringId) {
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> offering = jdbc.queryForMap(
                "SELECT o.*, c.name AS course_name, c.code AS course_code, c.credits, c.course_type, " +
                "u.real_name AS teacher_name, cl.name AS class_name, s.name AS semester_name " +
                "FROM course_offering o " +
                "JOIN course c ON c.id=o.course_id " +
                "JOIN teacher t ON t.id=o.teacher_id " +
                "JOIN sys_user u ON u.id=t.user_id " +
                "JOIN school_class cl ON cl.id=o.class_id " +
                "JOIN semester s ON s.id=o.semester_id WHERE o.id=?", offeringId);
        result.put("offering", offering);

        List<Map<String, Object>> students = jdbc.queryForList(
                "SELECT s.id AS student_id, s.student_no, u.real_name AS student_name, s.gender, " +
                "g.id AS grade_id, g.usual_score, g.midterm_score, g.final_score, " +
                "g.total_score, g.grade_point, g.level, g.makeup_score, g.remark, " +
                "g.entered_at, g.updated_at " +
                "FROM student s " +
                "JOIN sys_user u ON u.id=s.user_id " +
                "LEFT JOIN grade g ON g.student_id=s.id AND g.offering_id=? " +
                "JOIN course_offering o ON o.id=? AND o.class_id=s.class_id " +
                "ORDER BY s.student_no", offeringId, offeringId);
        result.put("students", students);
        return result;
    }

    @Transactional
    public void saveGrades(Long offeringId, List<Map<String, Object>> gradeList, Long enteredBy) {
        for (Map<String, Object> item : gradeList) {
            Long studentId = ((Number) item.get("studentId")).longValue();
            Double usual = toDouble(item.get("usualScore"));
            Double mid = toDouble(item.get("midtermScore"));
            Double fin = toDouble(item.get("finalScore"));
            Double makeup = toDouble(item.get("makeupScore"));
            String remark = (String) item.get("remark");

            // 课程信息用于计算总评
            Map<String, Object> info = jdbc.queryForMap(
                    "SELECT c.course_type FROM course_offering o JOIN course c ON c.id=o.course_id WHERE o.id=?", offeringId);
            String type = (String) info.get("course_type");
            double total = GradeCalculator.calculateTotal(usual, mid, fin, type);
            double gp = GradeCalculator.gradePoint(total);
            String level = GradeCalculator.level(total);

            // 补考覆盖
            double finalTotal = total;
            if (makeup != null && makeup > 0) {
                if (makeup > finalTotal) {
                    finalTotal = Math.max(60, makeup);
                    gp = GradeCalculator.gradePoint(finalTotal);
                    level = GradeCalculator.level(finalTotal);
                }
            }

            // 查 grade 是否存在
            Optional<Grade> existing = gradeRepo.findByOfferingIdAndStudentId(offeringId, studentId);
            Grade g;
            if (existing.isPresent()) {
                g = existing.get();
            } else {
                g = new Grade();
                g.setOfferingId(offeringId);
                g.setStudentId(studentId);
            }
            g.setUsualScore(usual);
            g.setMidtermScore(mid);
            g.setFinalScore(fin);
            g.setTotalScore(round1(finalTotal));
            g.setGradePoint(round1(gp));
            g.setLevel(level);
            g.setMakeupScore(makeup);
            g.setRemark(remark);
            g.setEnteredBy(enteredBy);
            g.setEnteredAt(g.getEnteredAt() == null ? LocalDateTime.now().toString() : g.getEnteredAt());
            g.setUpdatedAt(LocalDateTime.now().toString());
            gradeRepo.save(g);
        }
    }

    public List<Map<String, Object>> listTranscriptByClass(Long offeringId) {
        return jdbc.queryForList(
                "SELECT s.student_no, u.real_name AS student_name, s.gender, " +
                "g.usual_score, g.midterm_score, g.final_score, g.total_score, g.grade_point, g.level " +
                "FROM grade g " +
                "JOIN student s ON s.id=g.student_id " +
                "JOIN sys_user u ON u.id=s.user_id " +
                "WHERE g.offering_id=? ORDER BY s.student_no", offeringId);
    }

    public Map<String, Object> gradeStatistics(Long offeringId) {
        Map<String, Object> r = jdbc.queryForMap(
                "SELECT COUNT(*) AS total, " +
                "AVG(total_score) AS avg_score, MAX(total_score) AS max_score, MIN(total_score) AS min_score, " +
                "SUM(CASE WHEN total_score>=60 THEN 1 ELSE 0 END) AS pass_count, " +
                "SUM(CASE WHEN total_score>=90 THEN 1 ELSE 0 END) AS excellent_count, " +
                "SUM(CASE WHEN total_score<60 THEN 1 ELSE 0 END) AS fail_count, " +
                "AVG(grade_point) AS avg_gp " +
                "FROM grade WHERE offering_id=?", offeringId);
        List<Map<String, Object>> dist = jdbc.queryForList(
                "SELECT level, COUNT(*) AS cnt FROM grade WHERE offering_id=? AND level IS NOT NULL " +
                "GROUP BY level", offeringId);
        r.put("levelDistribution", dist);
        return r;
    }

    private Double toDouble(Object o) {
        if (o == null) return 0.0;
        if (o instanceof Number) return ((Number) o).doubleValue();
        try { return Double.parseDouble(o.toString()); } catch (Exception e) { return 0.0; }
    }

    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }
}