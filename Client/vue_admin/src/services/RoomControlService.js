import { RoomApi } from '../api/RoomApi'
import { RegistrationApi } from '../api/RegistrationApi'
import { DataApi } from '../api/DataApi'
import RoomControlApi from '../api/RoomControlApi'

// --- 🏷️ 狀態碼定義 ---
export const REG_STATE = {
  NOT_CHECKED_IN: 0,
  CHECKED_IN: 1,
  PASSED: 2,
  COMPLETED: 3
};

export const RoomControlService = {
  REG_STATE,

  /**
   * 📊 獲取並整合所有診間資料
   */
  getAllRoomData: async () => {
    try {
      // 1. 平行請求資料
      const [roomsRes, registrationsRes, doctorsRes, departmentsRes, patientsRes, associationsRes] = await Promise.all([
        RoomApi.getAll().catch(e => { console.warn('Fetch Rooms failed', e); return { data: [] }; }),          
        RegistrationApi.getAll().catch(e => { console.warn('Fetch Registrations failed', e); return { data: [] }; }),  
        DataApi.getDoctors().catch(e => { console.warn('Fetch Doctors failed', e); return { data: [] }; }),
        DataApi.getDepartments().catch(e => { console.warn('Fetch Departments failed', e); return []; }), 
        DataApi.getPatients().catch(e => { console.warn('Fetch Patients failed', e); return { data: [] }; }),
        // 呼叫我們剛剛在 DataApi.js 修改好的方法
        DataApi.getDoctorRoomAssociations().catch(e => { console.warn('Fetch Associations failed', e); return []; })
      ]);

      const rooms = roomsRes?.data || [];
      const doctors = doctorsRes?.data || [];
      // 注意：getDepartments 和 getDoctorRoomAssociations 已經直接回傳陣列，不需要 .data
      const subjects = Array.isArray(departmentsRes) ? departmentsRes : (departmentsRes?.data || []);
      const doctorRoomLinks = Array.isArray(associationsRes) ? associationsRes : (associationsRes?.data || []);
      const patients = patientsRes?.data || [];

      // 建立病患名稱對照
      const patientMap = {};
      if (Array.isArray(patients)) {
        patients.forEach(p => {
          const pid = String(p.id ?? p.patient_id ?? '').trim();
          if (!pid) return;
          const full =
            (p.name ??
            p.patient_name ??
            [p.firstName, p.lastName].filter(Boolean).join(' ').trim()) ||
            `Patient ${pid}`;
          patientMap[pid] = full;
        });
      }

      // 解析掛號資料
      let rawRegistrations = [];
      if (Array.isArray(registrationsRes)) {
         rawRegistrations = registrationsRes;
      } else if (Array.isArray(registrationsRes?.data)) {
         rawRegistrations = registrationsRes.data;
      } else if (registrationsRes?.data?.RegisterData) {
         rawRegistrations = registrationsRes.data.RegisterData;
      }
      
      // 2. 建立查找表
      
      const doctorMap = {};
      doctors.forEach(d => { doctorMap[d.id] = d; });

      const subjectMap = {};
      subjects.forEach(s => { 
          const sId = String(s.id || s.subject_id || s.department_id);
          if (sId) subjectMap[sId] = s; 
      });

      // ✅ [關鍵修正] 建立 Room ID -> Doctor ID 的對應表
      // 後端 controller.py 回傳結構為: { "doctor": 1, "clinicRoom": 9 }
      const roomToDoctorMap = {};
      doctorRoomLinks.forEach(link => {
          // 優先使用後端回傳的 key: clinicRoom 和 doctor
          const rId = link.clinicRoom || link.room_id;
          const dId = link.doctor || link.doctor_id;

          if (rId && dId) {
              roomToDoctorMap[String(rId)] = dId;
          }
      });

      const result = {};

      for (const room of rooms) {
        const roomId = String(room.id);
        
        // --- A. 醫師綁定邏輯 ---
        // 1. 查關聯表 (最準確)
        let targetDocId = roomToDoctorMap[roomId];
        
        // 2. Fallback: 查 Room 本身欄位
        if (!targetDocId) {
            targetDocId = room.doctor || room.doctor_id;
        }

        let doctorName = 'Unknown';
        if (targetDocId && doctorMap[targetDocId]) {
            doctorName = doctorMap[targetDocId].name;
        }

        // --- B. 科別名稱解析 ---
        let targetSubjectId = room.subject;
        if (targetSubjectId === undefined) {
             targetSubjectId = room.department || room.departmentId || room.subject_id;
        }
        
        let departmentName = 'General';
        const subjectObj = subjectMap[String(targetSubjectId)];
        
        if (subjectObj) {
            departmentName = subjectObj.name || subjectObj.subject_name;
        } else if (targetSubjectId !== undefined) {
             departmentName = `Dept-${targetSubjectId}`;
        }

        // --- C. 掛號單過濾 ---
        let roomRegs = rawRegistrations.filter(r => {
          const rDocId = r.doctorID || r.doctorId || r.doctor_id || r.doctor;
          const rRoomId = r.clinic_id || r.clinicId || r.room_id || r.roomId || r.ClinicRoomId;

          // 比對醫師或診間
          if (rDocId && String(rDocId) === String(targetDocId)) return true;
          if (rRoomId && String(rRoomId) === String(roomId)) return true;

          return false;
        });

        // 排序與重新編號
        roomRegs.sort((a, b) => new Date(a.time || 0).getTime() - new Date(b.time || 0).getTime());
        roomRegs.forEach((reg, index) => {
            const backendSeq = reg.order_number ?? reg.seq_no ?? reg.number;
            reg.sequenceNumber = backendSeq != null ? parseInt(backendSeq, 10) : (index + 1);
        });

        const mappedRegs = roomRegs.map(r => _mapBackendRegistration(r, patientMap));

        // --- D. 佇列狀態 ---
        let currentNumber = parseInt(room.nowNumber ?? room.currentNumber ?? 0, 10);

        const queue = mappedRegs.filter(r => r.state == REG_STATE.CHECKED_IN);
        const missedQueue = mappedRegs.filter(r => r.state == REG_STATE.PASSED);
        const notCheckedInQueue = mappedRegs.filter(r => r.state == REG_STATE.NOT_CHECKED_IN);
        const completedQueue = mappedRegs.filter(r => r.state == REG_STATE.COMPLETED);

        // 當前病患
        let currentReg = null;
        if (room.current_register_id) {
            currentReg = mappedRegs.find(r => String(r.id) === String(room.current_register_id));
        } else if (currentNumber > 0) {
            currentReg = mappedRegs.find(r => r.number == currentNumber);
        }

        let displayPatientName = currentReg ? currentReg.name : (room.current_patient_name || 'None');
        if (!currentReg && currentNumber > 0) displayPatientName = 'Waiting...';

        // ✅ 統一轉成布林：優先解析 status，其次解析 isActive/active/enabled
        const isActiveBoolean = _extractIsActive(room);

        result[roomId] = {
          id: roomId,
          name: room.name || `Room ${roomId}`,
          subjectId: parseInt(targetSubjectId || 0, 10),
          department: departmentName,
          currentDoctor: doctorName,
          
          currentPatientNumber: currentNumber,
          currentPatientName: displayPatientName,
          currentRegisterId: currentReg ? currentReg.id : null,
          
          nextPatientNumber: queue.length > 0 ? queue[0].number : (currentNumber + 1),
          queue,
          missedQueue, 
          notCheckedInQueue,
          completedQueue,
          isDisabled: !isActiveBoolean 
        };
      }

      return result;

    } catch (error) {
      console.error('[RoomControlService] Failed to aggregate data:', error);
      throw error;
    }
  },

  changeRegisterState: async (registrationId, state) => {
    try {
      const payload = { data: { RegisterData: { id: registrationId, state: state } } };
      return await RoomControlApi.changeRegisterState(payload);
    } catch (error) {
      console.error('Error changing register state:', error);
      throw error;
    }
  },

  gotoRegister: async (clinicId, targetNumber) => {
    try {
      const payload = {
        data: { ClinicRoomId: parseInt(clinicId, 10), RegisterDataOrderNumber: parseInt(targetNumber, 10) }
      };
      const response = await RoomControlApi.gotoRegister(payload);
      await new Promise(resolve => setTimeout(resolve, 1000));
      return response;
    } catch (error) {
      console.error('[Service] gotoRegister failed:', error);
      throw error;
    }
  },

  toggleRoomStatus: async (roomViewModel) => {
    try {
      const targetActiveState = !roomViewModel.isDisabled; 
      const clinicData = {
        id: parseInt(roomViewModel.id, 10), 
        name: roomViewModel.name,
        subject: parseInt(roomViewModel.subjectId || 0, 10), 
        nowNumber: roomViewModel.currentPatientNumber,
        isActive: targetActiveState
      };
      return await RoomApi.update(clinicData);
    } catch (error) {
      console.error('Error toggling room status:', error);
      throw error;
    }
  },
  
  updateRoomNumber: async (roomId, number) => RoomControlService.gotoRegister(roomId, number)
};

