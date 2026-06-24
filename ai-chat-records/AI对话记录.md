# AI 对话记录 — 大学成绩管理系统

> 格式说明: 每条记录包含 `## [序号] 日期` 标题, `**用户:**` 开头的问题, `**助手:**` 开头的回答。

---

## [1] 2025-05-01

**用户:** 我要做一个大作业项目, 要求使用 Spring Boot 4 + Vue 3, 实现一个大学成绩管理系统, 需要支持多角色(管理员/教师/学生), 能帮我规划一下吗?

**助手:** 当然可以!以下是一个完整的技术规划:

**项目结构:**
```
UniversityGradeSystem/
├── backend/          # Spring Boot
├── frontend/         # Vue 3
├── docs/             # 设计文档
└── deploy/           # Docker 部署
```

**技术选型:**
- 后端: Spring Boot 3.x (当前稳定版) + Spring Data JPA
- 前端: Vue 3 + Vite + Element Plus + Pinia
- 数据库: SQLite (演示用) 或 MySQL (生产)
- 认证: Spring Security + Session
- 容器: Docker Compose

**数据库设计要点:**
- `sys_user` (用户账号, 含 role 区分角色)
- `student` / `teacher` (扩展信息)
- `department` / `major` / `school_class` (组织结构)
- `course` / `course_offering` (课程与开课)
- `grade` (成绩, 含绩点计算)
- `semester` (学期管理)
- `notice` (通知公告)

**核心 API:**
- `POST /api/auth/login` — 登录
- `GET /api/dashboard/{role}` — 各角色首页
- `POST /api/grades` — 录入成绩 (教师)
- `GET /api/grades/transcript` — 成绩单 (学生)

是否需要我开始搭建项目骨架?

---

## [2] 2025-05-01

**用户:** 帮我创建 Spring Boot 项目, 需要包含 Spring Web、Spring Data JPA、Lombok、Spring Validation, 用 Maven 构建。

**助手:**

```xml
<!-- pom.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.0</version>
    </parent>
    <groupId>com.university</groupId>
    <artifactId>grade-system</artifactId>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

主类:

```java
@SpringBootApplication
public class GradeSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(GradeSystemApplication.class, args);
    }
}
```

---

## [3] 2025-05-02

**用户:** Spring Boot 中配置 SQLite 数据库连接, JPA ddl-auto 应该怎么设置?

**助手:** SQLite + JPA 的配置要点:

```yaml
spring:
  datasource:
    url: jdbc:sqlite:./data/grade_system.db
    driver-class-name: org.sqlite.JDBC

  jpa:
    hibernate:
      ddl-auto: none        # SQLite 不要自动建表, 用 SQL 文件管理
    properties:
      hibernate:
        dialect: org.hibernate.community.dialect.SQLiteDialect
```

关键点:
1. **`ddl-auto: none`** — SQLite 是文件型数据库, 不要让 Hibernate 自动创建/修改表结构, 用独立的 `schema.sql` 管理
2. **SQLite 方言** — 使用 `hibernate-community-dialects` 库中的 `SQLiteDialect`
3. **HikariCP** — 注意 SQLite 单写锁, 连接池设为 `maximum-pool-size: 1`

---

## [4] 2025-05-02

**用户:** 我想在 Spring Boot 中用 SQLite, 需要添加什么 Maven 依赖?

**助手:**

```xml
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.46.0.0</version>
</dependency>
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-community-dialects</artifactId>
</dependency>
```

注意: `hibernate-community-dialects` 需要 Hibernate 6.5+, 配合 Spring Boot 3.3 使用刚好。SQLite JDBC 驱动会自动注册。

---

## [5] 2025-05-02

**用户:** Spring Boot 如何启用 Session 会话管理, 实现登录功能?

**助手:** 使用 Spring Security + HttpSession 的方案:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(s -> s
                .maximumSessions(1)
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

登录 Controller:

```java
@PostMapping("/login")
public ApiResponse<?> login(@RequestBody LoginRequest req, HttpSession session) {
    SysUser user = authService.login(req);
    session.setAttribute("CURRENT_USER", user);
    return ApiResponse.ok(user);
}
```

前端用 `withCredentials: true` 发送 Cookie。

---

## [6] 2025-05-03

**用户:** BCrypt 密码加密, 如何在 Java 中验证用户输入的密码?

**助手:**

```java
@Autowired
private PasswordEncoder encoder;

public boolean verify(String raw, String encoded) {
    return encoder.matches(raw, encoded);
}

// 使用示例
if (!encoder.matches(inputPassword, user.getPassword())) {
    throw new UnauthorizedException("密码错误");
}
```

BCrypt 的特点:
- `encode(raw)` — 对明文加密, 返回 `$2a$10$...` 格式哈希
- `matches(raw, encoded)` — 安全比较明文和哈希, 抗时序攻击
- 每次 `encode` 生成的盐不同, 结果也不同, 不能直接比较字符串

密码存储: 用户注册时 `encoder.encode(password)` 后存入数据库。

---

## [7] 2025-05-03

**用户:** Vue 3 项目用 Vite 构建, 帮我搭建基础工程结构。

**助手:**

```bash
npm create vite@latest frontend -- --template vue
cd frontend
npm install
npm install vue-router@4 pinia axios element-plus @element-plus/icons-vue
```

目录结构:

```
frontend/src/
├── main.js              # 入口
├── App.vue              # 根组件
├── router/index.js      # 路由配置
├── store/user.js        # Pinia 用户状态
├── utils/http.js        # Axios 封装
├── views/               # 页面
│   ├── Login.vue
│   ├── student/
│   ├── teacher/
│   └── admin/
├── components/          # 公共组件
└── styles/main.scss     # 全局样式
```

`main.js`:

```js
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
```

---

## [8] 2025-05-04

**用户:** Vue Router 如何实现路由守卫, 拦截未登录用户?

**助手:**

```js
// router/index.js
import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
    { path: '/student', component: () => import('@/views/student/Dashboard.vue'), meta: { role: 'STUDENT' } },
    // ...
  ]
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.public) return next()

  // 未登录则跳转登录
  if (!userStore.isLogin) {
    try {
      await userStore.fetchMe()  // 尝试从服务端刷新用户状态
    } catch (e) {
      return next('/login')
    }
  }

  // 角色权限检查
  if (to.meta.role && to.meta.role !== userStore.role) {
    return next(userStore.homePath)
  }

  next()
})

export default router
```

`store/user.js`:

```js
import { defineStore } from 'pinia'
export const useUserStore = defineStore('user', {
  state: () => ({ user: null, role: null }),
  getters: {
    isLogin: (s) => !!s.user,
    homePath: (s) => s.role === 'ADMIN' ? '/admin' : s.role === 'TEACHER' ? '/teacher' : '/student'
  },
  actions: {
    async fetchMe() {
      const data = await http.get('/auth/me')
      this.user = data.user
      this.role = data.role
    }
  }
})
```

---

## [9] 2025-05-04

**用户:** Vue 中 Axios 请求如何统一封装错误处理和响应拦截?

**助手:**

```js
// utils/http.js
import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  withCredentials: true,   // 发送 Session Cookie
  timeout: 30000
})

// 响应拦截
http.interceptors.response.use(
  resp => {
    const data = resp.data
    // 统一解包 { code, message, data } 格式
    if (data && data.code === 0) return data.data
    ElMessage.error(data.message || '操作失败')
    return Promise.reject(new Error(data.message))
  },
  err => {
    if (err.response?.status === 401) {
      ElMessage.error('登录已过期')
      setTimeout(() => { window.location.href = '/#/login' }, 800)
    } else {
      ElMessage.error(err.response?.data?.message || err.message)
    }
    return Promise.reject(err)
  }
)

export default http
```

使用:

```js
import http from '@/utils/http'

// GET
const user = await http.get('/auth/me')

// POST
await http.post('/auth/login', { username, password })

// 带参数
const list = await http.get('/users/students', { params: { keyword: '李' } })
```

---

## [10] 2025-05-05

**用户:** Vue 3 组合式 API 中, 如何使用 Pinia 状态管理?

**助手:**

```js
// store/user.js
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    role: null,
    token: null
  }),

  getters: {
    isLogin: (state) => !!state.user,
    isAdmin: (state) => state.role === 'ADMIN',
    isTeacher: (state) => state.role === 'TEACHER',
    isStudent: (state) => state.role === 'STUDENT',
  },

  actions: {
    async login(payload) {
      const data = await http.post('/auth/login', payload)
      this.user = data.user
      this.role = data.role
    },
    logout() {
      this.user = null
      this.role = null
    }
  }
})
```

组件中使用:

```vue
<script setup>
import { storeToRefs } from 'pinia'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const { isLogin, role, user } = storeToRefs(userStore)

// 直接调用 actions
await userStore.login({ username, password })
</script>
```

---

## [11] 2025-05-05

**用户:** 数据库成绩表 grade, 需要记录平时成绩、期中、期末, 并计算总评和绩点, 帮我设计一下。

**助手:**

```sql
CREATE TABLE grade (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    offering_id     INTEGER NOT NULL,    -- 开课计划ID
    student_id      INTEGER NOT NULL,     -- 学生ID (引用 student.id)
    usual_score     REAL    DEFAULT 0,   -- 平时成绩
    midterm_score   REAL    DEFAULT 0,   -- 期中成绩
    final_score     REAL    DEFAULT 0,   -- 期末成绩
    total_score     REAL    DEFAULT 0,   -- 总评成绩 (加权计算)
    grade_point     REAL    DEFAULT 0,   -- 绩点 (4.0制)
    level           TEXT,                -- 等级 (优秀/良好/中等/及格/不及格)
    makeup_score    REAL,                -- 补考成绩
    remark          TEXT,                -- 备注
    entered_by      INTEGER,            -- 录入人
    entered_at      TEXT,               -- 录入时间
    updated_at      TEXT,
    FOREIGN KEY (offering_id) REFERENCES course_offering(id),
    FOREIGN KEY (student_id) REFERENCES student(id),
    UNIQUE (offering_id, student_id)   -- 每门课每个学生只有一条成绩
);
```

Java 绩点计算:

```java
public static double gradePoint(double total) {
    if (total >= 90) return 4.0;
    if (total >= 85) return 3.7;
    if (total >= 82) return 3.3;
    if (total >= 78) return 3.0;
    if (total >= 75) return 2.7;
    if (total >= 72) return 2.3;
    if (total >= 68) return 2.0;
    if (total >= 64) return 1.5;
    if (total >= 60) return 1.0;
    return 0.0;
}
```

---

## [12] 2025-05-06

**用户:** 成绩管理系统中, 如何计算学生的平均 GPA?

**助手:**

```sql
-- 计算单个学生的 GPA
SELECT
    SUM(g.grade_point * c.credits) / SUM(c.credits) AS gpa
FROM grade g
JOIN course_offering o ON o.id = g.offering_id
JOIN course c ON c.id = o.course_id
WHERE g.student_id = :studentId
  AND g.total_score >= 60;  -- 只计算及格的课程
```

Java 实现:

```java
public double calculateGPA(List<Grade> grades) {
    double totalPoints = 0;
    double totalCredits = 0;
    for (Grade g : grades) {
        if (g.getTotalScore() != null && g.getTotalScore() >= 60) {
            totalPoints += g.getGradePoint() * g.getCredits();
            totalCredits += g.getCredits();
        }
    }
    return totalCredits == 0 ? 0 : Math.round(totalPoints / totalCredits * 100.0) / 100.0;
}
```

前端展示示例:
```vue
<div class="stat-card green">
  <div>平均绩点 (GPA)</div>
  <div class="stat-value">{{ statistics.averageGpa?.toFixed(2) }}</div>
</div>
```

---

## [13] 2025-05-06

**用户:** Spring Boot 中如何使用 @Transactional 注解, 有哪些坑需要注意?

**助手:** `@Transactional` 的关键注意事项:

**1. 默认只对 RuntimeException 回滚**
```java
@Transactional(rollbackFor = Exception.class)  // 指定所有异常都回滚
```

**2. 只能在 public 方法上生效** (代理限制)
```java
// ❌ 无效 - private 方法
@Transactional
private void save() { }

// ✅ 有效 - public 方法
@Transactional
public void save() { }
```

**3. 同一个类内部调用不生效** (自我调用问题)
```java
// ❌ this.save() 绕过代理, 事务无效
@Transactional
public void outer() {
    this.inner();  // 不走代理
}

// ✅ 通过代理调用
public void outer() {
    save();  // 走注入的 bean
}
```

**4. SQLite 特殊问题**
SQLite 默认 auto-commit, 与 Spring 事务冲突。解决: 不要在 SQLite 上使用 `@Transactional` 写操作, 或在 `application.yml` 中移除事务管理器配置, 改用手动提交。

**5. 只读事务优化**
```java
@Transactional(readOnly = true)  // 告诉 Spring 优化查询, 不要加锁
public List<Grade> findByStudentId(Long id) { ... }
```

---

## [14] 2025-05-07

**用户:** Spring Boot 如何实现全局异常处理, 统一返回 JSON 格式?

**助手:**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<?> handleBiz(BizException ex) {
        return ApiResponse.fail(400, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ApiResponse<?> handleUnauthorized(UnauthorizedException ex) {
        return ApiResponse.fail(401, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ApiResponse<?> handleForbidden(ForbiddenException ex) {
        return ApiResponse.fail(403, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<?> handleException(Exception ex) {
        ex.printStackTrace();
        return ApiResponse.fail(500, "服务器内部错误: " + ex.getMessage());
    }
}
```

统一响应类:

```java
@Data
@AllArgsConstructor
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(0, "ok", data);
    }
    public static <T> ApiResponse<T> fail(int code, String msg) {
        return new ApiResponse<>(code, msg, null);
    }
}
```

这样前端无论什么错误都能收到 `{ code, message, data }` 格式的响应。

---

## [15] 2025-05-07

**用户:** Vue 中如何使用 Element Plus 的 el-table 组件展示成绩列表?

**助手:**

```vue
<template>
  <el-table :data="grades" stripe border>
    <el-table-column type="index" label="#" width="50" align="center" />
    <el-table-column prop="courseName" label="课程名称" min-width="160" />
    <el-table-column prop="credits" label="学分" width="80" align="center" />
    <el-table-column prop="totalScore" label="总评" width="90" align="center">
      <template #default="{ row }">
        <span :class="scoreClass(row.totalScore)">{{ row.totalScore?.toFixed(1) }}</span>
      </template>
    </el-table-column>
    <el-table-column prop="level" label="等级" width="90" align="center">
      <template #default="{ row }">
        <el-tag :type="levelTag(row.level)" size="small">{{ row.level }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="gradePoint" label="绩点" width="80" align="center" />
  </el-table>
</template>

<script setup>
const grades = ref([])

function scoreClass(s) {
  if (s >= 90) return 'grade-A'
  if (s >= 80) return 'grade-B'
  if (s >= 70) return 'grade-C'
  if (s >= 60) return 'grade-D'
  return 'grade-F'
}

function levelTag(l) {
  return { '优秀': 'success', '良好': '', '中等': 'warning', '及格': 'info', '不及格': 'danger' }[l] || ''
}

onMounted(async () => {
  grades.value = await http.get('/grades/transcript')
})
</script>

<style scoped>
.grade-A { color: #52c41a; font-weight: 600; }
.grade-B { color: #4f7cff; }
.grade-C { color: #faad14; }
.grade-D { color: #ff7a45; }
.grade-F { color: #ff4d4f; font-weight: 600; }
</style>
```

