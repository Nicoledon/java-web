#!/usr/bin/env python3
"""
生成大学成绩管理系统的初始化测试数据 (data.sql)
- 1个管理员, 12个教师, 120个学生
- 5个学院, 12个专业, 12个班级
- 8个学期, 50门课程, 若干开课计划与成绩
"""
import random
from pathlib import Path

random.seed(20250124)  # 保证可复现

OUT = Path(__file__).parent / "data.sql"

# ---------------- 通用工具 ----------------
def bcrypt_hash(plain: str) -> str:
    # 用 {noop} 前缀, 让 Spring Security DelegatingPasswordEncoder 自动识别为明文
    return "{noop}" + plain

PWD = bcrypt_hash("123456")  # 所有账号密码均为 123456

# ---------------- 学院 ----------------
DEPARTMENTS = [
    ("DEP01", "计算机科学与技术学院", "聚焦人工智能、大数据、云计算等前沿方向"),
    ("DEP02", "电子信息工程学院", "通信工程、电子科学与技术"),
    ("DEP03", "机械工程学院", "智能制造、机器人"),
    ("DEP04", "经济管理学院", "经济学、金融学、工商管理"),
    ("DEP05", "外国语学院", "英语、日语、翻译"),
]

# ---------------- 专业 ----------------
MAJORS = [
    # code, name, dep_idx, duration, degree
    ("MAJ01", "计算机科学与技术",     0, 4, "工学学士"),
    ("MAJ02", "软件工程",            0, 4, "工学学士"),
    ("MAJ03", "人工智能",            0, 4, "工学学士"),
    ("MAJ04", "数据科学与大数据技术", 0, 4, "工学学士"),
    ("MAJ05", "通信工程",            1, 4, "工学学士"),
    ("MAJ06", "电子科学与技术",      1, 4, "工学学士"),
    ("MAJ07", "机械设计制造及其自动化", 2, 4, "工学学士"),
    ("MAJ08", "智能制造工程",        2, 4, "工学学士"),
    ("MAJ09", "金融学",              3, 4, "经济学学士"),
    ("MAJ10", "工商管理",            3, 4, "管理学学士"),
    ("MAJ11", "会计学",              3, 4, "管理学学士"),
    ("MAJ12", "英语",                4, 4, "文学学士"),
]

# ---------------- 学期 ----------------
SEMESTERS = [
    # code, name, start, end, is_current
    ("2021-2022-1", "2021-2022学年第一学期", "2021-09-01", "2022-01-15", 0),
    ("2021-2022-2", "2021-2022学年第二学期", "2022-02-20", "2022-07-10", 0),
    ("2022-2023-1", "2022-2023学年第一学期", "2022-09-01", "2023-01-15", 0),
    ("2022-2023-2", "2022-2023学年第二学期", "2023-02-20", "2023-07-10", 0),
    ("2023-2024-1", "2023-2024学年第一学期", "2023-09-01", "2024-01-15", 0),
    ("2023-2024-2", "2023-2024学年第二学期", "2024-02-20", "2024-07-10", 0),
    ("2024-2025-1", "2024-2025学年第一学期", "2024-09-01", "2025-01-15", 0),
    ("2024-2025-2", "2024-2025学年第二学期", "2025-02-20", "2025-07-10", 1),  # 当前
]

