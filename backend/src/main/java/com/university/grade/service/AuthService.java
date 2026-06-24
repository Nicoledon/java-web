package com.university.grade.service;

import com.university.grade.common.SessionContext;
import com.university.grade.common.UnauthorizedException;
import com.university.grade.dto.LoginRequest;
import com.university.grade.dto.LoginResponse;
import com.university.grade.entity.SysUser;
import com.university.grade.repository.SysUserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    @Autowired private SysUserRepository userRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private SessionContext sessionContext;

    public LoginResponse login(LoginRequest req, HttpSession session) {
        SysUser user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new UnauthorizedException("用户名或密码错误"));
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new UnauthorizedException("账号已被禁用");
        }
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("用户名或密码错误");
        }
        Long studentId = null, teacherId = null;
        if (SessionContext.ROLE_STUDENT.equals(user.getRole())) {
            studentId = userRepo.findById(user.getId()).map(u -> u.getId()).orElse(null);
        } else if (SessionContext.ROLE_TEACHER.equals(user.getRole())) {
            teacherId = user.getId();
        }
        sessionContext.login(session, user, studentId, teacherId);
        return new LoginResponse(user, user.getRole(), studentId, teacherId);
    }

    public void logout(HttpSession session) {
        sessionContext.logout(session);
    }

    public SysUser current(HttpSession session) {
        return sessionContext.currentUser(session);
    }

    @Transactional
    public SysUser register(SysUser user) {
        if (userRepo.existsByUsername(user.getUsername())) {
            throw new com.university.grade.common.BizException("用户名已存在");
        }
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepo.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String oldPwd, String newPwd) {
        SysUser u = userRepo.findById(userId).orElseThrow();
        if (!encoder.matches(oldPwd, u.getPassword())) {
            throw new com.university.grade.common.BizException("原密码错误");
        }
        u.setPassword(encoder.encode(newPwd));
        u.setUpdatedAt(java.time.LocalDateTime.now().toString());
        userRepo.save(u);
    }

    public List<SysUser> listAll() { return userRepo.findAll(); }
}