"""
依賴注入容器
管理應用程式的依賴關係，遵循依賴反轉原則
"""
from typing import Dict, Any
from ..domain.repositories import IMUDataRepository, ClickDataRepository
from ..infrastructure.database.repositories import SQLAlchemyIMUDataRepository, SQLAlchemyClickDataRepository
from ..application.use_cases import SaveIMUDataUseCase, SaveClickDataUseCase
from ..interfaces.controllers import IMUDataController, ClickDataController


class DependencyContainer:
    """依賴注入容器"""
    
    def __init__(self):
        self._repositories: Dict[str, Any] = {}
        self._use_cases: Dict[str, Any] = {}
        self._controllers: Dict[str, Any] = {}
    
    def get_imu_repository(self) -> IMUDataRepository:
        """獲取 IMU 數據倉儲"""
        if 'imu_repository' not in self._repositories:
            self._repositories['imu_repository'] = SQLAlchemyIMUDataRepository()
        return self._repositories['imu_repository']
    
    def get_click_repository(self) -> ClickDataRepository:
        """獲取點擊數據倉儲"""
        if 'click_repository' not in self._repositories:
            self._repositories['click_repository'] = SQLAlchemyClickDataRepository()
        return self._repositories['click_repository']
    
    def get_save_imu_use_case(self) -> SaveIMUDataUseCase:
        """獲取保存 IMU 數據用例"""
        if 'save_imu_use_case' not in self._use_cases:
            repository = self.get_imu_repository()
            self._use_cases['save_imu_use_case'] = SaveIMUDataUseCase(repository)
        return self._use_cases['save_imu_use_case']
    
    def get_save_click_use_case(self) -> SaveClickDataUseCase:
        """獲取保存點擊數據用例"""
        if 'save_click_use_case' not in self._use_cases:
            repository = self.get_click_repository()
            self._use_cases['save_click_use_case'] = SaveClickDataUseCase(repository)
        return self._use_cases['save_click_use_case']
    
    def get_imu_controller(self) -> IMUDataController:
        """獲取 IMU 數據控制器"""
        if 'imu_controller' not in self._controllers:
            repository = self.get_imu_repository()
            self._controllers['imu_controller'] = IMUDataController(repository)
        return self._controllers['imu_controller']
    
    def get_click_controller(self) -> ClickDataController:
        """獲取點擊數據控制器"""
        if 'click_controller' not in self._controllers:
            repository = self.get_click_repository()
            self._controllers['click_controller'] = ClickDataController(repository)
        return self._controllers['click_controller']


# 全局依賴容器實例
dependency_container = DependencyContainer() 