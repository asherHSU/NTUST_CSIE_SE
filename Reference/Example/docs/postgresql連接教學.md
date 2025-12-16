# postgresql連接教學


## 進入 PostgreSQL 容器

假設你的容器名稱是 `taoli_postgres`，資料庫名稱是 `taoli_data`：

```bash
docker exec -it taoli_postgres psql -U user -d taoli_data
```

---

## 查看資料表

在 psql 提示符下輸入：

```sql
-- 查看所有資料表
\dt

-- 查看某個資料表結構
\d imu_data
\d click_data

-- 應該會出現以下表格，因為他已經根據`init.sql`建立資料表
          List of relations
 Schema |    Name    | Type  | Owner
--------+------------+-------+-------
 public | click_data | table | user
 public | imu_data   | table | user
```

---

## 查詢前 10 筆資料

```sql
-- IMU 數據表
SELECT * FROM imu_data LIMIT 10;

-- 點擊數據表
SELECT * FROM click_data LIMIT 10;
```

## 快速命令清單（總結）

```bash
# 1. 查看容器狀態
docker compose ps

# 2. 進入 PostgreSQL
docker exec -it taoli_postgres psql -U postgres -d taolidb

# 3. 查看資料表
\dt
\d imu_data
\d click_data

# 4. 查詢資料
SELECT * FROM imu_data LIMIT 10;
SELECT * FROM click_data LIMIT 10;

# 5. 執行初始化 SQL
# 可以直接在 psql 裡貼上你的 SQL 腳本
```
