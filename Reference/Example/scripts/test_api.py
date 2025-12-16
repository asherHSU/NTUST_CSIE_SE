#!/usr/bin/env python3
"""
API 測試腳本
用於手動測試數據收集 API 的功能
"""
import requests
import json
import time
from typing import Dict, Any


class APITester:
    """API 測試器"""
    
    def __init__(self, base_url: str = "http://localhost:5000"):
        self.base_url = base_url
        self.session = requests.Session()
    
    def test_health_check(self) -> bool:
        """測試健康檢查"""
        try:
            response = self.session.get(f"{self.base_url}/api/v1/health")
            print(f"Health Check: {response.status_code} - {response.json()}")
            return response.status_code == 200
        except Exception as e:
            print(f"Health Check Failed: {e}")
            return False
    
    def test_imu_data(self) -> bool:
        """測試 IMU 數據保存"""
        data = {
            "timestamp": int(time.time() * 1000),
            "interval": 0.01,
            "deltaAngles": [0.001, -0.002, 0.0005],
            "avgAngularVelocity": [0.01, 0.02, -0.01],
            "avgAccelVelocity": [0.0, -0.2, 9.8],
            "sampleCount": 10
        }
        
        try:
            response = self.session.post(
                f"{self.base_url}/api/v1/imu",
                json=data,
                headers={"Content-Type": "application/json"}
            )
            print(f"IMU Data Save: {response.status_code} - {response.json()}")
            return response.status_code == 201
        except Exception as e:
            print(f"IMU Data Save Failed: {e}")
            return False
    
    def test_click_data(self) -> bool:
        """測試點擊數據保存"""
        data = {
            "x": 150.5,
            "y": 320.0,
            "timestamp": int(time.time() * 1000),
            "hasRapidClicks": False,
            "hasIntegerCoordinates": True
        }
        
        try:
            response = self.session.post(
                f"{self.base_url}/api/v1/click",
                json=data,
                headers={"Content-Type": "application/json"}
            )
            print(f"Click Data Save: {response.status_code} - {response.json()}")
            return response.status_code == 201
        except Exception as e:
            print(f"Click Data Save Failed: {e}")
            return False
    
    def test_invalid_data(self) -> bool:
        """測試無效數據處理"""
        # 測試缺少欄位的 IMU 數據
        invalid_imu_data = {
            "timestamp": int(time.time() * 1000),
            "interval": 0.01
            # 缺少其他必要欄位
        }
        
        try:
            response = self.session.post(
                f"{self.base_url}/api/v1/imu",
                json=invalid_imu_data,
                headers={"Content-Type": "application/json"}
            )
            print(f"Invalid IMU Data: {response.status_code} - {response.json()}")
            return response.status_code == 400
        except Exception as e:
            print(f"Invalid IMU Data Test Failed: {e}")
            return False
    
    def run_all_tests(self):
        """運行所有測試"""
        print("=== API 測試開始 ===")
        
        tests = [
            ("健康檢查", self.test_health_check),
            ("IMU 數據保存", self.test_imu_data),
            ("點擊數據保存", self.test_click_data),
            ("無效數據處理", self.test_invalid_data)
        ]
        
        results = []
        for test_name, test_func in tests:
            print(f"\n--- 測試: {test_name} ---")
            result = test_func()
            results.append((test_name, result))
        
        print("\n=== 測試結果總結 ===")
        for test_name, result in results:
            status = "✅ 通過" if result else "❌ 失敗"
            print(f"{test_name}: {status}")
        
        passed = sum(1 for _, result in results if result)
        total = len(results)
        print(f"\n總計: {passed}/{total} 測試通過")


def main():
    """主函數"""
    import sys
    
    # 檢查命令行參數
    base_url = "http://localhost:5000"
    if len(sys.argv) > 1:
        base_url = sys.argv[1]
    
    print(f"測試 API 端點: {base_url}")
    
    # 創建測試器並運行測試
    tester = APITester(base_url)
    tester.run_all_tests()


if __name__ == "__main__":
    main() 