"""
資料庫連接管理
負責資料庫連接的創建和管理
"""
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, Session
from sqlalchemy.pool import QueuePool
from contextlib import contextmanager

from ...config import config_manager


class DatabaseConnection:
    """資料庫連接管理器"""
    
    def __init__(self):
        self._engine = None
        self._session_factory = None
    
    def initialize(self, database_url: str, echo: bool = False, 
                   pool_size: int = 10, max_overflow: int = 20, 
                   pool_pre_ping: bool = True):
        """初始化資料庫連接"""
        self._engine = create_engine(
            database_url,
            echo=echo,
            poolclass=QueuePool,
            pool_size=pool_size,
            max_overflow=max_overflow,
            pool_pre_ping=pool_pre_ping
        )
        self._session_factory = sessionmaker(
            bind=self._engine,
            autocommit=False,
            autoflush=False
        )
    
    def initialize_from_config(self):
        """從配置初始化資料庫連接"""
        config = config_manager.load_config()
        db_config = config.database
        
        self.initialize(
            database_url=db_config.url,
            echo=db_config.echo,
            pool_size=db_config.pool_size,
            max_overflow=db_config.max_overflow,
            pool_pre_ping=db_config.pool_pre_ping
        )
    
    @contextmanager
    def get_session(self):
        """獲取資料庫會話的上下文管理器"""
        if not self._session_factory:
            raise RuntimeError("Database not initialized. Call initialize() first.")
        
        session = self._session_factory()
        try:
            yield session
            session.commit()
        except Exception:
            session.rollback()
            raise
        finally:
            session.close()
    
    def get_session_for_save(self):
        """獲取用於保存操作的會話（需要手動管理）"""
        if not self._session_factory:
            raise RuntimeError("Database not initialized. Call initialize() first.")
        
        return self._session_factory()
    
    def create_tables(self):
        """創建資料庫表"""
        from .models import Base
        Base.metadata.create_all(bind=self._engine)
    
    def dispose(self):
        """釋放資料庫連接"""
        if self._engine:
            self._engine.dispose()


# 全局資料庫連接實例
db_connection = DatabaseConnection() 