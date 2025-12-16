from datetime import datetime
from DataBase.DataManager import DataManager
from DataBase.DataEntity import Room, Doctor, Patient, DoctorRoomAssociation, Appointment, AppointmentStatus
from typing import Tuple

# type checking
def is_positive_int(value) -> bool:
    return isinstance(value, int) and value >= 0

def is_non_empty_str(value) -> bool:
    return isinstance(value, str) and len(value.strip()) > 0

def is_bool(value) -> bool:
    return isinstance(value, bool)

def is_valid_room(data:dict)-> Tuple[bool, str]:
    required = ["name", "subject", "nowNumber", "isActive"]
    for r in required:
        if r not in data:
            return False, f"Missing field: {r}"
    if not is_non_empty_str(data["name"]):
        return False, "Invalid name: must be non-empty string"
    if not is_positive_int(data["subject"]):
        return False, "Invalid subject: must be positive integer"
    if not is_positive_int(data["nowNumber"]):
        return False, "Invalid nowNumber: must be positive integer"
    if not is_bool(data["isActive"]):
        return False, "Invalid isActive: must be boolean"
    return True, ""

def is_valid_doctor(data:dict)-> Tuple[bool, str]:
    required = ["name", "roomID"]
    for r in required:
        if r not in data:
            return False, f"Missing field: {r}"
    if not is_non_empty_str(data["name"]):
        return False, "Invalid name: must be non-empty string"
    if not is_positive_int(data["roomID"]):
        return False, "Invalid roomID: must be positive integer"
    
    # check roomID valid
    roomID = data["roomID"]
    max_room_id = max((room._id for room in DataManager.getInstance().get_all(Room)), default=0)
    if roomID < 1 or roomID > max_room_id:
        return False, f"Invalid roomID: must be between 1 and {max_room_id}"
    
    return True, ""

def is_valid_patient(data)-> Tuple[bool, str]:
    required = ["name", "humanId", "birthday", "gender"]
    for r in required:
        if r not in data:
            return False, f"Missing field: {r}"
    if not is_non_empty_str(data["name"]):
        return False, "Invalid name: must be non-empty string"
    if not is_non_empty_str(data["humanId"]):
        return False, "Invalid humanId: must be non-empty string"
    if not is_non_empty_str(data["birthday"]):
        return False, "Invalid birthday: must be non-empty string"
    if not is_non_empty_str(data["gender"]):
        return False, "Invalid gender: must be non-empty string"
    if data["gender"] not in ["male", "female", "other"]:
        return False, "Invalid gender: must be 'male', 'female', or 'other'"
    return True, ""

def is_valid_appointment(data:dict)-> Tuple[bool, str]:
    required = ["patientID", "doctorID", "time", "state"]
    for r in required:
        if r not in data:
            return False, f"Missing field: {r}"
        
    #check patient id in range
    if not is_positive_int(data["patientID"]):
        return False, "Invalid patientID: must be positive integer"
    max_patient_id = max((patient._id for patient in DataManager.getInstance().get_all(Patient)), default=0)
    if data["patientID"] < 1 or data["patientID"] > max_patient_id:
        return False, f"Invalid patientID: must be between 1 and {max_patient_id}"
    
    #check doctor id in range
    if not is_positive_int(data["doctorID"]):
        return False, "Invalid doctorID: must be positive integer"
    max_doctor_id = max((doctor._id for doctor in DataManager.getInstance().get_all(Doctor)), default=0)
    if data["doctorID"] < 1 or data["doctorID"] > max_doctor_id:
        return False, f"Invalid doctorID: must be between 1 and {max_doctor_id}"
    
    if not isinstance(data["time"], datetime):
        if not is_non_empty_str(data["time"]):
            return False, "Invalid time: must be non-empty string"
        
        try:
            datetime.fromisoformat(data["time"])
        except ValueError:
            return False, "Invalid time: ISO format string is not valid"    
    
    if not isinstance(data["state"], int) or data["state"] not in [status.value for status in AppointmentStatus]:
        return False, "Invalid state: must be a valid AppointmentStatus value"
    return True, ""