---

## [16] 2025-05-08

**用户:** Spring Boot 如何开启跨域支持, 让前端可以从不同端口访问 API?

**助手:**

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")           // 允许所有来源 (开发环境)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)              // 允许发送 Cookie
                .maxAge(3600);
    }
}
```

前端 Vite 代理 (开发环境 `vite.config.js`):

```js
export default {
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
}
```

生产环境用 Nginx 反向代理:

```nginx
location /api/ {
    proxy_pass http://backend:8080/api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
}
```

---

## [17] 2025-05-08

**用户:** Docker Compose 中如何编排 Spring Boot 后端和 Vue 前端两个服务?

**助手:**

```yaml
# docker-compose.yml
version: "3.9"
services:
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: grade-backend
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    healthcheck:
      test: ["CMD", "wget", "-qO-", "http://localhost:8080/api/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: grade-frontend
    ports:
      - "5173:5173"
    depends_on:
      backend:
        condition: service_healthy  # 等后端健康后再启动
```

**后端 Dockerfile:**

```dockerfile
FROM eclipse-temurin:21-jre-alpine
COPY target/grade-system.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**前端 Dockerfile (多阶段构建):**

```dockerfile
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 5173
CMD ["nginx", "-g", "daemon off;"]
```

---

## [18] 2025-05-09

**用户:** Spring Data JPA 中, 如何实现复杂查询, 比如按多个条件筛选学生?

**助手:** 有三种方式, 按复杂度选择:

**1. 方法名推导 (简单查询)**
```java
List<Student> findByClassIdAndEnrollmentYear(Long classId, Integer year);
// SELECT * FROM student WHERE class_id=? AND enrollment_year=?
```

**2. @Query 注解 (复杂查询)**
```java
@Query("SELECT s FROM Student s JOIN s.user u " +
       "WHERE s.classId = :classId " +
       "AND (u.realName LIKE %:keyword% OR s.studentNo LIKE %:keyword%)")
List<Student> searchStudents(@Param("classId") Long classId, @Param("keyword") String keyword);
```

**3. JdbcTemplate 原生 SQL (最灵活, 推荐用于统计)**
```java
@Autowired private JdbcTemplate jdbc;

public List<Map<String, Object>> searchStudents(String keyword, Long classId) {
    String sql = """
        SELECT s.*, u.real_name, c.name AS class_name
        FROM student s
        JOIN sys_user u ON u.id = s.user_id
        JOIN school_class c ON c.id = s.class_id
        WHERE (:keyword IS NULL OR u.real_name LIKE :keyword)
          AND (:classId IS NULL OR s.class_id = :classId)
        """;
    return jdbc.queryForList(sql,
        Map.of("keyword", keyword != null ? "%" + keyword + "%" : null,
                "classId", classId));
}
```

推荐用 **JdbcTemplate** 做复杂关联查询, JPA 做标准 CRUD。

---

## [19] 2025-05-09

**用户:** Vue 中如何实现响应式布局, 让表格在小屏幕上也能正常显示?

**助手:** 使用 Element Plus 的栅格系统和响应式断点:

```vue
<template>
  <!-- 统计卡片: 大屏4列, 中屏2列, 小屏1列 -->
  <el-row :gutter="16">
    <el-col :xs="24" :sm="12" :md="6" v-for="(card, i) in cards" :key="i">
      <div class="stat-card">{{ card.label }}</div>
    </el-col>
  </el-row>

  <!-- 个人信息: 大屏左右布局, 小屏上下布局 -->
  <el-row :gutter="16">
    <el-col :xs="24" :md="8">  <!-- 移动端全宽, 桌面端占1/3 -->
      <div>侧边栏</div>
    </el-col>
    <el-col :xs="24" :md="16"> <!-- 移动端全宽, 桌面端占2/3 -->
      <div>主内容</div>
    </el-col>
  </el-row>

  <!-- 表格: 小屏幕水平滚动 -->
  <div style="overflow-x: auto;">
    <el-table :data="list" style="min-width: 800px;">...</el-table>
  </div>
</template>
```

断点说明:
- `xs` (<768px) — 手机
- `sm` (≥768px) — 平板
- `md` (≥992px) — 小桌面
- `lg` (≥1200px) — 大桌面

---

## [20] 2025-05-10

**用户:** Spring Boot 如何读取 resources 目录下的 SQL 文件并执行?

**助手:** 在 `application.yml` 中配置:

```yaml
spring:
  sql:
    init:
      mode: always                    # 每次启动都执行
      schema-locations: classpath:db/schema.sql
      data-locations: classpath:db/data.sql
      continue-on-error: false         # 遇到错误停止
```

**关键点:**
1. `schema.sql` — 建表语句 (不含 INSERT)
2. `data.sql` — 初始数据 (INSERT)
3. `mode: always` — 每次启动都执行 (幂等性好, 需 `IF NOT EXISTS`)
4. `defer-datasource-initialization: true` — 让 SQL init 在 JPA 初始化之后执行, 避免表不存在

```sql
-- schema.sql 示例
CREATE TABLE IF NOT EXISTS sys_user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    role TEXT NOT NULL
);

-- data.sql 示例
INSERT INTO sys_user (username, password, role) VALUES
    ('admin', '$2a$10$...', 'ADMIN');
```

**注意:** `schema-locations` 和 `data-locations` 不能指向同一个文件。

---

## [21] 2025-05-10

**用户:** Vue 中如何用 ECharts 绘制柱状图展示各学期开课数量?

**助手:**

```vue
<template>
  <div ref="chartEl" style="height: 220px;"></div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import * as echarts from 'echarts'

const chartEl = ref(null)

onMounted(() => {
  const chart = echarts.init(chartEl.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['2021-2022-1', '2022-2023-1', '2023-2024-1', '2024-2025-1'],
      axisLabel: { rotate: 30, fontSize: 11 }
    },
    yAxis: { type: 'value', name: '开课数' },
    series: [{
      type: 'bar',
      data: [60, 63, 122, 173],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ])
      },
      barWidth: '50%'
    }]
  })
})
</script>
```

饼图示例:

```js
chart.setOption({
  tooltip: { trigger: 'item' },
  legend: { orient: 'vertical', right: 10, top: 'center' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: [
      { value: 100, name: '优秀', itemStyle: { color: '#52c41a' } },
      { value: 80, name: '良好', itemStyle: { color: '#4f7cff' } },
      { value: 60, name: '中等', itemStyle: { color: '#faad14' } }
    ]
  }]
})
```

---

## [22] 2025-05-11

**用户:** Spring Boot 中如何获取当前登录用户?

**助手:** 通过 HttpSession 获取:

```java
@RestController
@RequestMapping("/api")
public class GradeController {

    @Autowired private SessionContext sessionContext;

    @GetMapping("/me")
    public ApiResponse<?> getMe(HttpSession session) {
        SysUser user = sessionContext.currentUser(session);
        return ApiResponse.ok(user);
    }
}
```

Session 工具类:

```java
@Component
public class SessionContext {
    public static final String KEY_USER = "CURRENT_USER";

    public SysUser currentUser(HttpSession session) {
        SysUser u = (SysUser) session.getAttribute(KEY_USER);
        if (u == null) throw new UnauthorizedException("未登录");
        return u;
    }

    public void login(HttpSession session, SysUser user) {
        session.setAttribute(KEY_USER, user);
        session.setMaxInactiveInterval(8 * 60 * 60); // 8小时
    }

    public void requireRole(HttpSession session, String... roles) {
        SysUser u = currentUser(session);
        if (!Arrays.asList(roles).contains(u.getRole())) {
            throw new ForbiddenException("无权限");
        }
    }
}
```

---

## [23] 2025-05-11

**用户:** Vue 中如何使用 ElMessage 提示操作结果?

**助手:**

```js
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'

// 成功提示
ElMessage.success('保存成功')

// 错误提示
ElMessage.error('保存失败: ' + err.message)

// 警告
ElMessage.warning('数据将被永久删除')

// 确认对话框
async function onDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确认删除 "${row.name}" 吗? 此操作不可撤销`,
      '删除确认',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
    await http.delete(`/users/${row.id}`)
    ElMessage.success('删除成功')
    await load()  // 刷新列表
  } catch (e) {
    if (e !== 'cancel') throw e  // 用户取消不抛错
  }
}

// 通知 (右上角悬浮)
ElNotification({ title: '通知', message: '成绩已全部录入', type: 'success' })
```

---

## [24] 2025-05-12

**用户:** Spring Boot 如何配置 SLF4J 日志, 输出 SQL 语句?

**助手:**

```yaml
logging:
  level:
    root: INFO
    com.university: DEBUG        # 项目包
    org.hibernate.SQL: WARN       # 打印 SQL
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE  # 参数绑定
```

代码中打印日志:

```java
@Slf4j
@Service
public class GradeService {

    public void saveGrade(Grade g) {
        log.info("录入成绩: studentId={}, offeringId={}, total={}",
            g.getStudentId(), g.getOfferingId(), g.getTotalScore());
        gradeRepo.save(g);
        log.debug("成绩保存成功, id={}", g.getId());
    }
}
```

格式化输出:
```java
log.info("用户 {} 登录成功, role={}, ip={}", username, role, ip);
```

---

## [25] 2025-05-12

**用户:** Vue 中如何实现按学期分组的成绩单展示?

**助手:**

```vue
<template>
  <div v-for="(group, i) in semesterGroups" :key="i" class="section-card">
    <div class="section-title">
      {{ group.semesterName }}
      <el-tag size="small" style="margin-left: 8px;">
        学期 GPA: {{ group.semesterGpa?.toFixed(2) }}
      </el-tag>
    </div>
    <el-table :data="group.grades" stripe border size="small">
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="totalScore" label="总评" width="80" />
      <el-table-column prop="gradePoint" label="绩点" width="80" />
    </el-table>
  </div>
</template>

<script setup>
// 后端返回的 DTO
const transcript = ref(null)
const semesterGroups = computed(() => transcript.value?.semesterGroups || [])

onMounted(async () => {
  transcript.value = await http.get('/grades/transcript')
})
</script>
```

后端将成绩按 `semesterCode` 分组:

```java
Map<String, List<Grade>> grouped = grades.stream()
    .collect(Collectors.groupingBy(Grade::getSemesterCode));

List<SemesterGroup> result = grouped.entrySet().stream()
    .map(e -> {
        SemesterGroup sg = new SemesterGroup();
        sg.setSemesterCode(e.getKey());
        sg.setGrades(e.getValue());
        sg.setSemesterGpa(calcGPA(e.getValue()));
        return sg;
    })
    .sorted(Comparator.comparing(SemesterGroup::getSemesterCode).reversed())
    .toList();
```

---

## [26] 2025-05-13

**用户:** Spring Boot 中如何实现分页查询?

**助手:** 两种常用方式:

**1. JPA 内置分页**
```java
public Page<Student> findByClassId(Long classId, Pageable pageable) {
    return studentRepo.findByClassId(classId, pageable);
}

// Controller
@GetMapping("/students")
public ApiResponse<Page<Student>> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    return ApiResponse.ok(studentRepo.findAll(PageRequest.of(page, size)));
}
```

**2. 自定义 DTO 分页**
```java
public PageResult<StudentVO> listStudents(String kw, int page, int size) {
    int offset = page * size;
    List<StudentVO> records = jdbc.query(
        "SELECT * FROM student WHERE ... LIMIT ? OFFSET ?",
        (rs, n) -> map(rs), size, offset);

    long total = jdbc.queryForObject("SELECT COUNT(*) FROM student ...", Long.class);
    return PageResult.of(records, total, page, size);
}
```

前端分页:

```vue
<el-pagination
  v-model:current-page="page"
  v-model:page-size="size"
  :total="total"
  :page-sizes="[10, 20, 50]"
  layout="total, sizes, prev, pager, next"
  @current-change="load"
  @size-change="load"
/>
```

---

## [27] 2025-05-13

**用户:** Spring Boot 中 @RestController 和 @Controller 有什么区别?

**助手:**

| 特性 | `@Controller` | `@RestController` |
|------|-------------|-------------------|
| 返回值处理 | 视图名 (String) | 直接作为响应体 (JSON) |
| 需要 `@ResponseBody` | 需要额外加 | 已内置 |
| 使用场景 | 返回 JSP/Thymeleaf 页面 | REST API |
| 等价于 | `@Controller` + `@ResponseBody` | `@Controller` |

```java
// REST API (前后端分离)
@RestController
@RequestMapping("/api/students")
public class StudentController {
    @GetMapping("/{id}")
    public ApiResponse<Student> get(@PathVariable Long id) {
        return ApiResponse.ok(studentService.findById(id));
    }
}

// 传统模板引擎
@Controller
@RequestMapping("/pages")
public class PageController {
    @GetMapping("/students")
    public String studentPage(Model model) {
        model.addAttribute("students", studentService.listAll());
        return "students";  // 返回视图名 "students.html"
    }
}
```

本项目是前后端分离架构, 所以全用 `@RestController`。

---

## [28] 2025-05-14

**用户:** Vue 3 中的 `<script setup>` 语法有什么优势?

**助手:** `<script setup>` 是 Vue 3.2+ 引入的编译时语法糖, 对比 Options API:

**优势:**

1. **更简洁**: 不需要 `export default {}`
```vue
<script setup>
import { ref, computed, onMounted } from 'vue'
const count = ref(0)        // 自动暴露到模板
const doubled = computed(() => count.value * 2)
onMounted(() => { console.log('mounted') })
</script>
```

2. **性能更好**: 编译时确定依赖, 减少运行时代码

3. **更好的 TypeScript 支持**

4. **defineProps / defineEmits 简化**
```vue
<script setup>
const props = defineProps({ title: String, count: Number })
const emit = defineEmits(['update', 'delete'])
</script>
```

5. **引入的组件自动注册**
```vue
<script setup>
import MyTable from '@/components/MyTable.vue'
// MyTable 直接可用, 不需 components 中声明
</script>
```

本项目中的典型用法:
```vue
<script setup>
import { ref, computed, onMounted } from 'vue'
import http from '@/utils/http'

