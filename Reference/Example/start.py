#!/usr/bin/env python3
"""
數據收集 API 啟動腳本
"""
import os
import sys
import subprocess
import time
from pathlib import Path

def check_dependencies():
    """檢查依賴是否安裝"""
    try:
        import flask
        import sqlalchemy
        import psycopg2
        print("🔸 所有依賴已安裝")
        return True
    except ImportError as e:
        print(f"🔻 缺少依賴: {e}")
        print("請運行: uv add <package-name>")
        return False

def check_database():
    """檢查資料庫連接"""
    try:
        import psycopg2
        # 使用絕對導入
        sys.path.insert(0, str(Path(__file__).parent.parent))
        from data_collector.config import config_manager
        
        config = config_manager.load_config()
        conn = psycopg2.connect(config.database.url)
        conn.close()
        print("🔸 資料庫連接正常")
        return True
    except Exception as e:
        print(f"🔻 資料庫連接失敗: {e}")
        print("請確保 PostgreSQL 服務正在運行")
        return False

def start_database():
    """啟動資料庫服務"""
    print("正在啟動 PostgreSQL 資料庫...")
    try:
        subprocess.run(["docker-compose", "up", "-d", "postgres"], check=True)
        print("🔸 PostgreSQL 已啟動")
        
        # 等待資料庫準備就緒
        print("等待資料庫準備就緒...")
        time.sleep(10)
        return True
    except subprocess.CalledProcessError as e:
        print(f"🔻 啟動資料庫失敗: {e}")
        return False
    except FileNotFoundError:
        print("🔻 未找到 docker-compose，請確保已安裝 Docker")
        return False

def main():
    """主函數"""
    print("=== 數據收集 API 啟動程序 ===")
    
    # 檢查依賴
    if not check_dependencies():
        sys.exit(1)
    
    # 檢查環境變數文件
    env_file = Path(__file__).parent / ".env"
    if not env_file.exists():
        print("⚠️  未找到 .env 文件，將使用預設配置")
        print("建議複製 .env.example 到 .env 並修改配置")
    
    # 啟動資料庫
    if not check_database():
        print("嘗試啟動資料庫...")
        if not start_database():
            print("請手動啟動資料庫或檢查配置")
            sys.exit(1)
    
    # 啟動 API 服務
    print("\n正在啟動 API 服務...")
    try:
        # 添加專案根目錄到路徑
        project_root = Path(__file__).parent.parent
        sys.path.insert(0, str(project_root))
        
        # 使用絕對導入
        from data_collector.main import main as start_api
        start_api()
    except KeyboardInterrupt:
        print("\n服務已停止")
    except Exception as e:
        print(f"🔻 啟動 API 服務失敗: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()