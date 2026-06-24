package com.university.grade.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "notice")
public class Notice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private String category;

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    @Column(nullable = false)
    private Integer pinned = 0;

    @Column(name = "created_at", insertable = false, updatable = false)
    private String createdAt;

    @Transient
    private String publisherName;
}