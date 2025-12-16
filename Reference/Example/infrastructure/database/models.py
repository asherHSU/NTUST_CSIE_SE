"""
資料庫模型
SQLAlchemy ORM 映射，實現資料庫表結構
"""
from datetime import datetime, timezone
from sqlalchemy import Column, Integer, Float, Boolean, BigInteger, DateTime, Text
from sqlalchemy.orm import declarative_base

Base = declarative_base()


class IMUDataModel(Base):
    """IMU 數據資料庫模型"""
    __tablename__ = "imu_data"
    
    id = Column(Integer, primary_key=True, autoincrement=True)
    timestamp = Column(BigInteger, nullable=False, index=True)
    interval = Column(Float, nullable=False)
    delta_angles_x = Column(Float, nullable=False)
    delta_angles_y = Column(Float, nullable=False)
    delta_angles_z = Column(Float, nullable=False)
    avg_angular_velocity_x = Column(Float, nullable=False)
    avg_angular_velocity_y = Column(Float, nullable=False)
    avg_angular_velocity_z = Column(Float, nullable=False)
    avg_accel_velocity_x = Column(Float, nullable=False)
    avg_accel_velocity_y = Column(Float, nullable=False)
    avg_accel_velocity_z = Column(Float, nullable=False)
    sample_count = Column(Integer, nullable=False)
    created_at = Column(DateTime, default=lambda: datetime.now(timezone.utc), nullable=False)


class ClickDataModel(Base):
    """點擊數據資料庫模型"""
    __tablename__ = "click_data"
    
    id = Column(Integer, primary_key=True, autoincrement=True)
    x = Column(Float, nullable=False)
    y = Column(Float, nullable=False)
    timestamp = Column(BigInteger, nullable=False, index=True)
    has_rapid_clicks = Column(Boolean, nullable=False)
    has_integer_coordinates = Column(Boolean, nullable=False)
    created_at = Column(DateTime, default=lambda: datetime.now(timezone.utc), nullable=False) 