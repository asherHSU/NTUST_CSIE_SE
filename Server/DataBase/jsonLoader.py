from DataBase.DataEntity import Room, Doctor, Patient, DoctorRoomAssociation, Appointment
from DataBase.csvLoader import csv_loader
import json
from typing import Type, List, Any,TypeVar

T = TypeVar("T")  # 泛型：代表任何 DataEntity class
# get load id secretKey
secret = csv_loader()._SECRET

def newData(Type,data):
    if Type == Room:
        new = Room(_token=secret,
            _id=int(data["id"]) +1,
            name=data["name"],
            subject=int(data["subject"]),
            nowNumber=int(data["nowNumber"]),
            isActive=data["isActive"]
        )
    elif Type == Doctor:
        new = Doctor(
            _token=secret,
            _id=int(data["id"])+1,
            name=data["name"]
        )
    elif Type == Patient:
        new = Patient(
            _token=secret,
            _id=int(data["id"])+1,
            name=data["name"],
            human_id=data["humanId"],
            birthday=data["birthday"],
            gender=data["gender"]
        )
    elif Type == DoctorRoomAssociation:
        new = DoctorRoomAssociation(
            _token=secret,
            _id=int(data["id"])+1,
            doctor_id=int(data["doctor"])+1,
            room_id=int(data["clinicRoom"])+1
        )
    elif Type == Appointment:
        new = Appointment(
            _token=secret,
            _id=int(data["id"])+1,
            patient_id=int(data["patient"])+1,
            doctor_id=int(data["doctor"])+1,
            time=str(data["time"]),
            state=int(data["registerStatus"])
        )
    return new
classIndex = {
    Room: "ClinicRoom",
    Doctor: "Doctor",
    Patient: "Patient",
    DoctorRoomAssociation: "DoctorClinicRelation",
    Appointment : "RegisterData"
}

file_path = "DataBase/DataSet/initData.json"
out_file_path = "DataBase/DataSet/initData_fixId.json"

class json_loader:
    
    # 不填路徑 -> 初始資料
    def load_from_json(entity_cls: Type[T],_file_path = file_path) -> List[T]: 
        
        # 讀json -> dict -> 存成自己的格式(list : Room,Dictor....)

        records: List[T] = []
        try:
            # 讀取json
            with open(_file_path, "r", encoding="utf-8") as f:
                reader = json.load(f)

                for row in reader["data"][classIndex[entity_cls]]:
                    # 呼叫每個 class 自己的 from_csv
                    obj = newData(entity_cls,row)
                    records.append(obj)

        except FileNotFoundError:
            print(f"[警告] 找不到 {_file_path}，無法載入資料。")
        return records
    
    def update_json_id():
        # 寫入檔案
        with open(file_path, "r", encoding="utf-8") as f:
                reader = json.load(f)
                for ds in reader["data"]["Doctor"]:
                    ds["id"] += 1
                for ds in reader["data"]["Patient"]:
                    ds["id"] += 1
                for ds in reader["data"]["ClinicRoom"]:
                    ds["id"] += 1
                for ds in reader["data"]["DoctorClinicRelation"]:
                    ds["id"] += 1
                    ds["doctor"] += 1
                    ds["clinicRoom"] +=1
                for ds in reader["data"]["RegisterData"]:
                    ds["id"] += 1
                    ds["patient"] += 1
                    ds["doctor"] += 1
                
        # with open(out_file_path, 'w', encoding='utf-8') as f:
        #     json.dump(reader, f, ensure_ascii=False, indent=2)
        dump_custom_json(reader,file_path)

def _custom_json_str(obj, depth, max_depth, indent):
    """
    內部遞迴函式：負責將物件轉為混合縮排的字串
    """
    # 1. 產生當前層級的縮排空白
    space = " " * indent * depth
    child_space = " " * indent * (depth + 1)
    
   # 2. 【關鍵邏輯】
    # 如果深度超過 max_depth，或是非容器類別(不是dict/list)，
    # 就直接用標準 json.dumps 轉成單行字串 (Compact Mode)
    if depth >= max_depth or not isinstance(obj, (dict, list)):
        s = json.dumps(obj, ensure_ascii=False, separators=(', ', ': '))
        # 若是字典且非空，手動在 {} 內加入空格，例如 {"a":1} -> { "a":1 }
        if isinstance(obj, dict) and obj:
            return "{ " + s[1:-1] + " }"
        return s

    # 3. 處理 Dictionary (展開模式)
    if isinstance(obj, dict):
        if not obj: return "{}" # 空字典
        items = []
        for k, v in obj.items():
            key_str = json.dumps(k, ensure_ascii=False)
            val_str = _custom_json_str(v, depth + 1, max_depth, indent)
            items.append(f"{child_space}{key_str}: {val_str}")
        return "{\n" + ",\n".join(items) + "\n" + space + "}"

    # 4. 處理 List (展開模式)
    elif isinstance(obj, list):
        if not obj: return "[]" # 空陣列
        items = []
        for item in obj:
            val_str = _custom_json_str(item, depth + 1, max_depth, indent)
            items.append(f"{child_space}{val_str}")
        return "[\n" + ",\n".join(items) + "\n" + space + "]"

def dump_custom_json(data, filename, max_depth=3, indent=4):
    """
    主函式：將資料寫入 json 檔案，並套用客製化縮排
    :param data: 字典資料
    :param filename: 輸出的檔案名稱 (例如 'output.json')
    :param max_depth: 超過第幾層後開始不換行 (預設 3 適合你的案例)
    :param indent: 縮排格數
    """
    # 取得格式化後的字串
    json_content = _custom_json_str(data, depth=0, max_depth=max_depth, indent=indent)
    
    # 寫入檔案 (指定 utf-8 以支援中文)
    with open(filename, 'w', encoding='utf-8') as f:
        f.write(json_content)
    
    print(f"檔案已成功儲存為: {filename}")

# --- 測試資料 ---
my_data = {
    "status": "success",
    "code": 200,
    "data": {
        "RegisterStatus": [
            { "id": 0, "name": "未報到" },
            { "id": 1, "name": "已報到" },
            { "id": 2, "name": "已過號" },
            { "id": 3, "name": "已看診" }
        ],
        "Subject": [
            { "id": 0, "name": "心臟內科" },
            { "id": 1, "name": "復健科" }
        ],
        "Meta": {
            "Version": "1.0",
            "Tags": ["Hospital", "API"]
        }
    }
}


# json to csv 使用方法
# ------------------------------------------- #
#   必須在 NTUST_SE/Server 下執行才能定位到csv
#   >>  cd .\Server\
# ------------------------------------------- #


# from DataBase.DataManager import DataManager
# from DataBase.DataEntity import Room, Doctor, Patient, DoctorRoomAssociation, Appointment
# from DataBase.jsonLoader import json_loader

# dm = DataManager.getInstance()

# dm.entities[Room] = json_loader.load_from_json(Room)
# dm.entities[Doctor] = json_loader.load_from_json(Doctor)
# dm.entities[Patient] = json_loader.load_from_json(Patient)
# dm.entities[DoctorRoomAssociation] = json_loader.load_from_json(DoctorRoomAssociation)
# dm.entities[Appointment] = json_loader.load_from_json(Appointment)

# dm.save_csv()