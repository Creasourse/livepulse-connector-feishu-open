# 飞书多维表格连接器

## 项目简介

飞书多维表格连接器是LivePulse连接器平台的一部分，提供飞书多维表格的数据同步、字段管理、记录管理等功能。

## 功能特性

### 1. 飞书应用管理
- ✅ 应用配置的增删改查
- ✅ 应用连接测试
- ✅ 访问令牌自动缓存和刷新

### 2. 多维表格管理
- ✅ 多维表格配置管理
- ✅ 支持多个应用配置
- ✅ 表格版本号管理

### 3. 数据表管理
- ✅ 从飞书API同步数据表列表
- ✅ 数据表信息查询
- ✅ 字段列表同步
- ✅ 支持一个多维表格包含多个数据表

### 4. 字段管理
- ✅ 支持20+种飞书字段类型
- ✅ 字段属性JSON存储
- ✅ 字段必填/唯一性标识

### 5. 数据同步（待完善）
- ⏳ 全量同步
- ⏳ 增量同步
- ⏳ 定时同步
- ⏳ 实时同步

### 6. 记录管理（待完善）
- ⏳ 记录查询
- ⏳ 记录创建
- ⏳ 记录更新
- ⏳ 记录删除

## 技术栈

- **Spring Boot 3.x**
- **MyBatis-Plus** - ORM框架
- **Swagger/OpenAPI 3.0** - API文档
- **Nacos** - 服务注册与配置中心
- **Apache HttpClient 5** - HTTP客户端

## 数据库表设计

### 核心表

1. **feishu_app** - 飞书应用配置表
2. **feishu_bitable** - 多维表格配置表
3. **feishu_data_table** - 数据表信息表
4. **feishu_field** - 字段信息表
5. **feishu_data_sync** - 数据同步任务表
6. **feishu_sync_log** - 数据同步日志表
7. **feishu_webhook_config** - Webhook配置表

### 表关系

```
feishu_app (飞书应用)
  ├── feishu_bitable (多维表格配置)
  │     ├── feishu_data_table (数据表信息)
  │     │     ├── feishu_field (字段信息)
  │     │     └── feishu_data_sync (数据同步任务)
  │     │           └── feishu_sync_log (同步日志)
  └── feishu_webhook_config (Webhook配置)
```

## 快速开始

### 1. 数据库初始化

执行SQL脚本初始化数据库表：

```bash
mysql -u root -p your_database < src/main/resources/sql/feishu_multi_table_schema.sql
```

### 2. 修改配置

编辑 `application.yml`：

```yaml
server:
  port: 23018

spring:
  application:
    name: livepulse-connector-feishu-muti-table-open
  profiles:
    active: dev
```

### 3. 启动应用

```bash
mvn clean package
java -jar target/livepulse-connector-feishu-muti-table-open.jar
```

### 4. 访问Swagger文档

启动后访问：http://localhost:23018/swagger-ui.html

## API接口

### 飞书应用管理

```
POST   /feishu/app/saveOrUpdate   # 保存或更新应用
GET    /feishu/app/detail/{id}    # 查询应用详情
DELETE /feishu/app/delete/{id}    # 删除应用
POST   /feishu/app/test           # 测试应用连接
```

### 多维表格管理

```
POST   /feishu/bitable/saveOrUpdate   # 保存或更新多维表格
GET    /feishu/bitable/detail/{id}    # 查询多维表格详情
DELETE /feishu/bitable/delete/{id}    # 删除多维表格配置
```

### 数据表管理

```
POST   /feishu/table/syncTables/{bitableId}  # 同步数据表列表
POST   /feishu/table/syncFields/{tableId}    # 同步字段列表
GET    /feishu/table/list/{bitableId}        # 查询数据表列表
GET    /feishu/table/fields/{tableId}        # 查询字段列表
GET    /feishu/table/detail/{id}             # 查询数据表详情
DELETE /feishu/table/delete/{id}             # 删除数据表
```

## 飞书字段类型映射

支持以下飞书字段类型：

| 飞书UI类型 | 系统类型 | 说明 |
|-----------|---------|------|
| text | text | 文本 |
| number | number | 数字 |
| datetime | datetime | 日期时间 |
| date | datetime | 日期 |
| select | select | 单选 |
| multiSelect | multiSelect | 多选 |
| checkbox | boolean | 复选框 |
| user | user | 用户 |
| createdBy | user | 创建人 |
| modifiedBy | user | 修改人 |
| createdTime | datetime | 创建时间 |
| modifiedTime | datetime | 修改时间 |
| attachment | attachment | 附件 |
| url | text | URL |
| email | text | 邮箱 |
| phone | text | 电话 |
| rating | number | 评分 |
| progress | progress | 进度 |
| currency | number | 货币 |
| percent | number | 百分比 |
| formula | formula | 公式 |
| lookup | lookup | 查找引用 |

## 开发指南

### 项目结构

```
livepulse-connector-feishu-muti-table-open/
├── src/main/java/com/cs/
│   ├── entity/           # 实体类
│   ├── mapper/           # MyBatis Mapper
│   ├── service/          # 服务接口
│   ├── service/impl/     # 服务实现
│   ├── controller/       # 控制器
│   ├── dto/              # 数据传输对象
│   ├── param/            # 请求参数
│   ├── vo/               # 视图对象
│   └── config/           # 配置类
└── src/main/resources/
    ├── sql/              # SQL脚本
    └── application.yml   # 配置文件
```

### 代码规范

- Entity类使用`@Data`注解
- Controller使用`@RestController`和Swagger注解
- Service接口和实现分离
- 统一异常处理使用`CommonException`
- 日志使用Slf4j

### 扩展开发

如需添加新功能：

1. 创建Entity、Mapper、Service、Controller
2. 在FeishuApiService中添加API调用方法
3. 在FeishuApiServiceImpl中实现API调用
4. 编写单元测试

## 常见问题

### Q: 如何获取飞书应用的App ID和App Secret？

A: 登录[飞书开放平台](https://open.feishu.cn/)，创建应用后在"凭证与基础信息"页面获取。

### Q: 如何获取多维表格的app_token？

A: 在飞书多维表格的URL中可以看到，格式如：`https://xxx.feishu.cn/base/{app_token}/...`

### Q: 访问令牌会自动刷新吗？

A: 是的，系统会自动缓存访问令牌，并在过期前5分钟自动刷新。

## 后续计划

- [ ] 完善记录管理的CRUD接口
- [ ] 实现Webhook事件处理
- [ ] 添加字段映射功能
- [ ] 实现定时同步任务
- [ ] 添加同步性能监控
- [ ] 完善单元测试覆盖率

## 参考文档

- [飞书开放平台 - 多维表格API](https://open.feishu.cn/document/server-docs/docs/bitable-v1/bitable-overview)
- [飞书开放平台 - 获取数据表列表](https://open.feishu.cn/document/server-docs/docs/bitable-v1/app/tables/list)
- [飞书开放平台 - 获取字段列表](https://open.feishu.cn/document/server-docs/docs/bitable-v1/app/field/list)

## 许可证

Apache License 2.0

## 联系方式

- 项目地址: https://github.com/livepulse/livepulse-connectorx
- 问题反馈: https://github.com/livepulse/livepulse-connectorx/issues
- 邮箱: support@livepulse.com
