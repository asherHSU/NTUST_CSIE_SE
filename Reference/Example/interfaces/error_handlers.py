"""
錯誤處理模組
提供統一的錯誤處理機制
"""
from flask import jsonify
from typing import Dict, Any
import logging


class ErrorHandler:
    """錯誤處理器"""
    
    @staticmethod
    def handle_validation_error(error: ValueError) -> tuple[Dict[str, Any], int]:
        """處理驗證錯誤"""
        return {
            "status": "error",
            "message": str(error)
        }, 400
    
    @staticmethod
    def handle_database_error(error: Exception) -> tuple[Dict[str, Any], int]:
        """處理資料庫錯誤"""
        logging.error(f"Database error: {error}")
        return {
            "status": "error",
            "message": "Database operation failed",
            "details": "Internal server error"
        }, 500
    
    @staticmethod
    def handle_general_error(error: Exception) -> tuple[Dict[str, Any], int]:
        """處理一般錯誤"""
        logging.error(f"General error: {error}")
        return {
            "status": "error",
            "message": "Internal server error",
            "details": "An unexpected error occurred"
        }, 500
    
    @staticmethod
    def handle_not_found_error(resource: str) -> tuple[Dict[str, Any], int]:
        """處理資源未找到錯誤"""
        return {
            "status": "error",
            "message": "Resource not found",
            "details": f"{resource} not found"
        }, 404


def register_error_handlers(app):
    """註冊錯誤處理器"""
    
    @app.errorhandler(400)
    def bad_request(error):
        return jsonify({
            "status": "error",
            "message": "Bad request",
            "details": "Invalid request format"
        }), 400
    
    @app.errorhandler(404)
    def not_found(error):
        return jsonify({
            "status": "error",
            "message": "Not found",
            "details": "The requested resource was not found"
        }), 404
    
    @app.errorhandler(500)
    def internal_error(error):
        return jsonify({
            "status": "error",
            "message": "Internal server error",
            "details": "An unexpected error occurred"
        }), 500 