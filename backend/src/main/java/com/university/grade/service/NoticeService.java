package com.university.grade.service;

import com.university.grade.entity.Notice;
import com.university.grade.repository.NoticeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NoticeService {
    @Autowired private NoticeRepository noticeRepo;
    @Autowired private JdbcTemplate jdbc;

    public List<Map<String, Object>> listAll() {
        return jdbc.queryForList(
                "SELECT n.*, u.real_name AS publisher_name FROM notice n " +
                "JOIN sys_user u ON u.id=n.publisher_id " +
                "ORDER BY n.pinned DESC, n.created_at DESC");
    }

    public Notice getById(Long id) { return noticeRepo.findById(id).orElse(null); }

    public Notice save(Notice n) { return noticeRepo.save(n); }

    public void delete(Long id) { noticeRepo.deleteById(id); }
}