# ---------------- 课程 ----------------
COURSES = [
    # 计算机类
    ("CSE101", "C语言程序设计",         4.0, 64,  "必修", 0),
    ("CSE102", "数据结构",              4.0, 64,  "必修", 0),
    ("CSE201", "计算机组成原理",         4.0, 64,  "必修", 0),
    ("CSE202", "操作系统",              3.5, 56,  "必修", 0),
    ("CSE203", "计算机网络",            3.5, 56,  "必修", 0),
    ("CSE204", "数据库系统原理",         3.5, 56,  "必修", 0),
    ("CSE301", "软件工程",              3.0, 48,  "必修", 0),
    ("CSE302", "面向对象程序设计(Java)", 3.5, 56,  "必修", 0),
    ("CSE303", "Web应用开发",           3.0, 48,  "必修", 0),
    ("CSE304", "编译原理",              3.0, 48,  "选修", 0),
    ("CSE305", "算法设计与分析",         3.0, 48,  "必修", 0),
    ("CSE401", "人工智能导论",           3.0, 48,  "选修", 0),
    ("CSE402", "机器学习",              3.0, 48,  "选修", 0),
    ("CSE403", "深度学习与应用",         2.5, 40,  "选修", 0),
    ("CSE404", "大数据处理技术",         2.5, 40,  "选修", 0),
    ("CSE405", "云计算与分布式系统",     2.5, 40,  "选修", 0),
    ("CSE406", "Python数据分析",         2.0, 32,  "选修", 0),
    ("CSE407", "计算机图形学",           2.5, 40,  "选修", 0),
    # 电子信息
    ("EEE101", "电路分析基础",           4.0, 64,  "必修", 1),
    ("EEE201", "模拟电子技术",           4.0, 64,  "必修", 1),
    ("EEE202", "数字电子技术",           3.5, 56,  "必修", 1),
    ("EEE301", "信号与系统",             3.5, 56,  "必修", 1),
    ("EEE302", "通信原理",              3.5, 56,  "必修", 1),
    ("EEE303", "数字信号处理",           3.0, 48,  "必修", 1),
    ("EEE401", "嵌入式系统设计",         2.5, 40,  "选修", 1),
    ("EEE402", "物联网技术",            2.5, 40,  "选修", 1),
    # 机械
    ("MEE101", "工程制图",              4.0, 64,  "必修", 2),
    ("MEE201", "理论力学",              4.0, 64,  "必修", 2),
    ("MEE202", "材料力学",              3.5, 56,  "必修", 2),
    ("MEE301", "机械原理",              3.5, 56,  "必修", 2),
    ("MEE302", "数控技术",              3.0, 48,  "必修", 2),
    ("MEE401", "工业机器人",            2.5, 40,  "选修", 2),
    # 经管
    ("BUS101", "微观经济学",            3.5, 56,  "必修", 3),
    ("BUS102", "宏观经济学",            3.5, 56,  "必修", 3),
    ("BUS201", "会计学原理",            3.0, 48,  "必修", 3),
    ("BUS202", "管理学原理",            3.0, 48,  "必修", 3),
    ("BUS301", "金融市场学",            3.0, 48,  "必修", 3),
    ("BUS302", "财务报表分析",           3.0, 48,  "必修", 3),
    ("BUS401", "投资学",                2.5, 40,  "选修", 3),
    ("BUS402", "市场营销学",            2.5, 40,  "选修", 3),
    # 外语
    ("ENG101", "综合英语I",            4.0, 64,  "必修", 4),
    ("ENG102", "综合英语II",           4.0, 64,  "必修", 4),
    ("ENG201", "英语听力",              2.0, 32,  "必修", 4),
    ("ENG202", "英语口语",              2.0, 32,  "必修", 4),
    ("ENG203", "英美文学选读",          2.5, 40,  "必修", 4),
    ("ENG301", "翻译理论与实践",         2.5, 40,  "必修", 4),
    ("ENG401", "学术英语写作",          2.0, 32,  "选修", 4),
    # 公共必修
    ("GEN101", "高等数学A",             5.0, 80,  "必修", 0),
    ("GEN102", "线性代数",              3.0, 48,  "必修", 0),
    ("GEN103", "概率论与数理统计",       3.5, 56,  "必修", 0),
    ("GEN104", "大学英语",              4.0, 64,  "必修", 4),
    ("GEN105", "马克思主义基本原理",     3.0, 48,  "必修", 3),
    ("GEN106", "思想道德与法治",         2.0, 32,  "必修", 3),
]