const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try { list.value = await http.get('/students') }
  finally { loading.value = false }
}
onMounted(load)
</script>
```

---

## [29] 2025-05-14

**用户:** Spring Boot 如何实现密码重置功能?

**助手:**

```java
@Transactional
public void resetPassword(Long userId, String newPassword) {
    SysUser user = userRepo.findById(userId)
        .orElseThrow(() -> new NotFoundException("用户不存在"));

    // 密码加密存储
    user.setPassword(passwordEncoder.encode(newPassword));
    user.setUpdatedAt(LocalDateTime.now().toString());
    userRepo.save(user);

    log.info("用户 {} 的密码已重置", user.getUsername());
}
```

管理员重置 (随机密码):

```java
@Transactional
public String resetPasswordRandom(Long userId) {
    String newPwd = UUID.randomUUID().toString().substring(0, 8);
    resetPassword(userId, newPwd);
    return newPwd;  // 返回给管理员
}
```

Controller:

```java
@PostMapping("/{id}/reset-password")
public ApiResponse<Void> resetPwd(@PathVariable Long id, HttpSession session) {
    sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
    String newPwd = userService.resetPasswordRandom(id);
    return ApiResponse.ok();
}
```

前端:

```vue
<el-button size="small" @click="onResetPwd(row)">
  重置密码
</el-button>

async function onResetPwd(row) {
  await ElMessageBox.confirm(`将 "${row.real_name}" 密码重置为 123456?`, '重置')
  await http.post(`/users/${row.user_id}/reset-password`, { password: '123456' })
  ElMessage.success('密码已重置为 123456')
}
```

---

## [30] 2025-05-15

**用户:** Vue 中如何实现教师录入成绩的表单, 支持实时计算总评?

**助手:**

```vue
<template>
  <el-table :data="roster" stripe>
    <el-table-column prop="studentName" label="姓名" width="100" />
    <el-table-column label="平时成绩(20%)" width="150">
      <template #default="{ row }">
        <el-input-number v-model="row.usualScore" :min="0" :max="100"
          :precision="1" size="small" @change="calc(row)" />
      </template>
    </el-table-column>
    <el-table-column label="期中成绩(30%)" width="150">
      <template #default="{ row }">
        <el-input-number v-model="row.midtermScore" :min="0" :max="100"
          :precision="1" size="small" @change="calc(row)" />
      </template>
    </el-table-column>
    <el-table-column label="期末成绩(50%)" width="150">
      <template #default="{ row }">
        <el-input-number v-model="row.finalScore" :min="0" :max="100"
          :precision="1" size="small" @change="calc(row)" />
      </template>
    </el-table-column>
    <el-table-column label="总评" width="90">
      <template #default="{ row }">
        <span :class="scoreClass(row.totalScore)">
          {{ row.totalScore?.toFixed(1) }}
        </span>
      </template>
    </el-table-column>
    <el-table-column label="等级" width="80">
      <template #default="{ row }">
        <el-tag :type="levelTag(row.level)" size="small">
          {{ row.level || '--' }}
        </el-tag>
      </template>
    </el-table-column>
  </el-table>

  <el-button type="primary" @click="onSave" :loading="saving">保存成绩</el-button>
</template>

<script setup>
function calc(row) {
  // 必修: 平时20% + 期中30% + 期末50%
  row.totalScore = Math.round(
    (row.usualScore * 0.2 + row.midtermScore * 0.3 + row.finalScore * 0.5) * 10
  ) / 10

  if (row.totalScore >= 90) row.level = '优秀'
  else if (row.totalScore >= 80) row.level = '良好'
  else if (row.totalScore >= 70) row.level = '中等'
  else if (row.totalScore >= 60) row.level = '及格'
  else row.level = '不及格'
}

async function onSave() {
  saving.value = true
  try {
    const grades = roster.map(s => ({
      studentId: s.studentId,
      usualScore: s.usualScore ?? 0,
      midtermScore: s.midtermScore ?? 0,
      finalScore: s.finalScore ?? 0
    }))
    await http.post(`/courses/offerings/${offeringId}/grades`, { grades })
    ElMessage.success('成绩已保存')
  } finally { saving.value = false }
}
</script>
```

---

## [31] 2025-05-15

**用户:** Spring Boot 如何返回 PageResult 分页数据给前端?

**助手:**

```java
@Data
public class PageResult<T> {
    private long total;
    private int page;
    private int size;
    private int totalPages;
    private List<T> records;

    public static <T> PageResult<T> of(List<T> records, long total, int page, int size) {
        PageResult<T> p = new PageResult<>();
        p.records = records;
        p.total = total;
        p.page = page;
        p.size = size;
        p.totalPages = (int) Math.ceil((double) total / size);
        return p;
    }
}

@RestController
public class StudentController {

    @GetMapping("/students")
    public ApiResponse<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {

        String sql = "SELECT * FROM student WHERE 1=1";
        if (keyword != null) sql += " AND name LIKE '%' || ? || '%'";
        sql += " LIMIT ? OFFSET ?";

        List<Map<String, Object>> records = jdbc.query(sql,
            keyword != null ? new Object[]{keyword, size, page * size}
                               : new Object[]{size, page * size});

        long total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM student" + (keyword != null ? " WHERE name LIKE '%' || ? || '%'" : ""),
            Long.class, keyword != null ? keyword : null);

        return ApiResponse.ok(PageResult.of(records, total, page, size));
    }
}
```

前端使用:

```vue
<el-table :data="page.records" />
<el-pagination
  v-model:current-page="page.page"
  :page-size="page.size"
  :total="page.total"
  @current-change="load"
/>

const page = ref({ records: [], total: 0, page: 0, size: 20 })
async function load(p = 1) {
  const data = await http.get('/students', { params: { page: p - 1, size: 20 } })
  page.value = data
}
```

---

## [32] 2025-05-16

**用户:** Vue 中如何实现动态路由菜单?

**助手:**

```vue
<!-- Layout.vue -->
<el-menu :default-active="route.path" :router="true" :collapse="collapse">
  <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
    <el-icon><component :is="item.icon" /></el-icon>
    <template #title>{{ item.title }}</template>
  </el-menu-item>
</el-menu>

<script setup>
const userStore = useUserStore()

// 根据角色动态生成菜单
const menus = computed(() => {
  if (userStore.isAdmin) return [
    { path: '/admin', icon: 'House', title: '首页' },
    { path: '/admin/students', icon: 'UserFilled', title: '学生管理' },
    { path: '/admin/teachers', icon: 'Avatar', title: '教师管理' },
    { path: '/admin/courses', icon: 'Reading', title: '课程管理' },
    { path: '/admin/notices', icon: 'Bell', title: '通知公告' },
  ]
  if (userStore.isTeacher) return [
    { path: '/teacher', icon: 'House', title: '首页' },
    { path: '/teacher/courses', icon: 'Notebook', title: '我的授课' },
  ]
  return [
    { path: '/student', icon: 'House', title: '首页' },
    { path: '/student/grades', icon: 'DataAnalysis', title: '成绩查询' },
  ]
})
</script>
```

---

## [33] 2025-05-16

**用户:** Spring Boot 如何处理文件上传?

**助手:**

```java
@PostMapping("/upload")
public ApiResponse<String> upload(@RequestParam("file") MultipartFile file) {
    if (file.isEmpty()) throw new BizException("文件不能为空");
    if (file.getSize() > 10 * 1024 * 1024) throw new BizException("文件大小不能超过10MB");

    String ext = file.getOriginalFilename()
        .substring(file.getOriginalFilename().lastIndexOf("."));

    String filename = UUID.randomUUID() + ext;
    Path target = Path.of("uploads", filename);
    Files.createDirectories(target.getParent());
    file.transferTo(target);

    return ApiResponse.ok("/uploads/" + filename);
}
```

前端:

```vue
<el-upload
  :action="'/api/upload'"
  :headers="{ Authorization: token }"
  :on-success="(res) => { fileUrl = res.data }"
  :before-upload="(f) => { if(f.size > 10*1024*1024) { ElMessage.error('文件过大'); return false } }"
>
  <el-button type="primary">上传文件</el-button>
</el-upload>
```

配置 (application.yml):
```yaml
spring.servlet:
  multipart:
    max-file-size: 10MB
    max-request-size: 10MB
```

---

## [34] 2025-05-17

**用户:** Vue 中如何使用 Pinia 管理全局用户状态?

**助手:**

```js
// store/user.js
import { defineStore } from 'pinia'
import http from '@/utils/http'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    role: null,
    studentId: null,   // 学生扩展ID
    teacherId: null    // 教师扩展ID
  }),

  getters: {
    isLogin: (s) => !!s.user,
    isAdmin: (s) => s.role === 'ADMIN',
    isTeacher: (s) => s.role === 'TEACHER',
    isStudent: (s) => s.role === 'STUDENT',
    homePath: (s) => {
      if (s.role === 'ADMIN') return '/admin'
      if (s.role === 'TEACHER') return '/teacher'
      return '/student'
    },
    realName: (s) => s.user?.realName || '',
  },

  actions: {
    async login(payload) {
      const data = await http.post('/auth/login', payload)
      this.user = data.user
      this.role = data.role
      this.studentId = data.studentId
      this.teacherId = data.teacherId
    },

    async logout() {
      try { await http.post('/auth/logout') } catch (e) {}
      this.$reset()  // 重置所有 state
    },

    async refresh() {
      if (!this.isLogin) return
      const data = await http.get('/auth/me')
      this.user = data.user
      this.role = data.role
    }
  }
})
```

在组件中使用:

```vue
<script setup>
import { useUserStore } from '@/store/user'
const userStore = useUserStore()

// template 中直接用
console.log(userStore.realName)
</script>
```

---

## [35] 2025-05-17

**用户:** Spring Boot 中 @Valid 注解如何做参数校验?

**助手:**

```java
@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名3-20位")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}

@Data
public class StudentForm {
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^\\d{10}$", message = "学号必须为10位数字")
    private String studentNo;

    @NotBlank(message = "姓名不能为空")
    private String realName;

    @NotNull(message = "班级不能为空")
    private Long classId;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Min(value = 1950, message = "入学年份不正确")
    private Integer enrollmentYear;
}
```

Controller 中使用:

```java
@PostMapping("/students")
public ApiResponse<Student> create(
        @Valid @RequestBody StudentForm form,
        BindingResult result) {
    if (result.hasErrors()) {
        String msg = result.getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining("; "));
        throw new BizException(msg);
    }
    return ApiResponse.ok(userService.createStudent(form));
}
```

全局异常处理:

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ApiResponse<?> handleValid(MethodArgumentNotValidException ex) {
    String msg = ex.getBindingResult().getFieldErrors().stream()
        .map(e -> e.getField() + " " + e.getDefaultMessage())
        .collect(Collectors.joining("; "));
    return ApiResponse.fail(400, msg);
}
```

---

## [36] 2025-05-18

**用户:** Vue 中如何使用 el-select 支持多选和远程搜索?

**助手:**

```vue
<el-select
  v-model="form.classId"
  placeholder="选择班级"
  filterable
  remote
  :remote-method="searchClasses"
  :loading="searching"
  style="width: 100%"
>
  <el-option
    v-for="c in classList"
    :key="c.id"
    :label="c.name"
    :value="c.id"
  />
</el-select>

<script setup>
const classList = ref([])
const searching = ref(false)

async function searchClasses(query) {
  if (!query) { classList.value = []; return }
  searching.value = true
  try {
    classList.value = await http.get('/base/classes', {
      params: { keyword: query }
    })
  } finally { searching.value = false }
}
</script>
```

多选:

```vue
<el-select v-model="form.courseIds" multiple placeholder="选择课程" filterable>
  <el-option
    v-for="c in courses"
    :key="c.id"
    :label="`${c.code} - ${c.name}`"
    :value="c.id"
  />
</el-select>
```

---

## [37] 2025-05-18

**用户:** Spring Boot 如何实现批量插入成绩?

**助手:**

```java
@Transactional
public void saveGrades(Long offeringId, List<GradeDTO> gradeList, Long enteredBy) {
    for (GradeDTO item : gradeList) {
        // 查重: 每人每门课只有一条记录
        Optional<Grade> existing = gradeRepo.findByOfferingIdAndStudentId(
            offeringId, item.getStudentId());

        Grade g = existing.orElse(new Grade());
        g.setOfferingId(offeringId);
        g.setStudentId(item.getStudentId());
        g.setUsualScore(item.getUsualScore());
        g.setMidtermScore(item.getMidtermScore());
        g.setFinalScore(item.getFinalScore());

        // 自动计算总评
        double total = calcTotal(item, courseType);
        g.setTotalScore(total);
        g.setGradePoint(gradePoint(total));
        g.setLevel(level(total));

        g.setEnteredBy(enteredBy);
        g.setEnteredAt(g.getEnteredAt() == null
            ? LocalDateTime.now().toString()
            : g.getEnteredAt());
        g.setUpdatedAt(LocalDateTime.now().toString());

        gradeRepo.save(g);
    }
}
```

前端批量提交:

```js
async function onSave() {
  saving.value = true
  try {
    await http.post(`/courses/offerings/${offeringId}/grades`, {
      grades: roster.value.map(s => ({
        studentId: s.studentId,
        usualScore: s.usualScore ?? 0,
        midtermScore: s.midtermScore ?? 0,
        finalScore: s.finalScore ?? 0
      }))
    })
    ElMessage.success('批量保存成功, 共 ' + roster.value.length + ' 条')
  } finally { saving.value = false }
}
```

---

## [38] 2025-05-19

**用户:** Vue 中如何实现数字输入框 el-input-number?

**助手:**

```vue
<!-- 基本用法 -->
<el-input-number v-model="score" :min="0" :max="100" />

<!-- 保留1位小数 -->
<el-input-number
  v-model="score"
  :min="0"
  :max="100"
  :precision="1"        <!-- Vue3 Element Plus 需要自定义处理 -->
  :step="0.5"
  controls-position="right"
/>

<!-- 自定义步进按钮位置 -->
<el-input-number v-model="n" controls-position="right" />

<!-- 禁用状态 -->
<el-input-number v-model="n" :disabled="true" />

<!-- 范围限制 -->
<el-input-number
  v-model="form.credits"
  :min="0.5"
  :max="10"
  :step="0.5"
/>
```

成绩录入中的实际应用:

```vue
<el-input-number
  v-model="row.usualScore"
  :min="0"
  :max="100"
  :precision="1"
  size="small"
  controls-position="right"
  @change="calc(row)"
/>
```

注意: Element Plus 的 `el-input-number` 不直接支持 `precision`, 需要:

```js
// 自定义格式化
function fmt(val) {
  return Math.round(val * 10) / 10
}
```

---

## [39] 2025-05-19

**用户:** Spring Boot 中如何使用 @PathVariable 和 @RequestParam?

**助手:**

```java
// @PathVariable — URL 路径变量
@GetMapping("/students/{id}")
public ApiResponse<Student> getById(@PathVariable Long id) {
    return ApiResponse.ok(studentService.findById(id));
}

@GetMapping("/courses/{courseId}/offerings/{offeringId}/roster")
public ApiResponse<RosterVO> roster(
        @PathVariable Long courseId,
        @PathVariable Long offeringId) {
    return ApiResponse.ok(courseService.getRoster(offeringId));
}

// @RequestParam — URL 查询参数
@GetMapping("/students")
public ApiResponse<List<Student>> search(
        @RequestParam(required = false) String keyword,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(required = false) Long classId) {
    return ApiResponse.ok(studentService.search(keyword, classId, page, size));
}

// 数组参数
@GetMapping("/courses/batch")
public ApiResponse<List<Course>> batch(@RequestParam List<Long> ids) {
    return ApiResponse.ok(courseService.findByIds(ids));
}

// @RequestBody — 请求体 (JSON)
@PostMapping("/students")
public ApiResponse<Student> create(@RequestBody @Valid StudentForm form) {
    return ApiResponse.ok(studentService.create(form));
}

// 混合使用
@PostMapping("/courses/{courseId}/grades")
public ApiResponse<Void> saveGrades(
        @PathVariable Long courseId,
        @RequestParam Long teacherId,
        @RequestBody List<GradeDTO> grades) {
    courseService.saveGrades(courseId, teacherId, grades);
    return ApiResponse.ok();
}
```

