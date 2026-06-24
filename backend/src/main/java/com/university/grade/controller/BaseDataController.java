package com.university.grade.controller;

import com.university.grade.common.SessionContext;
import com.university.grade.dto.ApiResponse;
import com.university.grade.entity.*;
import com.university.grade.service.BaseDataService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/base")
public class BaseDataController {

    @Autowired private BaseDataService service;
    @Autowired private SessionContext sessionContext;

    private void requireLogin(HttpSession session) { sessionContext.currentUser(session); }

    // 学院
    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments(HttpSession session) {
        requireLogin(session);
        return ApiResponse.ok(service.listDepartments());
    }
    @PostMapping("/departments")
    public ApiResponse<Department> saveDept(@RequestBody Department d, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(service.saveDept(d));
    }
    @DeleteMapping("/departments/{id}")
    public ApiResponse<Void> delDept(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        service.delDept(id);
        return ApiResponse.ok();
    }

    // 专业
    @GetMapping("/majors")
    public ApiResponse<List<Major>> majors(@RequestParam(required = false) Long departmentId, HttpSession session) {
        requireLogin(session);
        return ApiResponse.ok(departmentId == null ? service.listMajors() : service.majorsByDept(departmentId));
    }
    @PostMapping("/majors")
    public ApiResponse<Major> saveMajor(@RequestBody Major m, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(service.saveMajor(m));
    }
    @DeleteMapping("/majors/{id}")
    public ApiResponse<Void> delMajor(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        service.delMajor(id);
        return ApiResponse.ok();
    }

    // 班级
    @GetMapping("/classes")
    public ApiResponse<List<SchoolClass>> classes(@RequestParam(required = false) Long majorId, HttpSession session) {
        requireLogin(session);
        return ApiResponse.ok(majorId == null ? service.listClasses() : service.classesByMajor(majorId));
    }
    @PostMapping("/classes")
    public ApiResponse<SchoolClass> saveClass(@RequestBody SchoolClass c, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(service.saveClass(c));
    }
    @DeleteMapping("/classes/{id}")
    public ApiResponse<Void> delClass(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        service.delClass(id);
        return ApiResponse.ok();
    }

    // 课程
    @GetMapping("/courses")
    public ApiResponse<List<Course>> courses(HttpSession session) {
        requireLogin(session);
        return ApiResponse.ok(service.listCourses());
    }
    @PostMapping("/courses")
    public ApiResponse<Course> saveCourse(@RequestBody Course c, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(service.saveCourse(c));
    }
    @DeleteMapping("/courses/{id}")
    public ApiResponse<Void> delCourse(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        service.delCourse(id);
        return ApiResponse.ok();
    }

    // 学期
    @GetMapping("/semesters")
    public ApiResponse<List<Semester>> semesters(HttpSession session) {
        requireLogin(session);
        return ApiResponse.ok(service.listSemesters());
    }
    @GetMapping("/semesters/current")
    public ApiResponse<Semester> currentSemester(HttpSession session) {
        requireLogin(session);
        return ApiResponse.ok(service.currentSemester());
    }
    @PostMapping("/semesters")
    public ApiResponse<Semester> saveSemester(@RequestBody Semester s, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(service.saveSemester(s));
    }
    @PostMapping("/semesters/{id}/current")
    public ApiResponse<Void> setCurrentSemester(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        service.setCurrentSemester(id);
        return ApiResponse.ok();
    }
    @DeleteMapping("/semesters/{id}")
    public ApiResponse<Void> delSemester(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        service.delSemester(id);
        return ApiResponse.ok();
    }
}