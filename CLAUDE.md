# 项目规范

## 项目概述

这是一个 Spring Boot 图书馆管理系统，提供用户认证、图书管理等功能。

## 技术栈

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- Redis (缓存和限流)
- JWT (身份认证)
- Maven

## 项目结构

```
src/main/java/com/library/
├── controller/     # REST API 控制器
├── service/        # 业务逻辑层
├── repository/      # 数据访问层
├── model/           # 实体类
├── dto/             # 数据传输对象
├── exception/       # 异常处理
├── config/          # 配置类
└── util/            # 工具类
```

## 代码规范

### 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 类名 | UpperCamelCase | `BookController` |
| 方法名 | lowerCamelCase | `getBookById` |
| 变量名 | lowerCamelCase | `bookTitle` |
| 常量 | UPPER_SNAKE_CASE | `MAX_BORROW_COUNT` |
| 包名 | 全小写 | `com.library.controller` |

### 注释规范

- 所有类必须有 Javadoc 注释，说明功能、作者、版本
- public 方法必须有 Javadoc 注释
- 关键业务逻辑必须添加行内注释
- 简单 Getter/Setter 不需要注释

### 异常处理

| 异常类 | HTTP状态码 | 使用场景 |
|--------|-----------|---------|
| ResourceNotFoundException | 404 | 资源不存在 |
| BadRequestException | 400 | 参数错误 |
| RateLimitException | 429 | 请求过于频繁 |

统一响应格式:
```json
{
    "code": 200,
    "message": "success",
    "data": {}
}
```

## API 规范

- RESTful 风格
- 版本控制: `/api/v1/{resource}`
- 分页参数: `page`, `size`
- 排序参数: `sort`

## 分支与提交规范

### 分支命名
- `feature/` - 新功能
- `fix/` - 修复bug
- `refactor/` - 重构

### 提交信息
```
feat: 新功能
fix: 修复bug
docs: 文档更新
refactor: 重构
test: 测试
chore: 构建/工具
```