class ClinicService():
    def __init__(self):
        self.dataManager = DataManager.getInstance()
        
    def getAllRooms(self) -> list[Room]:
        print("ClinicService: getAllRooms called")
        # 直接回傳所有 Room 物件
        return self.dataManager.get_all(Room)
    
    def getRoomById(self, id: int) -> Room:
        result = None
        
        if id is not None and id >=1:
            print(f"ClinicService: getRoomById called with id={id}")
            result = self.dataManager.get_by_id(Room, id)
        else:
            print(f"ClinicService: getRoomById called with invalid id: {id}")
            
        return result

    def createRoom(self, data: dict)-> Tuple[bool, str]:
        print("ClinicService: createRoom called")
        valid, msg = is_valid_room(data)
        if not valid:
            print(f"Typecheck failed for Room: {msg}")
            return False, msg
        newRoom = Room(
            name=data["name"],
            subject=data["subject"],
            nowNumber=data["nowNumber"],
            isActive=data["isActive"]
        )
        self.dataManager.add(Room, newRoom)
        print(f"Service Created new room: {newRoom}")
        return True, ""

    def updateRoom(self, data: dict):
        if "id" not in data:
            return False, "Missing field: id"
        room = self.dataManager.get_by_id(Room, data["id"])
        if room is None:
            print(f"Room with id {data['id']} not found.")
            return False, "Room not found"
        
        room.name = data.get("name", room.name)
        room.subject = data.get("subject", room.subject)
        room.nowNumber = data.get("nowNumber", room.nowNumber)
        room.isActive = data.get("isActive", room.isActive)
                
        valid, msg = is_valid_room({
            "name": room.name,
            "subject": room.subject,
            "nowNumber": room.nowNumber,
            "isActive": room.isActive
        })
        
        if not valid:
            print(f"Typecheck failed for Room after creation: {msg}")
            return False, msg
        self.dataManager.update(Room, data["id"], room)
        print(f"Room updated: {room}")
        return True, ""

    def deleteRoom(self, roomID: int)-> bool:
        room = self.dataManager.get_by_id(Room, roomID)
        if room is None:
            print(f"Room with id {roomID} not found.")
            return False
        
        self.dataManager.delete(Room, roomID)
        return True

    def resetRoomNumber(self, roomID: int)-> bool:
        print("ClinicService: resetRoomNumber called")
        # 取得原本的 Room
        room = self.dataManager.get_by_id(Room, roomID)
        if room is None:
            print(f"Room with id {roomID} not found.")
            return False
        # 重設 nowNumber 為 0
        room.nowNumber = 0
        self.dataManager.update(Room, roomID, room)
        return True

    def updateRoomNumber(self, roomID: int, nowNumber: int):
        """Update room's nowNumber."""
        room = self.dataManager.get_by_id(Room, roomID)
        if room is None:
            print(f"Room with id {roomID} not found.")
            return False
        if not isinstance(nowNumber, int) or nowNumber < 0:
            print(f"Invalid nowNumber: {nowNumber}")
            return False
        room.nowNumber = nowNumber
        self.dataManager.update(Room, roomID, room)
        return True
    
