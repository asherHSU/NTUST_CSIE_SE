"""
API 路由定義
定義 Flask 應用程式的路由
""" 
from pathlib import Path
from flask import Blueprint, jsonify, request
import asyncio
import os
import json
from DataBase.DataEntity import Room, Doctor, Patient, DoctorRoomAssociation, AppointmentStatus, SubjectIdMap_zh
from service import ClinicService, DoctorService, PatientService, AndroidService, RoomControlService
from service import AppointmentService

# 將 BASE_DIR 設為此檔案所在的 server 資料夾
BASE_DIR = Path(__file__).resolve().parent
task_queue = asyncio.Queue()
processing = False

clinic_handler = ClinicService()
doctor_handler = DoctorService()
patient_handler = PatientService()
android_service = AndroidService()
appointment_service = AppointmentService()
roomControl_service = RoomControlService()

async def process_queue():
    """Process tasks in FIFO order (one by one)."""
    global processing
    if processing:
        return
    processing = True

    while not task_queue.empty():
        client_id, data = await task_queue.get()
        print(f"Processing task from client {client_id} ...")

        await asyncio.sleep(2)

        print(f"Finished task from {client_id}")
        task_queue.task_done()

    processing = False

def create_api_routes() -> Blueprint:
    """創建 API 路由藍圖"""
    api_bp = Blueprint('api', __name__, url_prefix='/api/v1')

    # -------------------- 基本 ---------------------------
    @api_bp.route('/', methods=['GET'])
    def root():
        """根端點"""
        return jsonify({
            "message": "軟工Project API",
            "version": "v1"
        }), 200

    @api_bp.route('/health', methods=['GET'])
    def health_check():
        """健康檢查端點"""
        return jsonify({
            "status": "healthy",
            "message": "Data collector API is running"
        }), 200

    # -------------------- 取得所有資料 --------------------
    @api_bp.route('/allData/get', methods=['GET'])
    def get_all_data():
        import json
        register_status_list = {
            "RegisterStatus": [
            {"id": 0, "name": "未報到"},
            {"id": 1, "name": "已報到"},
            {"id": 2, "name": "已過號"},
            {"id": 3, "name": "已看診"}
            ]
        }
        
        subject_list = {
            "Subject": [
            {"id": id, "name": name_zh}
            for name_zh, id in SubjectIdMap_zh.items()
            ]
        }
        
        doctor_list = {
            "Doctor": [
            {"id": doctor.id, "name": doctor.name}
            for doctor in doctor_handler.getAllDoctors()[0]
            ]
        }
        
        patient_list = {
            "Patient": [
            {
                "id": patient.id,
                "name": patient.name,
                "humanId": patient.human_id,
                "birthday": patient.birthday,
                "gender": patient.gender
            }
            for patient in patient_handler.getAllPatients()
            ]
        }
        
        room_list = {
            "ClinicRoom": [
            {
                "id": room.id,
                "name": room.name,
                "subject": room.subject,
                "nowNumber": room.nowNumber,
                "isActive": room.isActive
            }
            for room in clinic_handler.getAllRooms()
            ]
        }
        
        doctor_clinic_association_list = {
            "DoctorClinicRelation": [
            {
                "id": assoc._id,
                "doctor": assoc.doctor_id,
                "clinicRoom": assoc.room_id
            }
            for assoc in doctor_handler.getAllDoctors()[1]
            ]
        }
        
        register_list = {
            "RegisterData": [
                {
                    "id": register._id,
                    "patientId": register.patient_id,
                    "doctorId": register.doctor_id,
                    "time": register.time.isoformat() if hasattr(register.time, 'isoformat') else str(register.time),
                    "registerStatus": register.state.value if hasattr(register.state, 'value') else register.state
                }
                for register in appointment_service.getAllAppointments()
            ]
        }
        
        #get register_list from initial data json file
        target = (BASE_DIR / 'DataBase/DataSet/initData.json').resolve()
        with target.open('r', encoding='utf-8') as f:
            data = json.load(f)
            register_list = {
                "RegisterData": data.get("data").get("RegisterData", [])
            }
        
        #check data not none
        if not all([register_status_list, subject_list, doctor_list, patient_list, room_list, doctor_clinic_association_list, register_list]):
            return jsonify({
                "status": "error",
                "message": "Failed to fetch all data"
            }), 400
        
        result = jsonify({
            "status": "success",
            "code": 200,
            "data": {
            **register_status_list,
            **subject_list,
            **doctor_list,
            **patient_list,
            **room_list,
            **doctor_clinic_association_list,
            **register_list
            }
        })
        
        #print(json.dumps(result.get_json(), ensure_ascii=False, indent=4))
        return result, 200
    
    
    @api_bp.route('/android/allData/get', methods=['GET'])
    def get_android_all_data():
        import json
        register_status_list = {
            "RegisterStatus": [
            {"id": 0, "name": "未報到"},
            {"id": 1, "name": "已報到"},
            {"id": 2, "name": "已過號"},
            {"id": 3, "name": "已看診"}
            ]
        }
        
        subject_list = {
            "Subject": [
            {"id": id, "name": name_zh}
            for name_zh, id in SubjectIdMap_zh.items()
            ]
        }
        
        doctor_list = {
            "Doctor": [
            {"id": doctor.id, "name": doctor.name}
            for doctor in doctor_handler.getAllDoctors()[0]
            ]
        }
        
        patient_list = {
            "Patient": [
            {
                "id": patient.id,
                "name": patient.name,
                "humanId": patient.human_id,
                "birthday": patient.birthday,
                "gender": patient.gender
            }
            for patient in patient_handler.getAllPatients()
            ]
        }
        
        doctor_assoc_ids = {assoc.room_id for assoc in doctor_handler.getAllDoctors()[1]}
        room_list = {
            "ClinicRoom": [
            {
                "id": room.id,
                "name": room.name,
                "subject": room.subject,
                "nowNumber": room.nowNumber,
                "isActive": room.isActive
            }
            for room in clinic_handler.getAllRooms()
            if room.id in doctor_assoc_ids
            ]
        }
        
        doctor_clinic_association_list = {
            "DoctorClinicRelation": [
            {
            "id": assoc._id,
            "doctor": assoc.doctor_id,
            "clinicRoom": assoc.room_id
            }
            for assoc in doctor_handler.getAllDoctors()[1] if assoc.room_id != 0 and assoc.doctor_id != 0
            ]
        }
        
        doctor_assoc_ids = {assoc.doctor_id for assoc in doctor_handler.getAllDoctors()[1]}
        register_list = {
            "RegisterData": [
            {
            "id": register._id,
            "patient": register.patient_id,
            "doctor": register.doctor_id,
            "time": register.time.isoformat() if hasattr(register.time, 'isoformat') else str(register.time),
            "registerStatus": register.state.value if hasattr(register.state, 'value') else register.state
            }
            for register in appointment_service.getAllAppointments() if register.patient_id != 0 and register.doctor_id != 0 and register.doctor_id in doctor_assoc_ids
            ]
        }
        
        #check data not none
        if not all([register_status_list, subject_list, doctor_list, patient_list, room_list, doctor_clinic_association_list, register_list]):
            return jsonify({
                "status": "error",
                "message": "Failed to fetch all data"
            }), 400
        
        result = jsonify({
            "status": "success",
            "code": 200,
            "data": {
            **register_status_list,
            **subject_list,
            **doctor_list,
            **patient_list,
            **room_list,
            **doctor_clinic_association_list,
            **register_list
            }
        })
        #print(json.dumps(result.get_json(), ensure_ascii=False, indent=4))
        return result, 200
    # -------------------- Android 端 --------------------
    @api_bp.route('/android/checkin', methods=['POST']) # 報到
    def android_checkin():
        payload = request.get_json()
        #print(f"Received payload: {payload}")
        patientId = payload.get("data", {}).get("Patient", {}).get("id")
        clinicRoomId = payload.get("data", {}).get("ClinicRoom", {}).get("id")
        
        #check patientId and clinicRoomId existence and type
        if patientId is None or clinicRoomId is None:
            return jsonify({
                "status": "error",
                "message": "patientId or clinicRoomId is required"
            }), 400
            
        if not isinstance(patientId, int) or not isinstance(clinicRoomId, int):
            return jsonify({
                "status": "error",
                "message": "patientId and clinicRoomId must be integers"
            }), 400
        
        #pass to service
        result = android_service.register(patientId, clinicRoomId)
        if result: #success
            return jsonify({
                "status": "success",
                "received": payload
            }), 200
        else: #failed
            return jsonify({
                "status": "error",
                "message": "failed to check-in"
            }), 400
            
    @api_bp.route('/android/fetchClinicRoomList', methods=['GET']) # 取得診間列表
    def android_get_clinic_room_list():
        clinics_response = clinic_handler.getAllRooms()

        # 處理資料
        doctor_assoc_ids = {assoc.room_id for assoc in doctor_handler.getAllDoctors()[1]}
        result_data = {
            "ClinicRoom": [
            {
            "id": clinic.id,
            "name": clinic.name,
            "subject": clinic.subject,
            "nowNumber": clinic.nowNumber,
            "isActive": clinic.isActive
            }
            for clinic in clinics_response if clinic.id in doctor_assoc_ids
            ]
        }

        return jsonify({
            "status": "success",
            "data": result_data 
        }), 200
        
    @api_bp.route('/android/fetchClinic', methods=['POST']) # 取得診間資訊及掛號資料
    def android_get_clinic():
        payload = request.get_json()
        clinicID = payload.get("data", {}).get("ClinicRoom", {}).get("id")
        
        # check clinicID existence and type
        if clinicID is None or not isinstance(clinicID, int) or clinicID < 1:
            return jsonify({
                "status": "error",
                "message": "ClinicRoom id is required and must be >= 1"
            }), 400
        
        #pass to service
        ClinicRoom, RegisterData = android_service.fetchClinicRoomData(clinicID)
        
        #check result vaild
        if ClinicRoom is None or RegisterData is None:
            return jsonify({
                "status": "error",
                "message": "fetch_response not found"
            }), 400
            
        result = jsonify({
            "status": "success",
            "code": 200,
            "data": {
            "ClinicRoom": {
                "id": ClinicRoom._id,
                "subject": ClinicRoom.subject,
                "nowNumber": ClinicRoom.nowNumber,
                "isActive": ClinicRoom.isActive,
                'name': ClinicRoom.name
            },
            "RegisterData": [
                {
                    "id": register._id,
                    "patient": register.patient_id,
                    "doctor": register.doctor_id,
                    "time": register.time.isoformat() if hasattr(register.time, 'isoformat') else str(register.time),
                    "registerStatus": register.state.value if hasattr(register.state, 'value') else register.state,
                    "order": getattr(register, "order", None)
                }
                for register in RegisterData
                if register.patient_id != 0 and register.doctor_id != 0
            ]
            }
        })
        
        #print(json.dumps(result.get_json(), ensure_ascii=False, indent=4))
        return result, 200

    # -------------------- Admin 醫師頁面 --------------------
    @api_bp.route('/admin/doctors/get', methods=['GET'])
    def get_doctors():
        doctor_response, associations_response = doctor_handler.getAllDoctors()
        clinic_response = clinic_handler.getAllRooms()
        
        if doctor_response is None:
            return jsonify({
                "status": "error",
                "message": "Failed to fetch doctors, doctor_response is None"
            }), 400
        
        if associations_response is None:
            return jsonify({
                "status": "error",
                "message": "Failed to fetch doctor-room associations, associations_response is None"
            }), 400
        
        if clinic_response is None:
            return jsonify({
                "status": "error",
                "message": "Failed to fetch clinic rooms, clinic_response is None"
            }), 400

        # 直接回傳 service.py getAllDoctors() 的格式（包含 id）
        result_data = []
        for doctor in doctor_response:
            roomid = next((assoc.room_id for assoc in associations_response if assoc.doctor_id == doctor._id), None)
            subject = next((room.subject for room in clinic_response if room._id == roomid), None)
            
            if subject is None or roomid is None:
                print(f"Warning: No room found for doctor id {doctor._id}")
                subject = 0
                roomid = 0
                
            result_data.append({
                "id": doctor._id,
                "name": doctor.name,
                "subject": subject,
                "clinicRoom": roomid
            })

        return jsonify({
            "status": "success",
            "code": 200,
            "data": result_data
        }), 200

    @api_bp.route('/admin/doctors/create', methods=['POST'])
    def create_doctor():
        # print("API: create_doctor called")
        payload = request.get_json()
        
        #pass to service
        isSuccess, msg = doctor_handler.createDoctor(payload.get("data", {}).get("Doctor", {}))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to create doctor: {msg}"
            }), 400
            
        else:
            return jsonify({
                "status": "created",
                "doctor": payload.get("data", {}).get("Doctor", {})
            }), 201

    @api_bp.route('/admin/doctors/update', methods=['PUT'])
    def update_doctor():
        payload = request.get_json()
        print(f"Received payload for update_doctor: {payload}")
        
        #pass to service
        isSuccess, msg = doctor_handler.updateDoctor(payload.get("data", {}).get("Doctor", {}))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to update Doctor: {msg}"
            }), 400
            
        else:
            return jsonify({
                "status": "updated",
                "doctor": payload.get("data", {}).get("Doctor", {})
            }), 201

    @api_bp.route('/admin/doctors/delete', methods=['DELETE'])
    def delete_doctor():
        payload = request.get_json()
        
        isSuccess = doctor_handler.deleteDoctor(payload.get("data", {}).get("Doctor", {}).get("id"))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": "Failed to delete doctor"
            }), 400
            
        else:
            return jsonify({
                "status": "deleted",
                "doctor": payload.get("data", {}).get("Doctor", {})
            }), 201

    # -------------------- Admin 病患頁面 --------------------
    @api_bp.route('/admin/patients/get', methods=['GET'])
    def get_patients():
        response = patient_handler.getAllPatients()

        # 處理資料
        result_data = []
        for patient in response:
            result_data.append({
                "id": patient.id,           # 數字 ID
                "name": patient.name,       # 數字 Name
                "human_id": patient.human_id,
                "birthday": patient.birthday, 
                "gender" : patient.gender
            })

        return jsonify({
            "status": "success",
            "data": result_data 
        }), 200
        
    @api_bp.route('/admin/patients/create', methods=['POST'])
    def create_patient():
        payload = request.get_json()
        
        #pass to service
        isSuccess, msg = patient_handler.createPatient(payload.get("data", {}).get("Patient", {}))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to create patient: {msg}"
            }), 400
            
        else:
            return jsonify({
                "status": "created",
                "patient": payload.get("data", {}).get("Patient", {})
            }), 201

    @api_bp.route('/admin/patients/update', methods=['PUT'])
    def update_patient():
        payload = request.get_json()
        
        #pass to service
        isSuccess, msg = patient_handler.updatePatient(payload.get("data", {}).get("Patient", {}))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to update Patient: {msg}"
            }), 400
            
        else:
            return jsonify({
                "status": "updated",
                "patient": payload.get("data", {}).get("Patient", {})
            }), 201

    @api_bp.route('/admin/patients/delete', methods=['DELETE'])
    def delete_patient():
        payload = request.get_json()
        
        isSuccess = patient_handler.deletePatient(payload.get("data", {}).get("Patient", {}).get("id"))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": "Failed to delete Patient"
            }), 400
            
        else:
            return jsonify({
                "status": "deleted",
                "patient": payload.get("data", {}).get("Patient", {})
            }), 201


    # -------------------- Admin 掛號頁面 --------------------
    @api_bp.route('/admin/registrations/get', methods=['GET'])
    def get_registrations():
        appointments = appointment_service.getAllAppointments()
        patients = patient_handler.getAllPatients()
        patient_map = {p.id: p.name for p in patients}

        result_data = []
        for app in appointments:
            result_data.append({
                "id": app._id,
                "patientID": app.patient_id,
                "patient_name": patient_map.get(app.patient_id, "Unknown"),
                "doctorID": app.doctor_id,
                "time": app.time.isoformat() if hasattr(app.time, 'isoformat') else str(app.time),
                "state": app.state.value if hasattr(app.state, 'value') else app.state
            })
        return jsonify({
            "status": "success",
            "data": result_data
        }), 200

    @api_bp.route('/admin/registrations/create', methods=['POST'])
    def create_registration():
        payload = request.get_json()
        reg_data = payload.get("data", {}).get("RegisterData", {})
        isSuccess, msg = appointment_service.createAppointment(reg_data)
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to create registration: {msg}"
            }), 400
        else:
            return jsonify({
                "status": "success",
                "registration": reg_data
            }), 201

    @api_bp.route('/admin/registrations/update', methods=['PUT'])
    def update_registration():
        payload = request.get_json()
        reg_data = payload.get("data", {}).get("RegisterData", {})
        isSuccess, msg = appointment_service.updateAppointment(reg_data)
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to update registration: {msg}"
            }), 400
        else:
            return jsonify({
                "status": "success",
                "registration": reg_data
            }), 200

    @api_bp.route('/admin/registrations/delete', methods=['DELETE'])
    def delete_registration():
        payload = request.get_json()
        reg_id = payload.get("data", {}).get("RegisterData", {}).get("id")
        isSuccess = appointment_service.deleteAppointment(reg_id)
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": "Failed to delete registration"
            }), 400
        else:
            return jsonify({
                "status": "deleted",
                "registration_id": reg_id
            }), 200

    # -------------------- Admin 診間頁面 --------------------
    @api_bp.route('/admin/clinics/get', methods=['GET'])
    def get_all_clinics():
        clinics_response = clinic_handler.getAllRooms()

        # 處理資料
        result_data = []
        for clinic in clinics_response:
            result_data.append({
                "id": clinic.id,     
                "name": clinic.name,   
                "department": clinic.subject, #Subject之後改成int傳輸
                "currentNumber": clinic.nowNumber,
                "status": "active" if clinic.isActive else "inactive"
            })

        return jsonify({
            "status": "success",
            "data": result_data 
        }), 200
    
    @api_bp.route('/admin/clinics/create', methods=['POST'])
    def create_clinic():
        # print("API: create_clinic called")
        payload = request.get_json()
        
        #pass to service
        isSuccess, msg = clinic_handler.createRoom(payload.get("data", {}).get("ClinicRoom", {}))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to create clinic room: {msg}"
            }), 400
            
        else:
            return jsonify({
                "status": "created",
                "clinic": payload.get("data", {}).get("ClinicRoom", {})
            }), 201

    @api_bp.route('/admin/clinics/update', methods=['PUT'])
    def update_clinic():
        # print("API: update_clinic called")
        payload = request.get_json()
        
        #pass to service
        isSuccess, msg = clinic_handler.updateRoom(payload.get("data", {}).get("ClinicRoom", {}))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": f"Failed to update clinic room: {msg}"
            }), 400
            
        else:
            return jsonify({
                "status": "updated",
                "clinic": payload.get("data", {}).get("ClinicRoom", {})
            }), 201

    @api_bp.route('/admin/clinics/delete', methods=['DELETE'])
    def delete_clinic():
        # print("API: delete_clinic called")
        payload = request.get_json()
        
        #pass to service
        isSuccess = clinic_handler.deleteRoom(payload.get("data", {}).get("ClinicRoom", {}).get("id"))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": "Failed to delete clinic room"
            }), 400
            
        else:
            return jsonify({
                "status": "deleted",
                "clinic": payload.get("data", {}).get("ClinicRoom", {})
            }), 201

    @api_bp.route('/admin/clinics/reset', methods=['POST'])
    def reset_clinic():
        # print("API: reset_clinic called")
        payload = request.get_json()
        
        #pass to service
        isSuccess = clinic_handler.resetRoomNumber(payload.get("data", {}).get("ClinicRoom", {}).get("id"))
        
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": "Failed to reset clinic room"
            }), 400
            
        else:
            return jsonify({
                "status": "reset",
                "clinic": payload.get("data", {}).get("ClinicRoom", {})
            }), 201

    # -------------------- Admin 診間控制頁面 --------------------
    @api_bp.route('/admin/clinic-control/get', methods=['POST'])
    def room_control_get():
        payload = request.get_json()
        clinic_id = payload.get("data", {}).get("ClinicRoom", {}).get("id")
        
        # fetch register data for this room
        ClinicRoom, RegisterData, error_msg = roomControl_service.fetchClinicControl(clinic_id)
        if RegisterData is None:
            RegisterData = []
            
        if ClinicRoom is None or RegisterData is None:
            return jsonify({
                "status": "error",
                "message": error_msg or "fetchClinicControl returned None"
            }), 400
        
        # format response according to expected JSON structure
        result = jsonify({
            "status": "success",
            "code": 200,
            "data": {
                "clinicRoom": {
                    "id": ClinicRoom.id,
                    "name": ClinicRoom.name,
                    "subject": ClinicRoom.subject,
                    "nowNumber": ClinicRoom.nowNumber,
                    "isActive": ClinicRoom.isActive
                },
                "registerData": [
                    {
                        "id": register._id,
                        "patient": register.patient_id,
                        "doctor": register.doctor_id,
                        "time": register.time.isoformat() if hasattr(register.time, 'isoformat') else str(register.time),
                        "state": register.state.value if hasattr(register.state, 'value') else register.state,
                        "order": register.order
                    }
                    for register in RegisterData
                ]
            }
        })
        
        return result, 200

    @api_bp.route('/admin/clinic-control/changeRegisterState', methods=['PUT'])
    def change_register_state():
        payload = request.get_json()
        register_id = payload.get("data", {}).get("RegisterData", {}).get("id")
        state = payload.get("data", {}).get("RegisterData", {}).get("state")
        isSuccess = appointment_service.updateAppointment({
            "id": register_id,
            "state": state
        })
        if not isSuccess:
            return jsonify({
                "status": "error",
                "message": "Failed to change register state"
            }), 400
        else:
            return jsonify({
                "status": "success",
                "register": payload.get("data", {}).get("RegisterData", {})
            }), 200
            
    @api_bp.route('/admin/clinic-control/gotoRegister', methods=['PUT'])
    def goto_register():
        payload = request.get_json()
        clinic_id = payload.get("data", {}).get("ClinicRoomId")
        target_register_id = payload.get("data", {}).get("RegisterDataOrderNumber")

        # 控制器層基本驗證
        if clinic_id is None or not isinstance(clinic_id, int) or clinic_id < 1:
            return jsonify({"status": "error", "message": "ClinicRoomId is required and must be >= 1"}), 400
        if target_register_id is None or not isinstance(target_register_id, int):
            return jsonify({"status": "error", "message": "RegisterDataId is required"}), 400

        # 呼叫服務層執行核心邏輯
        isSuccess, msg = roomControl_service.gotoRegister(clinic_id, target_register_id)
        if not isSuccess:
            return jsonify({"status": "error", "message": msg}), 400

        return jsonify({"status": "success", "code": 200}), 200

    return api_bp