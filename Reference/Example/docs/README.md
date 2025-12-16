# ⭐ 數據收集 API 詳細文檔

## 🔸 API 端點詳解

### POST /api/v1/imu

接收並保存 IMU 數據

**請求格式:**
```json
{
  "timestamp": 1692951123456,
  "interval": 0.01,
  "deltaAngles": [0.001, -0.002, 0.0005],
  "avgAngularVelocity": [0.01, 0.02, -0.01],
  "avgAccelVelocity": [0.0, -0.2, 9.8],
  "sampleCount": 10
}
```

**參數說明:**
- `timestamp`: 時間戳 (毫秒)
- `interval`: 資料間隔 (秒)
- `deltaAngles`: 旋轉角度差 [x, y, z]
- `avgAngularVelocity`: 平均角速度 [x, y, z]
- `avgAccelVelocity`: 平均加速度 [x, y, z]
- `sampleCount`: 樣本數量

**成功回應:**
```json
{
  "status": "success",
  "message": "IMU data saved successfully",
  "data_id": 123
}
```

**錯誤回應:**
```json
{
  "status": "error",
  "message": "Validation error: Invalid timestamp format"
}
```

### POST /api/v1/click

接收並保存點擊數據

**請求格式:**
```json
{
  "x": 150.5,
  "y": 320.0,
  "timestamp": 1692951123456,
  "hasRapidClicks": false,
  "hasIntegerCoordinates": true
}
```

**參數說明:**
- `x`: 點擊座標 X
- `y`: 點擊座標 Y
- `timestamp`: 時間戳 (毫秒)
- `hasRapidClicks`: 是否有快速點擊
- `hasIntegerCoordinates`: 座標是否為整數

**成功回應:**
```json
{
  "status": "success",
  "message": "Click data saved successfully",
  "data_id": 456
}
```

### GET /api/v1/health

健康檢查端點

**回應:**
```json
{
  "status": "healthy",
  "message": "Data collector API is running",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### GET /

根端點，提供 API 信息

**回應:**
```json
{
  "message": "Data Collector API",
  "version": "1.0.0",
  "endpoints": {
    "imu": "/api/v1/imu",
    "click": "/api/v1/click",
    "health": "/api/v1/health"
  },
  "documentation": "/docs"
}
```

## 🔸 資料庫結構詳解

### IMU 資料表 (imu_data)

| 欄位 | 型態 | 說明 | 約束 |
|------|------|------|------|
| id | SERIAL | 主鍵 | PRIMARY KEY |
| timestamp | BIGINT | 時間戳 (毫秒) | NOT NULL |
| interval | FLOAT | 資料間隔 (秒) | NOT NULL |
| delta_angles_x | FLOAT | X軸旋轉角度差 | NOT NULL |
| delta_angles_y | FLOAT | Y軸旋轉角度差 | NOT NULL |
| delta_angles_z | FLOAT | Z軸旋轉角度差 | NOT NULL |
| avg_angular_velocity_x | FLOAT | X軸平均角速度 | NOT NULL |
| avg_angular_velocity_y | FLOAT | Y軸平均角速度 | NOT NULL |
| avg_angular_velocity_z | FLOAT | Z軸平均角速度 | NOT NULL |
| avg_accel_velocity_x | FLOAT | X軸平均加速度 | NOT NULL |
| avg_accel_velocity_y | FLOAT | Y軸平均加速度 | NOT NULL |
| avg_accel_velocity_z | FLOAT | Z軸平均加速度 | NOT NULL |
| sample_count | INTEGER | 樣本數 | NOT NULL |
| created_at | TIMESTAMP | 創建時間 | DEFAULT NOW() |

### 點擊資料表 (click_data)

| 欄位 | 型態 | 說明 | 約束 |
|------|------|------|------|
| id | SERIAL | 主鍵 | PRIMARY KEY |
| x | FLOAT | 點擊座標 X | NOT NULL |
| y | FLOAT | 點擊座標 Y | NOT NULL |
| timestamp | BIGINT | 時間戳 (毫秒) | NOT NULL |
| has_rapid_clicks | BOOLEAN | 是否有快速點擊 | NOT NULL |
| has_integer_coordinates | BOOLEAN | 座標是否為整數 | NOT NULL |
| created_at | TIMESTAMP | 創建時間 | DEFAULT NOW() |

## 🔸 系統架構詳解

### Clean Architecture 架構

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   C++ 模擬器    │───▶│   Flask API     │───▶│   SQLAlchemy    │───▶│   PostgreSQL    │
│                │    │                │    │                │    │                │
│ HTTP POST      │    │ 路由 → 控制器   │    │ ORM 映射       │    │ 資料庫表       │
│ JSON 數據      │    │ → 用例 → 倉儲   │    │ → SQL 執行     │    │ 持久化存儲     │
└─────────────────┘    └─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 數據流詳解

1. **HTTP 請求接收**
   - Flask 路由接收 HTTP POST 請求
   - 解析 JSON 格式的請求體
   - 驗證請求格式和參數

2. **控制器處理**
   - 調用相應的業務用例
   - 處理請求參數轉換
   - 錯誤處理和回應格式化

3. **業務邏輯執行**
   - 創建領域實體對象
   - 執行業務規則驗證
   - 調用倉儲介面保存數據

4. **數據持久化**
   - SQLAlchemy ORM 映射
   - 執行 SQL 語句
   - 事務管理和錯誤回滾

## 🔸 測試方法詳解

### 1. 使用 curl 測試

#### 健康檢查
```bash
curl -X GET http://localhost:5000/api/v1/health
```

#### IMU 數據測試
```bash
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