class DoctorService():
    def __init__(self):
        self.dataManager = DataManager.getInstance()
        
    def getAllDoctors(self) -> Tuple[list[Doctor], list[DoctorRoomAssociation]]:
        print("DoctorService: getAllDoctors called")
        doctors = self.dataManager.get_all(Doctor)
        associations = self.dataManager.get_all(DoctorRoomAssociation)
        
        if doctors is None or associations is None:
            print("No doctors or associations found.")
            return None, None
            
        return doctors, associations
    
    def createDoctor(self, data: dict)-> Tuple[bool, str]:
        valid, msg = is_valid_doctor(data)
        if not valid:
            print(f"Typecheck failed for Doctor: {msg}")
            return False, msg
        newDoctor = Doctor(
            name=data["name"]
        )
        self.dataManager.add(Doctor, newDoctor)
        self.dataManager.add(DoctorRoomAssociation, DoctorRoomAssociation(
            doctor_id=newDoctor._id,
            room_id=data["roomID"]
        ))
        
        if "roomID" in data:
            #set room id nownumber to 0
            room = self.dataManager.get_by_id(Room, data["roomID"])
            if room is not None:
                room.nowNumber = 0
                self.dataManager.update(Room, room._id, room)
            
            #set other doctor room to unassign
            for assoc in self.dataManager.get_all(DoctorRoomAssociation):
                if assoc.room_id == data["roomID"] and assoc.doctor_id != newDoctor._id:
                    assoc.room_id = 0  # unassign
                    self.dataManager.update(DoctorRoomAssociation, assoc._id, assoc)
                
        print(f"New doctor created: {newDoctor}")
        return True, ""
        
    def updateDoctor(self, data: dict)-> Tuple[bool, str]:
        required = ["id"]
        for r in required:
            if r not in data:
                return False, f"Missing field: {r}"
            
        doctor = self.dataManager.get_by_id(Doctor, data["id"])
        if doctor is None:
            print(f"Doctor with id {data['id']} not found.")
            return False, "Doctor not found"
        
        doctor_room_assoc_list = self.dataManager.get_all(DoctorRoomAssociation)
        doctor_room_assoc = next((assoc for assoc in doctor_room_assoc_list if assoc.doctor_id == doctor.id), None)
        if doctor_room_assoc is None:
            print(f"No room association found for doctor id {doctor.id}.")
            return False, "Room association not found"
       
        doctor.name = data.get("name", doctor.name)
        doctor_room_assoc.room_id = data.get("roomID", doctor_room_assoc.room_id)
        
        valid, msg = is_valid_doctor({
            "name": doctor.name,
            "roomID": doctor_room_assoc.room_id
        })
        
        if not valid:
            print(f"Typecheck failed for Doctor during update: {msg}")
            return False, msg
        
        self.dataManager.update(Doctor, data["id"], doctor)
        self.dataManager.update(DoctorRoomAssociation, doctor_room_assoc._id, doctor_room_assoc)
        
        if "roomID" in data:
            #set room id nownumber to 0
            room = self.dataManager.get_by_id(Room, data["roomID"])
            if room is not None:
                room.nowNumber = 0
                self.dataManager.update(Room, room._id, room)
            
            #set other doctor room to unassign
            for assoc in self.dataManager.get_all(DoctorRoomAssociation):
                if assoc.room_id == data["roomID"] and assoc.doctor_id != doctor.id:
                    assoc.room_id = 0  # unassign
                    self.dataManager.update(DoctorRoomAssociation, assoc._id, assoc)
        print(f"Doctor updated: {doctor}")
        return True, ""
    
    def deleteDoctor(self, doctorID: int)-> bool:
        doctor = self.dataManager.get_by_id(Doctor, doctorID)
        doctor_room_assoc_list = self.dataManager.get_all(DoctorRoomAssociation)
        doctor_room_assoc = next((assoc for assoc in doctor_room_assoc_list if assoc.doctor_id == doctorID), None)
        if doctor is None:
            print(f"Doctor with id {doctorID} not found.")
            return False
        
        if doctor_room_assoc is not None:
            self.dataManager.delete(DoctorRoomAssociation, doctor_room_assoc._id)
        
        self.dataManager.delete(Doctor, doctorID)
        #self appointments associated to 0
        for appointment in self.dataManager.get_all(Appointment):
            if appointment.doctor_id == doctorID:
                appointment.doctor_id = 0
                self.dataManager.update(Appointment, appointment._id, appointment)
        return True
    
