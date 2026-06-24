package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sys_log")
public class SysLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;
    private String username;
    @Column(nullable = false)
    private String operation;
    private String method;
    @Column(columnDefinition = "TEXT")
    private String params;
    private String ip;
    @Column(name = "created_at", insertable = false, updatable = false)
    private String createdAt;
}