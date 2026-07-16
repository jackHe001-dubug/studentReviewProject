# Learning Platform Backend

Spring Boot + MyBatis-Plus + MySQL.

## Prerequisites

1. JDK 17+
2. Maven 3.6+
3. MySQL 8+ — create database first:

```sql
CREATE DATABASE learning_platform DEFAULT CHARACTER SET utf8mb4;
```

4. Update `src/main/resources/application.yml` datasource username/password if needed (default `root` / `root`).

## Run

```bash
# Default: MySQL (create DB learning_platform first)
mvn spring-boot:run

# Without MySQL (in-memory H2, for local smoke test)
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Server: `http://localhost:8080`

## Seed admin (dev only)

- Username: `admin`
- Password: `admin123`

Change JWT secret and admin password before production use.

## Main APIs

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | public | Student register |
| POST | `/api/auth/login` | public | Login, returns JWT |
| GET | `/api/auth/me` | JWT | Current user |
| GET | `/api/users?page=1&size=10` | ADMIN | User list |
| PUT | `/api/users/{id}/status` | ADMIN | Enable/disable user |
