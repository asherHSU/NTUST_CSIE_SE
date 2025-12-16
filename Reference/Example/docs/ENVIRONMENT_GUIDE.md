# 🔸 環境配置指南

本指南詳細說明如何區分和管理測試、開發和生產環境的 PostgreSQL 配置。

## 🟩 環境類型

### 1. 開發環境 (Development)
- **用途**: 日常開發和調試
- **資料庫**: `taoli_data` (端口 5444)
- **特點**: 
  - 啟用除錯模式
  - SQL 語句回顯
  - 寬鬆的連接池配置

### 2. 測試環境 (Test)
- **用途**: 單元測試和整合測試
- **資料庫**: `taoli_test` (端口 5445)
- **特點**:
  - 獨立的測試資料庫
  - 啟用 SQL 回顯
  - 較小的連接池配置

### 3. 生產環境 (Production)
- **用途**: 正式部署
- **資料庫**: 生產資料庫 (由環境變數指定)
- **特點**:
  - 關閉除錯模式
  - 關閉 SQL 回顯
  - 優化的連接池配置

## 🟩 環境變數配置

### 開發環境 (.env)
```bash
# 環境配置
FLASK_ENV=development

# 開發環境資料庫
DATABASE_URL=postgresql://user:password@localhost:5444/taoli_data

# Flask 配置
FLASK_DEBUG=True
FLASK_HOST=0.0.0.0
FLASK_PORT=8080
SECRET_KEY=dev-secret-key

# 日誌配置
LOG_LEVEL=INFO
```

### 測試環境 (.env.test)
```bash
# 環境配置
FLASK_ENV=test

# 測試環境資料庫
TEST_DATABASE_URL=postgresql://user:password@localhost:5445/taoli_test

# Flask 配置
FLASK_DEBUG=True
FLASK_HOST=127.0.0.1
FLASK_PORT=5001
SECRET_KEY=test-secret-key

# 日誌配置
LOG_LEVEL=DEBUG
```

### 生產環境 (.env.production)
```bash
# 環境配置
FLASK_ENV=production

# 生產環境資料庫 (必須設置)
DATABASE_URL=postgresql://user:password@production-host:5432/taoli_prod

# Flask 配置
FLASK_DEBUG=False
FLASK_HOST=0.0.0.0
FLASK_PORT=5000
SECRET_KEY=your-production-secret-key

# 日誌配置
LOG_LEVEL=WARNING
```

## 🟩 資料庫配置差異

| 配置項 | 開發環境 | 測試環境 | 生產環境 |
|--------|----------|----------|----------|
| 資料庫名稱 | `taoli_data` | `taoli_test` | 自定義 |
| 端口 | 5444 | 5445 | 5432 |
| SQL 回顯 | 可選 | 啟用 | 關閉 |
| 連接池大小 | 10 | 5 | 20 |
| 最大溢出 | 20 | 10 | 30 |
| 除錯模式 | 啟用 | 啟用 | 關閉 |

## 🟩 運行方式

### 開發環境
```bash
# 啟動開發資料庫
cd data_collector
docker compose up -d

# 運行應用
python -m data_collector.main
```

### 測試環境
```bash
# 方法 1: 使用測試腳本
python scripts/run_tests.py

# 方法 2: 手動設置
export FLASK_ENV=test
docker-compose -f docker-compose.test.yml up -d
python -m pytest tests/ -v
```

### 生產環境
```bash
# 設置生產環境變數
export FLASK_ENV=production
export DATABASE_URL="your-production-database-url"
export SECRET_KEY="your-production-secret-key"

# 使用 Gunicorn 運行
gunicorn -w 4 -b 0.0.0.0:5000 data_collector.main:app
```

## 🟩 Docker Compose 配置

### 開發環境 (docker-compose.yml)
```yaml
services:
  postgres:
    image: postgres:15
    container_name: taoli_postgres
    environment:
      POSTGRES_DB: taoli_data
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
    ports:
      - "5444:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
```

### 測試環境 (docker-compose.test.yml)
```yaml
services:
  postgres_test:
    image: postgres:15
    container_name: taoli_postgres_test
    environment:
      POSTGRES_DB: taoli_test
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
    ports:
      - "5445:5432"
    volumes:
      - postgres_test_data:/var/lib/postgresql/data
```

## 🟩 配置驗證

### 檢查當前環境
```python
from data_collector.config import config_manager

config = config_manager.load_config()
print(f"當前環境: {config.environment.value}")
print(f"資料庫 URL: {config.database.url}")
print(f"Flask 端口: {config.flask.port}")
```

### API 健康檢查
```bash
# 開發環境
curl http://localhost:8080/

# 測試環境
curl http://localhost:5001/

# 生產環境
curl http://your-production-host:5000/
```

## 🟩 最佳實踐

### 1. 環境隔離
- 每個環境使用獨立的資料庫
- 使用不同的端口避免衝突
- 設置適當的環境變數

### 2. 安全性
- 生產環境必須設置強密碼
- 不要在程式碼中硬編碼敏感資訊
- 使用環境變數管理密鑰

### 3. 監控和日誌
- 生產環境使用適當的日誌級別
- 監控資料庫連接池狀態
- 設置健康檢查端點

### 4. 測試策略
- 單元測試使用記憶體資料庫或模擬
- 整合測試使用獨立的測試資料庫
- 定期清理測試資料

## 🟩 故障排除

### 常見問題

1. **端口衝突**
   ```bash
   # 檢查端口使用情況
   netstat -an | findstr 5444
   netstat -an | findstr 5445
   ```

2. **資料庫連接失敗**
   ```bash
   # 檢查容器狀態
   docker ps --filter name=taoli_postgres
   
   # 檢查容器日誌
   docker logs taoli_postgres
   ```

3. **環境變數未生效**
   ```bash
   # 檢查環境變數
   echo $FLASK_ENV
   echo $DATABASE_URL
   ```

4. **測試資料庫問題**
   ```bash
   # 重新創建測試資料庫
   docker-compose -f docker-compose.test.yml down -v
   docker-compose -f docker-compose.test.yml up -d
   ``` 