package com.university.grade.controller;

import com.university.grade.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> m = new HashMap<>();
        m.put("status", "UP");
        m.put("app", "University Grade Management System");
        m.put("version", "1.0.0");
        m.put("timestamp", System.currentTimeMillis());
        return ApiResponse.ok(m);
    }
}