"""
API 路由定義
定義 Flask 應用程式的路由
"""
from flask import Blueprint
from ..infrastructure.container import dependency_container


def create_api_routes() -> Blueprint:
    """創建 API 路由藍圖"""
    api_bp = Blueprint('api', __name__, url_prefix='/api/v1')
    
    # 從依賴容器獲取控制器實例
    imu_controller = dependency_container.get_imu_controller()
    click_controller = dependency_container.get_click_controller()
    
    # 註冊路由
    @api_bp.route('/imu', methods=['POST'])
    def save_imu_data():
        """保存 IMU 數據端點"""
        return imu_controller.save_imu_data()
    
    @api_bp.route('/click', methods=['POST'])
    def save_click_data():
        """保存點擊數據端點"""
        return click_controller.save_click_data()
    
    @api_bp.route('/health', methods=['GET'])
    def health_check():
        """健康檢查端點"""
        return {"status": "healthy", "message": "Data collector API is running"}, 200
    
    return api_bp 