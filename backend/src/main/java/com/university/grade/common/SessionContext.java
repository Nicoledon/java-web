package com.university.grade.common;

import com.university.grade.entity.SysUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Session 工具类 + 权限控制
 */
@Component
public class SessionContext {

    public static final String KEY_USER = "CURRENT_USER";
    public static final String KEY_LOGIN_AT = "LOGIN_AT";
    public static final String KEY_STUDENT_ID = "STUDENT_ID";
    public static final String KEY_TEACHER_ID = "TEACHER_ID";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";

    public SysUser currentUser(HttpSession session) {
        SysUser u = (SysUser) session.getAttribute(KEY_USER);
        if (u == null) throw new UnauthorizedException("未登录或会话已过期");
        return u;
    }

    public void login(HttpSession session, SysUser user, Long studentId, Long teacherId) {
        session.setAttribute(KEY_USER, user);
        session.setAttribute(KEY_LOGIN_AT, System.currentTimeMillis());
        if (studentId != null) session.setAttribute(KEY_STUDENT_ID, studentId);
        if (teacherId != null) session.setAttribute(KEY_TEACHER_ID, teacherId);
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public void requireRole(HttpSession session, String... roles) {
        SysUser u = currentUser(session);
        List<String> allow = Arrays.asList(roles);
        if (!allow.contains(u.getRole())) {
            throw new ForbiddenException("无权限访问");
        }
    }

    public boolean hasRole(HttpSession session, String role) {
        SysUser u = (SysUser) session.getAttribute(KEY_USER);
        return u != null && role.equals(u.getRole());
    }
}