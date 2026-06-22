# 智慧渔业管理系统 (ZHYX)

> 面向水产养殖企业的智慧渔业管理平台，以宁德三沙湾大黄鱼养殖为业务场景

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2 + MyBatis-Plus + MySQL 8.0 + JDK 17 |
| 前端 | Vue 3 + Element Plus + ECharts + Vite + TypeScript |
| 部署 | Nginx 反向代理 + 云服务器 |

## 功能模块

- **数据大屏** — 全场运营数据可视化（ECharts 折线图、柱状图、饼图）
- **实时监控** — 网箱设备状态、水质数据展示、增氧机远程控制
- **投喂推荐** — 基于水温的规则化投喂算法，记录推荐量与实际量偏差
- **单鱼溯源** — 批次管理、单鱼档案、出栏登记、二维码溯源
- **消费者溯源** — 公开页面，扫码查看全生命周期追溯信息
- **财务管理** — 成本/收入分类记录、利润分析、图表统计
- **用户管理** — 管理员/场长/养殖员三种角色，权限粒度到设备级
- **视频监控** — 多路摄像头网格布局模拟界面
- **天气信息** — 养殖区域天气展示与养殖建议

## 系统架构

```
浏览器 (Vue 3 + Element Plus)
    ↓ /api 代理
Spring Boot 后端 (Controller → Service → Mapper)
    ↓
MySQL (zhyx_db, 7 张核心表)
```

## 数据库设计

7 张核心数据表：

| 表名 | 说明 |
|------|------|
| user | 用户信息（三种角色） |
| fish_box | 网箱设备 |
| water_quality | 水质监测数据 |
| fish_archive | 单鱼档案（全生命周期） |
| feed_record | 投喂记录 |
| cost_record | 成本记录 |
| revenue_record | 收入记录 |

## 快速启动

### 后端

```bash
cd backend
# 创建数据库并导入
mysql -u root -p < init.sql
mysql -u root -p < init_data.sql
mysql -u root -p < finance_init.sql

# 启动
mvn spring-boot:run
```

### 前端

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`，默认管理员账号：`admin / 123456`

## 项目截图

### 数据大盘
![数据大盘](screenshots/数据大盘.jpeg)

### 实时监控
![实时监控](screenshots/监控大屏.png)

### AI 智能投喂
![AI智能投喂](screenshots/AI智能投喂.jpeg)

### 财务成本管理
![财务成本管理](screenshots/财务成本管理.jpeg)

### 单鱼溯源
![单鱼溯源](screenshots/单鱼溯源.jpeg)

## 个人项目 / 独立开发