# ---------------- 教师 ----------------
TEACHER_LAST = ["张", "王", "李", "赵", "刘", "陈", "杨", "黄", "周", "吴", "徐", "孙"]
TEACHER_FIRST_M = ["建国", "志远", "海涛", "建华", "永强", "伟", "磊", "勇", "军", "斌", "杰", "峰"]
TEACHER_FIRST_F = ["丽", "敏", "静", "霞", "燕", "艳", "娟", "芳", "婷", "雪", "倩", "晓"]

TEACHER_TITLES = ["讲师", "讲师", "副教授", "副教授", "教授"]
TEACHER_EDU    = ["博士", "博士", "博士", "硕士"]

# 12 名教师 (user_id 起始为 2, admin=1)
TEACHERS = [
    (2,  "张志远",   "M", "T2001001", 0, "教授"),
    (3,  "王海涛",   "M", "T2002002", 0, "副教授"),
    (4,  "李建华",   "F", "T2003003", 0, "副教授"),
    (5,  "赵永强",   "M", "T2004004", 0, "讲师"),
    (6,  "刘伟",     "M", "T2005005", 0, "讲师"),
    (7,  "陈敏",     "F", "T2006006", 1, "教授"),
    (8,  "杨磊",     "M", "T2007007", 1, "副教授"),
    (9,  "黄静",     "F", "T2008008", 2, "副教授"),
    (10, "周勇",     "M", "T2009009", 3, "教授"),
    (11, "吴霞",     "F", "T2010010", 3, "副教授"),
    (12, "徐军",     "M", "T2011011", 4, "副教授"),
    (13, "孙杰",     "M", "T2012012", 4, "讲师"),
]

# ---------------- 学生姓名 ----------------
SURNAMES = ["李", "王", "张", "刘", "陈", "杨", "黄", "赵", "周", "吴", "徐", "孙", "马", "朱", "胡", "林", "郭", "何", "高", "罗", "郑", "梁", "谢", "宋", "唐", "许", "韩", "冯", "邓", "曹", "彭", "曾", "萧", "田", "董", "袁", "潘", "于", "蒋", "蔡", "余", "杜", "叶", "程", "苏", "魏", "吕", "丁", "任", "沈", "姚", "卢", "姜", "崔", "钟", "谭", "陆", "汪", "范", "金", "石", "廖", "贾", "夏", "韦", "付", "方", "白", "邹", "孟", "熊", "秦", "邱", "江", "尹", "薛", "闫", "段", "雷", "侯", "龙", "史", "陶", "黎", "贺", "顾", "毛", "郝", "龚", "邵", "万", "钱", "严", "覃", "武", "戴", "莫", "孔", "向", "汤"]
GIVEN_M = ["伟", "强", "磊", "军", "勇", "杰", "涛", "明", "超", "辉", "建国", "志强", "建华", "海涛", "俊", "浩", "宇", "浩然", "天宇", "宇航", "梓豪", "子轩", "昊然", "泽宇", "思源", "致远", "天佑", "嘉豪", "哲翰", "语桐", "星宇", "亦凡", "凌霄", "晨阳", "鸿涛", "博文", "鸿渐", "俊熙", "逸尘", "清韵", "凌风", "浩宇", "凯", "亮", "志", "远", "波", "鹏", "辉", "凯", "瑞", "鑫", "涛", "斌", "鑫", "浩", "强", "辉", "飞", "宁", "毅", "林", "平", "刚", "桂", "博", "彪", "昕", "岩", "晔", "铎", "镭", "锵", "镕", "澈", "澎", "澍", "瀛", "灏", "瀚", "炜", "炅", "烜", "炟", "燊", "熠", "燚", "瓒", "玮", "珩", "瑧", "璇", "琛", "琬", "琰", "珂", "珈", "璞", "璠", "璧", "韫", "飏", "腾", "骞", "骅", "骐", "骥", "麒", "麓", "麟", "黛", "麒", "骏", "骧", "骐", "骞", "骜", "骅", "骈", "鹍", "鹏", "鹤", "鹂", "鸾", "凤", "鸣", "鸾", "鸿", "骊", "骓", "骁", "骆", "骅", "骐", "骠", "骡", "骢", "驿", "骈", "骁", "骂", "骘", "骜", "骞"]
GIVEN_F = ["芳", "娟", "敏", "静", "丽", "艳", "霞", "燕", "婷", "雪", "倩", "晓", "玲", "桂英", "丹", "萍", "佳", "欣", "怡", "思", "梦", "雨彤", "梓涵", "可馨", "雅婷", "雨欣", "思琪", "妙彤", "若曦", "美玲", "雅静", "雨萱", "可怡", "思颖", "雨涵", "美琪", "雅琪", "思妍", "雨彤", "欣妍", "可昕", "雅雯", "雨欣", "思怡", "雨萱", "雅琴", "诗琪", "美琳", "思婧", "可馨", "雨萌", "美琪", "雅诗", "诗韵", "雨嘉", "美娜", "雅洁", "诗瑶", "美珊", "雅雯", "诗语", "美颖", "雅楠", "美琪", "雅丽", "美怡", "雅莉", "诗洁", "美玲", "雅颖", "诗颖", "美欣", "雅洁", "诗颖", "美欣", "诗晴", "雅慧", "诗涵", "美玲", "雅颖", "雅静", "诗妍", "美佳", "雅芝", "美玲", "诗颖", "雅慧", "诗涵", "美玲", "雅洁", "美怡", "雅洁", "雅洁", "雅静", "雅婷", "雅诗", "雅雯", "雅欣", "雅丽", "雅莉", "雅倩", "雅芝", "雅洁", "雅静", "雅婷", "雅雯", "雅欣", "雅丽", "雅莉", "雅倩", "雅婷", "雅洁", "雅颖", "雅丽", "雅莉", "雅倩", "雅婷", "雅诗"]

