package com.university.grade.controller;

import com.university.grade.common.SessionContext;
import com.university.grade.dto.ApiResponse;
import com.university.grade.entity.CourseOffering;
import com.university.grade.entity.SysUser;
import com.university.grade.repository.TeacherRepository;
import com.university.grade.service.CourseService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired private CourseService courseService;
    @Autowired private SessionContext sessionContext;
    @Autowired private TeacherRepository teacherRepo;
    @Autowired private org.springframework.jdbc.core.JdbcTemplate jdbc;

    @GetMapping("/offerings")
    public ApiResponse<List<Map<String, Object>>> listOfferings(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        sessionContext.currentUser(session);
        // 教师只能看自己的课
        if (sessionContext.hasRole(session, SessionContext.ROLE_TEACHER)) {
            SysUser u = sessionContext.currentUser(session);
            teacherId = teacherRepo.findByUserId(u.getId()).map(t -> t.getId()).orElse(null);
        }
        return ApiResponse.ok(courseService.listOfferings(teacherId, classId, semesterId, keyword));
    }

    @PostMapping("/offerings")
    public ApiResponse<CourseOffering> createOffering(@RequestBody CourseOffering o, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(courseService.createOffering(o));
    }

    @DeleteMapping("/offerings/{id}")
    public ApiResponse<Void> deleteOffering(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        courseService.deleteOffering(id);
        return ApiResponse.ok();
    }

    @GetMapping("/offerings/{id}/roster")
    public ApiResponse<Map<String, Object>> roster(@PathVariable Long id, HttpSession session) {
        sessionContext.currentUser(session);
        return ApiResponse.ok(courseService.offeringRoster(id));
    }

    @PostMapping("/offerings/{id}/grades")
    public ApiResponse<Void> saveGrades(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        SysUser u = sessionContext.currentUser(session);
        // 教师仅能录入自己授课
        if (sessionContext.hasRole(session, SessionContext.ROLE_TEACHER)) {
            Long teacherId = teacherRepo.findByUserId(u.getId()).map(t -> t.getId()).orElse(null);
            Integer cnt = countByTeacher(teacherId, id);
            if (cnt == null || cnt == 0) {
                throw new com.university.grade.common.ForbiddenException("无权操作非本人授课");
            }
        } else {
            sessionContext.requireRole(session, SessionContext.ROLE_TEACHER, SessionContext.ROLE_ADMIN);
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list = (List<Map<String, Object>>) body.get("grades");
        courseService.saveGrades(id, list, u.getId());
        return ApiResponse.ok();
    }

    @GetMapping("/offerings/{id}/transcript")
    public ApiResponse<List<Map<String, Object>>> transcript(@PathVariable Long id, HttpSession session) {
        sessionContext.currentUser(session);
        return ApiResponse.ok(courseService.listTranscriptByClass(id));
    }

    @GetMapping("/offerings/{id}/statistics")
    public ApiResponse<Map<String, Object>> statistics(@PathVariable Long id, HttpSession session) {
        sessionContext.currentUser(session);
        return ApiResponse.ok(courseService.gradeStatistics(id));
    }

    private Integer countByTeacher(Long teacherId, Long offeringId) {
        if (teacherId == null) return 0;
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM course_offering WHERE id=? AND teacher_id=?",
                Integer.class, offeringId, teacherId);
        return cnt == null ? 0 : cnt;
    }
}