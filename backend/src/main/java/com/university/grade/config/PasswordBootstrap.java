package com.university.grade.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动完成后, 把 data.sql 中以 {noop} 开头的明文占位密码升级为 BCrypt 哈希.
 * 这样既保持 SQL 可读, 又保证运行期密码是 BCrypt 加密的.
 */
@Component
@Order(1)
public class PasswordBootstrap {

    private static final Logger log = LoggerFactory.getLogger(PasswordBootstrap.class);

    @Autowired private JdbcTemplate jdbc;
    @Autowired private PasswordEncoder encoder;

    @EventListener(ApplicationReadyEvent.class)
    public void upgradeNoopPasswords() {
        // 等待 schema 初始化完成 (最多 30s)
        long start = System.currentTimeMillis();
        boolean tableExists = false;
        while (System.currentTimeMillis() - start < 30_000) {
            try {
                Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM sys_user", Integer.class);
                if (c != null && c > 0) {
                    tableExists = true;
                    break;
                }
            } catch (Exception e) {
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
            }
        }
        if (!tableExists) {
            log.warn("[Bootstrap] sys_user 表为空或不存在, 跳过密码升级");
            return;
        }
        try {
            var rows = jdbc.queryForList(
                    "SELECT id, password FROM sys_user WHERE password LIKE '{noop}%'");
            int n = 0;
            for (var r : rows) {
                Long id = ((Number) r.get("id")).longValue();
                String pwd = ((String) r.get("password")).substring("{noop}".length());
                String hashed = encoder.encode(pwd);
                jdbc.update("UPDATE sys_user SET password=? WHERE id=?", hashed, id);
                n++;
            }
            log.info("[Bootstrap] 升级 {} 个账号的密码为 BCrypt 哈希", n);
        } catch (Exception e) {
            log.error("[Bootstrap] 升级密码失败", e);
        }
    }
}