# ---------------- 课程时段 ----------------
SCHEDULES = [
    "周一第1-2节", "周一第3-4节", "周一第5-6节", "周一第7-8节", "周一第9-10节",
    "周二第1-2节", "周二第3-4节", "周二第5-6节", "周二第7-8节", "周二第9-10节",
    "周三第1-2节", "周三第3-4节", "周三第5-6节", "周三第7-8节", "周三第9-10节",
    "周四第1-2节", "周四第3-4节", "周四第5-6节", "周四第7-8节", "周四第9-10节",
    "周五第1-2节", "周五第3-4节", "周五第5-6节", "周五第7-8节", "周五第9-10节",
]
LOCATIONS = [f"{b}{n:03d}" for b in ["教A", "教B", "教C", "实D", "实E", "图F"] for n in range(101, 121)]

# ===================================================
# 生成 SQL
# ===================================================
out = []
out.append("-- =====================================================")
out.append("-- 大学成绩管理系统 - 初始测试数据")
out.append("-- 由 Python 脚本生成, 可重复执行")
out.append("-- =====================================================\n")

# ---- sys_user: 1 admin + 12 teachers + 120 students + 12 counselors = 145
out.append("-- ---------- 用户账号 ----------")

# admin
out.append(f"INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES "
           f"('admin', '{PWD}', 'ADMIN', '系统管理员', 'admin@uni.edu.cn', '13800000000', 1);")

# teachers
out.append("\n-- 教师账号")
for _, name, gender, tno, dep_idx, title in TEACHERS:
    username = tno.lower()
    email = f"{username}@uni.edu.cn"
    out.append(f"INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES "
               f"('{username}', '{PWD}', 'TEACHER', '{name}', '{email}', '138{username[-4:]}8888', 1);")

# students
out.append("\n-- 学生账号(后写, 需要先确定 student_no)")
student_records = []  # (user_id, student_no, name, gender, major_idx, class_idx)

