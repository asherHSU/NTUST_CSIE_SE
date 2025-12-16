"""
資料庫倉儲實現
實現領域倉儲介面，提供 PostgreSQL 資料庫操作
"""
from typing import List, Optional
from sqlalchemy.orm import Session
from sqlalchemy import and_

from ...domain.entities import IMUData, ClickData
from ...domain.repositories import IMUDataRepository, ClickDataRepository
from .models import IMUDataModel, ClickDataModel
from .connection import db_connection


class SQLAlchemyIMUDataRepository(IMUDataRepository):
    """SQLAlchemy IMU 數據倉儲實現"""
    
    def save(self, imu_data: IMUData) -> IMUData:
        """保存 IMU 數據"""
        session = db_connection.get_session_for_save()
        try:
            model = IMUDataModel(
                timestamp=imu_data.timestamp,
                interval=imu_data.interval,
                delta_angles_x=imu_data.delta_angles[0],
                delta_angles_y=imu_data.delta_angles[1],
                delta_angles_z=imu_data.delta_angles[2],
                avg_angular_velocity_x=imu_data.avg_angular_velocity[0],
                avg_angular_velocity_y=imu_data.avg_angular_velocity[1],
                avg_angular_velocity_z=imu_data.avg_angular_velocity[2],
                avg_accel_velocity_x=imu_data.avg_accel_velocity[0],
                avg_accel_velocity_y=imu_data.avg_accel_velocity[1],
                avg_accel_velocity_z=imu_data.avg_accel_velocity[2],
                sample_count=imu_data.sample_count
            )
            
            session.add(model)
            session.flush()  # 先 flush 獲取 ID
            session.commit()
            session.refresh(model)  # 刷新以獲取所有值
            
            # 現在可以安全地訪問 model 屬性
            return IMUData(
                id=model.id,  # type: ignore
                timestamp=model.timestamp,  # type: ignore
                interval=model.interval,  # type: ignore
                delta_angles=[model.delta_angles_x, model.delta_angles_y, model.delta_angles_z],  # type: ignore
                avg_angular_velocity=[model.avg_angular_velocity_x, model.avg_angular_velocity_y, model.avg_angular_velocity_z],  # type: ignore
                avg_accel_velocity=[model.avg_accel_velocity_x, model.avg_accel_velocity_y, model.avg_accel_velocity_z],  # type: ignore
                sample_count=model.sample_count,  # type: ignore
                created_at=model.created_at  # type: ignore
            )
        except Exception:
            session.rollback()
            raise
        finally:
            session.close()
    
    def find_by_id(self, data_id: int) -> Optional[IMUData]:
        """根據 ID 查找 IMU 數據"""
        with db_connection.get_session() as session:
            model = session.query(IMUDataModel).filter(IMUDataModel.id == data_id).first()
            if not model:
                return None
            
            return IMUData(
                id=model.id,  # type: ignore
                timestamp=model.timestamp,  # type: ignore
                interval=model.interval,  # type: ignore
                delta_angles=[model.delta_angles_x, model.delta_angles_y, model.delta_angles_z],  # type: ignore
                avg_angular_velocity=[model.avg_angular_velocity_x, model.avg_angular_velocity_y, model.avg_angular_velocity_z],  # type: ignore
                avg_accel_velocity=[model.avg_accel_velocity_x, model.avg_accel_velocity_y, model.avg_accel_velocity_z],  # type: ignore
                sample_count=model.sample_count,  # type: ignore
                created_at=model.created_at  # type: ignore
            )
    
    def find_by_timestamp_range(self, start: int, end: int) -> List[IMUData]:
        """根據時間戳範圍查找 IMU 數據"""
        with db_connection.get_session() as session:
            models = session.query(IMUDataModel).filter(
                and_(IMUDataModel.timestamp >= start, IMUDataModel.timestamp <= end)
            ).all()
            
            return [
                IMUData(
                    id=model.id,  # type: ignore
                    timestamp=model.timestamp,  # type: ignore
                    interval=model.interval,  # type: ignore
                    delta_angles=[model.delta_angles_x, model.delta_angles_y, model.delta_angles_z],  # type: ignore
                    avg_angular_velocity=[model.avg_angular_velocity_x, model.avg_angular_velocity_y, model.avg_angular_velocity_z],  # type: ignore
                    avg_accel_velocity=[model.avg_accel_velocity_x, model.avg_accel_velocity_y, model.avg_accel_velocity_z],  # type: ignore
                    sample_count=model.sample_count,  # type: ignore
                    created_at=model.created_at  # type: ignore
                )
                for model in models
            ]


class SQLAlchemyClickDataRepository(ClickDataRepository):
    """SQLAlchemy 點擊數據倉儲實現"""
    
    def save(self, click_data: ClickData) -> ClickData:
        """保存點擊數據"""
        session = db_connection.get_session_for_save()
        try:
            model = ClickDataModel(
                x=click_data.x,
                y=click_data.y,
                timestamp=click_data.timestamp,
                has_rapid_clicks=click_data.has_rapid_clicks,
                has_integer_coordinates=click_data.has_integer_coordinates
            )
            
            session.add(model)
            session.flush()  # 先 flush 獲取 ID
            session.commit()
            session.refresh(model)  # 刷新以獲取所有值
            
            return ClickData(
                id=model.id,  # type: ignore
                x=model.x,  # type: ignore
                y=model.y,  # type: ignore
                timestamp=model.timestamp,  # type: ignore
                has_rapid_clicks=model.has_rapid_clicks,  # type: ignore
                has_integer_coordinates=model.has_integer_coordinates,  # type: ignore
                created_at=model.created_at  # type: ignore
            )
        except Exception:
            session.rollback()
            raise
        finally:
            session.close()
    
    def find_by_id(self, data_id: int) -> Optional[ClickData]:
        """根據 ID 查找點擊數據"""
        with db_connection.get_session() as session:
            model = session.query(ClickDataModel).filter(ClickDataModel.id == data_id).first()
            if not model:
                return None
            
            return ClickData(
                id=model.id,
                x=model.x,
                y=model.y,
                timestamp=model.timestamp,
                has_rapid_clicks=model.has_rapid_clicks,
                has_integer_coordinates=model.has_integer_coordinates,
                created_at=model.created_at
            )
    
    def find_by_timestamp_range(self, start: int, end: int) -> List[ClickData]:
        """根據時間戳範圍查找點擊數據"""
        with db_connection.get_session() as session:
            models = session.query(ClickDataModel).filter(
                and_(ClickDataModel.timestamp >= start, ClickDataModel.timestamp <= end)
            ).all()
            
            return [
                ClickData(
                    id=model.id,
                    x=model.x,
                    y=model.y,
                    timestamp=model.timestamp,
                    has_rapid_clicks=model.has_rapid_clicks,
                    has_integer_coordinates=model.has_integer_coordinates,
                    created_at=model.created_at
                )
                for model in models
            ] 