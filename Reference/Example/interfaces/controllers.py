"""
API 控制器
處理 HTTP 請求和回應，遵循單一職責原則
"""
from flask import request, jsonify
from typing import Dict, Any
import json

from ..application.use_cases import SaveIMUDataUseCase, SaveClickDataUseCase
from ..domain.repositories import IMUDataRepository, ClickDataRepository
from .error_handlers import ErrorHandler


class IMUDataController:
    """IMU 數據控制器"""
    
    def __init__(self, repository: IMUDataRepository):
        self.use_case = SaveIMUDataUseCase(repository)
    
    def save_imu_data(self) -> tuple[Dict[str, Any], int]:
        """保存 IMU 數據的 API 端點"""
        try:
            # 使用 force=True 來處理無效 JSON
            data = request.get_json(force=True, silent=True)
            if not data:
                return ErrorHandler.handle_validation_error(ValueError("Invalid JSON format"))
            
            # 驗證必要欄位
            required_fields = ["timestamp", "interval", "deltaAngles", "avgAngularVelocity", "avgAccelVelocity", "sampleCount"]
            missing_fields = [field for field in required_fields if field not in data]
            if missing_fields:
                return ErrorHandler.handle_validation_error(
                    ValueError(f"Missing required fields: {', '.join(missing_fields)}")
                )
            
            result = self.use_case.execute(data)
            
            if result["status"] == "success":
                return result, 201
            else:
                return result, 400
                
        except ValueError as e:
            return ErrorHandler.handle_validation_error(e)
        except Exception as e:
            return ErrorHandler.handle_general_error(e)


class ClickDataController:
    """點擊數據控制器"""
    
    def __init__(self, repository: ClickDataRepository):
        self.use_case = SaveClickDataUseCase(repository)
    
    def save_click_data(self) -> tuple[Dict[str, Any], int]:
        """保存點擊數據的 API 端點"""
        try:
            # 使用 force=True 來處理無效 JSON
            data = request.get_json(force=True, silent=True)
            if not data:
                return ErrorHandler.handle_validation_error(ValueError("Invalid JSON format"))
            
            # 驗證必要欄位
            required_fields = ["x", "y", "timestamp", "hasRapidClicks", "hasIntegerCoordinates"]
            missing_fields = [field for field in required_fields if field not in data]
            if missing_fields:
                return ErrorHandler.handle_validation_error(
                    ValueError(f"Missing required fields: {', '.join(missing_fields)}")
                )
            
            result = self.use_case.execute(data)
            
            if result["status"] == "success":
                return result, 201
            else:
                return result, 400
                
        except ValueError as e:
            return ErrorHandler.handle_validation_error(e)
        except Exception as e:
            return ErrorHandler.handle_general_error(e) 