# 12 个班级, 4 个年级(2021/2022/2023/2024), 共 12 * 4 = 48 个班级班次
# 但我们仅给每个专业每年级一个班, 12专业 x 4年级 = 48个班, 太小
# 改成: 12专业 x 4年级 = 48个班, 班容量=25, 120 / 48 ≈ 2-3人/班 -> 数据量太小
# 调整为: 12个班级对应 12 个专业, 每个班4个年级, 共48个班; 我们随机抽 48 个班, 学生120人分布其中
# 再改: 直接 12 个专业, 每个专业仅当前 1 个班, 4 年级, 班容量 30
# 简化: 12个专业, 每个专业4个年级, 4 * 12 = 48 班, 每班约 30 学生 -> 1440, 太多
# 折中: 12 个专业, 每专业 1 个当前班级(2024级), 班容量 10 = 120 学生.
# 但还需要更完整的多班级演示. 最终方案: 12 个专业 x 2 年级(2022, 2023) = 24 个班, 每班 5 人 = 120
# 这样既能展示多班级, 又能控制总数

GRADE_YEARS = [2022, 2023, 2024]  # 3 个年级
class_records = []  # (class_id(=主键), class_code, name, major_idx, grade_year, counselor_user_id)

# 管理员 user_id=1, 教师 2-13, 学生从 14 开始
TEACHER_USER_ID_START = 2
STUDENT_USER_ID_START = TEACHER_USER_ID_START + len(TEACHERS)  # 14
next_student_uid = STUDENT_USER_ID_START
next_student_pid = 1  # student.id 主键, 从 1 开始

for major_idx, (mcode, mname, dep_idx, duration, degree) in enumerate(MAJORS):
    for gy in GRADE_YEARS:
        class_no = len(class_records) + 1
        class_code = f"CL{gy}{mcode[-2:]}{class_no:02d}"
        class_name = f"{gy}级{mname}{class_no:02d}班"
        # 班主任随机一名同学院教师 user_id
        counselor_uid = random.choice([t[0] for t in TEACHERS if t[4] == dep_idx])
        class_records.append((class_code, class_name, major_idx, gy, counselor_uid))
        # head_count 后写
out.append("\n-- 学生账号批量")
all_students = []  # (student_pid, user_id, student_no, real_name, gender, class_idx, major_idx, gy)
for class_idx, (ccode, cname, major_idx, gy, counselor_uid) in enumerate(class_records):
    head = 4 + random.randint(1, 3)  # 4-6 学生/班
    for k in range(head):
        gender = random.choice(["M", "F"])
        if gender == "M":
            gname = random.choice(GIVEN_M)
        else:
            gname = random.choice(GIVEN_F)
        sname = random.choice(SURNAMES) + gname
        sno = f"{gy}{major_idx+1:02d}{class_idx+1:02d}{k+1:02d}"  # 学号: 年级+专业+班级+序号
        uname = f"stu_{sno}"
        email = f"{uname}@stu.uni.edu.cn"
        out.append(f"INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES "
                   f"('{uname}', '{PWD}', 'STUDENT', '{sname}', '{email}', '139{sno[-8:]}', 1);")
        all_students.append((next_student_pid, next_student_uid, sno, sname, gender, class_idx, major_idx, gy))
        next_student_pid += 1
        next_student_uid += 1

# 实际学生数
STUDENT_COUNT = len(all_students)
print(f"生成 {STUDENT_COUNT} 个学生")

# ---- 学院
out.append("\n-- ---------- 学院 ----------")
for i, (code, name, desc) in enumerate(DEPARTMENTS):
    out.append(f"INSERT INTO department (code, name, description) VALUES ('{code}', '{name}', '{desc}');")

# ---- 专业
out.append("\n-- ---------- 专业 ----------")
for i, (code, name, dep_idx, duration, degree) in enumerate(MAJORS):
    out.append(f"INSERT INTO major (code, name, department_id, duration, degree) VALUES "
               f"('{code}', '{name}', {dep_idx+1}, {duration}, '{degree}');")

# ---- 班级
out.append("\n-- ---------- 班级 ----------")
for cidx, (ccode, cname, midx, gy, cuid) in enumerate(class_records):
    out.append(f"INSERT INTO school_class (code, name, major_id, grade_year, counselor_id, head_count) VALUES "
               f"('{ccode}', '{cname}', {midx+1}, {gy}, {cuid}, 0);")

