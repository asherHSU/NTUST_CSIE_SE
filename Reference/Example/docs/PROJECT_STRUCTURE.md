# 專案結構與 Clean Architecture

## 🔸 目錄結構

```
data_collector/
├── domain/                    # 領域層 (Domain Layer)
│   ├── entities.py           # 業務實體
│   └── repositories.py       # 倉儲介面
├── application/              # 應用層 (Application Layer)
│   └── use_cases.py         # 業務用例
├── infrastructure/           # 基礎設施層 (Infrastructure Layer)
│   └── database/
│       ├── connection.py    # 資料庫連接管理
│       ├── models.py        # SQLAlchemy 模型
│       └── repositories.py  # 倉儲實現
├── interfaces/               # 介面層 (Interface Layer)
│   ├── controllers.py       # 控制器
│   └── routes.py           # 路由定義
├── tests/                   # 測試
│   ├── test_api.py         # API 測試
│   └── conftest.py         # 測試配置
├── scripts/                 # 實用腳本
│   └── bulk_test.py        # 批量測試腳本
├── docs/                    # 文檔
├── main.py                  # 應用程式入口
├── config.py               # 配置管理
├── requirements.txt        # 依賴管理
├── docker-compose.yml      # Docker 配置
└── init.sql               # 資料庫初始化腳本
```

## 🔸 Clean Architecture 架構詳解

### 架構原則

本專案嚴格遵循 Clean Architecture 的四層架構：

```
┌─────────────────────────────────────────────────────────────┐
│                    Interface Layer                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │   Routes    │  │ Controllers │  │   Views     │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                  Application Layer                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │ Use Cases   │  │   Services  │  │   DTOs      │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                    Domain Layer                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │  Entities   │  │Repositories │  │ Value Objs  │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                Infrastructure Layer                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │  Database   │  │   External  │  │   Config    │        │
│  │  Repos      │  │   Services  │  │             │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
└─────────────────────────────────────────────────────────────┘
```

### 依賴方向

```
Interface Layer → Application Layer → Domain Layer
     ↓                    ↓                    ↓
Infrastructure Layer → Infrastructure Layer → Infrastructure Layer
```

**重要原則：**
- 內層不依賴外層
- 外層依賴內層的抽象
- 依賴反轉原則

## 🔸 各層詳細說明

### 1. Domain Layer (領域層)

**職責：** 包含業務邏輯的核心，定義實體、值對象和倉儲介面。

#### entities.py
```python
class IMUData:
    """IMU 數據實體"""
    def __init__(self, timestamp, interval, delta_angles, ...):
        self.timestamp = timestamp
        self.interval = interval
        # ...

class ClickData:
    """點擊數據實體"""
    def __init__(self, x, y, timestamp, ...):
        self.x = x
        self.y = y
        # ...
```

#### repositories.py
```python
from abc import ABC, abstractmethod

class IMUDataRepository(ABC):
    """IMU 數據倉儲介面"""
    @abstractmethod
    def save(self, imu_data: IMUData) -> IMUData:
        pass

class ClickDataRepository(ABC):
    """點擊數據倉儲介面"""
    @abstractmethod
    def save(self, click_data: ClickData) -> ClickData:
        pass
```

### 2. Application Layer (應用層)

**職責：** 協調領域對象，實現業務用例。

#### use_cases.py
```python
class SaveIMUDataUseCase:
    """保存 IMU 數據用例"""
    def __init__(self, repository: IMUDataRepository):
        self.repository = repository
    
    def execute(self, data: Dict[str, Any]) -> Dict[str, Any]:
        # 業務邏輯實現
        pass
```

### 3. Infrastructure Layer (基礎設施層)

**職責：** 實現技術細節，如資料庫操作、外部服務調用。

#### database/models.py
```python
class IMUDataModel(Base):
    """IMU 數據模型"""
    __tablename__ = 'imu_data'
    
    id = Column(Integer, primary_key=True)
    timestamp = Column(BigInteger, nullable=False)
    # ...
```

#### database/repositories.py
```python
class SQLAlchemyIMUDataRepository(IMUDataRepository):
    """SQLAlchemy IMU 數據倉儲實現"""
    def __init__(self, session: Session):
        self.session = session
    
    def save(self, imu_data: IMUData) -> IMUData:
        # 實現保存邏輯
        pass
```

### 4. Interface Layer (介面層)

**職責：** 處理 HTTP 請求，路由和控制器。

#### controllers.py
```python
class IMUDataController:
    """IMU 數據控制器"""
    def __init__(self, use_case: SaveIMUDataUseCase):
        self.use_case = use_case
    
    def save_imu_data(self, request_data: Dict) -> Response:
        # 處理 HTTP 請求
        pass
```

#### routes.py
```python
@app.route('/api/v1/imu', methods=['POST'])
def save_imu_data():
    """保存 IMU 數據路由"""
    return controller.save_imu_data(request.get_json())
```