---

## [40] 2025-05-20

**用户:** Vue 中如何使用 el-dialog 弹窗做新增/编辑表单?

**助手:**

```vue
<template>
  <el-button type="primary" @click="open(null)">新增学生</el-button>

  <el-dialog v-model="visible" :title="isEdit ? '编辑学生' : '新增学生'" width="480px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="学号" prop="studentNo">
        <el-input v-model="form.studentNo" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="姓名" prop="realName">
        <el-input v-model="form.realName" />
      </el-form-item>
      <el-form-item label="班级" prop="classId">
        <el-select v-model="form.classId" style="width: 100%">
          <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="onSave" :loading="saving">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
const visible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const saving = ref(false)
const form = ref({ studentNo: '', realName: '', classId: null })

function open(row) {
  if (row) {
    form.value = { ...row }; isEdit.value = true
  } else {
    form.value = { studentNo: '', realName: '', classId: null }; isEdit.value = false
  }
  visible.value = true
}

async function onSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    isEdit.value
      ? await http.put(`/students/${form.value.id}`, form.value)
      : await http.post('/students', form.value)
    ElMessage.success('保存成功')
    visible.value = false
    await load()
  } finally { saving.value = false }
}
</script>
```

---

## [41] 2025-05-20

**用户:** Spring Boot 如何配置多环境 profiles?

**助手:**

```
src/main/resources/
├── application.yml              # 公共配置
├── application-dev.yml          # 开发环境
├── application-prod.yml         # 生产环境
└── application-test.yml        # 测试环境
```

```yaml
# application.yml
spring:
  profiles:
    active: dev
```

```yaml
# application-dev.yml
spring:
  datasource:
    url: jdbc:sqlite:./data/dev.db
  jpa:
    show-sql: true
```

```yaml
# application-prod.yml
spring:
  datasource:
    url: jdbc:sqlite:/app/data/grade_system.db
  jpa:
    show-sql: false
  sql:
    init:
      mode: never   # 生产环境不自动初始化数据
logging:
  level:
    root: WARN
    com.university: INFO
```

启动时指定:

```bash
java -jar app.jar --spring.profiles.active=prod
# 或
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

Docker Compose 中:

```yaml
services:
  backend:
    environment:
      - SPRING_PROFILES_ACTIVE=prod
```

---

## [42] 2025-05-21

**用户:** Vue 中如何使用 watch 监听数据变化?

**助手:**

```js
import { ref, watch, watchEffect } from 'vue'

const form = ref({ keyword: '', classId: null, status: '' })

// 监听单个属性
watch(() => form.value.keyword, (newVal, oldVal) => {
  console.log('keyword changed:', oldVal, '->', newVal)
  load()
})

// 监听多个属性
watch(
  () => [form.value.keyword, form.value.classId],
  ([kw, cid], [oldKw, oldCid]) => {
    if (kw !== oldKw || cid !== oldCid) load()
  }
)

// 深度监听 (对象)
watch(() => form.value, (newVal) => {
  console.log('form changed:', newVal)
}, { deep: true })

// watchEffect — 自动收集依赖
watchEffect(async () => {
  // form.value.keyword 和 form.value.classId 变化时自动执行
  const data = await http.get('/students', {
    params: { keyword: form.value.keyword, classId: form.value.classId }
  })
  list.value = data
})
```

防抖:

```js
import { debounce } from 'lodash-es'

const load = debounce(async () => {
  list.value = await http.get('/students', { params: form.value })
}, 300)

watch(() => form.value.keyword, load)
```

---

## [43] 2025-05-21

**用户:** Spring Boot 如何实现通知公告功能?

**助手:**

```java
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
    private String category;  // 通知/公告/新闻

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    @Column(nullable = false)
    private Integer pinned = 0;  // 1=置顶

    @Column(name = "created_at", insertable = false)
    private String createdAt;
}

@Service
public class NoticeService {
    @Autowired private NoticeRepository noticeRepo;

    public List<Notice> listAll() {
        return noticeRepo.findAllByOrderByPinnedDescCreatedAtDesc();
    }

    public Notice save(Notice n, Long publisherId) {
        n.setPublisherId(publisherId);
        return noticeRepo.save(n);
    }

    public void delete(Long id) {
        noticeRepo.deleteById(id);
    }
}
```

Controller:

```java
@GetMapping
public ApiResponse<List<Notice>> list() {
    return ApiResponse.ok(noticeService.listAll());
}

@PostMapping
public ApiResponse<Notice> create(@RequestBody Notice n, HttpSession session) {
    SysUser u = sessionContext.currentUser(session);
    sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
    return ApiResponse.ok(noticeService.save(n, u.getId()));
}

@DeleteMapping("/{id}")
public ApiResponse<Void> delete(@PathVariable Long id, HttpSession session) {
    sessionContext.requireRole(session, SessionContext.ROLE_ADMIN);
    noticeService.delete(id);
    return ApiResponse.ok();
}
```

---

## [44] 2025-05-22

**用户:** Vue 中如何使用 computed 计算属性?

**助手:**

```vue
<script setup>
import { ref, computed } from 'vue'

const grades = ref([
  { name: 'C语言', credits: 4, totalScore: 88 },
  { name: '数据结构', credits: 4, totalScore: 75 },
  { name: '高数', credits: 5, totalScore: 92 },
])

// 统计: 总学分
const totalCredits = computed(() =>
  grades.value.reduce((sum, g) => sum + g.credits, 0)
)

// 统计: 已通过学分
const passedCredits = computed(() =>
  grades.value.filter(g => g.totalScore >= 60)
    .reduce((sum, g) => sum + g.credits, 0)
)

// 统计: 平均成绩
const avgScore = computed(() => {
  if (!grades.value.length) return 0
  const sum = grades.value.reduce((s, g) => s + g.totalScore, 0)
  return Math.round(sum / grades.value.length * 100) / 100
})

// 过滤: 不及格课程
const failedCourses = computed(() =>
  grades.value.filter(g => g.totalScore < 60)
)

// 格式化: 等级
const gradeLevel = computed(() => (score) => {
  if (score >= 90) return 'A'
  if (score >= 80) return 'B'
  if (score >= 70) return 'C'
  if (score >= 60) return 'D'
  return 'F'
})
</script>

<template>
  <div>总学分: {{ totalCredits }}</div>
  <div>通过学分: {{ passedCredits }}</div>
  <div>平均成绩: {{ avgScore }}</div>
</template>
```

computed vs methods:
- `computed` — 有缓存, 依赖不变时不重复计算
- `methods` — 每次调用都重新计算

---

## [45] 2025-05-22

**用户:** Spring Boot 中如何实现开课计划管理?

**助手:**

```java
@Data
@Entity
@Table(name = "course_offering")
public class CourseOffering {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "semester_id", nullable = false)
    private Long semesterId;

    private String schedule;   // "周一第1-2节"
    private String location;   // "教A101"
    @Column(nullable = false)
    private Integer capacity = 50;
    @Column(nullable = false)
    private String status = "已开课";
}

@Service
public class CourseService {
    public List<Map<String, Object>> listOfferings(Long teacherId, Long semesterId) {
        String sql = """
            SELECT o.id, o.schedule, o.location, c.name AS course_name,
                   t.real_name AS teacher_name, cl.name AS class_name,
                   s.name AS semester_name
            FROM course_offering o
            JOIN course c ON c.id=o.course_id
            JOIN teacher t ON t.id=o.teacher_id
            JOIN school_class cl ON cl.id=o.class_id
            JOIN semester s ON s.id=o.semester_id
            WHERE (:teacherId IS NULL OR o.teacher_id=:teacherId)
              AND (:semesterId IS NULL OR o.semester_id=:semesterId)
            ORDER BY s.start_date DESC
            """;
        return jdbc.queryForList(sql,
            Map.of("teacherId", teacherId, "semesterId", semesterId));
    }

    @Transactional
    public CourseOffering createOffering(CourseOffering o) {
        return offeringRepo.save(o);
    }
}
```

---

## [46] 2025-05-23

**用户:** Vue 中如何使用 el-form 做表单验证?

**助手:**

```vue
<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
    <el-form-item label="学号" prop="studentNo">
      <el-input v-model="form.studentNo" />
    </el-form-item>

    <el-form-item label="姓名" prop="realName">
      <el-input v-model="form.realName" />
    </el-form-item>

    <el-form-item label="邮箱" prop="email">
      <el-input v-model="form.email" />
    </el-form-item>

    <el-form-item label="性别" prop="gender">
      <el-radio-group v-model="form.gender">
        <el-radio label="M">男</el-radio>
        <el-radio label="F">女</el-radio>
      </el-radio-group>
    </el-form-item>

    <el-form-item>
      <el-button type="primary" @click="onSubmit">提交</el-button>
      <el-button @click="formRef.resetFields()">重置</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
const formRef = ref()
const form = ref({
  studentNo: '',
  realName: '',
  email: '',
  gender: 'M'
})

const rules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{10}$/, message: '学号为10位数字', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名2-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

async function onSubmit() {
  await formRef.value.validate()   // 触发验证
  await http.post('/students', form.value)
  ElMessage.success('提交成功')
}
</script>
```

---

## [47] 2025-05-23

**用户:** Spring Boot 中如何实现密码修改功能?

**助手:**

```java
@Service
public class AuthService {

    @Autowired private SysUserRepository userRepo;
    @Autowired private PasswordEncoder encoder;

    @Transactional
    public void changePassword(Long userId, String oldPwd, String newPwd) {
        SysUser user = userRepo.findById(userId)
            .orElseThrow(() -> new NotFoundException("用户不存在"));

        // 验证原密码
        if (!encoder.matches(oldPwd, user.getPassword())) {
            throw new BizException("原密码错误");
        }

        // 新密码长度校验
        if (newPwd.length() < 6) {
            throw new BizException("新密码至少6位");
        }

        // 加密保存
        user.setPassword(encoder.encode(newPwd));
        user.setUpdatedAt(java.time.LocalDateTime.now().toString());
        userRepo.save(user);

        log.info("用户 {} 修改了密码", user.getUsername());
    }
}
```

Controller:

```java
@PostMapping("/change-password")
public ApiResponse<Void> changePassword(
        @RequestBody Map<String, String> body,
        HttpSession session) {
    SysUser u = sessionContext.currentUser(session);
    authService.changePassword(
        u.getId(),
        body.get("oldPassword"),
        body.get("newPassword")
    );
    return ApiResponse.ok();
}
```

前端:

```vue
<el-form :model="pwdForm" :rules="rules" ref="pwdFormRef" label-width="100px">
  <el-form-item label="原密码" prop="oldPwd">
    <el-input v-model="pwdForm.oldPwd" type="password" show-password />
  </el-form-item>
  <el-form-item label="新密码" prop="newPwd">
    <el-input v-model="pwdForm.newPwd" type="password" show-password />
  </el-form-item>
  <el-form-item label="确认密码" prop="confirm">
    <el-input v-model="pwdForm.confirm" type="password" show-password />
  </el-form-item>
</el-form>
```

---

## [48] 2025-05-24

**用户:** Vue 中如何使用 v-for 渲染列表?

**助手:**

```vue
<!-- 基本列表 -->
<ul>
  <li v-for="student in students" :key="student.id">
    {{ student.name }} - {{ student.studentNo }}
  </li>
</ul>

<!-- 带索引 -->
<div v-for="(student, index) in students" :key="student.id">
  {{ index + 1 }}. {{ student.name }}
</div>

<!-- 表格 -->
<el-table :data="students" stripe>
  <el-table-column v-for="col in columns" :key="col.prop"
    :prop="col.prop" :label="col.label" :width="col.width" />
</el-table>

<!-- 条件渲染 (v-if/v-else) -->
<template v-for="(group, name) in groupedStudents" :key="name">
  <h3>{{ name }}</h3>
  <el-table :data="group" :key="name" />
</template>

<!-- 对象遍历 -->
<div v-for="(value, key) in user" :key="key">
  {{ key }}: {{ value }}
</div>

<!-- 计算属性分组 -->
<script setup>
import { computed } from 'vue'
const groupedStudents = computed(() => {
  return students.value.reduce((groups, s) => {
    const cls = s.className
    if (!groups[cls]) groups[cls] = []
    groups[cls].push(s)
    return groups
  }, {})
})
</script>
```

`v-for` 和 `v-if` 不要一起用 (性能问题), 改用计算属性过滤后再渲染。

---

## [49] 2025-05-24

**用户:** Spring Boot 中如何用 Lombok 简化实体类?

**助手:**

```java
@Data                 // getter/setter/toString/equals/hashCode
@Entity               // JPA 实体
@Table(name = "student")
@NoArgsConstructor    // 无参构造
@AllArgsConstructor   // 全参构造
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "student_no", nullable = false, unique = true)
    private String studentNo;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(nullable = false)
    private Integer enrollmentYear;

    @Column(nullable = false)
    private String status = "在读";

    // @Transient — 不映射到数据库列 (用于关联展示)
    @Transient
    private String realName;

    // 日期字段, 自动填充
    @Column(name = "created_at", insertable = false, updatable = false)
    private String createdAt;
}
```

注意: `@Data` 在 JPA 实体中有时会与懒加载代理冲突 (如 `toString()` 触发懒加载字段)。对于实体类, 推荐只加 `@Getter @Setter`, 不用 `@Data` 完整版:

```java
@Getter @Setter
@Entity
public class Student { ... }
```

---

## [50] 2025-05-25

**用户:** Vue 中如何使用 el-pagination 分页?

**助手:**

```vue
<el-pagination
  v-model:current-page="query.page"
  v-model:page-size="query.size"
  :total="total"
  :page-sizes="[10, 20, 50, 100]"
  layout="total, sizes, prev, pager, next, jumper"
  background
  @current-change="load"
  @size-change="load"
/>

<script setup>
const query = ref({ page: 1, size: 20 })
const total = ref(0)
const list = ref([])

async function load() {
  const data = await http.get('/students', {
    params: {
      page: query.value.page - 1,  // 后端从0开始
      size: query.value.size,
      keyword: keyword.value
    }
  })
  list.value = data.records
  total.value = data.total
}
</script>
```

后台需要返回:

```json
{
  "records": [...],
  "total": 100,
  "page": 1,
  "size": 20,
  "totalPages": 5
}
```

---

## [51] 2025-05-25

**用户:** Spring Boot 中如何使用 @Async 异步执行?

**助手:**

```java
@SpringBootApplication
@EnableAsync
public class GradeSystemApplication { }

