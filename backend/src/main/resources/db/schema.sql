-- =====================================================
-- 大学成绩管理系统 - 数据库 Schema (SQLite)
-- =====================================================

-- 用户表（所有登录账号）
CREATE TABLE IF NOT EXISTS sys_user (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    username     TEXT    NOT NULL UNIQUE,
    password     TEXT    NOT NULL,                   -- BCrypt 加密
    role         TEXT    NOT NULL,                   -- ADMIN / TEACHER / STUDENT
    real_name    TEXT    NOT NULL,
    avatar       TEXT,
    email        TEXT,
    phone        TEXT,
    status       INTEGER NOT NULL DEFAULT 1,         -- 1启用 / 0禁用
    created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    updated_at   TEXT
);

-- 学院
CREATE TABLE IF NOT EXISTS department (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    code         TEXT    NOT NULL UNIQUE,
    name         TEXT    NOT NULL,
    description  TEXT,
    created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- 专业
CREATE TABLE IF NOT EXISTS major (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    code           TEXT    NOT NULL UNIQUE,
    name           TEXT    NOT NULL,
    department_id  INTEGER NOT NULL,
    duration       INTEGER NOT NULL DEFAULT 4,        -- 学制(年)
    degree         TEXT    NOT NULL DEFAULT '工学学士',
    description    TEXT,
    FOREIGN KEY (department_id) REFERENCES department(id)
);

-- 班级
CREATE TABLE IF NOT EXISTS school_class (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    code         TEXT    NOT NULL UNIQUE,
    name         TEXT    NOT NULL,
    major_id     INTEGER NOT NULL,
    grade_year   INTEGER NOT NULL,                   -- 入学年份, 例如 2022
    counselor_id INTEGER,                             -- 班主任(user.id)
    head_count   INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (major_id) REFERENCES major(id),
    FOREIGN KEY (counselor_id) REFERENCES sys_user(id)
);

-- 教师扩展表
CREATE TABLE IF NOT EXISTS teacher (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id      INTEGER NOT NULL UNIQUE,
    teacher_no   TEXT    NOT NULL UNIQUE,             -- 工号
    department_id INTEGER NOT NULL,
    title        TEXT    NOT NULL,                    -- 助教/讲师/副教授/教授
    education    TEXT,                                -- 学历
    research_dir TEXT,
    entry_date   TEXT,
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (department_id) REFERENCES department(id)
);

-- 学生扩展表
CREATE TABLE IF NOT EXISTS student (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id      INTEGER NOT NULL UNIQUE,
    student_no   TEXT    NOT NULL UNIQUE,             -- 学号
    class_id     INTEGER NOT NULL,
    gender       TEXT,                                -- 男/女
    birth_date   TEXT,
    id_card      TEXT,
    enrollment_year INTEGER NOT NULL,
    status       TEXT    NOT NULL DEFAULT '在读',     -- 在读/毕业/休学/退学
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (class_id) REFERENCES school_class(id)
);

-- 学期
CREATE TABLE IF NOT EXISTS semester (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    code         TEXT    NOT NULL UNIQUE,             -- 2024-2025-1
    name         TEXT    NOT NULL,                    -- 2024-2025学年第一学期
    start_date   TEXT    NOT NULL,
    end_date     TEXT    NOT NULL,
    is_current   INTEGER NOT NULL DEFAULT 0
);

-- 课程
CREATE TABLE IF NOT EXISTS course (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    code          TEXT    NOT NULL UNIQUE,
    name          TEXT    NOT NULL,
    credits       REAL    NOT NULL,                   -- 学分
    hours         INTEGER NOT NULL,                   -- 总学时
    course_type   TEXT    NOT NULL,                   -- 必修/选修/实践
    department_id INTEGER NOT NULL,
    description   TEXT,
    FOREIGN KEY (department_id) REFERENCES department(id)
);

-- 开课计划（某学期某个教师教某门课给某个班级）
CREATE TABLE IF NOT EXISTS course_offering (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    course_id    INTEGER NOT NULL,
    teacher_id   INTEGER NOT NULL,
    class_id     INTEGER NOT NULL,
    semester_id  INTEGER NOT NULL,
    schedule     TEXT,                                -- 上课时间描述, 周一1-2节
    location     TEXT,                                -- 教室
    capacity     INTEGER NOT NULL DEFAULT 50,
    status       TEXT    NOT NULL DEFAULT '已开课',   -- 已开课/已结课/已取消
    FOREIGN KEY (course_id) REFERENCES course(id),
    FOREIGN KEY (teacher_id) REFERENCES teacher(id),
    FOREIGN KEY (class_id) REFERENCES school_class(id),
    FOREIGN KEY (semester_id) REFERENCES semester(id),
    UNIQUE (course_id, teacher_id, class_id, semester_id)
);

-- 成绩
CREATE TABLE IF NOT EXISTS grade (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    offering_id   INTEGER NOT NULL,
    student_id    INTEGER NOT NULL,
    usual_score   REAL    DEFAULT 0,                  -- 平时成绩
    midterm_score REAL    DEFAULT 0,                  -- 期中成绩
    final_score   REAL    DEFAULT 0,                  -- 期末成绩
    total_score   REAL    DEFAULT 0,                  -- 总评成绩
    grade_point   REAL    DEFAULT 0,                  -- 绩点
    level         TEXT,                                -- 优秀/良好/中等/及格/不及格
    makeup_score  REAL,                                -- 补考成绩
    remark        TEXT,
    entered_by    INTEGER,                             -- 录入人
    entered_at    TEXT,
    updated_at    TEXT,
    FOREIGN KEY (offering_id) REFERENCES course_offering(id),
    FOREIGN KEY (student_id) REFERENCES student(id),
    FOREIGN KEY (entered_by) REFERENCES sys_user(id),
    UNIQUE (offering_id, student_id)
);

-- 通知公告
CREATE TABLE IF NOT EXISTS notice (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    title        TEXT    NOT NULL,
    content      TEXT    NOT NULL,
    category     TEXT    NOT NULL DEFAULT '通知',     -- 通知/公告/新闻
    publisher_id INTEGER NOT NULL,
    pinned       INTEGER NOT NULL DEFAULT 0,
    created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (publisher_id) REFERENCES sys_user(id)
);

-- 操作日志
CREATE TABLE IF NOT EXISTS sys_log (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id      INTEGER,
    username     TEXT,
    operation    TEXT    NOT NULL,
    method       TEXT,
    params       TEXT,
    ip           TEXT,
    created_at   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_student_class ON student(class_id);
CREATE INDEX IF NOT EXISTS idx_grade_student ON grade(student_id);
CREATE INDEX IF NOT EXISTS idx_grade_offering ON grade(offering_id);
CREATE INDEX IF NOT EXISTS idx_offering_semester ON course_offering(semester_id);
CREATE INDEX IF NOT EXISTS idx_offering_teacher ON course_offering(teacher_id);
CREATE INDEX IF NOT EXISTS idx_offering_class ON course_offering(class_id);