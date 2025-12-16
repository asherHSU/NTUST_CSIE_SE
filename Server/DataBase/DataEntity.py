from dataclasses import dataclass
from datetime import datetime, timezone # for 掛號資料 time
from enum import Enum

# =============================
# Subject: enum 
# =============================
class Subject:
    Cardiology = 0          #心臟內科
    Rehabilitation = 1      #復健科
    FamilyMedicine = 2      #家醫科
    Pediatrics = 3          #小兒科
    Dermatology = 4         #皮膚科
    Neurosurgery = 5        #神經外科
    Geriatrics = 6          #老年醫學科

# =============================
# SubjectIdMap 科別對照表(英、中) 
# =============================
SubjectIdMap_en = {
    "Cardiology" : 0,          #心臟內科
    "Rehabilitation" : 1,      #復健科
    "FamilyMedicine" : 2,     #家醫科
    "Pediatrics" : 3,          #小兒科
    "Dermatology" : 4,         #皮膚科
    "Neurosurgery" : 5,        #神經外科
    "Geriatrics" : 6,          #老年醫學科
}
SubjectIdMap_zh = {
    "心臟內科" : 0,   
    "復健科" : 1,    
    "家醫科" : 2,   
    "小兒科" : 3,     
    "皮膚科" : 4,  
    "神經外科" : 5,
    "老年醫學科" : 6,
}


# =============================
# AppointmentStatus: enum
# =============================
class AppointmentStatus(Enum):
    NotCheckedIn = 0   # 未報到
    CheckedIn = 1      # 已報到
    Skipped = 2        # 過號
    Completed = 3       # 已看診

# =============================
# Room
# =============================
@dataclass
class Room:
    _id : int
    name: str
    subject: int
    nowNumber: int
    isActive: bool
    # doctor: Doctor # Doctor 尚未實作

    @property
    def id(self):
        return self._id  # 只提供讀取，外部無法修改
    
    def __init__(self, name: str, subject: int, nowNumber: int, isActive: bool,
                  _token:object | None = None, _id: int | None = None,):
        
        # 區分是由 DataManager 建立還是外部建立
        if _token is None:
            if _id is not None:
                raise ValueError("ID cannot be provided when creating Room externally.")
            _id = 0  # 會由 DataManager 指派 # ID由1開始記錄
        else:
            from DataBase.csvLoader import csv_loader # 避免循環引用
            if _token is not csv_loader._SECRET: # 只有 csvLoader 可以建立有正確ID的Room
                raise PermissionError("Room can only be created by RoomManager.")
            if _id is None:
                raise ValueError("ID must be provided when creating Room from DataManager.")
        self._id = _id
        self.name = name
        self.subject = subject
        self.nowNumber = nowNumber
        self.isActive = isActive

    @classmethod
    def from_csv(cls,secret: object, data: dict):
        """factory：讓 CSVLoader 能產生 Room"""
        return cls(
            _token=secret,
            _id=int(data["id"]),
            name=data["name"],
            subject=int(data["subject"]),
            nowNumber=int(data["nowNumber"]),
            isActive=data["isActive"].lower() == "true"
        )

    def to_dict(self):
        return {
            "id": self._id,
            "name": self.name,
            "subject": self.subject,
            "nowNumber": self.nowNumber,
            "isActive": self.isActive
        }
     
# =============================
# Patient
# =============================
@dataclass
class Patient:
    _id: int
    name: str
    human_id: str  # 身分證字號或其他 ID
    birthday: str
    gender: str

    @property
    def id(self):
        return self._id

    def __init__(self, name: str, human_id: str, birthday: str, gender: str,
                 _token: object | None = None, _id: int | None = None):

        if _token is None:
            if _id is not None:
                raise ValueError("ID cannot be provided when creating Patient externally.")
            _id = 0
        else:
            from DataBase.csvLoader import csv_loader
            if _token is not csv_loader._SECRET:
                raise PermissionError("Patient can only be created by CSVLoader with SECRET.")
            if _id is None:
                raise ValueError("ID must be provided when creating Patient from CSVLoader.")
        
        self._id = _id
        self.name = name
        self.human_id = human_id
        self.birthday = birthday
        self.gender = gender

    @classmethod
    def from_csv(cls, secret: object, data: dict):
        return cls(
            _token=secret,
            _id=int(data["id"]),
            name=data["name"],
            human_id=data["human_id"],
            birthday=data["birthday"],
            gender=data["gender"]
        )

    def to_dict(self):
        return {
            "id": self._id,
            "name": self.name,
            "human_id": self.human_id,
            "birthday": self.birthday,
            "gender": self.gender
        }