@Service
public class ExportService {

    @Async
    public CompletableFuture<String> exportTranscript(Long studentId) {
        // 模拟耗时操作
        List<Grade> grades = gradeRepo.findByStudentId(studentId);
        String filename = "transcript_" + studentId + ".pdf";

        // 生成 PDF...
        return CompletableFuture.completedFuture(filename);
    }
}
```

使用 Future 处理结果:

```java
@GetMapping("/students/{id}/export")
public ApiResponse<String> export(@PathVariable Long id) {
    ExportService es = context.getBean(ExportService.class);
    CompletableFuture<String> future = es.exportTranscript(id);
    // 异步处理, 立即返回
    return ApiResponse.ok("导出任务已提交");
}

// 异步任务完成后的回调
@Async
public void onExportComplete(Long studentId, String filename) {
    // 发送邮件通知学生...
}
```

注意:
- `@Async` 方法必须是 `public`, 且不能内部 `this` 调用
- 需要配置线程池 (`SimpleAsyncTaskExecutor` 默认无上限, 生产环境配置线程池)

---

## [52] 2025-05-26

**用户:** Vue 中如何使用 v-model 实现双向绑定?

**助手:**

```vue
<!-- 基本用法 -->
<el-input v-model="username" />
<!-- 等价于: :model-value="username" @update:model-value="username = $event" -->

<!-- 修饰符 -->
<el-input v-model.trim="name" />        <!-- 自动 trim -->
<el-input v-model.number="age" />       <!-- 自动转为数字 -->
<el-input v-model.lazy="email" />       <!-- 失焦时更新 (减少频繁更新) -->

<!-- 组件自定义 v-model (默认 modelValue + update:modelValue) -->
<!-- 子组件 MyInput.vue -->
<script setup>
const props = defineProps(['modelValue'])
const emit = defineEmits(['update:modelValue'])
</script>
<template>
  <input :value="props.modelValue" @input="emit('update:modelValue', $event.target.value)" />
</template>

<!-- 使用 -->
<my-input v-model="username" />

<!-- 多个 v-model -->
<my-form v-model:name="name" v-model:email="email" />
<!-- 子组件: -->
<script setup>
defineProps(['name', 'email'])
defineEmits(['update:name', 'update:email'])
</script>

<!-- 表单整体 v-model -->
<el-form ref="formRef" :model="form">
  <el-form-item label="姓名">
    <el-input v-model="form.name" />
  </el-form-item>
</el-form>
```

---

## [53] 2025-05-26

**用户:** Spring Boot 中如何使用 @ConfigurationProperties 绑定配置?

**助手:**

```java
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    private String name = "Grade System";
    private String version = "1.0.0";
    private Jwt jwt = new Jwt();

    @Data
    public static class Jwt {
        private String secret;
        private long expireMs = 8 * 60 * 60 * 1000; // 8小时
    }
}
```

application.yml:

```yaml
app:
  name: 大学成绩管理系统
  jwt:
    secret: mySecretKey2025
    expireMs: 28800000
```

使用:

```java
@Autowired
private AppConfig appConfig;

@GetMapping("/info")
public ApiResponse<AppConfig> info() {
    return ApiResponse.ok(appConfig);
}
```

启用校验:

```java
@Data
@Validated
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    @NotBlank
    private String name;

    @Min(1)
    private Integer jwtExpireMs;
}
```

---

## [54] 2025-05-27

**用户:** Vue 中如何使用 provide/inject 做跨组件传值?

**助手:**

```vue
<!-- 祖先组件: Layout.vue -->
<script setup>
import { provide, ref } from 'vue'
const theme = ref('light')
provide('theme', theme)
provide('appName', '大学成绩管理系统')

// 提供方法
const logout = () => { ... }
provide('logout', logout)
</script>

<!-- 后代组件: StudentDashboard.vue (不需要 import) -->
<script setup>
import { inject } from 'vue'

const theme = inject('theme')
const appName = inject('appName')
const logout = inject('logout')

// 带默认值的注入
const notFound = inject('notFoundKey', '默认值')
</script>
```

典型场景: 主题切换、用户信息、全局配置:

```js
// App.vue (根组件)
const userStore = useUserStore()
provide('userStore', userStore)

// 子孙组件中直接用
const userStore = inject('userStore')
console.log(userStore.realName)
```

**注意**: `provide/inject` 不是响应式的, 除非传入 `ref/reactive` 对象。

---

## [55] 2025-05-27

**用户:** Spring Boot 如何实现操作日志记录?

**助手:**

```java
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
    @Column(name = "created_at", insertable = false)
    private String createdAt;
}

// 注解方式
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
    String value();
}

// 切面记录
@Aspect
@Component
@Slf4j
public class LogAspect {

    @Autowired private SysLogRepository logRepo;
    @Autowired private HttpServletRequest request;

    @Around("@annotation(com.university.grade.annotation.LogOperation)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        LogOperation ann = sig.getMethod().getAnnotation(LogOperation.class);

        SysUser user = (SysUser) request.getSession().getAttribute("CURRENT_USER");

        SysLog log = new SysLog();
        log.setUserId(user != null ? user.getId() : null);
        log.setUsername(user != null ? user.getUsername() : "anonymous");
        log.setOperation(ann.value());
        log.setMethod(pjp.getSignature().getName());
        log.setParams(JSON.toJSONString(pjp.getArgs()));
        log.setIp(getIp());

        try {
            Object result = pjp.proceed();
            logRepo.save(log);
            return result;
        } catch (Exception e) {
            log.setOperation(log.getOperation() + " [ERROR]");
            logRepo.save(log);
            throw e;
        }
    }
}

// 使用
@LogOperation("新增学生")
@PostMapping
public ApiResponse<Student> create(@RequestBody StudentForm form) {
    return ApiResponse.ok(userService.createStudent(form));
}
```

---

## [56] 2025-05-28

**用户:** Vue 中如何使用 transition 做动画过渡?

**助手:**

```vue
<!-- 单元素过渡 -->
<transition name="fade">
  <el-alert v-if="show" title="保存成功" type="success" />
</transition>

<style>
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>

<!-- 列表过渡 (多个元素) -->
<transition-group name="list" tag="div">
  <div v-for="item in list" :key="item.id" class="list-item">
    {{ item.name }}
  </div>
</transition-group>

<style>
.list-enter-active, .list-leave-active { transition: all 0.3s; }
.list-enter-from { opacity: 0; transform: translateX(-20px); }
.list-leave-to { opacity: 0; transform: translateX(20px); }
.list-move { transition: transform 0.3s; }
</style>

<!-- 页面切换 -->
<router-view v-slot="{ Component }">
  <transition name="page" mode="out-in">
    <component :is="Component" />
  </transition>
</router-view>

<style>
.page-enter-active, .page-leave-active { transition: opacity 0.2s; }
.page-enter-from, .page-leave-to { opacity: 0; }
</style>
```

本项目 Layout 中的用法:

```vue
<transition name="fade" mode="out-in">
  <component :is="Component" />
</transition>
```

---

## [57] 2025-05-28

**用户:** Spring Boot 中如何使用 @EntityListeners 自动填充时间?

**助手:** 在 JPA 中用 `@PrePersist` 注解实现自动填充:

```java
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
public class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", insertable = false, updatable = false)
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;
}

public class SysLog extends BaseEntity {
    // ...
}
```

实体类中:

```java
@PrePersist
public void prePersist() {
    this.createdAt = LocalDateTime.now().toString();
}

@PreUpdate
public void preUpdate() {
    this.updatedAt = LocalDateTime.now().toString();
}
```

或在配置类启用 JPA Auditing:

```java
@Configuration
@EnableJpaAuditing
public class JpaConfig { }
```

使用 `@CreatedDate` / `@LastModifiedDate`:

```java
@CreatedDate
@Column(name = "created_at", updatable = false)
private LocalDateTime createdAt;

@LastModifiedDate
@Column(name = "updated_at")
private LocalDateTime updatedAt;
```

注意: SQLite 不自动管理时间, 建议在 Service 层或通过 SQL DEFAULT 填充。

---

## [58] 2025-05-29

**用户:** Vue 中如何使用 slot 插槽?

**助手:**

```vue
<!-- 具名插槽 -->
<el-dialog>
  <template #header>
    <h3>自定义标题</h3>
  </template>

  <p>对话框内容</p>

  <template #footer>
    <el-button @click="$emit('cancel')">取消</el-button>
    <el-button type="primary" @click="$emit('confirm')">确认</el-button>
  </template>
</el-dialog>

<!-- 默认插槽 -->
<el-table-column label="操作">
  <template #default="{ row }">
    <el-button size="small" @click="$emit('edit', row)">编辑</el-button>
    <el-button size="small" type="danger" @click="$emit('delete', row)">删除</el-button>
  </template>
</el-table-column>

<!-- 作用域插槽 (传数据给父组件) -->
<!-- 子组件: GradeRow.vue -->
<script setup>
defineProps(['grade'])
defineEmits(['edit'])
</script>
<template>
  <div @click="$emit('edit', grade)">
    <slot :grade="grade" :level="grade.level">
      <!-- 默认内容 -->
      {{ grade.courseName }}
    </slot>
  </div>
</template>

<!-- 父组件使用 -->
<grade-row v-for="g in grades" :key="g.id" :grade="g" #="{ grade }">
  {{ grade.courseName }} - {{ grade.totalScore }}分
</grade-row>

<!-- 动态插槽 -->
<component :is="`slot-${type}`">
  <template #default>默认内容</template>
</component>
```

---

## [59] 2025-05-29

**用户:** Spring Boot 如何做 CORS 预检请求处理?

**助手:** 预检请求 (OPTIONS) 是浏览器自动发送的, 不需要特别处理。只需正确配置 CORS:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);   // 预检缓存 1 小时
    }
}
```

`allowedOriginPatterns("*")` 支持通配符 (Spring 5.3+), 替代已废弃的 `allowedOrigins`。

如果是 Filter 方式:

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse r = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        r.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
        r.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        r.setHeader("Access-Control-Allow-Headers", "*");
        r.setHeader("Access-Control-Allow-Credentials", "true");
        r.setHeader("Access-Control-Max-Age", "3600");

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            r.setStatus(HttpServletResponse.SC_OK);
        } else {
            chain.doFilter(req, res);
        }
    }
}
```

---

## [60] 2025-05-30

**用户:** Vue 中如何使用 nextTick 在 DOM 更新后执行代码?

**助手:**

```js
import { ref, nextTick } from 'vue'

const list = ref([])
const inputRef = ref()

async function load() {
  list.value = await http.get('/students')

  // DOM 尚未更新, 直接访问 el-input 的 DOM 为空
  // inputRef.value?.focus()  // ❌ 可能无效

  // 等待 DOM 更新完成
  await nextTick()

  // 此时 DOM 已更新
  inputRef.value?.focus()
  console.log('DOM 已更新, 共', list.value.length, '条')
}

// 或者在 then 中使用
function onClick() {
  list.value = newData
  nextTick().then(() => {
    // DOM 更新后执行
    chart.resize()
  })
}
```

典型场景:
1. **ECharts 图表渲染后 resize**
2. **表格数据更新后滚动到某行**
3. **输入框自动聚焦**
4. **Modal 打开后自动聚焦第一个字段**

```js
const visible = ref(false)
async function open() {
  visible.value = true
  await nextTick()
  firstInput.value?.focus()
}
```

---

## [61] 2025-05-30

**用户:** Spring Boot 中 @Service 和 @Component 的区别?

**助手:**

| 注解 | 用途 | 特殊处理 |
|------|------|---------|
| `@Component` | 通用组件注册到 Spring 容器 | 无 |
| `@Service` | 标记业务逻辑层 (语义化) | 无 (同 Component) |
| `@Repository` | 标记数据访问层 | 有, Spring 会自动翻译 `DataAccessException` |
| `@Controller` | 标记 Web 控制器 | 有, 支持 `@RequestMapping` |

```java
// 三者本质一样, 都是将类注册为 Spring Bean
// 语义区别:
@Service                    // 业务逻辑
public class GradeService { ... }

@Repository                 // 数据访问 (有异常翻译)
public class GradeRepo { ... }

@Component                  // 通用工具
public class MyUtil { ... }
```

Spring 会自动将 `@Service`/`@Repository` 视为 `@Component`。建议按语义选用:
- `GradeService` → `@Service`
- `GradeRepository` → `@Repository`
- `SessionContext` → `@Component`

---

## [62] 2025-05-31

**用户:** Vue 中如何使用 emit 向父组件传递事件?

**助手:**

```vue
<!-- 子组件: NoticeItem.vue -->
<script setup>
const props = defineProps({ notice: Object })

const emit = defineEmits(['edit', 'delete', 'pin'])

function onEdit() {
  emit('edit', props.notice)           // 传递整个对象
}
function onDelete() {
  emit('delete', props.notice.id)      // 传递特定字段
}
function onPin() {
  emit('pin', props.notice.id, !props.notice.pinned)  // 多个参数
}
</script>
```

```vue
<!-- 父组件: NoticeList.vue -->
<script setup>
import NoticeItem from './NoticeItem.vue'

function handleEdit(notice) {
  form.value = { ...notice }
  showDialog.value = true
}

function handleDelete(id) {
  ElMessageBox.confirm('确认删除?')
    .then(() => http.delete(`/notices/${id}`))
    .then(() => load())
}
</script>

<template>
  <notice-item
    v-for="n in notices"
    :key="n.id"
    :notice="n"
    @edit="handleEdit"
    @delete="handleDelete"
  />
</template>
```

`defineEmits` 返回的函数可直接调用, 无需在模板中引用。

---

## [63] 2025-05-31

**用户:** Spring Boot 中如何使用 @Repository 的异常翻译?

**助手:** `@Repository` 注解的类会被 Spring Data 的 `PersistenceExceptionTranslationPostProcessor` 处理, 自动将 JPA/Hibernate 异常翻译为 Spring 的 `DataAccessException` 层次结构:

```java
@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> { }

@Service
public class GradeService {
    @Autowired private GradeRepository gradeRepo;

    public void save(Grade g) {
        try {
            gradeRepo.save(g);
        } catch (DataAccessException e) {
            // Spring 统一异常, 不需要判断是 JPA/Hibernate/SQL 具体实现
            throw new BizException("保存失败: " + e.getMessage());
        }
    }
}
```

异常层次:

```
DataAccessException (Root)
├── DataIntegrityViolationException  // 违反约束 (如唯一键冲突)
├── DataRetrievalFailureException     // 查询失败
├── DeadlockLoserDataAccessException // 死锁
├── ConcurrencyFailureException      // 并发冲突
└── ...
```

`@Repository` 注解后, 即使底层换成 MySQL/PostgreSQL, 异常处理代码也不需要改动。

---

## [64] 2025-06-01

**用户:** Vue 中如何使用 watchEffect 监听响应式依赖?

**助手:**

```vue
<script setup>
import { ref, watchEffect } from 'vue'

const filters = ref({ keyword: '', classId: null, status: '' })
const list = ref([])
const loading = ref(false)

