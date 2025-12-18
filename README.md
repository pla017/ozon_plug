# Ozon卖家插件 (Ozon Seller Plugin)

基于Vue3前端和Spring Boot后端的综合性电商管理系统，为Ozon平台卖家提供选品、铺货、定价、广告管理和数据分析等核心功能。

## 项目结构

```
ozon-seller-plugin/
├── backend/                 # Spring Boot后端服务
│   ├── src/
│   │   ├── main/java/      # 主要源代码
│   │   └── test/java/      # 测试代码
│   └── pom.xml             # Maven配置文件
├── frontend/               # Vue3前端应用
│   ├── src/
│   │   ├── views/          # 页面组件
│   │   ├── router/         # 路由配置
│   │   └── test/           # 测试文件
│   └── package.json        # npm配置文件
└── README.md
```

## 技术栈

### 后端
- **Spring Boot 3.2.0** - 主框架
- **Spring Data JPA** - 数据访问层
- **Spring Security** - 安全框架
- **MySQL** - 生产数据库
- **H2** - 测试数据库
- **JUnit 5** - 单元测试
- **jqwik** - 属性测试框架

### 前端
- **Vue 3** - 前端框架
- **TypeScript** - 类型安全
- **Vite** - 构建工具
- **Element Plus** - UI组件库
- **Pinia** - 状态管理
- **Vue Router** - 路由管理
- **Vitest** - 测试框架
- **fast-check** - 属性测试库

## 快速开始

### 前置要求
- Java 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.6+

### 后端启动

1. 进入后端目录：
```bash
cd backend
```

2. 配置数据库连接（修改 `application.yml`）

3. 运行应用：
```bash
mvn spring-boot:run
```

4. 运行测试：
```bash
mvn test
```

### 前端启动

1. 进入前端目录：
```bash
cd frontend
```

2. 安装依赖：
```bash
npm install
```

3. 启动开发服务器：
```bash
npm run dev
```

4. 运行测试：
```bash
npm run test
```

## 测试框架配置

### 后端测试
- **JUnit 5**: 单元测试和集成测试
- **jqwik**: 属性测试，每个测试运行100次迭代
- **Spring Boot Test**: 应用上下文测试

### 前端测试
- **Vitest**: 单元测试框架
- **Vue Test Utils**: Vue组件测试
- **fast-check**: 属性测试，每个测试运行100次迭代
- **jsdom**: DOM环境模拟

## API端点

后端服务运行在 `http://localhost:8080/api`

- `GET /health` - 健康检查

## 开发规范

- 后端遵循Spring Boot最佳实践
- 前端使用Vue 3 Composition API
- 所有代码必须通过测试
- 属性测试用于验证核心业务逻辑
- 单元测试覆盖具体功能点