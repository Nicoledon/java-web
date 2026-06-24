package com.university.grade.dto;

import com.university.grade.entity.SysUser;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private SysUser user;
    private String role;
    private Long studentId;   // 学生扩展ID
    private Long teacherId;   // 教师扩展ID
}