// 自动追踪 filters.value 中所有属性的变化
watchEffect(async () => {
  // 此函数会自动追踪 filters.value.keyword 和 filters.value.classId
  // 当其中任一值变化时自动重新执行
  loading.value = true
  try {
    list.value = await http.get('/students', {
      params: filters.value
    })
  } finally {
    loading.value = false
  }
})

// 注意: watchEffect 立即执行一次 (默认)
// 禁用立即执行:
watchEffect(async () => {
  // ...
}, { flush: 'post' })  // DOM 更新后执行
</script>
```

`watch` vs `watchEffect`:

| | `watch` | `watchEffect` |
|--|---------|--------------|
| 显式声明依赖 | ✅ 需要 | ❌ 自动推断 |
| 首次执行 | 否 (默认) | ✅ 立即执行 |
| 适用场景 | 已知具体依赖 | 复杂依赖关系 |

---

## [65] 2025-06-01

**用户:** Spring Boot 中如何使用 @EntityListeners 做审计?

**助手:**

```java
@MappedSuperclass
public abstract class Auditable {

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

@Entity
@Table(name = "student")
public class Student extends Auditable {
    // id, studentNo, classId 等字段...
}
```

JPA Auditing (Spring Data 提供):

```java
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    @Bean
    public AuditingEntityListener audingEntityListener() {
        return new AuditingEntityListener();
    }
}

// 实体中使用
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Student {
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

注意: SQLite 没有自动时间戳功能, 建议在 Service 层手动设置:

```java
grade.setEnteredAt(java.time.LocalDateTime.now().toString());
```

---

## [66] 2025-06-02

**用户:** Vue 中如何使用 $refs 访问子组件方法?

**助手:**

```vue
<!-- 父组件 -->
<script setup>
import { ref } from 'vue'
import GradeEntry from './GradeEntry.vue'

const gradeEntryRef = ref()

function onSave() {
  // 调用子组件的公开方法
  gradeEntryRef.value.saveGrades()
}

function onReset() {
  gradeEntryRef.value.reset()
}
</script>

<template>
  <grade-entry ref="gradeEntryRef" />
  <el-button @click="onSave">保存</el-button>
</template>
```

```vue
<!-- 子组件: GradeEntry.vue -->
<script setup>
import { ref } from 'vue'
const roster = ref([])
const changed = ref(false)

function saveGrades() {
  // 实际的保存逻辑
  changed.value = false
}

function reset() {
  roster.value.forEach(r => {
    r.usualScore = 0
    r.midtermScore = 0
    r.finalScore = 0
  })
  changed.value = false
}

// defineExpose 暴露给父组件
defineExpose({ saveGrades, reset })
</script>
```

**关键**: 子组件中必须用 `defineExpose` 显式暴露方法, 否则父组件无法调用。

---

## [67] 2025-06-02

**用户:** Spring Boot 中如何使用 @Cacheable 做缓存?

**助手:**

```java
@EnableCaching
@Configuration
public class CacheConfig {
    @Bean
    public CacheManager cacheManager() {
        // 简单内存缓存 (生产可用 Redis)
        return new ConcurrentMapCacheManager("departments", "teachers");
    }
}

@Service
public class BaseDataService {

    @Cacheable(value = "departments")
    public List<Department> listDepartments() {
        return departmentRepo.findAll();
    }

    // 带条件缓存
    @Cacheable(value = "teachers", key = "#departmentId", unless = "#result == null || #result.isEmpty()")
    public List<Teacher> listByDepartment(Long departmentId) {
        return teacherRepo.findByDepartmentId(departmentId);
    }

    // 缓存更新
    @CacheEvict(value = "departments", allEntries = true)
    public Department saveDept(Department d) {
        return departmentRepo.save(d);
    }

    // 缓存清除
    @CacheEvict(value = "departments", allEntries = true)
    public void deleteDept(Long id) {
        departmentRepo.deleteById(id);
    }
}
```

Spring Boot 自动配置感知 `spring-boot-starter-cache`, 但需要实际缓存实现 (如 Caffeine):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
<dependency>
    <groupId>com.github.ben-manes.caffeine</groupId>
    <artifactId>caffeine</artifactId>
</dependency>
```

---

## [68] 2025-06-03

**用户:** Vue 中如何使用 Teleport 将组件渲染到指定 DOM 位置?

**助手:**

```vue
<!-- 将弹窗渲染到 body, 避免被父组件的 overflow/transform 影响 -->
<teleporter to="body">
  <el-dialog v-model="visible" title="成绩详情">
    <p>这里是成绩详情内容</p>
  </el-dialog>
</teleporter>

<!-- 条件 teleport -->
<teleporter to="#portal-root" :disabled="!isMobile">
  <div class="mobile-menu">
    <!-- 移动端菜单位置 -->
  </div>
</teleporter>

<!-- 在 JS 中获取 teleport 目标元素 -->
<teleporter to="body">
  <div ref="teleportEl">内容</div>
</teleporter>

<!-- 动态目标 -->
<teleporter :to="containerEl">
  <div>内容</div>
</teleporter>
```

典型场景:
1. **弹窗/Modal** — 避免层级(z-index)问题
2. **下拉菜单** — 避免被父容器裁剪
3. **全屏覆盖层** — 覆盖整个页面

本项目不需要 teleport, 因为 Element Plus 的 `el-dialog` 默认已 teleport 到 body。

---

## [69] 2025-06-03

**用户:** Spring Boot 中如何使用 @Scheduled 做定时任务?

**助手:**

```java
@SpringBootApplication
@EnableScheduling
public class GradeSystemApplication { }

@Service
public class ScheduleService {

    @Scheduled(cron = "0 0 2 * * ?")       // 每天凌晨2点
    public void cleanupExpiredData() {
        log.info("执行数据清理任务...");
        // 删除 30 天前的操作日志
        jdbc.update("DELETE FROM sys_log WHERE created_at < datetime('now', '-30 days')");
    }

    @Scheduled(fixedRate = 60000)            // 每 60 秒
    public void checkHealth() {
        // 健康检查...
    }

    // 启动时执行一次, 然后按 cron
    @Scheduled(initialDelay = 5000, cron = "0 */5 * * * ?")
    public void syncData() {
        // 每5分钟同步一次数据
    }
}
```

**注意**:
- `@Scheduled` 默认单线程, 多任务会串行执行
- 如需并行, 配置线程池:

```java
@Bean
public TaskScheduler taskScheduler() {
    ThreadPoolTaskScheduler t = new ThreadPoolTaskScheduler();
    t.setPoolSize(5);
    t.setThreadNamePrefix("scheduled-");
    return t;
}
```

Cron 表达式: `秒 分 时 日 月 周` (周可用 `?` 表示不指定)

---

## [70] 2025-06-04

**用户:** Vue 中如何使用 shallowRef 和 triggerRef 优化性能?

**助手:**

```vue
<script setup>
import { ref, shallowRef, triggerRef, watchEffect } from 'vue'

// ref — 深度响应 (对象内部变化也触发更新)
const user = ref({ name: '张三', profile: { age: 20, scores: [90, 85, 78] } })

// shallowRef — 仅第一层响应 (大对象性能优化)
const users = shallowRef([])  // 列表整体替换时触发更新, 列表内部变化不触发

// 手动触发更新
function updateScore(userId, courseId, score) {
  const usersCopy = users.value.map(u => {
    if (u.id === userId) {
      return { ...u, scores: [...u.scores] }  // 创建新数组
    }
    return u
  })
  users.value = usersCopy  // 替换整个数组, 触发 shallowRef 更新
}

// triggerRef — 强制触发 shallowRef 的更新
function forceRefresh() {
  triggerRef(users)  // 即使 users.value 引用没变也强制更新
}

// watchEffect 中使用 shallowRef
watchEffect(() => {
  // 这里追踪 users.value 的变化
  console.log(users.value.length)
})
</script>
```

典型场景:
- **大量列表数据** (`shallowRef`)
- **从 API 一次性加载大对象** (`shallowRef`)
- **手动控制更新时机** (`triggerRef`)

---

## [71] 2025-06-04

**用户:** Spring Boot 中如何使用 @JsonIgnore 和 @JsonFormat 处理 JSON 序列化?

**助手:**

```java
@Data
@Entity
@Table(name = "sys_user")
public class SysUser {

    @JsonIgnore   // 序列化时忽略 (密码不能返回给前端!)
    private String password;

    @JsonIgnore   // 内部字段不暴露
    private String internalCode;

    // 日期格式化 (前端收到 "2025-06-04" 格式)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 空字符串转为 null
    @JsonInclude(JsonInclude.Include.NON_NULL)  // 非 null 字段才序列化
    private String phone;

    // 重命名序列化字段名
    @JsonProperty("userId")
    private Long id;

    // 嵌套对象的深度过滤 (Spring Security 中配合 @JsonView 使用)
}
```

全局日期格式配置:

```java
@Configuration
public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
```

---

## [72] 2025-06-05

**用户:** Vue 中如何使用 defineAsyncComponent 做路由懒加载?

**助手:**

```js
// router/index.js
import { createRouter, createWebHashHistory } from 'vue-router'

// 方式1: 动态 import (最常用, 代码分割)
const routes = [
  { path: '/login', component: () => import('@/views/Login.vue') },
  { path: '/admin', component: () => import('@/views/admin/Dashboard.vue') },
  // ...
]

// 方式2: with 命名 chunk (可控制打包文件名)
const Dashboard = () => import(/* webpackChunkName: "admin" */ '@/views/admin/Dashboard.vue')

// 方式3: 带加载状态 (配合 Suspense)
const GradeEntry = defineAsyncComponent({
  loader: () => import('@/views/teacher/GradeEntry.vue'),
  loadingComponent: { template: '<div>加载中...</div>' },
  errorComponent: { template: '<div>加载失败</div>' },
  delay: 200,    // loading 延迟显示 (避免闪烁)
  timeout: 30000
})

// Suspense 方式 (Vue 3 内置)
<template>
  <suspense>
    <template #default>
      <async-component />
    </template>
    <template #fallback>
      <div class="loading">加载中...</div>
    </template>
  </suspense>
</template>
```

本项目使用 `() => import('@/views/...')` 方式, 每个路由页面独立打包, 首屏加载更快。

---

## [73] 2025-06-05

**用户:** Spring Boot 中如何使用 @Conditional 条件注册 Bean?

**助手:**

```java
// 仅在存在特定配置时注册
@ConditionalOnProperty(name = "app.sms.enabled", havingValue = "true")
@Bean
public SmsService smsService() {
    return new AliyunSmsService();
}

// 仅在类路径中存在某类时注册
@ConditionalOnClass(name = "io.lettuce.core.RedisClient")
@Bean
public RedisService redisService() { ... }

// 仅在 application.yml 中配置了某值时注册
@ConditionalOnExpression("'${app.storage:local}' == 'oss'")
@Bean
public OssStorageService ossStorage() { ... }

// 自定义条件
public class MyCondition implements Condition {
    @Override
    public boolean matches(ConditionContext ctx, AnnotatedTypeMetadata meta) {
        return ctx.getEnvironment().getProperty("app.mode", "dev").equals("prod");
    }
}

@Conditional(MyCondition.class)
@Bean
public MyBean myBean() { ... }
```

本项目中可选地使用:

```java
// 开发环境使用 H2, 生产使用 MySQL
@ConditionalOnClass(name = "org.h2.Driver")
@Bean
public H2Config h2Config() { ... }
```

---

## [74] 2025-06-06

**用户:** Vue 中如何使用 defineExpose 控制组件暴露的接口?

**助手:**

```vue
<!-- 子组件: StudentForm.vue -->
<script setup>
import { ref } from 'vue'

const formRef = ref()
const loading = ref(false)
const form = ref({ name: '', no: '' })

// 仅暴露这些给父组件
defineExpose({
  formRef,   // 暴露 ref
  form,      // 暴露数据
  validate,  // 暴露方法
  reset
})

function validate() {
  return formRef.value.validate()
}

function reset() {
  formRef.value.resetFields()
  form.value = { name: '', no: '' }
}
</script>
```

```vue
<!-- 父组件使用 -->
<script setup>
import { ref } from 'vue'
import StudentForm from './StudentForm.vue'

const formRef = ref()

async function onSubmit() {
  // 通过 ref 调用子组件暴露的方法
  await formRef.value.validate()
  await http.post('/students', formRef.value.form)
}
</script>

<template>
  <student-form ref="formRef" />
</template>
```

`defineExpose` 替代了 Vue 2 中的 `export default { methods: {...} }` 写法。

---

## [75] 2025-06-06

**用户:** Spring Boot 中如何使用 @EnableConfigurationProperties 读取配置?

**助手:**

```java
// 方式1: @EnableConfigurationProperties + @ConfigurationProperties
// 在 application.yml 中定义
app:
  jwt:
    secret: mySecret
    expire-hours: 8

// 配置类
@Data
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    private String secret;
    private int expireHours = 8;
}

// 启用 (推荐, 在启动类或配置类上)
@EnableConfigurationProperties(JwtProperties.class)
@SpringBootApplication
public class GradeSystemApplication { }

// 方式2: @ConfigurationProperties + @Component
// 直接加 @Component 注解, 自动注册
@Data
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    private String secret;
    private int expireHours = 8;
}

// 使用
@Service
public class AuthService {
    @Autowired
    private JwtProperties jwtProps;

    public String generateToken(Long userId) {
        return Jwts.builder()
            .setSubject(String.valueOf(userId))
            .setExpiration(new Date(System.currentTimeMillis() + jwtProps.getExpireHours() * 3600_000))
            .signWith(Keys.hmacShaKeyFor(jwtProps.getSecret().getBytes()))
            .compact();
    }
}
```

---

## [76] 2025-06-07

**用户:** Vue 中如何使用 shallowReactive 和 toRaw?

**助手:**

```vue
<script setup>
import { shallowReactive, toRaw, reactive, isRef } from 'vue'

// shallowReactive — 仅第一层响应
const state = shallowReactive({
  count: 0,
  deep: { nested: { value: 1 } }
})

state.count++            // ✅ 响应
state.deep.nested.value++  // ❌ 不响应!

// toRaw — 获取响应式对象的原始值
const raw = toRaw(state)  // 不需要 .value
console.log(raw.count)    // 0

// 典型场景: 性能优化, 不需要深层响应的大表单
const form = shallowReactive({
  student: { name: '', no: '' },
  grades: [{ score: 0 }, { score: 0 }]
})

// 修改第一层 (触发更新)
form.student = { name: '张三', no: '2025001' }  // ✅ 更新

// 修改深层 (不触发更新, 但值确实改了)
// 需要手动 triggerRef() 强制更新

// 工具函数组合
import { isProxy, toRaw, shallowRef, triggerRef } from 'vue'

const proxy = shallowReactive({ a: 1 })
isProxy(proxy)  // true
toRaw(proxy)    // { a: 1 }
</script>
```

---

## [77] 2025-06-07

**用户:** Spring Boot 中如何使用 @SpringBootTest 做集成测试?

**助手:**

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GradeServiceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testLogin() {
        String body = restTemplate.postForObject(
            "http://localhost:" + port + "/api/auth/login",
            Map.of("username", "admin", "password", "123456"),
            String.class
        );
        assertTrue(body.contains("realName"));
    }

    @Test
    void testUnauthorizedAccess() {
        ResponseEntity<String> resp = restTemplate.getForEntity(
            "/api/admin/students", String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, resp.getStatusCode());
    }
}
```