# ---- 教师扩展
out.append("\n-- ---------- 教师扩展 ----------")
for i, (uid, name, gender, tno, dep_idx, title) in enumerate(TEACHERS):
    edu = random.choice(TEACHER_EDU)
    entry_year = random.randint(2008, 2018)
    out.append(f"INSERT INTO teacher (user_id, teacher_no, department_id, title, education, research_dir, entry_date) VALUES "
               f"({uid}, '{tno}', {dep_idx+1}, '{title}', '{edu}', '人工智能与教育大数据', '{entry_year}-09-01');")

# ---- 学生扩展
out.append("\n-- ---------- 学生扩展 ----------")
for pid, uid, sno, sname, gender, cidx, midx, gy in all_students:
    birth = f"{gy}-0{random.randint(1,9)}-{random.randint(10,28):02d}"
    status = "在读"
    if gy <= 2022 and random.random() < 0.3:
        status = "毕业"
    out.append(f"INSERT INTO student (id, user_id, student_no, class_id, gender, birth_date, enrollment_year, status) VALUES "
               f"({pid}, {uid}, '{sno}', {cidx+1}, '{gender}', '{birth}', {gy}, '{status}');")

# 更新班级人数
out.append("\n-- ---------- 班级人数更新 ----------")
class_head = {cidx: 0 for cidx in range(len(class_records))}
for _, _, _, _, _, cidx, _, _ in all_students:
    class_head[cidx] += 1
    for cidx, cnt in class_head.items():
        if isinstance(cidx, int):
            out.append(f"UPDATE school_class SET head_count = {cnt} WHERE id = {cidx+1};")

# ---- 学期
out.append("\n-- ---------- 学期 ----------")
for code, name, s, e, cur in SEMESTERS:
    out.append(f"INSERT INTO semester (code, name, start_date, end_date, is_current) VALUES "
               f"('{code}', '{name}', '{s}', '{e}', {cur});")

# ---- 课程
out.append("\n-- ---------- 课程 ----------")
for i, (code, name, credit, hours, ctype, dep_idx) in enumerate(COURSES):
    desc = f"本课程系统讲授{name}的基本理论、方法与应用,是{DEPARTMENTS[dep_idx][1]}的核心课程之一。"
    out.append(f"INSERT INTO course (code, name, credits, hours, course_type, department_id, description) VALUES "
               f"('{code}', '{name}', {credit}, {hours}, '{ctype}', {dep_idx+1}, '{desc}');")

# ---- 开课计划 + 成绩
# 思路: 对每个班级在每个学期, 分配4-6门课; 课程选择该班级专业的同学院课程 + 公共课
# 当前学期 2024-2025-2: 4-2025; 历史学期也已结课, 可以填入成绩
out.append("\n-- ---------- 开课计划 (course_offering) ----------")

offerings = []  # (offering_id, course_id, teacher_id, class_id, semester_id, schedule, location, status)

