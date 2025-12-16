"""
數據收集 API 主程式
應用程式入口點，負責初始化和啟動 Flask 服務
"""
import os
import sys
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import logging
from flask import Flask
from dotenv import load_dotenv

from .config import config_manager, Environment
from .infrastructure.database.connection import db_connection
from .interfaces.routes import create_api_routes
from .interfaces.error_handlers import register_error_handlers


def create_app() -> Flask:
    """創建 Flask 應用程式"""
    # 載入環境變數
    load_dotenv()
    
    # 載入配置
    config = config_manager.load_config()
    
    # 配置日誌
    logging.basicConfig(
        level=getattr(logging, config.log_level),
        format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
    )
    
    # 記錄當前環境
    logger = logging.getLogger(__name__)
    logger.info(f"Starting application in {config.environment.value} environment")
    
    # 創建 Flask 應用程式
    app = Flask(__name__)
    app.config['SECRET_KEY'] = config.flask.secret_key
    app.config['DEBUG'] = config.flask.debug
    
    # 註冊錯誤處理器
    register_error_handlers(app)
    
    # 初始化資料庫
    try:
        db_connection.initialize_from_config()
        logger.info(f"Database initialized for {config.environment.value} environment")
    except Exception as e:
        logger.error(f"Failed to initialize database: {e}")
        raise
    
    # 創建資料庫表
    try:
        db_connection.create_tables()
        logger.info("Database tables created successfully")
    except Exception as e:
        logger.error(f"Failed to create database tables: {e}")
        raise
    
    # 註冊 API 路由
    api_bp = create_api_routes()
    app.register_blueprint(api_bp)
    
    # 根路由
    @app.route('/')
    def index():
        return {
            "message": "Data Collector API",
            "version": "1.0.0",
            "environment": config.environment.value,
            "endpoints": {
                "imu": "/api/v1/imu",
                "click": "/api/v1/click",
                "health": "/api/v1/health"
            }
        }
    
    return app


def main():
    """主程式入口"""
    try:
        # 創建應用程式
        app = create_app()
        
        # 載入配置
        config = config_manager.load_config()
        
        # 啟動服務
        logger = logging.getLogger(__name__)
        logger.info(f"Starting Data Collector API on {config.flask.host}:{config.flask.port}")
        logger.info(f"Environment: {config.environment.value}")
        
        app.run(
            host=config.flask.host,
            port=config.flask.port,
            debug=config.flask.debug
        )
        
    except Exception as e:
        logging.error(f"Failed to start application: {e}")
        raise
    finally:
        # 清理資源
        db_connection.dispose()


if __name__ == "__main__":
    main() 