#### 點擊數據測試
```bash
curl -X POST http://localhost:5000/api/v1/click \
  -H "Content-Type: application/json" \
  -d '{
    "x": 150.5,
    "y": 320.0,
    "timestamp": 1692951123456,
    "hasRapidClicks": false,
    "hasIntegerCoordinates": true
  }'
```

### 2. 使用 Python 腳本測試

#### 批量測試腳本
```bash
# 安裝依賴
pip install requests

# 綜合測試
python scripts/bulk_test.py

# 只測試 IMU 數據
python scripts/bulk_test.py --mode imu --count 10

# 只測試點擊數據
python scripts/bulk_test.py --mode click --count 10
```

#### 自定義測試腳本
```python
import requests
import json

def test_imu_data():
    url = "http://localhost:5000/api/v1/imu"
    data = {
        "timestamp": 1692951123456,
        "interval": 0.01,
        "deltaAngles": [0.001, -0.002, 0.0005],
        "avgAngularVelocity": [0.01, 0.02, -0.01],
        "avgAccelVelocity": [0.0, -0.2, 9.8],
        "sampleCount": 10
    }
    
    response = requests.post(url, json=data)
    print(f"Status: {response.status_code}")
    print(f"Response: {response.json()}")

if __name__ == "__main__":
    test_imu_data()
```

### 3. 使用 Postman 測試

1. **導入集合文件**
   - 下載 `postman_collection.json`
   - 在 Postman 中導入集合

2. **設置環境變數**
   - 創建環境：`Development`
   - 設置變數：`base_url` = `http://localhost:5000`

3. **運行測試**
   - 選擇環境
   - 運行整個集合或單個請求

## 🔸 數據驗證詳解

### 連接 PostgreSQL

```bash
# 使用 Docker 連接
docker exec -it taoli_postgres psql -U user -d taoli_data

# 或使用 psql 客戶端
psql -h localhost -p 5444 -U user -d taoli_data
```

### 查詢數據

#### 查看最新數據
```sql
-- 查看最新 5 條 IMU 數據
SELECT 
    id, 
    timestamp, 
    interval, 
    delta_angles_x, 
    delta_angles_y, 
    delta_angles_z,
    created_at
FROM imu_data 
ORDER BY created_at DESC 
LIMIT 5;

-- 查看最新 5 條點擊數據
SELECT 
    id, 
    x, 
    y, 
    timestamp, 
    has_rapid_clicks, 
    has_integer_coordinates,
    created_at
FROM click_data 
ORDER BY created_at DESC 
LIMIT 5;
```

#### 統計數據
```sql
-- 統計 IMU 數據總量
SELECT COUNT(*) as imu_count FROM imu_data;

-- 統計點擊數據總量
SELECT COUNT(*) as click_count FROM click_data;

-- 按日期統計
SELECT 
    DATE(created_at) as date,
    COUNT(*) as count
FROM imu_data 
GROUP BY DATE(created_at)
ORDER BY date DESC;
```

#### 數據分析
```sql
-- 分析 IMU 數據範圍
SELECT 
    MIN(timestamp) as min_timestamp,
    MAX(timestamp) as max_timestamp,
    AVG(interval) as avg_interval,
    AVG(sample_count) as avg_sample_count
FROM imu_data;

-- 分析點擊座標分佈
SELECT 
    MIN(x) as min_x, MAX(x) as max_x,
    MIN(y) as min_y, MAX(y) as max_y,
    COUNT(*) as total_clicks
FROM click_data;
```