offer_id = 1
# 1-based semester id
for sem_idx, (scode, sname, s, e, cur) in enumerate(SEMESTERS):
    sem_id = sem_idx + 1
    status = "已结课" if not cur else "已开课"
    # 仅对在读学生所属年级 (>= 该学期年份-4) 的班级开课
    for cidx, (ccode, cname, midx, gy, cuid) in enumerate(class_records):
        # 该班级所属学生入学年份
        enroll_year = gy
        sem_year = int(scode[:4])
        # 当 semester 在 enrollment 之前或之后 4 年以上, 跳过
        if sem_year < enroll_year or sem_year > enroll_year + 4:
            continue
        # 本学期该班级的课程数
        major = MAJORS[midx]
        major_dep = major[2]  # MAJORS 元素顺序: code,name,dep_idx,duration,degree
        # 候选课程: 同学院 + 公共课
        candidates = [(i+1, c) for i, c in enumerate(COURSES) if c[5] == major_dep or c[5] == 0 or (c[5] == 4 and c[0].startswith("GEN"))]
        # 加入跨专业选修: 随机抽 1-2 门其他学院
        for c in COURSES:
            if c[0].startswith("GEN") and c not in [x[1] for x in candidates]:
                candidates.append((COURSES.index(c)+1, c))
        random.shuffle(candidates)
        # 本学期课数 4-6
        sem_course_cnt = random.randint(4, 6)
        chosen_courses = candidates[:sem_course_cnt]
        for ci, (course_id, c) in enumerate(chosen_courses):
            # 教师: 同学院教师
            same_dep_teachers = [t for t in TEACHERS if t[4] == major_dep]
            if not same_dep_teachers:
                same_dep_teachers = TEACHERS
            t = random.choice(same_dep_teachers)
            teacher_id = TEACHERS.index(t) + 1  # 1-based teacher.id
            schedule = random.choice(SCHEDULES)
            location = random.choice(LOCATIONS)
            out.append(f"INSERT INTO course_offering (course_id, teacher_id, class_id, semester_id, schedule, location, capacity, status) VALUES "
                       f"({course_id}, {teacher_id}, {cidx+1}, {sem_id}, '{schedule}', '{location}', 60, '{status}');")
            offerings.append((offer_id, course_id, teacher_id, cidx+1, sem_id, schedule, location, status, c))
            offer_id += 1
print(f"生成 {len(offerings)} 个开课计划")

# ---- 成绩
out.append("\n-- ---------- 成绩 ----------")

def calc_total(usual, mid, fin, ctype):
    """计算总评: 必修 平时20+期中30+期末50, 选修/实践 不同"""
    if ctype == "必修":
        return round(usual * 0.2 + mid * 0.3 + fin * 0.5, 1)
    else:
        return round(usual * 0.3 + mid * 0.2 + fin * 0.5, 1)

def calc_gp(total):
    if total >= 90: return 4.0
    if total >= 85: return 3.7
    if total >= 82: return 3.3
    if total >= 78: return 3.0
    if total >= 75: return 2.7
    if total >= 72: return 2.3
    if total >= 68: return 2.0
    if total >= 64: return 1.5
    if total >= 60: return 1.0
    return 0.0

def calc_level(total):
    if total >= 90: return "优秀"
    if total >= 80: return "良好"
    if total >= 70: return "中等"
    if total >= 60: return "及格"
    return "不及格"

# 班级 -> 学生列表 (student_pid, user_id, sno)
class_to_students = {cidx: [] for cidx in range(len(class_records))}
for pid, uid, sno, sname, gender, cidx, midx, gy in all_students:
    class_to_students[cidx].append((pid, uid, sno))

grade_count = 0
for (offer_id_, course_id, teacher_id, class_id, sem_id, schedule, location, status, c) in offerings:
    ctype = c[4]   # 必修/选修/实践
    ccredit = c[2] # 学分
    students_in_class = class_to_students.get(class_id - 1, [])
    if not students_in_class:
        continue
    for (stu_pid, stu_uid, sno) in students_in_class:
        # 已结课的学期 -> 完整成绩, 当前学期 -> 部分
        if status == "已结课":
            usual = round(random.uniform(70, 98), 1)
            mid   = round(random.uniform(65, 95), 1)
            fin   = round(random.uniform(60, 95), 1)
        else:
            # 当前学期只有部分成绩, 期末尚未录入
            usual = round(random.uniform(70, 95), 1)
            mid   = round(random.uniform(65, 92), 1)
            fin   = 0
        total = calc_total(usual, mid, fin, ctype)
        gp = calc_gp(total)
        level = calc_level(total)
        makeup = ""
        if fin < 60 and status == "已结课":
            makeup_score = round(min(95, fin + random.uniform(5, 25)), 1)
            makeup = f", makeup_score = {makeup_score}"
        else:
            makeup_score = None
        entered_at = f"2025-01-1{random.randint(0,9)}" if status == "已结课" else f"2025-05-1{random.randint(0,5)}"
        remark = ""
        if makeup_score is not None and makeup_score < 60:
            remark = "缺考"
        makeup_col = f", makeup_score" if makeup_score is not None else ""
        if makeup_score is not None:
            # 已有 makeup 字段名, 重新组装
            makeup_str = f"{makeup_score}"
        else:
            makeup_str = "NULL"
        # 关键: grade.student_id 引用的是 student.id(主键), 而不是 user_id
        out.append(f"INSERT INTO grade (offering_id, student_id, usual_score, midterm_score, final_score, total_score, grade_point, level, makeup_score, remark, entered_by, entered_at) VALUES "
                   f"({offer_id_}, {stu_pid}, {usual}, {mid}, {fin}, {total}, {gp}, '{level}', {makeup_str}, '{remark}', {teacher_id}, '{entered_at}');")
        grade_count += 1

