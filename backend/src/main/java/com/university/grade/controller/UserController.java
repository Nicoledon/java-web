package com.university.grade.controller;

import com.university.grade.common.SessionContext;
import com.university.grade.dto.ApiResponse;
import com.university.grade.entity.Student;
import com.university.grade.entity.Teacher;
import com.university.grade.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserService userService;
    @Autowired private SessionContext sessionContext;

    @GetMapping("/students")
    public ApiResponse<List<Map<String, Object>>> listStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long majorId,
            HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(userService.listStudents(keyword, classId, majorId));
    }

    @GetMapping("/teachers")
    public ApiResponse<List<Map<String, Object>>> listTeachers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long departmentId,
            HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(userService.listTeachers(keyword, departmentId));
    }

    @PostMapping("/students")
    public ApiResponse<Student> createStudent(@RequestBody Map<String, Object> body, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(userService.createStudent(body));
    }

    @DeleteMapping("/students/{id}")
    public ApiResponse<Void> deleteStudent(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        userService.deleteStudent(id);
        return ApiResponse.ok();
    }

    @PostMapping("/teachers")
    public ApiResponse<Teacher> createTeacher(@RequestBody Map<String, Object> body, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(userService.createTeacher(body));
    }

    @DeleteMapping("/teachers/{id}")
    public ApiResponse<Void> deleteTeacher(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        userService.deleteTeacher(id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPwd(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        userService.resetPassword(id, body.getOrDefault("password", "123456"));
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/toggle-status")
    public ApiResponse<Void> toggleStatus(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        userService.toggleUserStatus(id);
        return ApiResponse.ok();
    }
}