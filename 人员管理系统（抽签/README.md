# 人员管理系统

一个基于 Spring Boot 的人员信息管理平台，支持人员筛选和抽签功能。

## 功能特点

- **人员管理**：增删改查人员信息（姓名、电话、邮箱、职称、部门等）
- **多条件筛选**：支持按性别、年龄、职称、部门、专业等多条件组合筛选
- **抽签功能**：从筛选结果中随机抽取人员
- **角色权限**：管理员和录入员两种角色
- **数据导出**：支持 Excel 格式导出

## 技术栈

- Spring Boot 3.2.0
- Spring Security（权限管理）
- Spring Data JPA（数据持久化）
- Thymeleaf（模板引擎）
- MySQL（数据库）
- Apache POI（Excel导出）

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 配置数据库

在 `src/main/resources/application.properties` 中配置数据库连接：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/personnel_db
spring.datasource.username=你的用户名
spring.datasource.password=你的密码
```

### 构建运行

```bash
mvn clean install
mvn spring-boot:run
```

访问 http://localhost:8081/personnel

### 默认账户

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456789 |
| 录入员 | inputter | inputter123 |

## 项目结构

```
src/main/java/com/personnel/
├── config/          # 安全配置和数据初始化
├── controller/      # 控制器层
├── entity/          # 实体类
├── repository/      # 数据访问层
├── service/         # 业务逻辑层
└── util/            # 工具类
```

## 许可证

MIT License