使用 MockMvc (不需要启动服务器):

```java
@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired private MockMvc mvc;

    @Test
    void testList() throws Exception {
        mvc.perform(get("/api/users/students")
                .session(session)  // 带会话
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }
}
```

测试数据库 (H2 内存):

```properties
# test/resources/application-test.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
  jpa:
    hibernate:
      ddl-auto: create-drop
```

---

## [78] 2025-06-08

**用户:** Vue 中如何使用 customRef 实现防抖?

**助手:**

```vue
<script setup>
import { customRef } from 'vue'

// 自定义防抖 ref
function useDebouncedRef(initialValue, delay = 300) {
  let timeout
  return customRef((track, trigger) => {
    return {
      get() {
        track()   // 告诉 Vue 追踪这个值
        return value
      },
      set(newVal) {
        clearTimeout(timeout)
        timeout = setTimeout(() => {
          value = newVal
          trigger()  // 告诉 Vue 触发更新
        }, delay)
      }
    }
  })
}

const keyword = useDebouncedRef('', 300)
const list = ref([])

watch(keyword, async (kw) => {
  if (!kw) { list.value = []; return }
  list.value = await http.get('/students', { params: { keyword: kw } })
})
</script>

<template>
  <el-input v-model="keyword" placeholder="搜索学生..." />
  <el-table :data="list" />
</template>
```

或者直接用 lodash:

```bash
npm install lodash-es
```

```js
import { ref, watch } from 'vue'
import { debounce } from 'lodash-es'

const keyword = ref('')
const search = debounce(async (kw) => {
  list.value = await http.get('/students', { params: { keyword: kw } })
}, 300)

watch(keyword, search)
```

---

## [79] 2025-06-08

**用户:** Spring Boot 中如何自定义验证注解?

**助手:**

```java
// 自定义注解: 验证学号格式 (10位数字)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StudentNoValidator.class)
public @interface ValidStudentNo {
    String message() default "学号必须为10位数字";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class StudentNoValidator implements ConstraintValidator<ValidStudentNo, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext ctx) {
        if (value == null || value.isBlank()) return true;  // @NotBlank 处理
        return value.matches("^\\d{10}$");
    }
}

// 使用
@Data
public class StudentForm {
    @NotBlank
    @ValidStudentNo(message = "学号必须是10位纯数字, 如: 2022000101")
    private String studentNo;

    @Min(1950)
    @Max(2030)
    private Integer enrollmentYear;
}
```

校验组:

```java
// 定义校验组
public interface Create {}
public interface Update {}

// 在 DTO 中指定组
@NotNull(groups = Update.class)
private Long id;

@NotBlank(groups = Create.class)
private String studentNo;

// Controller 中指定
@PostMapping public void create(@Validated(Create.class) @RequestBody StudentForm f) { }
@PutMapping public void update(@Validated(Update.class) @RequestBody StudentForm f) { }
```

---

## [80] 2025-06-09

**用户:** Vue 中如何使用 markRaw 防止对象被代理?

**助手:**

```vue
<script setup>
import { reactive, markRaw, shallowReactive } from 'vue'

// markRaw — 标记对象, Vue 不会对其进行响应式转换
const obj = markRaw({ name: '张三', method: () => {} })
const state = reactive({ data: obj })

// state.data 不会被代理 (方法直接引用, 性能更好)
// 适合: 静态配置、大数据、第三方库实例

// markRaw 的替代方案: shallowReactive (仅第一层响应)
const state2 = shallowReactive({
  config: { theme: 'dark' },  // 这个对象不会被代理
  user: { name: '李四' }         // 只有 user 是响应式的
})

// 典型场景: 存储一个不会变的列表
const CONSTANTS = markRaw({
  levels: ['优秀', '良好', '中等', '及格', '不及格'],
  gpaScale: [4.0, 3.7, 3.3, 3.0, 2.7, 2.3, 2.0, 1.5, 1.0, 0.0]
})

// 不要在 reactive/shallowReactive 中修改 markRaw 对象
const state3 = reactive({ items: markRaw([]) })
state3.items.push(1)   // ❌ 不触发更新 (推荐用普通数组)

// 正确做法: 替换整个数组
state3.items = [...state3.items, 1]  // ✅
</script>
```

---

## [81] 2025-06-09

**用户:** Spring Boot 中如何使用 @Nullable 和 Optional?

**助手:**

```java
// 方法参数: 明确允许 null
public Student findById(@Nullable Long id) {
    if (id == null) return null;
    return repo.findById(id).orElse(null);
}

// 方法返回值: 可能返回 null
@Nullable
public String getName() { return name; }

// Optional 替代 null 检查 (推荐)
public Optional<Student> findByStudentNo(String studentNo) {
    return repo.findByStudentNo(studentNo);
}

// 使用
@Service
public class GradeService {
    public Grade getGrade(Long offeringId, Long studentId) {
        return gradeRepo.findByOfferingIdAndStudentId(offeringId, studentId)
            .orElseThrow(() -> new NotFoundException("成绩记录不存在"));
    }
}

// 参数校验
public void save(@NonNull Grade grade) {
    // 如果传入 null, Spring 自动抛 IllegalArgumentException
}

// JPA Repository 自动支持 Optional
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNo(String studentNo);  // 自动返回 Optional
    Optional<Student> findByUserId(Long userId);
}
```

前端处理 Optional:

```java
// 后端返回 Map
public ApiResponse<?> getStudent(@RequestParam String no) {
    return studentRepo.findByStudentNo(no)
        .map(s -> ApiResponse.ok(s))
        .orElse(ApiResponse.fail(404, "学生不存在"));
}
```

---

## [82] 2025-06-10

**用户:** Vue 中如何使用 $attrs 和 inheritAttrs?

**助手:**

```vue
<!-- 子组件: MyButton.vue -->
<script setup>
// inheritAttrs: false — 关闭自动继承 (不将 attrs 作为 HTML 属性渲染)
defineOptions({ inheritAttrs: false })
</script>

<template>
  <el-button v-bind="$attrs" class="my-btn">
    <slot />
  </el-button>
</template>

<!-- 父组件使用 -->
<my-button
  type="primary"
  size="small"
  :loading="saving"
  @click="onSave"
>
  保存
</my-button>

<!-- type/size/loading 会通过 $attrs 传递给 el-button -->
<!-- click 通过 $attrs 触发父组件的 @click -->
```

多层级透传:

```vue
<!-- 中间层组件, 将 attrs 透传下去 -->
<script setup>
// 方式1: v-bind="$attrs"
<template>
  <div><el-input v-bind="$attrs" /></div>
</template>

// 方式2: useAttrs()
<script setup>
const attrs = useAttrs()
console.log(attrs.type)  // "primary"
</script>
```

本项目中的典型用法: 自定义封装的表单组件:

```vue
<el-form-item label="学号" v-bind="formItemAttrs">
  <el-input v-model="value" v-bind="inputAttrs" />
</el-form-item>
```

---

## [83] 2025-06-10

**用户:** Spring Boot 中如何使用 @Value 读取配置?

**助手:**

```java
@Service
public class AppService {

    // 读取简单值
    @Value("${app.name:默认值}")
    private String appName;

    // 读取系统属性
    @Value("${user.dir}")
    private String workDir;

    // 读取数组/列表
    @Value("${app.admins:admin,root}")
    private String[] adminUsers;

    // SpEL 表达式
    @Value("#{'${app.name}'.toUpperCase()}")
    private String upperName;

    // 读取嵌套配置
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expire-hours:8}")
    private int jwtExpireHours;
}
```

application.yml:
```yaml
app:
  name: 大学成绩管理系统
  admins: admin,superuser,manager
  jwt:
    secret: mySecret2025
```

注意: `@Value` 在 `@Bean` 初始化之前就有值, 所以不能用于构造函数参数。构造函数注入使用 `@ConfigurationProperties` 类。

---

## [84] 2025-06-11

**用户:** Vue 中如何使用 app.config.globalProperties 全局注册?

**助手:**

```vue
<!-- main.js -->
const app = createApp(App)

// 全局属性
app.config.globalProperties.$appName = '大学成绩管理系统'
app.config.globalProperties.$formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

// 全局混入 (不推荐, 用组合式 API 替代)
app.mixin({
  methods: {
    formatDate: (date) => new Date(date).toLocaleDateString()
  }
})

app.mount('#app')
```

```vue
<!-- 组件中使用 -->
<script setup>
import { getCurrentInstance } from 'vue'

const { proxy } = getCurrentInstance()
console.log(proxy.$appName)
console.log(proxy.$formatDate('2025-06-11'))
</script>

<!-- 模板中直接用 -->
<template>
  <div>{{ $appName }}</div>
  <div>{{ $formatDate(item.date) }}</div>
</template>
```

**推荐**: 用 `provide/inject` 或 Pinia 替代全局混入。

---

## [85] 2025-06-11

**用户:** Spring Boot 中如何使用 @Order 定义 Bean 加载顺序?

**助手:**

```java
// 多个 Filter 的执行顺序
@Order(1)
@Component
public class CorsFilter implements Filter { ... }

@Order(2)
@Component
public class AuthFilter implements Filter { ... }

// 多个 CommandLineRunner 的执行顺序
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {
    @Override
    public void run(String... args) {
        // 第一个执行
    }
}

@Component
@Order(2)
public class PasswordBootstrap implements CommandLineRunner {
    @Override
    public void run(String... args) {
        // 第二个执行
    }
}

// @Order 值越小优先级越高 (默认 LOWEST_PRECEDENCE = Integer.MAX_VALUE)
// 也可使用 @Priority 注解

// @Async 的执行顺序不能控制 (线程池决定)
// 但可以用 @EventListener + @Order 配合
```

本项目中 PasswordBootstrap 使用 `@Order(1)` 确保在数据初始化之后执行。

---

## [86] 2025-06-12

**用户:** Vue 中如何使用 getCurrentInstance 访问组件实例?

**助手:**

```vue
<script setup>
import { getCurrentInstance, onMounted } from 'vue'

const { proxy, appContext } = getCurrentInstance()

onMounted(() => {
  // proxy — 组件实例 (等同于 this)
  console.log(proxy.$route)       // 路由
  console.log(proxy.$router)      // 路由实例
  console.log(proxy.$store)       // Vuex/Pinia
  console.log(proxy.$attrs)       // 属性
  console.log(proxy.$slots)       // 插槽

  // 全局属性
  console.log(proxy.$appName)    // 全局注册的属性
  console.log(proxy.$formatDate) // 全局方法
})

// appContext — 应用上下文 (全局配置)
// 访问全局注册的组件/指令/插件
const globalComponents = appContext.components
const globalDirectives = appContext.directives
</script>
```

**注意**: `getCurrentInstance()` 仅在 `setup` 或 `Composition API` 生命周期中有效。

---

## [87] 2025-06-12

**用户:** Spring Boot 中如何使用 @ExceptionHandler 处理特定异常?

**助手:**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 业务异常
    @ExceptionHandler(BizException.class)
    public ApiResponse<?> handleBiz(BizException ex) {
        return ApiResponse.fail(400, ex.getMessage());
    }

    // 资源未找到
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<?> handleNotFound(NotFoundException ex) {
        return ApiResponse.fail(404, ex.getMessage());
    }

    // 方法参数校验失败
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<?> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining("; "));
        return ApiResponse.fail(400, msg);
    }

    // HTTP 请求方法不支持
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ApiResponse<?> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ApiResponse.fail(405, "不支持的请求方法: " + ex.getMethod());
    }

    // 数字格式异常
    @ExceptionHandler(NumberFormatException.class)
    public ApiResponse<?> handleNumberFormat(NumberFormatException ex) {
        return ApiResponse.fail(400, "数字格式错误: " + ex.getMessage());
    }

    // 全局兜底
    @ExceptionHandler(Exception.class)
    public ApiResponse<?> handleAll(Exception ex) {
        ex.printStackTrace();
        return ApiResponse.fail(500, "服务器错误");
    }
}
```

---

## [88] 2025-06-13

**用户:** Vue 中如何使用 readonly 和 isReadonly?

**助手:**

```vue
<script setup>
import { reactive, readonly, isReadonly, isProxy, ref } from 'vue'

// readonly — 创建只读代理 (深层)
const state = reactive({ count: 0, nested: { value: 1 } })
const readOnlyState = readonly(state)

// readOnlyState.count = 10  // ⚠️ 警告: Set operation on key "count" failed: target is readonly
// readOnlyState.nested.value = 2  // ⚠️ 同样只读

// isReadonly — 判断是否为只读代理
console.log(isReadonly(readOnlyState))  // true
console.log(isReadonly(state))           // false

// 典型用法: 将响应式数据传给外部, 防止被修改
function createReadonlyStore() {
  const state = reactive({ user: {}, permissions: [] })
  return {
    state: readonly(state),  // 返回只读版本
    // 同时暴露修改方法
    updateUser(data) { state.user = data }
  }
}

// 组合使用: 只读的状态 + 内部可修改
const { state: readState, update } = createReadonlyStore()

// isProxy — 判断是否被 Vue 代理
console.log(isProxy(state))         // true
console.log(isProxy(readOnlyState)) // true
console.log(isProxy({ a: 1 }))     // false
</script>
```

---

## [89] 2025-06-13

**用户:** Spring Boot 中如何使用 @Retryable 做重试?

**助手:**

```java
// 添加依赖
// <artifactId>spring-retry</artifactId>
// <artifactId>spring-aspects</artifactId>

@EnableRetry
@SpringBootApplication
public class GradeSystemApplication { }

@Service
public class ExternalService {

    @Retryable(
        value = Exception.class,
        maxAttempts = 3,              // 最多重试3次
        backoff = @Backoff(delay = 1000, multiplier = 2)  // 延迟1秒, 每次翻倍
    )
    public String callExternal(String param) {
        // 模拟网络调用
        return httpClient.get(param);
    }

    // 恢复方法 (重试耗尽后执行)
    @Recover
    public String fallback(Exception e, String param) {
        log.error("调用失败, 已重试3次: {}", param, e);
        return "默认值";
    }

    // 指定异常类型
    @Retryable(value = TimeoutException.class, maxAttempts = 2)
    public String callWithTimeout() { ... }
}
```

Spring Boot 自动配置, 只需添加依赖并 `@EnableRetry`。

---

## [90] 2025-06-14

**用户:** Vue 中如何使用 EffectScope 管理副作用?

**助手:**

```vue
<script setup>
import { effectScope, ref, watchEffect, onScopeDispose } from 'vue'

// 创建一个独立的作用域
const scope = effectScope()

// 在作用域中运行副作用
scope.run(() => {
  const counter = ref(0)
  const doubled = ref(0)

  watchEffect(() => {
    doubled.value = counter.value * 2
  })

  // 暴露方法给外部
  return { counter, doubled, increment: () => counter.value++ }
})