# =============================
# Doctor
# =============================
@dataclass
class Doctor:
    _id: int
    name: str

    @property
    def id(self):
        return self._id

    def __init__(self, name: str,
                 _token: object | None = None, _id: int | None = None):

        if _token is None:
            if _id is not None:
                raise ValueError("ID cannot be provided when creating Doctor externally.")
            _id = 0
        else:
            from DataBase.csvLoader import csv_loader
            if _token is not csv_loader._SECRET:
                raise PermissionError("Doctor can only be created by CSVLoader with SECRET.")
            if _id is None:
                raise ValueError("ID must be provided for internal Doctor creation.")

        self._id = _id
        self.name = name

    @classmethod
    def from_csv(cls, secret: object, data: dict):
        return cls(
            _token=secret,
            _id=int(data["id"]),
            name=data["name"]
        )

    def to_dict(self):
        return {
            "id": self._id,
            "name": self.name
        }


# =============================
# DoctorRoomAssociation
# =============================
@dataclass
class DoctorRoomAssociation:
    _id: int
    doctor_id: int  # doctor_id ( 0 表示無效ID or null )
    room_id: int    # room_id   ( 0 表示無效ID or null )

    @property
    def id(self):
        return self._id

    def __init__(self, doctor_id: int, room_id: int,
                 _token: object | None = None, _id: int | None = None):

        if _token is None:
            if _id is not None:
                raise ValueError("ID cannot be provided when creating association externally.")
            _id = 0
        else:
            from DataBase.csvLoader import csv_loader
            if _token is not csv_loader._SECRET:
                raise PermissionError("Association can only be created internally.")
            if _id is None:
                raise ValueError("ID must be provided for internal association creation.")

        self._id = _id
        self.doctor_id = doctor_id
        self.room_id = room_id

    @classmethod
    def from_csv(cls, secret: object, data: dict):
        return cls(
            _token=secret,
            _id=int(data["id"]),
            doctor_id=int(data["doctor_id"]),
            room_id=int(data["room_id"])
        )

    def to_dict(self):
        return {
            "id": self._id,
            "doctor_id": self.doctor_id,
            "room_id": self.room_id
        }
    

# =============================
# Appointment
# =============================
@dataclass
class Appointment:
    _id : int
    patient_id : int
    doctor_id : int
    time : datetime
    state : AppointmentStatus
    order: int | None = None

    @property
    def id(self):
        return self._id

    def __init__(self, patient_id: int, doctor_id: int, time: str, state: AppointmentStatus,
                 _token: object | None = None, _id: int | None = None):

        if _token is None:
            if _id is not None:
                raise ValueError("ID cannot be provided when creating association externally.")
            _id = 0
        else:
            from DataBase.csvLoader import csv_loader
            if _token is not csv_loader._SECRET:
                raise PermissionError("Association can only be created internally.")
            if _id is None:
                raise ValueError("ID must be provided for internal association creation.")

        self._id = _id
        self.patient_id = patient_id
        self.doctor_id = doctor_id
        # str to datetime exp : 2025-11-16T10:05:00+08:00 -> ISO 8601 標準格式
        self.time = datetime.fromisoformat(time)
        self.state = state
        self.order = None

    @classmethod
    def from_csv(cls, secret: object, data: dict):
        return cls(
            _token=secret,
            _id=int(data["id"]),
            patient_id=int(data["patient_id"]),
            doctor_id=int(data["doctor_id"]),
            time=str(data["time"]),
            state=int(data["state"])
        )

    def to_dict(self):
        return {
            "id": self._id,
            "patient_id":self.patient_id,
            "doctor_id": self.doctor_id,
            "time": self.time,
            "state":self.state
        }