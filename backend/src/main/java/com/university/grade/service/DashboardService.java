package com.university.grade.service;

import com.university.grade.dto.DashboardVO;
import com.university.grade.dto.PageResult;
import com.university.grade.dto.StatisticsVO;
import com.university.grade.dto.TranscriptVO;
import com.university.grade.entity.*;
import com.university.grade.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DashboardService {

    @Autowired private JdbcTemplate jdbc;
    @Autowired private SysUserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private TeacherRepository teacherRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private SchoolClassRepository classRepo;
    @Autowired private SemesterRepository semRepo;
    @Autowired private CourseOfferingRepository offeringRepo;
    @Autowired private GradeRepository gradeRepo;
    @Autowired private DepartmentRepository depRepo;

    public DashboardVO adminOverview() {
        DashboardVO v = new DashboardVO();
        v.setTotalStudents(countSql("SELECT COUNT(*) FROM student"));
        v.setTotalTeachers(countSql("SELECT COUNT(*) FROM teacher"));
        v.setTotalCourses(countSql("SELECT COUNT(*) FROM course"));
        v.setTotalClasses(countSql("SELECT COUNT(*) FROM school_class"));
        Long curSem = currentSemesterId();
        v.setCurrentSemesterOfferings(curSem == null ? 0 : countSql("SELECT COUNT(*) FROM course_offering WHERE semester_id = " + curSem));

        // 按学院统计学生数
        List<Map<String, Object>> depStat = jdbc.queryForList(
                "SELECT d.name AS department, COUNT(s.id) AS cnt " +
                "FROM department d LEFT JOIN major m ON m.department_id=d.id " +
                "LEFT JOIN school_class c ON c.major_id=m.id " +
                "LEFT JOIN student s ON s.class_id=c.id " +
                "GROUP BY d.id ORDER BY cnt DESC");
        // 各专业学生数(前10)
        List<Map<String, Object>> majorStat = jdbc.queryForList(
                "SELECT m.name AS major, COUNT(s.id) AS cnt FROM major m " +
                "LEFT JOIN school_class c ON c.major_id=m.id " +
                "LEFT JOIN student s ON s.class_id=c.id " +
                "GROUP BY m.id ORDER BY cnt DESC LIMIT 10");
        // 本学期开课数
        List<Map<String, Object>> offeringDist = jdbc.queryForList(
                "SELECT s.name AS semester, COUNT(o.id) AS cnt " +
                "FROM semester s LEFT JOIN course_offering o ON o.semester_id=s.id " +
                "GROUP BY s.id ORDER BY s.start_date");
        // 成绩分布
        List<Map<String, Object>> scoreDist = jdbc.queryForList(
                "SELECT level, COUNT(*) AS cnt FROM grade " +
                "WHERE level IS NOT NULL GROUP BY level");
        // 最近通知
        List<Map<String, Object>> recentNotices = jdbc.queryForList(
                "SELECT id, title, category, created_at FROM notice ORDER BY pinned DESC, created_at DESC LIMIT 5");

        Map<String, Object> rs = new HashMap<>();
        rs.put("departmentStat", depStat);
        rs.put("majorStat", majorStat);
        rs.put("offeringDist", offeringDist);
        rs.put("scoreDist", scoreDist);
        rs.put("recentNotices", recentNotices);
        v.setRoleSpecific(rs);
        return v;
    }

    public DashboardVO teacherOverview(Long teacherUserId) {
        DashboardVO v = new DashboardVO();
        Teacher t = teacherRepo.findByUserId(teacherUserId).orElseThrow();
        // 填充 realName/username 字段
        SysUser u = userRepo.findById(teacherUserId).orElse(null);
        if (u != null) {
            t.setRealName(u.getRealName());
            t.setUsername(u.getUsername());
            t.setEmail(u.getEmail());
            t.setPhone(u.getPhone());
        }
        Department d = depRepo.findById(t.getDepartmentId()).orElse(null);
        if (d != null) t.setDepartmentName(d.getName());
        long myOfferings = countSql("SELECT COUNT(*) FROM course_offering WHERE teacher_id = " + t.getId());
        long myStudents = countSql("SELECT COUNT(DISTINCT g.student_id) FROM grade g " +
                "JOIN course_offering o ON o.id=g.offering_id WHERE o.teacher_id=" + t.getId());

        Map<String, Object> rs = new HashMap<>();
        rs.put("teacherName", t.getRealName());
        rs.put("teacherNo", t.getTeacherNo());
        rs.put("title", t.getTitle());
        rs.put("myOfferings", myOfferings);
        rs.put("myStudents", myStudents);
        // 本学期我教的课
        Long curSem = currentSemesterId();
        if (curSem != null) {
            List<Map<String, Object>> myCourses = jdbc.queryForList(
                    "SELECT o.id, c.code, c.name AS course_name, cl.name AS class_name, " +
                            "cl.head_count, o.schedule, o.location, " +
                            "(SELECT COUNT(*) FROM grade g WHERE g.offering_id=o.id) AS graded " +
                            "FROM course_offering o " +
                            "JOIN course c ON c.id=o.course_id " +
                            "JOIN school_class cl ON cl.id=o.class_id " +
                            "WHERE o.teacher_id=? AND o.semester_id=?", t.getId(), curSem);
            rs.put("myCourses", myCourses);
        }
        v.setRoleSpecific(rs);
        return v;
    }

    public DashboardVO studentOverview(Long studentUserId) {
        DashboardVO v = new DashboardVO();
        Student s = studentRepo.findByUserId(studentUserId).orElseThrow();
        Long curSem = currentSemesterId();
        if (curSem != null) {
            List<Grade> grades = jdbc.query(
                    "SELECT g.*, c.name AS course_name, c.code AS course_code, c.credits AS credits, " +
                            "c.course_type AS course_type, sem.name AS semester_name " +
                            "FROM grade g JOIN course_offering o ON o.id=g.offering_id " +
                            "JOIN course c ON c.id=o.course_id " +
                            "JOIN semester sem ON sem.id=o.semester_id " +
                            "WHERE g.student_id=? AND o.semester_id=?",
                    (rs2, n) -> {
                        Grade g = new Grade();
                        g.setId(rs2.getLong("id"));
                        g.setOfferingId(rs2.getLong("offering_id"));
                        g.setStudentId(rs2.getLong("student_id"));
                        g.setUsualScore(rs2.getDouble("usual_score"));
                        g.setMidtermScore(rs2.getDouble("midterm_score"));
                        g.setFinalScore(rs2.getDouble("final_score"));
                        g.setTotalScore(rs2.getDouble("total_score"));
                        g.setGradePoint(rs2.getDouble("grade_point"));
                        g.setLevel(rs2.getString("level"));
                        g.setCourseName(rs2.getString("course_name"));
                        g.setCourseCode(rs2.getString("course_code"));
                        g.setCredits(rs2.getDouble("credits"));
                        g.setSemesterName(rs2.getString("semester_name"));
                        return g;
                    },
                    s.getId(), curSem);
            v.setCurrentGrades(grades);
        }
        return v;
    }

    public StatisticsVO studentStatistics(Long studentId) {
        StatisticsVO v = new StatisticsVO();
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT c.credits, c.course_type, g.total_score, g.grade_point FROM grade g " +
                "JOIN course_offering o ON o.id=g.offering_id " +
                "JOIN course c ON c.id=o.course_id WHERE g.student_id=?", studentId);
        double total = 0, req = 0, elec = 0, gpSum = 0, gpCnt = 0;
        long passed = 0, failed = 0;
        Set<String> passedSet = new HashSet<>();
        for (Map<String, Object> r : rows) {
            double credit = ((Number) r.get("credits")).doubleValue();
            String type = (String) r.get("course_type");
            double tot = r.get("total_score") == null ? 0 : ((Number) r.get("total_score")).doubleValue();
            double gp = r.get("grade_point") == null ? 0 : ((Number) r.get("grade_point")).doubleValue();
            total += credit;
            if ("必修".equals(type)) req += credit;
            else if ("选修".equals(type)) elec += credit;
            if (tot >= 60) { passed++; if (!passedSet.contains(type + "_" + credit)) passedSet.add(type + "_" + credit); }
            else { failed++; }
            if (tot > 0) { gpSum += gp; gpCnt++; }
        }
        v.setTotalCredits(round2(total));
        v.setRequiredCredits(round2(req));
        v.setElectiveCredits(round2(elec));
        v.setAverageGpa(gpCnt == 0 ? 0.0 : round2(gpSum / gpCnt));
        v.setCourseCount(rows.size());
        v.setPassedCount(passed);
        v.setFailedCount(failed);
        return v;
    }

    public TranscriptVO studentTranscript(Long studentId) {
        TranscriptVO vo = new TranscriptVO();
        vo.setStatistics(studentStatistics(studentId));
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT g.*, c.code AS course_code, c.name AS course_name, c.credits AS credits, " +
                        "c.course_type AS course_type, sem.id AS sem_id, sem.code AS sem_code, sem.name AS sem_name, " +
                        "o.schedule, o.location " +
                        "FROM grade g JOIN course_offering o ON o.id=g.offering_id " +
                        "JOIN course c ON c.id=o.course_id " +
                        "JOIN semester sem ON sem.id=o.semester_id " +
                        "WHERE g.student_id=? ORDER BY sem.start_date DESC", studentId);
        List<Grade> grades = new ArrayList<>();
        // 按学期分组
        Map<String, TranscriptVO.SemesterGroup> groups = new LinkedHashMap<>();
        for (Map<String, Object> r : rows) {
            Grade g = new Grade();
            g.setId(((Number) r.get("id")).longValue());
            g.setCourseName((String) r.get("course_name"));
            g.setCourseCode((String) r.get("course_code"));
            g.setCredits(((Number) r.get("credits")).doubleValue());
            g.setUsualScore((Double) r.get("usual_score"));
            g.setMidtermScore((Double) r.get("midterm_score"));
            g.setFinalScore((Double) r.get("final_score"));
            g.setTotalScore((Double) r.get("total_score"));
            g.setGradePoint((Double) r.get("grade_point"));
            g.setLevel((String) r.get("level"));
            g.setMakeupScore((Double) r.get("makeup_score"));
            grades.add(g);

            String semCode = (String) r.get("sem_code");
            String semName = (String) r.get("sem_name");
            TranscriptVO.SemesterGroup sg = groups.computeIfAbsent(semCode, k -> {
                TranscriptVO.SemesterGroup g2 = new TranscriptVO.SemesterGroup();
                g2.setSemesterCode(semCode);
                g2.setSemesterName(semName);
                return g2;
            });
            sg.getGrades().add(g);
        }
        // 算每学期GPA/学分
        for (TranscriptVO.SemesterGroup sg : groups.values()) {
            double sum = 0, cnt = 0, cred = 0;
            for (Grade g : sg.getGrades()) {
                if (g.getGradePoint() != null) { sum += g.getGradePoint(); cnt++; }
                if (g.getCredits() != null) cred += g.getCredits();
            }
            sg.setSemesterGpa(cnt == 0 ? 0.0 : round2(sum / cnt));
            sg.setSemesterCredits(round2(cred));
        }
        vo.setGrades(grades);
        vo.setSemesterGroups(new ArrayList<>(groups.values()));
        return vo;
    }

    private long countSql(String sql) {
        Long v = jdbc.queryForObject(sql, Long.class);
        return v == null ? 0 : v;
    }

    private Long currentSemesterId() {
        return semRepo.findFirstByIsCurrentOrderByIdDesc(1).map(Semester::getId).orElse(null);
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}