package com.university.grade.controller;

import com.university.grade.dto.ApiResponse;
import com.university.grade.dto.LoginRequest;
import com.university.grade.dto.LoginResponse;
import com.university.grade.entity.SysUser;
import com.university.grade.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest req, HttpSession session) {
        return ApiResponse.ok(authService.login(req, session));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        authService.logout(session);
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(HttpSession session) {
        SysUser u = authService.current(session);
        Map<String, Object> m = new HashMap<>();
        m.put("user", u);
        m.put("role", u.getRole());
        return ApiResponse.ok(m);
    }
}