## 🔸 SOLID 原則應用

### 1. 單一職責原則 (SRP)

每個類別只有一個變更的理由：

```python
# ✅ 好的設計
class SaveIMUDataUseCase:
    """只負責保存 IMU 數據"""
    pass

class ValidateIMUDataUseCase:
    """只負責驗證 IMU 數據"""
    pass

# ❌ 不好的設計
class IMUDataManager:
    """同時處理保存、驗證、轉換等多個職責"""
    pass
```

### 2. 開閉原則 (OCP)

對擴展開放，對修改封閉：

```python
# ✅ 好的設計
class IMUDataRepository(ABC):
    @abstractmethod
    def save(self, data: IMUData) -> IMUData:
        pass

class SQLAlchemyIMUDataRepository(IMUDataRepository):
    def save(self, data: IMUData) -> IMUData:
        # SQLAlchemy 實現
        pass

class RedisIMUDataRepository(IMUDataRepository):
    def save(self, data: IMUData) -> IMUData:
        # Redis 實現
        pass
```

### 3. 里氏替換原則 (LSP)

子類別可以替換父類別：

```python
# ✅ 好的設計
def save_data(repository: IMUDataRepository, data: IMUData):
    return repository.save(data)

# 可以傳入任何實現
save_data(SQLAlchemyIMUDataRepository(session), data)
save_data(RedisIMUDataRepository(redis_client), data)
```

### 4. 接口隔離原則 (ISP)

客戶端不應該依賴它不需要的介面：

```python
# ✅ 好的設計
class ReadOnlyRepository(ABC):
    @abstractmethod
    def get_by_id(self, id: int):
        pass

class WritableRepository(ABC):
    @abstractmethod
    def save(self, data):
        pass

class FullRepository(ReadOnlyRepository, WritableRepository):
    pass
```

### 5. 依賴反轉原則 (DIP)

高層模組不依賴低層模組，都依賴抽象：

```python
# ✅ 好的設計
class SaveIMUDataUseCase:
    def __init__(self, repository: IMUDataRepository):  # 依賴抽象
        self.repository = repository

# ❌ 不好的設計
class SaveIMUDataUseCase:
    def __init__(self):
        self.repository = SQLAlchemyIMUDataRepository()  # 依賴具體實現
```

## 🔸 依賴注入

### 依賴注入容器

```python
# main.py
def create_app():
    # 創建依賴
    session = create_database_session()
    imu_repository = SQLAlchemyIMUDataRepository(session)
    click_repository = SQLAlchemyClickDataRepository(session)
    
    # 創建用例
    save_imu_use_case = SaveIMUDataUseCase(imu_repository)
    save_click_use_case = SaveClickDataUseCase(click_repository)
    
    # 創建控制器
    imu_controller = IMUDataController(save_imu_use_case)
    click_controller = ClickDataController(save_click_use_case)
    
    # 創建應用
    app = Flask(__name__)
    register_routes(app, imu_controller, click_controller)
    
    return app
```

## 🔸 測試架構

### 測試分層

```
tests/
├── unit/                    # 單元測試
│   ├── test_entities.py    # 實體測試
│   ├── test_use_cases.py   # 用例測試
│   └── test_repositories.py # 倉儲測試
├── integration/            # 整合測試
│   ├── test_api.py        # API 測試
│   └── test_database.py   # 資料庫測試
└── conftest.py            # 測試配置
```

### 測試策略

```python
# 單元測試 - 測試用例
def test_save_imu_data_use_case():
    # Arrange
    mock_repository = Mock(spec=IMUDataRepository)
    use_case = SaveIMUDataUseCase(mock_repository)
    
    # Act
    result = use_case.execute(test_data)
    
    # Assert
    assert result["status"] == "success"
    mock_repository.save.assert_called_once()

# 整合測試 - 測試 API
def test_save_imu_data_api(client):
    response = client.post('/api/v1/imu', json=test_data)
    assert response.status_code == 200
    assert response.json["status"] == "success"
```

## 🔸 配置管理

### 環境配置

```python
# config.py
class Config:
    DATABASE_URL = os.getenv('DATABASE_URL', 'postgresql://...')
    FLASK_DEBUG = os.getenv('FLASK_DEBUG', 'False').lower() == 'true'
    FLASK_PORT = int(os.getenv('FLASK_PORT', 5000))

class DevelopmentConfig(Config):
    FLASK_DEBUG = True

class ProductionConfig(Config):
    FLASK_DEBUG = False
```

## 🔸 日誌架構

### 分層日誌

```python
# 應用層日誌
logger = logging.getLogger('data_collector.application')
logger.info("IMU data saved successfully", extra={"data_id": data_id})

# 基礎設施層日誌
logger = logging.getLogger('data_collector.infrastructure')
logger.debug("Executing SQL query", extra={"query": sql})
```
