package com.university.grade.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class PageResult<T> {
    private long total;
    private int page;
    private int size;
    private List<T> records;
    private int totalPages;

    public static <T> PageResult<T> of(List<T> records, long total, int page, int size) {
        PageResult<T> p = new PageResult<>();
        p.records = records;
        p.total = total;
        p.page = page;
        p.size = size;
        p.totalPages = size == 0 ? 0 : (int) Math.ceil((double) total / size);
        return p;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("total", total);
        m.put("page", page);
        m.put("size", size);
        m.put("totalPages", totalPages);
        m.put("records", records);
        return m;
    }
}