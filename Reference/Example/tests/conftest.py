"""
測試配置
"""
import pytest
import logging
import warnings
from data_collector.main import create_app


# 忽略特定警告
warnings.filterwarnings("ignore", category=DeprecationWarning, module="sqlalchemy")
warnings.filterwarnings("ignore", category=UserWarning, module="sqlalchemy")


@pytest.fixture(scope="session")
def app():
    """創建測試應用程式"""
    # 設置測試環境
    app = create_app()
    app.config['TESTING'] = True
    
    # 減少日誌輸出
    logging.getLogger('sqlalchemy.engine').setLevel(logging.WARNING)
    logging.getLogger('werkzeug').setLevel(logging.WARNING)
    logging.getLogger('urllib3').setLevel(logging.WARNING)
    
    return app


@pytest.fixture
def client(app):
    """創建測試客戶端"""
    return app.test_client()


# 自定義測試收集器
def pytest_collection_modifyitems(config, items):
    """修改測試項目的顯示名稱"""
    for item in items:
        # 獲取測試方法名稱
        test_name = item.name.lower()
        
        # 為測試添加表情符號和詳細描述
        if "test_save_imu_data_success" in test_name:
            item._nodeid = f"🔸 {item._nodeid} [IMU數據成功保存測試]"
        elif "test_save_click_data_success" in test_name:
            item._nodeid = f"🔸 {item._nodeid} [點擊數據成功保存測試]"
        elif "test_save_imu_data_missing" in test_name:
            item._nodeid = f"🔻 {item._nodeid} [IMU數據缺少欄位測試]"
        elif "test_save_click_data_missing" in test_name:
            item._nodeid = f"🔻 {item._nodeid} [點擊數據缺少欄位測試]"
        elif "test_save_imu_data_invalid" in test_name:
            item._nodeid = f"🔻 {item._nodeid} [無效JSON格式測試]"
        elif "test_health_check" in test_name:
            item._nodeid = f"🔸 {item._nodeid} [API健康檢查測試]"
        elif "test_root_endpoint" in test_name:
            item._nodeid = f"🔸 {item._nodeid} [根端點響應測試]"
        else:
            item._nodeid = f"🔻 {item._nodeid} [一般功能測試]" 