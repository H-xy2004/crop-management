# 农作物生长状态管理系统

基于 Spring Boot + Vue.js 的农作物生长状态管理系统，面向种植户提供数字化管理工具。

## 技术栈

### 后端
- Spring Boot 3.2.5
- MyBatis-Plus 3.5.7
- MySQL 8.0
- JWT (jjwt 0.12.5)
- Spring Security (BCrypt加密)

### 前端
- Vue 3.4 + Vite 5
- Element Plus 2.7
- ECharts 5.5
- Axios 1.7 + Pinia 2.1 + Vue Router 4.3

## 快速启动

### 1. 数据库
\\\sql
source sql/init.sql
\\\

### 2. 后端（端口 8080）
\\\ash
cd backend
mvn spring-boot:run
\\\

### 3. 前端（端口 3000）
\\\ash
cd frontend
npm install
npm run dev
\\\

访问 http://localhost:3000
演示账号：admin / admin123

## 配置
- 数据库密码：修改 backend/src/main/resources/application.yml 中的 spring.datasource.password