print(f"生成 {grade_count} 条成绩")

# ---- 通知公告
out.append("\n-- ---------- 通知公告 ----------")
notices = [
    ("关于2024-2025学年第二学期成绩录入的通知", "各位教师请于考试结束后两周内完成成绩录入, 系统将于2025年7月1日24:00关闭本学期成绩录入入口。", "通知", 1, 1),
    ("2024-2025学年优秀学生奖学金评选结果公示", "经学院初评、教务处审核, 共评选出2024-2025学年一等奖学金50名、二等奖学金120名、三等奖学金200名, 名单详见附件。", "公告", 1, 1),
    ("期末考试诚信应考倡议书", "期末考试临近, 全体同学应严格遵守考场纪律, 诚信应考。学校将严肃处理考试作弊行为。", "通知", 1, 0),
    ("关于开放2025-2026学年第一学期选课系统的通知", "选课系统将于2025年7月15日09:00开放, 7月21日17:00关闭, 请同学们合理安排时间。", "通知", 1, 1),
    ("【喜报】我校学子在ACM-ICPC亚洲区域赛获金奖", "5月18日-19日, 我校计算机学院三支队伍参加第49届ACM国际大学生程序设计竞赛亚洲区域赛, 斩获金奖1项、银奖2项, 取得历史性突破!", "新闻", 1, 1),
    ("关于举办2025年青年教师教学技能比赛的通知", "为提升青年教师教学水平, 学校决定举办2025年青年教师教学技能比赛, 欢迎各学院青年教师积极报名。", "通知", 1, 0),
    ("2025年暑期学校课程安排公告", "2025年暑期学校共开设24门通识选修课, 课程列表及上课时间详见教务系统通知公告栏。", "公告", 1, 0),
    ("关于2025届毕业生学历电子注册图像采集的通知", "2025届毕业生请于6月20日前完成学历电子注册图像采集工作, 未采集者将影响毕业证书发放。", "通知", 1, 1),
]
for title, content, cat, pub, pinned in notices:
    days_ago = random.randint(1, 60)
    out.append(f"INSERT INTO notice (title, content, category, publisher_id, pinned, created_at) VALUES "
               f"('{title}', '{content}', '{cat}', {pub}, {pinned}, datetime('now', '-{days_ago} days'));")

# ---- 操作日志
out.append("\n-- ---------- 操作日志 ----------")
log_ops = [
    ("LOGIN", "用户登录", 1),
    ("QUERY", "查询成绩列表", 1),
    ("INSERT", "新增学生", 1),
    ("UPDATE", "修改成绩", 1),
    ("DELETE", "删除用户", 1),
    ("EXPORT", "导出成绩单", 1),
]
for i in range(20):
    op = random.choice(log_ops)
    user_id = random.randint(1, STUDENT_USER_ID_START + STUDENT_COUNT - 1)
    days_ago = random.randint(0, 30)
    out.append(f"INSERT INTO sys_log (user_id, username, operation, method, params, ip, created_at) VALUES "
               f"({user_id}, 'user{user_id}', '{op[0]}', '{op[1]}', '{{}}', '192.168.1.{random.randint(2,254)}', datetime('now', '-{days_ago} days'));")

# 写入
content = "\n".join(out) + "\n"
OUT.write_text(content, encoding="utf-8")
print(f"已写入 {OUT}  ({len(content)} 字符)")
