"""
領域倉儲介面
定義數據存取的抽象契約，遵循依賴反轉原則
"""
from abc import ABC, abstractmethod
from typing import List, Optional
from .entities import IMUData, ClickData


class IMUDataRepository(ABC):
    """IMU 數據倉儲介面"""
    
    @abstractmethod
    def save(self, imu_data: IMUData) -> IMUData:
        """保存 IMU 數據"""
        pass
    
    @abstractmethod
    def find_by_id(self, data_id: int) -> Optional[IMUData]:
        """根據 ID 查找 IMU 數據"""
        pass
    
    @abstractmethod
    def find_by_timestamp_range(self, start: int, end: int) -> List[IMUData]:
        """根據時間戳範圍查找 IMU 數據"""
        pass


class ClickDataRepository(ABC):
    """點擊數據倉儲介面"""
    
    @abstractmethod
    def save(self, click_data: ClickData) -> ClickData:
        """保存點擊數據"""
        pass
    
    @abstractmethod
    def find_by_id(self, data_id: int) -> Optional[ClickData]:
        """根據 ID 查找點擊數據"""
        pass
    
    @abstractmethod
    def find_by_timestamp_range(self, start: int, end: int) -> List[ClickData]:
        """根據時間戳範圍查找點擊數據"""
        pass 