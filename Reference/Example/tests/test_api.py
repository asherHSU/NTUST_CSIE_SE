"""
API 測試
測試數據收集 API 的功能
"""
import pytest
import json
from typing import Dict, Any, Tuple
from unittest.mock import Mock, patch


class TestDataHelper:
    """🔸 測試數據輔助類別 - 單一職責：提供測試數據"""
    
    @staticmethod
    def get_valid_imu_data() -> Dict[str, Any]:
        """獲取有效的 IMU 數據"""
        return {
            "timestamp": 1692951123456,
            "interval": 0.01,
            "deltaAngles": [0.001, -0.002, 0.0005],
            "avgAngularVelocity": [0.01, 0.02, -0.01],
            "avgAccelVelocity": [0.0, -0.2, 9.8],
            "sampleCount": 10
        }
    
    @staticmethod
    def get_valid_click_data() -> Dict[str, Any]:
        """獲取有效的點擊數據"""
        return {
            "x": 150.5,
            "y": 320.0,
            "timestamp": 1692951123456,
            "hasRapidClicks": False,
            "hasIntegerCoordinates": True
        }
    
    @staticmethod
    def get_invalid_imu_data() -> Dict[str, Any]:
        """獲取無效的 IMU 數據（缺少必要欄位）"""
        return {
            "timestamp": 1692951123456,
            "interval": 0.01
            # 缺少其他必要欄位
        }
    
    @staticmethod
    def get_invalid_click_data() -> Dict[str, Any]:
        """獲取無效的點擊數據（缺少必要欄位）"""
        return {
            "x": 150.5,
            "y": 320.0
            # 缺少其他必要欄位
        }


class TestAssertionHelper:
    """🔸 測試斷言輔助類別 - 單一職責：提供斷言方法"""
    
    @staticmethod
    def assert_success_response(response, expected_status_code: int = 201) -> Dict[str, Any]:
        """斷言成功回應"""
        assert response.status_code == expected_status_code, \
            f"Expected {expected_status_code}, got {response.status_code}"
        
        result = json.loads(response.data)
        assert result['status'] == 'success', f"Expected success status, got {result['status']}"
        assert 'data_id' in result, "Response should contain data_id"
        return result
    
    @staticmethod
    def assert_error_response(response, expected_status_code: int = 400, 
                            expected_message: str | None = None) -> Dict[str, Any]:
        """斷言錯誤回應"""
        assert response.status_code == expected_status_code, \
            f"Expected {expected_status_code}, got {response.status_code}"
        
        result = json.loads(response.data)
        assert result['status'] == 'error', f"Expected error status, got {result['status']}"
        
        if expected_message:
            assert expected_message in result['message'], \
                f"Expected '{expected_message}' in message, got '{result['message']}'"
        
        return result
    
    @staticmethod
    def assert_health_response(response) -> Dict[str, Any]:
        """斷言健康檢查回應"""
        assert response.status_code == 200, f"Expected 200, got {response.status_code}"
        
        result = json.loads(response.data)
        assert result['status'] == 'healthy', f"Expected healthy status, got {result['status']}"
        return result


class TestRequestHelper:
    """🔸 測試請求輔助類別 - 單一職責：提供請求方法"""
    
    @staticmethod
    def post_json(client, endpoint: str, data: Dict[str, Any]) -> Any:
        """發送 POST JSON 請求"""
        return client.post(endpoint,
                          data=json.dumps(data),
                          content_type='application/json')
    
    @staticmethod
    def post_invalid_json(client, endpoint: str, data: str) -> Any:
        """發送無效 JSON 請求"""
        return client.post(endpoint,
                          data=data,
                          content_type='application/json')


