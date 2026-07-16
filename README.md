# 学情诊断平台

帮助学生定位知识点不足，帮助老师了解学情（本期为框架与用户管理）。

## 结构

- `backend/` — Spring Boot + MyBatis-Plus + MySQL（可选 H2 联调）
- `frontend/` — Vue 3 + Element Plus
- `openspec/` — 需求与变更文档

## 快速启动

### 后端

```bash
# 推荐：先创建 MySQL 库 learning_platform，并修改 application.yml 账号密码
cd backend
mvn spring-boot:run

# 若暂无 MySQL，可用内存库：
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

种子管理员：`admin` / `admin123`

### 前端

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173