class PatientService():
    def __init__(self):
        self.dataManager = DataManager.getInstance()
        
    def getAllPatients(self) -> list[Patient]:
        print("PatientService: getAllPatients called")
        return self.dataManager.get_all(Patient)
    
    def createPatient(self, data: dict)-> Tuple[bool, str]:
        valid, msg = is_valid_patient(data)
        if not valid:
            print(f"Typecheck failed for Patient: {msg}")
            return False, msg
        newPatient = Patient(
            name=data["name"],
            human_id=data["humanId"],
            birthday=data["birthday"],
            gender=data["gender"]
        )
        self.dataManager.add(Patient, newPatient)
        print(f"New patient created: {newPatient}")
        return True, ""
        
    def updatePatient(self, data: dict)-> Tuple[bool, str]:
        if "id" not in data:
            return False, "Missing field: id"
        patient = self.dataManager.get_by_id(Patient, data["id"])
        if patient is None:
            print(f"Patient with id {data['id']} not found.")
            return False, "Patient not found"
        
        patient.name = data.get("name", patient.name)
        patient.human_id = data.get("humanId", patient.human_id)
        patient.birthday = data.get("birthday", patient.birthday)
        patient.gender = data.get("gender", patient.gender)
        
        valid, msg = is_valid_patient({
            "name": patient.name,
            "humanId": patient.human_id,
            "birthday": patient.birthday,
            "gender": patient.gender
        })
        
        if not valid:
            print(f"Typecheck failed for Patient during update: {msg}")
            return False, msg
        
        self.dataManager.update(Patient, data["id"], patient)
        print(f"Patient updated: {patient}")
        return True, ""
    
    def deletePatient(self, patientID: int)-> bool:
        patient = self.dataManager.get_by_id(Patient, patientID)
        if patient is None:
            print(f"patient id: {patientID} not found.")
            return False
        
        self.dataManager.delete(Patient, patientID)
        
        #delete appointments associated with patient
        for appointment in self.dataManager.get_all(Appointment):
            if appointment.patient_id == patientID:
                self.dataManager.delete(Appointment, appointment._id)
        return True
    
class AndroidService():
    def __init__(self):
        self.dataManager = DataManager.getInstance()
        
    def fetchClinicRoomData(self, clinicID: int) -> tuple[Room, list[Appointment]]:
        print(f"AndroidService: fetchClinicRoomData called id={clinicID}")
        room = self.dataManager.get_by_id(Room, clinicID)
        if room is None:
            print(f"Room with id {clinicID} not found.")
            return None, None
        
        registerData = self.dataManager.get_all(Appointment)
        
        if registerData is None:
            print("No appointment data found.")
            return room, None
        
        respondRegisterData = []
        doctor_room_assoc = self.dataManager.get_all(DoctorRoomAssociation)
        
        # filter by room id, doctor
        for reg in registerData:
            # get clinic from doctor_id from DoctorRoomAssociation
            reg_clinicID = 0
            for assoc in doctor_room_assoc:
                if assoc.doctor_id == reg.doctor_id:
                    reg_clinicID = assoc.room_id
                    break
                
            if reg_clinicID == clinicID:
                respondRegisterData.append(reg)
        return room, respondRegisterData
    
    def register(self, patientId: int, clinicRoomId: int) -> bool:
        print("AndroidService: register called")
        
        #find appointment by patientId and clinicRoomId
        all_appointments = self.dataManager.get_all(Appointment)
        appointment = None
        doctor_room_assoc = self.dataManager.get_all(DoctorRoomAssociation)
        appointment = next(
            (app for app in all_appointments if app.patient_id == patientId and 
             any(assoc.doctor_id == app.doctor_id and assoc.room_id == clinicRoomId for assoc in doctor_room_assoc)),
            None
        )
            
        if appointment is None:
            print(f"fail to find existing appointment for patient {patientId} in clinic room {clinicRoomId}.")
            
            return False
        
        if AppointmentStatus(appointment.state) == AppointmentStatus.Completed:
            print(f"Appointment for patient {patientId} in clinic room {clinicRoomId} already completed.")
            return False
        
        elif AppointmentStatus(appointment.state)  == AppointmentStatus.Skipped:
            print(f"Appointment for patient {patientId} in clinic room {clinicRoomId} is already skipped.")
            return True
        
        elif AppointmentStatus(appointment.state)  == AppointmentStatus.CheckedIn:
            print(f"Appointment for patient {patientId} in clinic room {clinicRoomId} is already checked in.")
            return False
        
        elif AppointmentStatus(appointment.state) == AppointmentStatus.NotCheckedIn:
            appointment.state = AppointmentStatus.CheckedIn.value
            self.dataManager.update(Appointment, appointment._id, appointment)
            print(f"Patient {patientId} successfully checked in to clinic room {clinicRoomId}.")
            return True

        else:
            print(f"Unknown appointment state for patient {patientId} in clinic room {clinicRoomId}.")
            return False
        