## 🔸 配置詳解

### 環境變數配置

| 變數名 | 預設值 | 說明 | 範例 |
|--------|--------|------|------|
| `DATABASE_URL` | `postgresql://user:password@localhost:5444/taoli_data` | PostgreSQL 連接字串 | `postgresql://user:pass@host:port/db` |
| `FLASK_DEBUG` | `False` | 除錯模式 | `True` / `False` |
| `FLASK_HOST` | `0.0.0.0` | Flask 主機地址 | `127.0.0.1` |
| `FLASK_PORT` | `5000` | Flask 端口 | `8080` |
| `SECRET_KEY` | `dev-secret-key` | Flask 密鑰 | 隨機字串 |
| `LOG_LEVEL` | `INFO` | 日誌級別 | `DEBUG` / `INFO` / `WARNING` / `ERROR` |

### 資料庫配置

```python
# config.py
DATABASE_CONFIG = {
    'pool_size': 10,
    'max_overflow': 20,
    'pool_timeout': 30,
    'pool_recycle': 3600,
    'echo': False  # 設置為 True 可查看 SQL 語句
}
```

## 🔸 故障排除詳解

### 常見錯誤及解決方案

#### 1. 連接被拒絕 (Connection Refused)
```bash
# 檢查服務狀態
docker compose ps

# 檢查端口佔用
netstat -an | findstr 5000

# 重新啟動服務
docker compose restart
```

#### 2. 資料庫連接錯誤
```bash
# 檢查 PostgreSQL 容器
docker logs taoli_postgres

# 檢查資料庫連接
docker exec -it taoli_postgres psql -U user -d taoli_data -c "SELECT 1;"

# 重新初始化資料庫
docker compose down
docker compose up -d postgres
```

#### 3. 依賴缺失
```bash
# 安裝依賴
pip install -r requirements.txt

# 檢查 Python 版本
python --version

# 創建虛擬環境
python -m venv venv
source venv/bin/activate  # Linux/Mac
venv\Scripts\activate     # Windows
```

#### 4. 權限錯誤
```bash
# 檢查文件權限
ls -la

# 修改權限
chmod +x scripts/*.py
```

### 日誌分析

#### 應用日誌
```bash
# 查看實時日誌
tail -f logs/app.log

# 查看錯誤日誌
grep "ERROR" logs/app.log

# 查看特定時間的日誌
grep "2024-01-15" logs/app.log
```

#### 資料庫日誌
```bash
# 查看 PostgreSQL 日誌
docker logs taoli_postgres

# 查看慢查詢
docker exec -it taoli_postgres psql -U user -d taoli_data -c "
SELECT query, mean_time, calls 
FROM pg_stat_statements 
ORDER BY mean_time DESC 
LIMIT 10;
"
```

## 🔸 部署詳解

### 開發環境部署

```bash
# 1. 啟動資料庫
docker compose up -d postgres

# 2. 安裝依賴
pip install -r requirements.txt

# 3. 運行應用
python -m data_collector.main

# 4. 驗證部署
curl http://localhost:5000/api/v1/health
```

### 生產環境部署

#### 使用 Gunicorn
```bash
# 1. 安裝 Gunicorn
pip install gunicorn

# 2. 設置環境變數
export DATABASE_URL="postgresql://user:password@localhost:5432/taoli_data"
export FLASK_ENV="production"

# 3. 啟動服務
gunicorn -w 4 -b 0.0.0.0:5000 --timeout 120 data_collector.main:app

# 4. 後台運行
nohup gunicorn -w 4 -b 0.0.0.0:5000 data_collector.main:app > app.log 2>&1 &
```

#### 使用 Docker
```bash
# 1. 構建映像
docker build -t data-collector .

# 2. 運行容器
docker run -d \
  --name data-collector \
  -p 5000:5000 \
  -e DATABASE_URL="postgresql://user:password@host:5432/taoli_data" \
  data-collector

# 3. 查看日誌
docker logs data-collector
```

#### 使用 Docker Compose
```yaml
# docker-compose.prod.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "5000:5000"
    environment:
      - DATABASE_URL=postgresql://user:password@postgres:5432/taoli_data
      - FLASK_ENV=production
    depends_on:
      - postgres
    restart: unless-stopped

  postgres:
    image: postgres:15
    environment:
      - POSTGRES_DB=taoli_data
      - POSTGRES_USER=user
      - POSTGRES_PASSWORD=password
    volumes:
      - postgres_data:/var/lib/postgresql/data
    restart: unless-stopped

volumes:
  postgres_data:
```