// --- Helper Functions ---
function _toBooleanFlag(value) {
  if (typeof value === 'boolean') return value;
  if (typeof value === 'number') return value !== 0;
  if (typeof value === 'string') {
    const v = value.trim().toLowerCase();
    if (['active', 'enabled', 'enable', 'on', 'true', '1', 'yes', 'y', 'running'].includes(v)) return true;
    if (['inactive', 'disabled', 'disable', 'off', 'false', '0', 'no', 'n', 'stopped', 'stop'].includes(v)) return false;
  }
  return Boolean(value);
}

function _extractIsActive(room) {
  // 1) 若有狀態字串，先依字典判斷
  if (room.status != null) {
    const s = String(room.status).trim().toLowerCase();
    if (['inactive', 'disabled', 'off', 'false', '0', 'stopped', 'stop'].includes(s)) return false;
    if (['active', 'enabled', 'on', 'true', '1', 'running'].includes(s)) return true;
  }
  // 2) 其餘欄位通用轉換
  const candidate = room.isActive ?? room.active ?? room.enabled ?? room.is_active ?? null;
  if (candidate != null) return _toBooleanFlag(candidate);
  // 3) 最後兜底：若完全沒有資訊，預設為啟用
  return true;
}

function _mapBackendRegistration(reg, patientMap = {}) {
  const pid = reg.patientID ?? reg.patientId ?? reg.patient_id ?? reg.patient;
  const pidKey = pid != null ? String(pid) : null;
  const resolvedName =
    (pidKey && patientMap[pidKey]) ||
    reg.patient_name ||
    reg.name ||
    `Patient ${pid ?? 'Unknown'}`;

  return {
    id: reg.id,
    name: resolvedName,
    number: reg.sequenceNumber || reg.id,
    arrivalTime: reg.time ? String(reg.time).substring(11, 16) : '--:--',
    state: reg.state !== undefined ? reg.state : reg.registerStatus
  };
}