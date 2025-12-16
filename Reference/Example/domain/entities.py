"""
領域實體模組
定義 IMU 和點擊數據的領域模型
遵循單一職責原則，每個實體只負責自己的業務邏輯
"""
from dataclasses import dataclass
from typing import List, Optional
from datetime import datetime


@dataclass
class IMUData:
    """IMU 數據實體"""
    timestamp: int
    interval: float
    delta_angles: List[float]  # [x, y, z]
    avg_angular_velocity: List[float]  # [x, y, z]
    avg_accel_velocity: List[float]  # [x, y, z]
    sample_count: int
    id: Optional[int] = None
    created_at: Optional[datetime] = None
    
    def __post_init__(self):
        """驗證數據完整性"""
        if len(self.delta_angles) != 3:
            raise ValueError("delta_angles must have exactly 3 elements")
        if len(self.avg_angular_velocity) != 3:
            raise ValueError("avg_angular_velocity must have exactly 3 elements")
        if len(self.avg_accel_velocity) != 3:
            raise ValueError("avg_accel_velocity must have exactly 3 elements")
        if self.sample_count <= 0:
            raise ValueError("sample_count must be positive")
        if self.interval <= 0:
            raise ValueError("interval must be positive")


@dataclass
class ClickData:
    """點擊數據實體"""
    x: float
    y: float
    timestamp: int
    has_rapid_clicks: bool
    has_integer_coordinates: bool
    id: Optional[int] = None
    created_at: Optional[datetime] = None
    
    def __post_init__(self):
        """驗證數據完整性"""
        if self.x < 0:
            raise ValueError("x coordinate cannot be negative")
        if self.y < 0:
            raise ValueError("y coordinate cannot be negative") 