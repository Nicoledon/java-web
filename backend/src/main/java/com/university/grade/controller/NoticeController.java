package com.university.grade.controller;

import com.university.grade.common.SessionContext;
import com.university.grade.dto.ApiResponse;
import com.university.grade.entity.Notice;
import com.university.grade.service.NoticeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    @Autowired private NoticeService noticeService;
    @Autowired private SessionContext sessionContext;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(HttpSession session) {
        sessionContext.currentUser(session);
        return ApiResponse.ok(noticeService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Notice> get(@PathVariable Long id, HttpSession session) {
        sessionContext.currentUser(session);
        return ApiResponse.ok(noticeService.getById(id));
    }

    @PostMapping
    public ApiResponse<Notice> create(@RequestBody Notice n, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        n.setPublisherId(sessionContext.currentUser(session).getId());
        return ApiResponse.ok(noticeService.save(n));
    }

    @PutMapping("/{id}")
    public ApiResponse<Notice> update(@PathVariable Long id, @RequestBody Notice n, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        Notice old = noticeService.getById(id);
        if (old == null) throw new com.university.grade.common.NotFoundException("通知不存在");
        old.setTitle(n.getTitle());
        old.setContent(n.getContent());
        old.setCategory(n.getCategory());
        old.setPinned(n.getPinned() == null ? 0 : n.getPinned());
        return ApiResponse.ok(noticeService.save(old));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpSession session) {
        sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
        noticeService.delete(id);
        return ApiResponse.ok();
    }
}