class AppointmentService():
    def __init__(self):
        self.dataManager = DataManager.getInstance()
        
    def getAllAppointments(self) -> list[Appointment]:
        print("AppointmentService: getAllAppointments called")
        return self.dataManager.get_all(Appointment)
    
    def createAppointment(self, data: dict)-> Tuple[bool, str]:
        valid, msg = is_valid_appointment(data)
        if not valid:
            print(f"Typecheck failed for Appointment: {msg}")
            return False, msg
        
        newAppointment = Appointment(
            patient_id=data["patientID"],
            doctor_id=data["doctorID"],
            time=data["time"],
            state=AppointmentStatus(data["state"]).value
        )
        self.dataManager.add(Appointment, newAppointment)
        print(f"New appointment created: {newAppointment}")
        return True, ""
    
    def updateAppointment(self, data: dict)-> Tuple[bool, str]:
        if "id" not in data:
            return False, "Missing field: id"
        appointment = self.dataManager.get_by_id(Appointment, data["id"])
        if appointment is None:
            print(f"Appointment with id {data['id']} not found.")
            return False, "Appointment not found"
        
        appointment.patient_id = data.get("patientID", appointment.patient_id)
        appointment.doctor_id = data.get("doctorID", appointment.doctor_id)
        appointment.state = data.get("state", appointment.state)
        
        if "time" in data:
            #convert str to datetime
            if isinstance(data["time"], str):
                try:
                    appointment.time = datetime.fromisoformat(data["time"])
                except ValueError:
                    return False, "Invalid time: ISO format string is not valid"
            else:
                appointment.time = data["time"]
        else:
            appointment.time = appointment.time
        
        valid, msg = is_valid_appointment({
            "patientID": appointment.patient_id,
            "doctorID": appointment.doctor_id,
            "time": appointment.time,
            "state": appointment.state
        })
        if not valid:
            print(f"Typecheck failed for Appointment: {msg}")
            #print appointment info for debug
            print(f"Appointment info: patient_id={appointment.patient_id}, doctor_id={appointment.doctor_id}, time={appointment.time}, state={appointment.state}")
            return False, msg
        
        self.dataManager.update(Appointment, data["id"], appointment)
        print(f"Appointment updated: {appointment}")
        return True, ""
    
    def deleteAppointment(self, appointmentID: int)-> bool:
        appointment = self.dataManager.get_by_id(Appointment, appointmentID)
        if appointment is None:
            print(f"Appointment with id {appointmentID} not found.")
            return False
        
        self.dataManager.delete(Appointment, appointmentID)
        return True
    
