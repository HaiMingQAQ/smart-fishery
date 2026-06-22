# 智慧渔业系统 API 接口文档

## 1. 认证模块 (Auth)

### 登录

- **URL**: `/api/auth/login`
- **Method**: `POST`
- **Body**:

```json
{
  "account": "admin",
  "password": "password",
  "role": "管理员"
}
```

- **Success Response**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "user": { ... },
    "token": "..."
  }
}
```

## 2. 实时监控模块 (Monitor)

### 获取网箱列表及其最新水质

- **URL**: `/api/monitor/boxes`
- **Method**: `GET`
- **Success Response**:

```json
{
  "code": 200,
  "data": [
    {
      "box": { "boxId": "box001", "boxName": "网箱001", ... },
      "latestWaterQuality": { "oxygen": 5.5, "temp": 24.5, ... }
    }
  ]
}
```

### 远程控制增氧机

- **URL**: `/api/monitor/control/oxygen`
- **Method**: `POST`
- **Body**:

```json
{
  "boxId": "box001",
  "action": "open"
}
```

## 3. 单鱼溯源模块 (Trace)

### 创建养殖批次

- **URL**: `/api/trace/batch/create`
- **Method**: `POST`
- **Body**:

```json
{
  "batchId": "BATCH20260420",
  "boxId": "box001",
  "count": 100,
  "size": "10cm"
}
```

### 获取鱼列表 (支持筛选)

- **URL**: `/api/trace/list`
- **Method**: `GET`
- **Params**: `batchId`, `fishId`

### 获取单鱼详情

- **URL**: `/api/trace/fish/{fishId}`
- **Method**: `GET`

### 出栏登记

- **URL**: `/api/trace/out`
- **Method**: `POST`
- **Body**:

```json
{
  "fishId": "BATCH20260420-001"
}
```

## 4. 投喂模块 (Feed)

### 记录投喂信息

- **URL**: `/api/feed/record`
- **Method**: `POST`
- **Body**:

```json
{
  "boxId": "box001",
  "feedNum": 25.5
}
```

### 获取投喂记录列表

- **URL**: `/api/feed/list/{boxId}`
- **Method**: `GET`
