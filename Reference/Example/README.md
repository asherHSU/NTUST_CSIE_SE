# 數據收集 API 系統

## 📋 專案概述

本系統專門用於收集 C++ 手機模擬器的 IMU 和點擊數據，存入 PostgreSQL 資料庫，供後續模型訓練使用。採用 Clean Architecture 架構，嚴格遵循 SOLID 原則，確保代碼的可維護性、可測試性和可擴展性。

### 🛠️ Tech Stack
- **Backend**: Python Flask API
- **Database**: PostgreSQL (Docker)
- **ORM**: SQLAlchemy
- **Architecture**: Clean Architecture
- **Testing**: pytest
- **Data Source**: C++ phone simulator

### 🏗️ 系統架構

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   C++ 模擬器    │───▶│   Flask API     │───▶│   SQLAlchemy    │───▶│   PostgreSQL    │
│                │    │                │    │                │    │                │
│ HTTP POST      │    │ 路由 → 控制器   │    │ ORM 映射       │    │ 資料庫表       │
│ JSON 數據      │    │ → 用例 → 倉儲   │    │ → SQL 執行     │    │ 持久化存儲     │
└─────────────────┘    └─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🔸快速開始

### 1. 啟動 PostgreSQL 資料庫

```bash
cd data_collector
docker compose up -d postgres
```

### 2. 安裝依賴

```bash
pip install -r requirements.txt
```

### 3. 運行 API 服務

```bash
python -m data_collector.main
```

服務將在 `http://localhost:5000` 啟動

### 4. 快速測試

```bash
# 健康檢查
curl -X GET http://localhost:5000/api/v1/health

# 保存 IMU 數據
curl -X POST http://localhost:5000/api/v1/imu \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": 1692951123456,
    "interval": 0.01,
    "deltaAngles": [0.001, -0.002, 0.0005],
    "avgAngularVelocity": [0.01, 0.02, -0.01],
    "avgAccelVelocity": [0.0, -0.2, 9.8],
    "sampleCount": 10
  }'
```

## 🔸文檔指南

### 完整文檔
- **[詳細 API 文檔](./docs/README.md)** - 包含 API 端點、系統架構、測試方法、資料庫操作等完整指南

### 專題文檔
- **[專案結構](./docs/PROJECT_STRUCTURE.md)** - Clean Architecture 架構說明
- **[PostgreSQL 連接教學](./docs/postgresql連接教學.md)** - 資料庫連接和查詢指南

## 🔸專案結構

```
data_collector/
├── domain/                    # 領域層 (實體、值對象、倉儲介面)
├── application/              # 應用層 (用例、服務)
├── infrastructure/           # 基礎設施層 (資料庫、外部服務)
├── interfaces/               # 介面層 (API 控制器)
├── tests/                   # 測試
├── scripts/                 # 實用腳本
├── docs/                    # 文檔
├── main.py                  # 應用程式入口
├── config.py               # 配置管理
├── requirements.txt        # 依賴管理
├── docker-compose.yml      # Docker 配置
└── init.sql               # 資料庫初始化腳本
```

## 🔸API 端點概覽

| 端點 | 方法 | 說明 |
|------|------|------|
| `/api/v1/health` | GET | 健康檢查 |
| `/` | GET | 根端點 |
| `/api/v1/imu` | POST | 保存 IMU 數據 |
| `/api/v1/click` | POST | 保存點擊數據 |

詳細的 API 文檔請參考 [docs/README.md](./docs/README.md)

## 🔸測試

### 快速測試
```bash
# 運行所有測試
python -m pytest tests/

# 詳細輸出
python -m pytest tests/ -v
```

### 批量測試
```bash
# 安裝測試依賴
pip install requests

# 運行批量測試
python scripts/bulk_test.py
```

詳細的測試指南請參考 [API 測試指南](./docs/API_TESTING_GUIDE.md)

## 🔸配置

### 環境變數
| 變數名 | 預設值 | 說明 |
|--------|--------|------|
| `DATABASE_URL` | `postgresql://user:password@localhost:5444/taoli_data` | PostgreSQL 連接字串 |
| `FLASK_DEBUG` | `False` | 除錯模式 |
| `FLASK_HOST` | `0.0.0.0` | Flask 主機地址 |
| `FLASK_PORT` | `5000` | Flask 端口 |
| `SECRET_KEY` | `dev-secret-key` | Flask 密鑰 |
| `LOG_LEVEL` | `INFO` | 日誌級別 |

## 🔸部署

### 開發環境
```bash
# 啟動所有服務
docker compose up -d

# 運行應用
python -m data_collector.main
```

### 生產環境
```bash
# 使用 Gunicorn
pip install gunicorn
gunicorn -w 4 -b 0.0.0.0:5000 data_collector.main:app
```

## 🔸故障排除

### 常見問題

1. **連接被拒絕**
   ```bash
   docker compose ps
   netstat -an | findstr 5000
   ```

2. **資料庫連接錯誤**
   ```bash
   docker logs taoli_postgres
   docker compose restart postgres
   ```

3. **依賴缺失**
   ```bash
   pip install -r requirements.txt
   ```