class TestIMUDataAPI:
    """🔸 IMU 數據 API 測試"""
    
    def test_save_imu_data_success(self, client):
        """🔸 測試成功保存 IMU 數據"""
        data = TestDataHelper.get_valid_imu_data()
        response = TestRequestHelper.post_json(client, '/api/v1/imu', data)
        TestAssertionHelper.assert_success_response(response)
    
    def test_save_imu_data_missing_fields(self, client):
        """🔻 測試缺少必要欄位的 IMU 數據"""
        data = TestDataHelper.get_invalid_imu_data()
        response = TestRequestHelper.post_json(client, '/api/v1/imu', data)
        TestAssertionHelper.assert_error_response(response, expected_status_code=400)
    
    def test_save_imu_data_invalid_json(self, client):
        """🔻 測試無效的 JSON 數據"""
        response = TestRequestHelper.post_invalid_json(client, '/api/v1/imu', "invalid json")
        TestAssertionHelper.assert_error_response(
            response, 
            expected_status_code=400, 
            expected_message="Invalid JSON format"
        )
    
    def test_save_imu_data_validation_errors(self, client):
        """🔻 測試 IMU 數據驗證錯誤"""
        # 測試負數 sample_count
        data = TestDataHelper.get_valid_imu_data()
        data["sampleCount"] = -1
        response = TestRequestHelper.post_json(client, '/api/v1/imu', data)
        TestAssertionHelper.assert_error_response(response, expected_status_code=400)
        
        # 測試無效的 delta_angles 長度
        data = TestDataHelper.get_valid_imu_data()
        data["deltaAngles"] = [0.001, -0.002]  # 只有 2 個元素，需要 3 個
        response = TestRequestHelper.post_json(client, '/api/v1/imu', data)
        TestAssertionHelper.assert_error_response(response, expected_status_code=400)


class TestClickDataAPI:
    """🔸 點擊數據 API 測試"""
    
    def test_save_click_data_success(self, client):
        """🔸 測試成功保存點擊數據"""
        data = TestDataHelper.get_valid_click_data()
        response = TestRequestHelper.post_json(client, '/api/v1/click', data)
        TestAssertionHelper.assert_success_response(response)
    
    def test_save_click_data_missing_fields(self, client):
        """🔻 測試缺少必要欄位的點擊數據"""
        data = TestDataHelper.get_invalid_click_data()
        response = TestRequestHelper.post_json(client, '/api/v1/click', data)
        TestAssertionHelper.assert_error_response(response, expected_status_code=400)
    
    def test_save_click_data_invalid_json(self, client):
        """🔻 測試無效的 JSON 數據"""
        response = TestRequestHelper.post_invalid_json(client, '/api/v1/click', "invalid json")
        TestAssertionHelper.assert_error_response(
            response, 
            expected_status_code=400, 
            expected_message="Invalid JSON format"
        )
    
    def test_save_click_data_validation_errors(self, client):
        """🔻 測試點擊數據驗證錯誤"""
        # 測試負數座標
        data = TestDataHelper.get_valid_click_data()
        data["x"] = -10.0
        response = TestRequestHelper.post_json(client, '/api/v1/click', data)
        TestAssertionHelper.assert_error_response(response, expected_status_code=400)
        
        data = TestDataHelper.get_valid_click_data()
        data["y"] = -5.0
        response = TestRequestHelper.post_json(client, '/api/v1/click', data)
        TestAssertionHelper.assert_error_response(response, expected_status_code=400)


class TestHealthCheckAPI:
    """🔸 健康檢查 API 測試"""
    
    def test_health_check(self, client):
        """🔸 測試健康檢查端點"""
        response = client.get('/api/v1/health')
        TestAssertionHelper.assert_health_response(response)
    
    def test_root_endpoint(self, client):
        """🔸 測試根端點"""
        response = client.get('/')
        
        assert response.status_code == 200, f"Expected 200, got {response.status_code}"
        result = json.loads(response.data)
        assert 'message' in result, "Response should contain message"
        assert 'endpoints' in result, "Response should contain endpoints"
        assert 'version' in result, "Response should contain version"
        assert 'environment' in result, "Response should contain environment"


class TestAPIErrorHandling:
    """🔸 API 錯誤處理測試"""
    
    def test_404_error_handling(self, client):
        """🔻 測試 404 錯誤處理"""
        response = client.get('/api/v1/nonexistent')
        
        assert response.status_code == 404, f"Expected 404, got {response.status_code}"
        result = json.loads(response.data)
        assert result['status'] == 'error'
        assert 'Not found' in result['message']
    
    def test_method_not_allowed(self, client):
        """🔻 測試方法不允許錯誤"""
        response = client.get('/api/v1/imu')  # GET 方法不允許 