// 销毁作用域时, 自动清理所有内部副作用
function cleanup() {
  scope.stop()  // 触发所有 onScopeDispose 回调
}

// onScopeDispose — 在作用域销毁时执行清理
scope.run(() => {
  const timer = setInterval(() => { ... }, 1000)
  onScopeDispose(() => clearInterval(timer))
})

// 嵌套作用域
const outer = effectScope()
const inner = effectScope()

outer.run(() => {
  // outer 停止时, inner 也会自动停止
  inner.run(() => { ... })
})
</script>
```

典型场景:
- **弹窗/对话框** — 打开时创建作用域, 关闭时销毁
- **路由组件** — 组件卸载时清理副作用
- **批量订阅管理**

---

## [91] 2025-06-14

**用户:** Spring Boot 中如何使用 @PathVariable 和正则表达式?

**助手:**

```java
// 基础用法
@GetMapping("/students/{id}")
public Student get(@PathVariable Long id) { ... }

// 指定参数名
@GetMapping("/students/{id}/courses/{courseId}")
public Course get(@PathVariable("id") Long studentId,
                  @PathVariable("courseId") Long courseId) { ... }

// 正则约束
@GetMapping("/students/{id:[0-9]+}")
public Student get(@PathVariable Long id) { // id 必须是纯数字
    // /students/123  ✅
    // /students/abc  ❌ 404
}

// 路径段中不含 /
@GetMapping("/files/{filename:.+}")
public String get(@PathVariable String filename) {
    // 匹配 /files/a/b/c.txt
    return filename;
}

// 多路径变量
@GetMapping("/semesters/{year:\\d{4}}-{term:\\d}")
public Semester get(@PathVariable int year, @PathVariable int term) { }

// 可选路径变量 (用正则 |)
@GetMapping("/api/{version:v1|v2}/resource")
public String resource(@PathVariable String version) { }
```

---

## [92] 2025-06-15

**用户:** Vue 中如何使用 useTemplateRefsList?

**助手:**

```vue
<script setup>
import { ref, useTemplateRefsList } from 'vue'

// 批量获取多个 ref
const itemRefs = useTemplateRefsList()

// 模板中: 自动收集所有 ref="itemRefs" 的元素
<template>
  <div v-for="(item, i) in list" :key="item.id">
    <el-input :ref="el => itemRefs.set(el, i)" />
  </div>
</template>

// 更简洁的写法
<template>
  <el-input
    v-for="(_, i) in list"
    :key="i"
    :ref="itemRefs"
  />
</template>

<script setup>
// itemRefs 是一个 Set, 包含所有 el-input 实例
onMounted(() => {
  itemRefs.value.forEach((el, i) => {
    el?.focus()  // 自动聚焦所有输入框
  })
})
</script>
```

或者用数组 ref:

```vue
<script setup>
const inputs = ref([])

function setInput(el, index) {
  if (el) inputs.value[index] = el
  else inputs.value.splice(index, 1)
}

function focusAll() {
  inputs.value.forEach(el => el?.focus())
}
</script>

<template>
  <el-input v-for="(_, i) in list" :key="i" :ref="el => setInput(el, i)" />
</template>
```

---

## [93] 2025-06-15

**用户:** Spring Boot 中如何使用 @RequestHeader 获取请求头?

**助手:**

```java
@GetMapping("/profile")
public ApiResponse<?> profile(
    @RequestHeader("Authorization") String auth,
    @RequestHeader(value = "Accept-Language", defaultValue = "zh-CN") String locale,
    @RequestHeader(value = "X-Request-ID", required = false) String requestId
) {
    log.info("请求ID: {}", requestId);
    log.info("语言: {}", locale);
    return ApiResponse.ok(user);
}

// 获取所有请求头
@GetMapping("/debug")
public ApiResponse<?> debug(HttpServletRequest request) {
    Enumeration<String> headers = request.getHeaderNames();
    Map<String, String> headerMap = new HashMap<>();
    while (headers.hasMoreElements()) {
        String name = headers.nextElement();
        headerMap.put(name, request.getHeader(name));
    }
    return ApiResponse.ok(headerMap);
}

// @CookieValue — 获取 Cookie
@GetMapping("/cart")
public ApiResponse<?> cart(
    @CookieValue(value = "cart_id", required = false) String cartId
) {
    return ApiResponse.ok(cartService.getCart(cartId));
}
```

---

## [94] 2025-06-16

**用户:** Vue 中如何使用 v-memo 跳过不必要的更新?

**助手:**

```vue
<script setup>
import { ref } from 'vue'

const count = ref(0)
const list = ref([{ id: 1, name: 'A' }, { id: 2, name: 'B' }])

// v-memo — 仅当依赖值变化时才重新渲染
<div v-for="item in list" :key="item.id" v-memo="[item.id]">
  <!-- 只有 item.id 变化时重新渲染 -->
  {{ item.name }}
</div>

// 示例: 只在 status 或 role 变化时更新行
<tr v-for="user in users" :key="user.id"
    v-memo="[user.status, user.role]">
  <td>{{ user.name }}</td>
  <td>{{ user.status }}</td>
  <td>{{ user.role }}</td>
</tr>

// 当 user.name 变化时 (但 status/role 不变), 行不会重新渲染
// 性能优化: 大列表 + 少量字段变化时效果明显

// 条件 v-memo
<div v-for="item in largeList" :key="item.id"
    v-memo="[item.id, item.selected]">
  <!-- item.id 或 item.selected 变化时才更新 -->
  {{ item.content }}
</div>

// 注意: v-memo 不会影响子组件的更新
// 子组件如果用 v-if="false" 挂载, 仍会保持原状态
</script>
```

---

## [95] 2025-06-16

**用户:** Spring Boot 中如何使用 @MatrixVariable 处理矩阵 URL?

**助手:**

```java
// 矩阵 URL: /students/1;role=admin;dept=cs
@GetMapping("/students/{id}")
public ApiResponse<?> getStudent(
    @PathVariable Long id,
    @MatrixVariable Long role,
    @MatrixVariable(required = false) String dept
) {
    return ApiResponse.ok(studentService.findById(id));
}

// 矩阵变量映射到对象
@GetMapping("/search")
public ApiResponse<?> search(
    @MatrixVariable(pathVar = "filters", allParams = true)
    Map<String, String> filters
) {
    // URL: /search;name=张三;classId=1;status=active
    String name = filters.get("name");
    Integer classId = Integer.parseInt(filters.get("classId"));
    return ApiResponse.ok(studentService.search(name, classId));
}
```

启用矩阵变量 (Spring MVC 默认关闭):

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        UrlBasedViewResolverRegistration r = configurer.getUrlViewResolver();
        configurer.setUseSuffixPatternMatch(false);
        configurer.setRemoveSemicolonContent(false);  // 保留矩阵变量
    }
}
```

矩阵 URL 示例: `/students;ids=1,2,3/courses` 适合批量操作场景。

---

## [96] 2025-06-17

**用户:** Vue 中如何使用 @vueuse/core 工具库?

**助手:**

```bash
npm install @vueuse/core
```

常用工具函数:

```vue
<script setup>
import {
  useLocalStorage,    // 本地存储 (响应式)
  useDebounceFn,     // 防抖
  useClipboard,       // 剪贴板
  useDark,           // 暗色模式
  useFullscreen,    // 全屏
  useIntersectionObserver,  // 懒加载
  useScroll,         // 滚动监听
  useResizeObserver,        // 尺寸监听
  useEventListener,  // 事件监听
  onClickOutside,    // 点击外部
  useOnline         // 网络状态
} from '@vueuse/core'

// useLocalStorage — 自动持久化
const name = useLocalStorage('username', '默认值')

// useDark — 暗色模式切换
const isDark = useDark()
function toggleDark() { isDark.value = !isDark.value }

// useClipboard — 复制
const { copy, copied } = useClipboard()
async function copyText(text) {
  await copy(text)
  ElMessage.success('已复制')
}

// onClickOutside — 点击外部关闭
const dropdownRef = ref()
const visible = ref(false)
onClickOutside(dropdownRef, () => { visible.value = false })

// useIntersectionObserver — 懒加载
const cardRef = ref()
const isVisible = ref(false)
useIntersectionObserver(cardRef, ([{ isIntersecting }]) => {
  if (isIntersecting) loadData()
})
</script>
```

---

## [97] 2025-06-17

**用户:** Spring Boot 中如何使用 @WebListener 和 @ServerEndpoint?

**助手:**

```java
// Servlet 监听器 (应用启动/关闭时执行)
@WebListener
public class AppLifecycleListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("应用启动!");
        // 初始化缓存, 预热数据
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("应用关闭!");
        // 释放资源
    }
}

// HTTP Session 监听
@WebListener
public class SessionListener implements HttpSessionListener {
    private static int activeSessions = 0;

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        activeSessions++;
        System.out.println("会话创建, 当前: " + activeSessions);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        activeSessions--;
        System.out.println("会话销毁, 当前: " + activeSessions);
    }
}

// 或者用 @Component + 实现接口方式 (推荐, 可注入 Bean)
@Component
public class SessionCounter implements HttpSessionListener {
    @Autowired private CounterService counterService;

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        counterService.increment();
    }
}

// WebSocket 端点 (如果需要实时通信)
@ServerEndpoint("/ws/grade")
public class GradeWebSocket {

    @OnOpen
    public void onOpen(Session session) {
        System.out.println("WebSocket 连接: " + session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        session.getBasicRemote().sendText("收到: " + message);
    }

    @OnClose
    public void onClose(Session session) {
        System.out.println("WebSocket 关闭: " + session.getId());
    }
}
```

---

## [98] 2025-06-18

**用户:** Vue 中如何使用 h() 函数创建 VNode?

**助手:**

```vue
<script setup>
import { ref, h, KeepAlive, Transition } from 'vue'

const list = ref(['A', 'B', 'C'])

// h() — 编程式创建 VNode
const vnode = h('div', { class: 'container' }, [
  h('h1', '标题'),
  h('ul', list.value.map(item => h('li', { key: item }, item)))
])

// render 函数 (替换模板)
render(vnode, document.getElementById('app'))

// 配合 renderSlot
import { renderSlot } from 'vue'
function renderHeader(slot) {
  return h('div', { class: 'header' }, renderSlot(slot))
}

// 动态组件用 h
function createCell(type) {
  switch (type) {
    case 'text': return h('span')
    case 'button': return h('el-button')
    case 'link': return h('a')
    default: return h('div')
  }
}

// JSX 替代方案 (本项目不需要, 但作为补充)
const jsx = (
  <div class="container">
    {list.value.map(item => (
      <el-tag key={item}>{item}</el-tag>
    ))}
  </div>
)
</script>
```

**注意**: 本项目使用模板语法, 不需要 `h()` 函数。但在手写 render 函数或封装低级别组件时很有用。

---

## [99] 2025-06-18

**用户:** Spring Boot 中如何使用 @EnableScheduling 和线程池配置?

**助手:**

```java
@SpringBootApplication
@EnableScheduling
public class GradeSystemApplication { }

// 配置线程池
@Configuration
public class SchedulerConfig {
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler t = new ThreadPoolTaskScheduler();
        t.setPoolSize(5);
        t.setThreadNamePrefix("scheduled-");
        t.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        t.setWaitForTasksToCompleteOnShutdown(true);
        t.setAwaitTerminationSeconds(30);
        return t;
    }
}

@Service
public class ScheduleService {

    @Async  // 异步任务用不同线程池
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyCleanup() {
        log.info("每日清理任务开始");
    }

    @Scheduled(fixedRate = 60000, initialDelay = 10000)
    public void heartbeat() {
        log.debug("心跳检查: {}", new Date());
    }
}

// 异步任务线程池
@EnableAsync
@Configuration
public class AsyncConfig {
    @Bean("taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor t = new ThreadPoolTaskExecutor();
        t.setCorePoolSize(4);
        t.setMaxPoolSize(8);
        t.setQueueCapacity(100);
        t.setThreadNamePrefix("async-");
        return t;
    }
}
```

---

## [100] 2025-06-19

**用户:** 项目基本完成了, 帮我最后检查一下整体架构是否合理, 有什么可以改进的地方?

**助手:** 好的, 让我对你的项目整体做一个架构评审:

## ✅ 做得好的地方

### 架构分层
- **Controller → Service → Repository** 三层清晰, 职责分离
- **DTO** 用于 API 输入输出, 不暴露实体
- **异常统一处理** (`GlobalExceptionHandler`) 避免了大量 try-catch

### 安全设计
- **BCrypt 密码加密** (生产级安全)
- **Session + 路由守卫** 双重权限控制
- **@Transient** 敏感字段不暴露

### 数据库设计
- **多对多关系用中间表** (`course_offering`)
- **业务主键(外键) + 自增主键** 分离设计合理
- **唯一约束** 防止重复数据

### 前端工程化
- **Pinia 状态管理** 替代 Vuex, 现代方案
- **Axios 封装** 统一错误处理
- **路由懒加载** 首屏性能优化
- **Element Plus 组件库** 成熟稳定

---

## ⚠️ 可以改进的地方

### 1. 性能优化

```java
// 当前: N+1 问题 (循环内查数据库)
for (Student s : students) {
    List<Grade> grades = gradeRepo.findByStudentId(s.getId()); // 每学生一次查询!
}

// 改进: 批量查询
List<Grade> allGrades = gradeRepo.findByStudentIds(studentIds);
Map<Long, List<Grade>> gradeMap = allGrades.stream()
    .collect(Collectors.groupingBy(Grade::getStudentId));
```

### 2. 密码升级策略 (已改进)
当前 `ApplicationReadyEvent` + BCrypt 升级方案可行, 但生产环境建议:
```java
// 改用 PasswordEncoderFactories (支持多种编码)
public PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
}
```

### 3. 日志完善
```java
@Slf4j
@RestController
public class GradeController {
    @PostMapping
    public ApiResponse<?> save(@RequestBody List<GradeDTO> grades) {
        log.info("批量录入成绩: offeringId={}, count={}", offeringId, grades.size());
        // ...
    }
}
```

### 4. API 版本化 (可选)
```java
@RestController
@RequestMapping("/api/v1/students")
public class StudentControllerV1 { ... }

@RestController
@RequestMapping("/api/v2/students")  // 新版 API
public class StudentControllerV2 { ... }
```

### 5. 单元测试
```java
@SpringBootTest
class GradeCalculatorTest {
    @Test
    void testGradePoint() {
        assertEquals(4.0, GradeCalculator.gradePoint(92));
        assertEquals(0.0, GradeCalculator.gradePoint(55));
    }
}
```

### 6. 生产环境改进
- **换用 MySQL/PostgreSQL** (SQLite 并发写入有瓶颈)
- **Redis Session** (多实例部署时共享会话)
- **WebSocket** (成绩录入后实时推送学生)

---

**总结**: 整体架构设计合理, 分层清晰, 满足大作业要求。可以将 `spring-session-jdbc` 改为 Redis 实现生产级会话共享, 其他方面可直接部署使用。🎉
