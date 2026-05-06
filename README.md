# 创新学分管理系统 - 后端

## 项目简介

创新学分管理系统是一个面向高校的创新学分管理平台，用于管理学生创新学分的申请、审核、统计等全流程。本项目为该系统的后端服务，提供完整的API接口支持。

**前端项目地址：** [https://github.com/David10e6/innovation-credit](https://github.com/David10e6/innovation-credit)

## 技术栈

- **开发框架：** Spring Boot 3.2.5
- **JDK版本：** JDK 17
- **数据库：** MySQL 8.0
- **ORM框架：** MyBatis-Plus 3.5.5
- **缓存：** Redis
- **安全框架：** Spring Security + JWT
- **Excel处理：** Apache POI 5.2.3
- **AOP：** AspectJ

## 主要功能

### 用户角色
- **学生：** 查看活动通知、申请创新学分、查看学分记录
- **辅导员：** 管理活动、审核学分申请、查看学生名单
- **管理员：** 系统管理、学分统计、最终审核、学生导入

### 核心功能模块
1. **用户认证与授权** - JWT令牌认证、角色权限控制
2. **活动管理** - 活动发布、报名管理、参与者导入
3. **学分申请** - 学分申请提交、多级审核流程
4. **学分规则** - 学分规则配置、自动计算
5. **学分统计** - 多维度学分统计分析
6. **通知公告** - 学校/学院通知发布与阅读
7. **Excel导入** - 学生信息、活动参与者批量导入

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/你的用户名/innovation-credit-backend.git
cd innovation-credit-backend
```

2. **配置数据库**
   - 创建数据库：`innovation_credit`
   - 执行SQL脚本：`innovation_credit.sql`

3. **修改配置**
   编辑 `src/main/resources/application.properties`，配置数据库和Redis连接信息：
```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/innovation_credit
spring.datasource.username=your_username
spring.datasource.password=your_password

# Redis配置
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

4. **启动项目**
```bash
mvn clean install
mvn spring-boot:run
```

项目启动后，访问 `http://localhost:8080` 即可使用。

## 项目结构

```
innovation-credit-backend/
├── src/main/java/com/daiwenhao/innovationcreditbackend/
│   ├── config/              # 配置类
│   ├── controller/          # 控制器层
│   ├── dao/                 # 数据访问层
│   ├── dto/                 # 数据传输对象
│   ├── entity/              # 实体类
│   ├── exception/           # 异常处理
│   ├── security/            # 安全相关
│   ├── service/             # 服务层
│   │   └── impl/            # 服务实现
│   ├── test/                # 测试类
│   └── utils/               # 工具类
├── src/main/resources/
│   ├── mapper/              # MyBatis映射文件
│   └── application.properties
└── innovation_credit.sql    # 数据库脚本
```

## API接口

### 学分规则相关

#### 1. 计算学分
- **接口：** `GET /api/credit-rule/calculate`
- **参数：**
  - `activityType`：活动类型
  - `level`：级别
  - `role`：个人角色/名次
- **响应：**
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "credit": 1.0
  }
}
```

#### 2. 获取活动类型和学分规则
- **接口：** `GET /api/credit-rule/activity-types`
- **响应：**
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "activityTypes": ["学科竞赛", "文体活动", "志愿服务"],
    "levels": ["校级", "院级"],
    "creditRules": [
      {
        "activityType": "学科竞赛",
        "level": "校级",
        "role": "一等奖",
        "credit": 2.0
      }
    ]
  }
}
```

更多API接口请参考各Controller类。

## 数据库表结构

主要数据表包括：
- `user` - 用户表
- `student` - 学生表
- `college` - 学院表
- `activity` - 活动表
- `activity_participant` - 活动参与者表
- `credit_rule` - 学分规则表
- `credit_application` - 学分申请表
- `audit_record` - 审核记录表
- `school_notice` - 学校通知表
- `college_notice` - 学院通知表

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

MIT License
