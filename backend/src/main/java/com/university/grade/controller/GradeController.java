package com.university.grade.controller;

import com.university.grade.common.SessionContext;
import com.university.grade.dto.ApiResponse;
import com.university.grade.dto.StatisticsVO;
import com.university.grade.dto.TranscriptVO;
import com.university.grade.entity.SysUser;
import com.university.grade.repository.StudentRepository;
import com.university.grade.service.DashboardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    @Autowired private DashboardService dashboardService;
    @Autowired private SessionContext sessionContext;
    @Autowired private StudentRepository studentRepo;

    @GetMapping("/statistics")
    public ApiResponse<StatisticsVO> myStatistics(HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_STUDENT);
        SysUser u = sessionContext.currentUser(session);
        Long sid = studentRepo.findByUserId(u.getId()).map(s -> s.getId()).orElseThrow();
        return ApiResponse.ok(dashboardService.studentStatistics(sid));
    }

    @GetMapping("/transcript")
    public ApiResponse<TranscriptVO> myTranscript(HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_STUDENT);
        SysUser u = sessionContext.currentUser(session);
        Long sid = studentRepo.findByUserId(u.getId()).map(s -> s.getId()).orElseThrow();
        return ApiResponse.ok(dashboardService.studentTranscript(sid));
    }
}