class RoomControlService():
    def __init__(self):
        self.dataManager = DataManager.getInstance()
        self.initializeRoomNumber()

    def initializeRoomNumber(self) -> Tuple[bool, str]:
        """
        Initialize the nowNumber for each room to the first appointment's order.
        If no appointments exist for a room, set nowNumber to 0.
        """
        try:
            rooms = self.dataManager.get_all(Room)
            if not rooms:
                return False, "No rooms found to initialize."

            for room in rooms:
                # Fetch appointments for the room
                _, registerData_filtered, _ = self.fetchClinicControl(room._id)

                if registerData_filtered and len(registerData_filtered) > 0:
                    # Set nowNumber to the first appointment's order
                    room.nowNumber = registerData_filtered[0].order
                else:
                    # No appointments, set nowNumber to 0
                    room.nowNumber = 0

                # Update the room in the database
                self.dataManager.update(Room, room._id, room)

            print("All room nowNumbers have been initialized to the first appointment's order.")
            return True, "Room numbers initialized successfully."
        except Exception as e:
            print(f"Error initializing room numbers: {e}")
            return False, str(e)

    def fetchClinicControl(self, clinic_id: int)-> tuple[Room | None, list[Appointment] | None, str]:
        """
        Fetch clinic room data with control rules:
        - Filters out CheckedIn (1) and Completed (3)
        - Moves Skipped (2) to the end of each doctor's queue, preserving order
        - Recomputes order (1-based) per doctor for response
        Returns (room, adjusted_register_list) or (None, None) if not found.
        """
        # check clinicID existence and type
        if clinic_id is None or not isinstance(clinic_id, int) or clinic_id < 1:
            return None, None, "Invalid clinic_id"
            
        room = self.dataManager.get_by_id(Room, clinic_id)
        if room is None:
            print(f"RoomControlService: fetchClinicControl - room {clinic_id} not found")
            return None, None, f"Room with id {clinic_id} not found"

        registerData = self.dataManager.get_all(Appointment)
        if registerData is None:
            registerData = []

        doctor_room_assoc = self.dataManager.get_all(DoctorRoomAssociation)
        doctor_id = next((assoc.doctor_id for assoc in doctor_room_assoc if assoc.room_id == clinic_id), None)
        
        if doctor_id is None:
            print(f"RoomControlService: fetchClinicControl - no doctors assigned to room {clinic_id}")
            return None, None, f"No doctors assigned to room {clinic_id}"

        # filter by doctor_id
        registerData_filtered = []
        for reg in registerData:
            if reg.doctor_id == doctor_id:
                registerData_filtered.append(reg)
                
        #sort by time
        registerData_filtered = sorted(registerData_filtered, key=lambda r: r.time)
        
        #add order number for each appointment
        for idx, r in enumerate(registerData_filtered, start=1):
            r.order = idx

        waitList = []
        passedList = []
        for idx, r in enumerate(registerData_filtered):
            if AppointmentStatus(r.state) == AppointmentStatus.Skipped:
                passedList.append(r)
                
            elif AppointmentStatus(r.state) == AppointmentStatus.CheckedIn or AppointmentStatus(r.state) == AppointmentStatus.NotCheckedIn:
                waitList.append(r)
                
        registerData_filtered = waitList + passedList
        return room, registerData_filtered, ""

    def gotoRegister(self, clinic_id: int, RegisterDataOrderNumber: int) -> Tuple[bool, str]:
        # 基本資料檢查（服務層保守檢查，控制器已做一次）
        if clinic_id is None or not isinstance(clinic_id, int) or clinic_id < 1:
            return False, "ClinicRoom id is required and must be >= 1"
        if RegisterDataOrderNumber is None or not isinstance(RegisterDataOrderNumber, int):
            return False, "RegisterData order number is required"
        
        room = self.dataManager.get_by_id(Room, clinic_id)
        if room is None:
            return False, f"Room with id {clinic_id} not found"

        # Use fetchClinicControl to get register data
        room, registerData_filtered, msg = self.fetchClinicControl(clinic_id)
        if room is None:
            return False, msg

        # 找到目標掛號
        target = next((r for r in registerData_filtered if r.order == RegisterDataOrderNumber), None)
        if target is None:
            return False, f"RegisterData order number {RegisterDataOrderNumber} not found in room {clinic_id}"
    
        # 更新房間的 nowNumber
        room.nowNumber = target.order
        self.dataManager.update(Room, clinic_id, room)

        return True, ""
