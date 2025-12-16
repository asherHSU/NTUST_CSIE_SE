# DataManager.py
from copy import deepcopy
from pathlib import Path
from DataBase.DataEntity import Room, Doctor, Patient, DoctorRoomAssociation, Appointment
from DataBase.csvLoader import csv_loader
from typing import TypeVar,Type

# 泛型：代表任何 DataEntity class
T = TypeVar("T")  

# --- [修正] 使用 pathlib 建立相對於此檔案的絕對路徑 ---
BASE_DIR = Path(__file__).resolve().parent  # 取得 DataManager.py 所在的目錄 (DataBase)

# csv 檔案路徑
ROOMS_CSV_PATH = BASE_DIR / "DataSet" / "rooms.csv"
DOCTRORS_CSV_PATH = BASE_DIR / "DataSet" / "doctors.csv"
PATIENTS_CSV_PATH = BASE_DIR / "DataSet" / "patients.csv"
ASSOCIATIONS_CSV_PATH = BASE_DIR / "DataSet" / "doctor_room_associations.csv"
APPOINTMENT_CSV_PATH = BASE_DIR / "DataSet" / "appointment.csv"



class DataManager:
    __instance = None  # 單例模式用
    
    @staticmethod
    def getInstance():
        """取得單例實例"""
        if DataManager.__instance is None:
            DataManager()
        return DataManager.__instance

    def __init__(self):
        if DataManager.__instance is not None:
            raise Exception("此類別為單例，請使用 getInstance() 取得實例")
        else:
            DataManager.__instance = self
        
        # 所有 entity 資料會放這裡
        self.entities: dict[Type[T], list] = {
            Room: csv_loader.load_from_csv(ROOMS_CSV_PATH, Room),
            Doctor: csv_loader.load_from_csv(DOCTRORS_CSV_PATH, Doctor),
            Patient: csv_loader.load_from_csv(PATIENTS_CSV_PATH, Patient),
            DoctorRoomAssociation: csv_loader.load_from_csv(ASSOCIATIONS_CSV_PATH, DoctorRoomAssociation),
            Appointment: csv_loader.load_from_csv(APPOINTMENT_CSV_PATH, Appointment)
        }

        # 所有 entity 路徑
        self.csv_paths: dict[Type[T], str] = {
            Room: ROOMS_CSV_PATH,
            Doctor: DOCTRORS_CSV_PATH,
            Patient: PATIENTS_CSV_PATH,
            DoctorRoomAssociation: ASSOCIATIONS_CSV_PATH,
            Appointment : APPOINTMENT_CSV_PATH
        }

        self.load_csv()

    # ----------------------------
    # ID 管理 (自動分配)
    # ----------------------------
    def _get_next_id(self,entity_type: str) -> int:

        #=========== 自動補齊 ID ===========
        # existing_ids = sorted(r.id for r in self.entities[entity_type])
        # # 找最小可用 ID
        # i = 1
        # for eid in existing_ids:
        #     if i < eid:
        #         return i
        #     i += 1
        # return i
        #=========== 自動補齊 ID ===========

        #=========== 最大 ID +1 ===========
        existing_ids = [r.id for r in self.entities[entity_type]]
        if not existing_ids:
            return 1
        max_id = max(existing_ids)
        if max_id == 9999: # 預設最大 ID 為 9999
            raise OverflowError("ID exceeds maximum limit.")
        return max_id + 1
        #=========== 最大 ID +1 ===========
    

    # ----------------------------
    # 1. 讀取 CSV 檔案 (ALL)
    # ----------------------------
    def load_csv(self):
        """從 CSV 載入資料"""
        for entity_cls, path in self.csv_paths.items():
            self.entities[entity_cls] = csv_loader.load_from_csv(path, entity_cls)
    
    # ----------------------------
    # 2. 儲存 CSV 檔案 (ALL)
    # ----------------------------
    def save_csv(self):
        """將資料寫回 CSV"""
        # 確保 DoctorRoomAssociation 無錯誤連結 
        associations = self.entities[DoctorRoomAssociation] #All associations
        doctor_ids = {doctor.id for doctor in self.entities[Doctor]} #All doctor ids
        room_ids = {room.id for room in self.entities[Room]} #All room ids
        for assoc in associations:
            if assoc.doctor_id not in doctor_ids:
                assoc.doctor_id = 0 #表示無效ID or null
            if assoc.room_id not in room_ids:
                assoc.room_id = 0

        # 儲存所有 entity
        for entity_cls in self.entities.keys():
            csv_loader.save_to_csv(self.csv_paths[entity_cls], self.entities[entity_cls])
    
    # 通用 CRUD 方法可參考上述 Room 的實作

    # ----------------------------
    # 3. CRUD 功能
    # ----------------------------
    def get_all(self,entity_type: Type[T]) -> list[T]:
        """取得所有診間"""
        return deepcopy(self.entities[entity_type])

    def get_by_id(self,entity_type: Type[T], item_id: int) -> T | None:
        """根據 ID 取得診間"""
        for item in self.entities[entity_type]:
            if item.id == item_id:
                return deepcopy(item)
        return None

    # ----------------------------
    #           新增
    # ----------------------------
    def add(self, entity_type: Type[T],new_item: T):
        """新增診間 (使用 Room 物件)"""
        if new_item.id == 0:
            new_id = self._get_next_id(entity_type)
            new_item._id = new_id  # 指派新 ID
        else: 
            # 確保 ID 不重複
            existing_ids = {r.id for r in self.entities[entity_type]}
            if new_item.id in existing_ids:
                raise ValueError(f"ID 為 {new_item.id} 的 {str(entity_type)} 已存在，無法新增。")
            print(f"新增 {str(entity_type)} 時使用自訂 ID {new_item.id}。")
        self.entities[entity_type].append(deepcopy(new_item))
        self.save_csv()

    # ----------------------------
    #           修改
    # ----------------------------
    def update(self, entity_type: Type[T], id: int, updated_item: T):
        """修改診間資料 (使用 Room 物件)"""
        for i, r in enumerate(self.entities[entity_type]):
            if r.id == id:
                updated_item._id = r.id  # 保持原本 ID
                self.entities[entity_type][i] = deepcopy(updated_item)
                self.save_csv()
                return
        raise ValueError(f"找不到 ID 為 {updated_item.id} 的 {str(entity_type)}。")
    
    # ----------------------------
    #           刪除
    # ----------------------------
    def delete(self, entity_type: Type[T], item_id: int):
        """刪除診間"""
        for i, r in enumerate(self.entities[entity_type]):
            if r.id == item_id:
                del self.entities[entity_type][i]
                self.save_csv()
                return
        raise ValueError(f"找不到 ID 為 {item_id} 的{str(entity_type)}。")
    
    