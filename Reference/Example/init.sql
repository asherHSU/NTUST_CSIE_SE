-- 資料庫初始化腳本
-- 創建資料庫和用戶權限

-- 創建資料庫（如果不存在）
-- 注意：PostgreSQL 容器會自動創建指定的資料庫

-- 創建 IMU 數據表
CREATE TABLE IF NOT EXISTS imu_data (
    id SERIAL PRIMARY KEY,
    timestamp BIGINT NOT NULL,
    interval FLOAT NOT NULL,
    delta_angles_x FLOAT NOT NULL,
    delta_angles_y FLOAT NOT NULL,
    delta_angles_z FLOAT NOT NULL,
    avg_angular_velocity_x FLOAT NOT NULL,
    avg_angular_velocity_y FLOAT NOT NULL,
    avg_angular_velocity_z FLOAT NOT NULL,
    avg_accel_velocity_x FLOAT NOT NULL,
    avg_accel_velocity_y FLOAT NOT NULL,
    avg_accel_velocity_z FLOAT NOT NULL,
    sample_count INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 創建點擊數據表
CREATE TABLE IF NOT EXISTS click_data (
    id SERIAL PRIMARY KEY,
    x FLOAT NOT NULL,
    y FLOAT NOT NULL,
    timestamp BIGINT NOT NULL,
    has_rapid_clicks BOOLEAN NOT NULL,
    has_integer_coordinates BOOLEAN NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 創建索引以提高查詢性能
CREATE INDEX IF NOT EXISTS idx_imu_data_timestamp ON imu_data(timestamp);
CREATE INDEX IF NOT EXISTS idx_click_data_timestamp ON click_data(timestamp);
CREATE INDEX IF NOT EXISTS idx_imu_data_created_at ON imu_data(created_at);
CREATE INDEX IF NOT EXISTS idx_click_data_created_at ON click_data(created_at);

-- 授予權限
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO user; 