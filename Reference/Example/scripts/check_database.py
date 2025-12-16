#!/usr/bin/env python3
"""
資料庫檢查腳本
用於查看資料是否成功進入資料庫
"""
import os
import sys
from pathlib import Path
from datetime import datetime, timedelta

# 添加專案根目錄到路徑
project_root = Path(__file__).parent.parent.parent
sys.path.insert(0, str(project_root))

from data_collector.config import config_manager
from data_collector.infrastructure.database.connection import db_connection
from data_collector.infrastructure.database.models import IMUDataModel, ClickDataModel


def setup_environment():
    """設置環境"""
    print("🔸 設置環境...")
    
    # 載入配置
    config = config_manager.load_config()
    print(f"✅ 當前環境: {config.environment.value}")
    print(f"✅ 資料庫: {config.database.url}")
    
    # 初始化資料庫連接
    db_connection.initialize_from_config()
    print("✅ 資料庫連接已建立")


def check_imu_data():
    """檢查 IMU 資料"""
    print("\n🔸 檢查 IMU 資料...")
    
    with db_connection.get_session() as session:
        # 總數量
        total_count = session.query(IMUDataModel).count()
        print(f"🔻 IMU 資料總數: {total_count}")
        
        if total_count > 0:
            # 最新資料
            latest = session.query(IMUDataModel).order_by(IMUDataModel.created_at.desc()).first()
            if latest:
                print(f"🔻 最新資料時間: {latest.created_at}")
                
                # 最近 1 小時的資料
                one_hour_ago = datetime.utcnow() - timedelta(hours=1)
                recent_count = session.query(IMUDataModel).filter(
                    IMUDataModel.created_at >= one_hour_ago
                ).count()
                print(f"🔻 最近 1 小時資料: {recent_count}")
                
                # 顯示最新 5 筆資料
                recent_data = session.query(IMUDataModel).order_by(
                    IMUDataModel.created_at.desc()
                ).limit(5).all()
                
                print("\n🔻 最新 5 筆 IMU 資料:")
                for i, data in enumerate(recent_data, 1):
                    print(f"  {i}. ID: {data.id}, 時間: {data.created_at}, 樣本數: {data.sample_count}")


def check_click_data():
    """檢查點擊資料"""
    print("\n🔸 檢查點擊資料...")
    
    with db_connection.get_session() as session:
        # 總數量
        total_count = session.query(ClickDataModel).count()
        print(f"🔻 點擊資料總數: {total_count}")
        
        if total_count > 0:
            # 最新資料
            latest = session.query(ClickDataModel).order_by(ClickDataModel.created_at.desc()).first()
            if latest:
                print(f"🔻 最新資料時間: {latest.created_at}")
                
                # 最近 1 小時的資料
                one_hour_ago = datetime.utcnow() - timedelta(hours=1)
                recent_count = session.query(ClickDataModel).filter(
                    ClickDataModel.created_at >= one_hour_ago
                ).count()
                print(f"🔻 最近 1 小時資料: {recent_count}")
                
                # 顯示最新 5 筆資料
                recent_data = session.query(ClickDataModel).order_by(
                    ClickDataModel.created_at.desc()
                ).limit(5).all()
                
                print("\n🔻 最新 5 筆點擊資料:")
                for i, data in enumerate(recent_data, 1):
                    print(f"  {i}. ID: {data.id}, 時間: {data.created_at}, 座標: ({data.x}, {data.y})")


def check_database_health():
    """檢查資料庫健康狀態"""
    print("\n🔸 檢查資料庫健康狀態...")
    
    try:
        with db_connection.get_session() as session:
            # 測試查詢
            from sqlalchemy import text
            result = session.execute(text("SELECT 1 as test")).fetchone()
            if result and result.test == 1:
                print("✅ 資料庫連接正常")
            else:
                print("🔻 資料庫連接異常")
                
    except Exception as e:
        print(f"🔻 資料庫連接失敗: {e}")


def main():
    """主函數"""
    print("=== 資料庫檢查工具 ===")
    
    try:
        # 設置環境
        setup_environment()
        
        # 檢查資料庫健康狀態
        check_database_health()
        
        # 檢查各類資料
        check_imu_data()
        check_click_data()
        
        print("\n✅ 檢查完成")
        
    except Exception as e:
        print(f"🔻 檢查失敗: {e}")
        sys.exit(1)
    finally:
        # 清理資源
        db_connection.dispose()


if __name__ == "__main__":
    main() 