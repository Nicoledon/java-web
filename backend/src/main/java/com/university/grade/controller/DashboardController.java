package com.university.grade.controller;

import com.university.grade.common.SessionContext;
import com.university.grade.dto.ApiResponse;
import com.university.grade.dto.DashboardVO;
import com.university.grade.entity.SysUser;
import com.university.grade.service.DashboardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private DashboardService dashboardService;
    @Autowired private SessionContext sessionContext;

    @GetMapping("/admin")
    public ApiResponse<DashboardVO> admin(HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        return ApiResponse.ok(dashboardService.adminOverview());
    }

    @GetMapping("/teacher")
    public ApiResponse<DashboardVO> teacher(HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_TEACHER);
        SysUser u = sessionContext.currentUser(session);
        return ApiResponse.ok(dashboardService.teacherOverview(u.getId()));
    }

    @GetMapping("/student")
    public ApiResponse<DashboardVO> student(HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_STUDENT);
        SysUser u = sessionContext.currentUser(session);
        return ApiResponse.ok(dashboardService.studentOverview(u.getId()));
    }
}