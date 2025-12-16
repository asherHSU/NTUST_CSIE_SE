#!/usr/bin/env python3
"""
資料庫清空腳本
用於清空開發環境的資料
"""
import os
import sys
from pathlib import Path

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
    
    # 確認是否為開發環境
    if config.environment.value != "development":
        print("🔻 警告：此腳本僅用於清空開發環境資料！")
        response = input("確定要繼續嗎？(y/N): ").strip().lower()
        if response not in ['y', 'yes']:
            print("操作已取消")
            sys.exit(0)
    
    # 初始化資料庫連接
    db_connection.initialize_from_config()
    print("✅ 資料庫連接已建立")


def clear_imu_data():
    """清空 IMU 資料"""
    print("\n🔸 清空 IMU 資料...")
    
    with db_connection.get_session() as session:
        # 查詢當前資料量
        count = session.query(IMUDataModel).count()
        print(f"📊 當前 IMU 資料量: {count}")
        
        if count > 0:
            # 清空資料
            session.query(IMUDataModel).delete()
            session.commit()
            print(f"✅ 已清空 {count} 筆 IMU 資料")
        else:
            print("✅ IMU 資料表已為空")


def clear_click_data():
    """清空點擊資料"""
    print("\n🔸 清空點擊資料...")
    
    with db_connection.get_session() as session:
        # 查詢當前資料量
        count = session.query(ClickDataModel).count()
        print(f"📊 當前點擊資料量: {count}")
        
        if count > 0:
            # 清空資料
            session.query(ClickDataModel).delete()
            session.commit()
            print(f"✅ 已清空 {count} 筆點擊資料")
        else:
            print("✅ 點擊資料表已為空")


def clear_all_data():
    """清空所有資料"""
    print("\n🔸 清空所有資料...")
    
    with db_connection.get_session() as session:
        # 清空 IMU 資料
        imu_count = session.query(IMUDataModel).count()
        session.query(IMUDataModel).delete()
        
        # 清空點擊資料
        click_count = session.query(ClickDataModel).count()
        session.query(ClickDataModel).delete()
        
        # 提交變更
        session.commit()
        
        print(f"✅ 已清空 {imu_count} 筆 IMU 資料")
        print(f"✅ 已清空 {click_count} 筆點擊資料")
        print(f"✅ 總共清空 {imu_count + click_count} 筆資料")


def main():
    """主函數"""
    print("=== 資料庫清空工具 ===")
    print("⚠️  此工具將清空開發環境的所有資料！")
    
    try:
        # 設置環境
        setup_environment()
        
        # 選擇清空方式
        print("\n請選擇清空方式:")
        print("1. 清空 IMU 資料")
        print("2. 清空點擊資料")
        print("3. 清空所有資料")
        
        choice = input("\n請輸入選項 (1-3): ").strip()
        
        if choice == "1":
            clear_imu_data()
        elif choice == "2":
            clear_click_data()
        elif choice == "3":
            clear_all_data()
        else:
            print("🔻 無效選項")
            sys.exit(1)
        
        print("\n✅ 清空操作完成")
        
    except Exception as e:
        print(f"🔻 清空失敗: {e}")
        sys.exit(1)
    finally:
        # 清理資源
        db_connection.dispose()


if __name__ == "__main__":
    main() 