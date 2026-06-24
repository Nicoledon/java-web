package com.university.grade.service;

import com.university.grade.common.BizException;
import com.university.grade.entity.*;
import com.university.grade.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserService {

    @Autowired private SysUserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private TeacherRepository teacherRepo;
    @Autowired private DepartmentRepository depRepo;
    @Autowired private MajorRepository majorRepo;
    @Autowired private SchoolClassRepository classRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JdbcTemplate jdbc;

    public List<Map<String, Object>> listStudents(String keyword, Long classId, Long majorId) {
        StringBuilder sql = new StringBuilder(
                "SELECT s.id, s.user_id, s.student_no, s.gender, s.enrollment_year, s.status, " +
                "u.real_name, u.username, u.email, u.phone, u.status AS user_status, " +
                "c.id AS class_id, c.name AS class_name, m.id AS major_id, m.name AS major_name, " +
                "d.name AS department_name, c.grade_year " +
                "FROM student s JOIN sys_user u ON u.id=s.user_id " +
                "JOIN school_class c ON c.id=s.class_id " +
                "JOIN major m ON m.id=c.major_id " +
                "JOIN department d ON d.id=m.department_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (u.real_name LIKE ? OR s.student_no LIKE ? OR u.username LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        if (classId != null) { sql.append(" AND c.id = ?"); args.add(classId); }
        if (majorId != null) { sql.append(" AND m.id = ?"); args.add(majorId); }
        sql.append(" ORDER BY s.student_no ASC");
        return jdbc.queryForList(sql.toString(), args.toArray());
    }

    public List<Map<String, Object>> listTeachers(String keyword, Long departmentId) {
        StringBuilder sql = new StringBuilder(
                "SELECT t.id, t.user_id, t.teacher_no, t.title, t.education, t.entry_date, t.research_dir, " +
                "u.real_name, u.username, u.email, u.phone, u.status AS user_status, " +
                "d.id AS department_id, d.name AS department_name " +
                "FROM teacher t JOIN sys_user u ON u.id=t.user_id " +
                "JOIN department d ON d.id=t.department_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (u.real_name LIKE ? OR t.teacher_no LIKE ? OR u.username LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        if (departmentId != null) { sql.append(" AND d.id = ?"); args.add(departmentId); }
        sql.append(" ORDER BY t.teacher_no ASC");
        return jdbc.queryForList(sql.toString(), args.toArray());
    }

    @Transactional
    public Student createStudent(Map<String, Object> payload) {
        String sno = (String) payload.get("studentNo");
        String realName = (String) payload.get("realName");
        Long classId = ((Number) payload.get("classId")).longValue();
        String gender = (String) payload.getOrDefault("gender", "M");
        Integer enrollYear = (Integer) payload.getOrDefault("enrollmentYear", 2024);
        String status = (String) payload.getOrDefault("status", "在读");
        String email = (String) payload.get("email");
        String phone = (String) payload.get("phone");

        if (studentRepo.findByStudentNo(sno).isPresent()) {
            throw new BizException("学号已存在: " + sno);
        }
        SchoolClass sc = classRepo.findById(classId).orElseThrow(() -> new BizException("班级不存在"));
        SysUser u = new SysUser();
        u.setUsername("stu_" + sno);
        u.setPassword(encoder.encode("123456"));
        u.setRole("STUDENT");
        u.setRealName(realName);
        u.setEmail(email);
        u.setPhone(phone);
        u.setStatus(1);
        u = userRepo.save(u);

        Student s = new Student();
        s.setUserId(u.getId());
        s.setStudentNo(sno);
        s.setClassId(classId);
        s.setGender(gender);
        s.setEnrollmentYear(enrollYear);
        s.setStatus(status);
        s = studentRepo.save(s);
        sc.setHeadCount(sc.getHeadCount() + 1);
        classRepo.save(sc);
        return s;
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        Student s = studentRepo.findById(studentId).orElseThrow();
        jdbc.update("DELETE FROM grade WHERE student_id=?", studentId);
        studentRepo.deleteById(studentId);
        userRepo.deleteById(s.getUserId());
    }

    @Transactional
    public Teacher createTeacher(Map<String, Object> payload) {
        String tno = (String) payload.get("teacherNo");
        String realName = (String) payload.get("realName");
        Long departmentId = ((Number) payload.get("departmentId")).longValue();
        String title = (String) payload.get("title");
        String education = (String) payload.getOrDefault("education", "博士");
        String researchDir = (String) payload.get("researchDir");
        String entryDate = (String) payload.getOrDefault("entryDate", "2020-09-01");
        String email = (String) payload.get("email");
        String phone = (String) payload.get("phone");

        if (teacherRepo.findByTeacherNo(tno).isPresent()) {
            throw new BizException("工号已存在: " + tno);
        }
        SysUser u = new SysUser();
        u.setUsername(tno.toLowerCase());
        u.setPassword(encoder.encode("123456"));
        u.setRole("TEACHER");
        u.setRealName(realName);
        u.setEmail(email);
        u.setPhone(phone);
        u.setStatus(1);
        u = userRepo.save(u);

        Teacher t = new Teacher();
        t.setUserId(u.getId());
        t.setTeacherNo(tno);
        t.setDepartmentId(departmentId);
        t.setTitle(title);
        t.setEducation(education);
        t.setResearchDir(researchDir);
        t.setEntryDate(entryDate);
        return teacherRepo.save(t);
    }

    @Transactional
    public void deleteTeacher(Long teacherId) {
        Teacher t = teacherRepo.findById(teacherId).orElseThrow();
        // 检查是否还有授课
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM course_offering WHERE teacher_id=?", Integer.class, teacherId);
        if (cnt != null && cnt > 0) {
            throw new BizException("该教师仍有授课安排, 请先解除");
        }
        teacherRepo.deleteById(teacherId);
        userRepo.deleteById(t.getUserId());
    }

    @Transactional
    public void resetPassword(Long userId, String newPwd) {
        SysUser u = userRepo.findById(userId).orElseThrow();
        u.setPassword(encoder.encode(newPwd));
        u.setUpdatedAt(java.time.LocalDateTime.now().toString());
        userRepo.save(u);
    }

    @Transactional
    public void toggleUserStatus(Long userId) {
        SysUser u = userRepo.findById(userId).orElseThrow();
        u.setStatus(u.getStatus() == null || u.getStatus() == 0 ? 1 : 0);
        userRepo.save(u);
    }
}