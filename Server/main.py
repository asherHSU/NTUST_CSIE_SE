from flask import Flask
from flask_cors import CORS
from controller import create_api_routes 

app = Flask(__name__)
CORS(app, resources={r"/api/*": {"origins": "http://localhost:8080"}}) # <-- 2. 初始化 CORS
app.register_blueprint(create_api_routes()) 

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)