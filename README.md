# 大学成绩管理系统
## University Grade Management System

> 基于 Spring Boot 3 + Vue 3 的现代化高校成绩管理系统，支持多角色（管理员/教师/学生）协同操作。

---

## 系统概览

本系统覆盖高校成绩管理的全业务流程，包含以下功能模块：

| 模块 | 功能 |
|------|------|
| **学生端** | 成绩查询、成绩单、课表、个人信息 |
| **教师端** | 授课列表、成绩录入、学生名单、成绩统计 |
| **管理端** | 学生管理、教师管理、学院/专业/班级/课程/学期管理、开课计划、通知公告 |
| **数据仪表盘** | 各角色专属 Dashboard，图表可视化统计 |

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.3.5 + Spring Data JPA |
| 数据库 | SQLite 3 (单文件，易部署) |
| 认证 | HttpSession + Spring Security (BCrypt密码) |
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Vue Router |
| 图表 | ECharts 5 |
| 容器化 | Docker + Docker Compose |

---

## 快速启动

### 方式一：Docker Compose（推荐）

```bash
# 在项目根目录执行
cd UniversityGradeSystem
./deploy/start.sh

# 访问地址: http://localhost:5173
```

### 方式二：本地开发

```bash
# 后端 (JDK 21+)
cd backend
mvn spring-boot:run
# 访问: http://localhost:8080/api/health

# 前端 (Node 18+)
cd frontend
npm install
npm run dev
# 访问: http://localhost:5173
```

---

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `admin` | `123456` |
| 教师 | `t2001001` | `123456` |
| 学生 | `stu_2022010101` | `123456` |

---

## 系统数据规模

- 5 个学院
- 12 个专业
- 36 个班级
- 12 名教师
- 223 名学生
- 52 门课程
- 8 个学期
- 726 个开课计划
- 4478 条成绩记录

---

## 项目结构

```
UniversityGradeSystem/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/       # Java 源码
│   │   ├── com.university.grade/
│   │   │   ├── controller/  # REST 控制器
│   │   │   ├── service/     # 业务逻辑
│   │   │   ├── repository/  # 数据访问
│   │   │   ├── entity/      # JPA 实体
│   │   │   ├── dto/         # 数据传输对象
│   │   │   ├── common/      # 公共工具
│   │   │   └── config/      # 配置类
│   │   └── GradeSystemApplication.java
│   └── src/main/resources/
│       ├── application.yml   # 配置文件
│       └── db/
│           ├── schema.sql    # 表结构
│           └── data.sql      # 测试数据
├── frontend/                 # Vue 3 前端
│   ├── src/
│   │   ├── views/          # 页面组件 (按角色分目录)
│   │   ├── store/          # Pinia 状态管理
│   │   ├── router/         # Vue Router 路由
│   │   ├── utils/          # HTTP 工具
│   │   └── styles/         # 全局样式
│   └── package.json
├── deploy/                  # 部署配置
│   ├── Dockerfile.backend
│   ├── Dockerfile.frontend
│   ├── start.sh
│   └── stop.sh
├── docker-compose.yml
└── docs/                    # 设计报告
```

---

## API 接口

| 路径 | 方法 | 说明 | 权限 |
|------|------|------|------|
| `/api/auth/login` | POST | 登录 | 公开 |
| `/api/auth/me` | GET | 当前用户 | 登录 |
| `/api/dashboard/admin` | GET | 管理员仪表盘 | ADMIN |
| `/api/dashboard/teacher` | GET | 教师仪表盘 | TEACHER |
| `/api/dashboard/student` | GET | 学生仪表盘 | STUDENT |
| `/api/grades/statistics` | GET | 学生成绩统计 | STUDENT |
| `/api/grades/transcript` | GET | 完整成绩单 | STUDENT |
| `/api/courses/offerings` | GET | 开课计划列表 | ALL |
| `/api/courses/offerings/{id}/roster` | GET | 花名册 | ALL |
| `/api/courses/offerings/{id}/grades` | POST | 录入成绩 | TEACHER/ADMIN |
| `/api/users/students` | GET/POST/DELETE | 学生CRUD | ADMIN |
| `/api/users/teachers` | GET/POST/DELETE | 教师CRUD | ADMIN |
| `/api/notices` | GET/POST/PUT/DELETE | 通知公告 | ADMIN |

---

## License

MIT License
