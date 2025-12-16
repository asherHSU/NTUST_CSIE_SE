"""
配置管理模組
遵循單一職責原則，專門處理應用程式配置
"""
import os
from typing import Optional
from dataclasses import dataclass
from enum import Enum


class Environment(Enum):
    """環境類型枚舉"""
    TEST = "test"
    DEVELOPMENT = "development"
    PRODUCTION = "production"


@dataclass
class DatabaseConfig:
    """資料庫配置"""
    url: str
    echo: bool = False
    pool_size: int = 10
    max_overflow: int = 20
    pool_pre_ping: bool = True


@dataclass
class FlaskConfig:
    """Flask 應用配置"""
    secret_key: str
    debug: bool = False
    host: str = "0.0.0.0"
    port: int = 5000


@dataclass
class AppConfig:
    """應用程式配置"""
    environment: Environment
    database: DatabaseConfig
    flask: FlaskConfig
    log_level: str = "INFO"


class ConfigManager:
    """配置管理器 - 單一職責：管理配置"""
    
    def __init__(self):
        self._config: Optional[AppConfig] = None
    
    def load_config(self) -> AppConfig:
        """載入配置"""
        if self._config is None:
            self._config = self._create_config()
        return self._config
    
    def _get_environment(self) -> Environment:
        """獲取當前環境"""
        env = os.getenv("FLASK_ENV", "development").lower()
        if env == "test":
            return Environment.TEST
        elif env == "production":
            return Environment.PRODUCTION
        else:
            return Environment.DEVELOPMENT
    
    def _create_database_config(self, environment: Environment) -> DatabaseConfig:
        """根據環境創建資料庫配置"""
        if environment == Environment.TEST:
            # 測試環境：使用開發資料庫 (與開發環境共用)
            return DatabaseConfig(
                url=os.getenv(
                    "DATABASE_URL", 
                    "postgresql://user:password@localhost:5444/taoli_data"
                ),
                echo=True,  # 測試環境啟用 SQL 回顯
                pool_size=5,
                max_overflow=10
            )
        elif environment == Environment.PRODUCTION:
            # 生產環境：使用生產資料庫
            database_url = os.getenv("DATABASE_URL")
            if not database_url:
                raise ValueError("DATABASE_URL environment variable is required for production environment")
            return DatabaseConfig(
                url=database_url,
                echo=False,  # 生產環境關閉 SQL 回顯
                pool_size=20,
                max_overflow=30
            )
        else:
            # 開發環境：使用開發資料庫
            return DatabaseConfig(
                url=os.getenv(
                    "DATABASE_URL", 
                    "postgresql://user:password@localhost:5444/taoli_data"
                ),
                echo=os.getenv("FLASK_DEBUG", "False").lower() == "true",
                pool_size=10,
                max_overflow=20
            )
    
    def _create_flask_config(self, environment: Environment) -> FlaskConfig:
        """根據環境創建 Flask 配置"""
        if environment == Environment.TEST:
            return FlaskConfig(
                secret_key="test-secret-key",
                debug=True,
                host="127.0.0.1",
                port=5001
            )
        elif environment == Environment.PRODUCTION:
            secret_key = os.getenv("SECRET_KEY")
            if not secret_key:
                raise ValueError("SECRET_KEY environment variable is required for production environment")
            return FlaskConfig(
                secret_key=secret_key,
                debug=False,
                host=os.getenv("FLASK_HOST", "0.0.0.0"),
                port=int(os.getenv("FLASK_PORT", "5000"))
            )
        else:
            return FlaskConfig(
                secret_key=os.getenv("SECRET_KEY", "dev-secret-key"),
                debug=os.getenv("FLASK_DEBUG", "False").lower() == "true",
                host=os.getenv("FLASK_HOST", "0.0.0.0"),
                port=int(os.getenv("FLASK_PORT", "5000"))
            )
    
    def _create_config(self) -> AppConfig:
        """創建配置實例"""
        environment = self._get_environment()
        
        return AppConfig(
            environment=environment,
            database=self._create_database_config(environment),
            flask=self._create_flask_config(environment),
            log_level=os.getenv("LOG_LEVEL", "INFO")
        )
    
    def get_current_environment(self) -> Environment:
        """獲取當前環境"""
        return self.load_config().environment


# 全局配置管理器實例
config_manager = ConfigManager() 