"""
應用層用例
實現數據收集的業務邏輯，遵循單一職責原則
"""
from typing import Dict, Any
from ..domain.entities import IMUData, ClickData
from ..domain.repositories import IMUDataRepository, ClickDataRepository


class SaveIMUDataUseCase:
    """保存 IMU 數據用例"""
    
    def __init__(self, repository: IMUDataRepository):
        self.repository = repository
    
    def execute(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """執行保存 IMU 數據的業務邏輯"""
        try:
            # 創建領域實體
            imu_data = IMUData(
                timestamp=data["timestamp"],
                interval=data["interval"],
                delta_angles=data["deltaAngles"],
                avg_angular_velocity=data["avgAngularVelocity"],
                avg_accel_velocity=data["avgAccelVelocity"],
                sample_count=data["sampleCount"]
            )
            
            # 保存到倉儲
            saved_data = self.repository.save(imu_data)
            
            return {
                "status": "success",
                "message": "IMU data saved successfully",
                "data_id": saved_data.id
            }
        except ValueError as e:
            return {
                "status": "error",
                "message": f"Validation error: {str(e)}"
            }
        except Exception as e:
            return {
                "status": "error",
                "message": f"Failed to save IMU data: {str(e)}"
            }


class SaveClickDataUseCase:
    """保存點擊數據用例"""
    
    def __init__(self, repository: ClickDataRepository):
        self.repository = repository
    
    def execute(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """執行保存點擊數據的業務邏輯"""
        try:
            # 創建領域實體
            click_data = ClickData(
                x=data["x"],
                y=data["y"],
                timestamp=data["timestamp"],
                has_rapid_clicks=data["hasRapidClicks"],
                has_integer_coordinates=data["hasIntegerCoordinates"]
            )
            
            # 保存到倉儲
            saved_data = self.repository.save(click_data)
            
            return {
                "status": "success",
                "message": "Click data saved successfully",
                "data_id": saved_data.id
            }
        except ValueError as e:
            return {
                "status": "error",
                "message": f"Validation error: {str(e)}"
            }
        except Exception as e:
            return {
                "status": "error",
                "message": f"Failed to save click data: {str(e)}"
            } 