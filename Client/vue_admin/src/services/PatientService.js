import { PatientApi } from '../api/PatientApi.js';
import { DataService } from './DataService.js';

// Helper function to format patient data for the API
const formatPatientForApi = (patientData) => ({
  name: patientData.name,
  humanId: patientData.idNumber,
  birthday: patientData.birthday,
  gender: patientData.gender,
});

export const PatientService = {
  
  getAllPatients: async () => {
    try {
      const response = await PatientApi.getAll();
      if (response && Array.isArray(response.data)) {
        return response.data.map(p => ({
          id: p.id,
          name: p.name,
          idNumber: p.human_id,
          birthday: p.birthday,
          gender: p.gender
        }));
      }
      console.error("getAllPatients response format error:", response);
      return [];
    } catch (error) {
      console.error('Error in PatientService.getAllPatients:', error);
      throw error;
    }
  },

  createPatient: async (patientData) => {
    try {
      const apiData = formatPatientForApi(patientData);
      return await PatientApi.create(apiData);
    } catch (error) {
      console.error('Error in PatientService.createPatient:', error);
      throw error;
    }
  },
  
  updatePatient: async (id, patientData) => {
    try {
      const apiData = { id, ...formatPatientForApi(patientData) };
      return await PatientApi.update(apiData);
    } catch (error) {
      console.error('Error in PatientService.updatePatient:', error);
      throw error;
    }
  },

  deletePatient: async (id) => {
    try {
      return await PatientApi.delete(id);
    } catch (error) {
      console.error('Error in PatientService.deletePatient:', error);
      throw error;
    }
  },

  getPatientHistory: async (patientId) => {
    try {
      const [appointmentsResponse, doctors, departments] = await Promise.all([
        PatientApi.getHistory(),
        DataService.getDoctors(),
        DataService.getDepartments()
      ]);

      if (!appointmentsResponse || !Array.isArray(appointmentsResponse.data)) {
        console.error("getPatientHistory response format error:", appointmentsResponse);
        return [];
      }
      const allAppointments = appointmentsResponse.data;

      // 建立對照表
      const doctorMap = new Map(doctors.map(d => [d.id, d.name]));
      // 後端 /admin/doctors/get 回傳欄位：{ id, name, subject, clinicRoom }
      // 若前端有映射為 department/room，則以 fallback 兼容
      const doctorToSubjectMap = new Map(
        doctors.map(d => [d.id, d.subject ?? d.department])
      );
      const doctorToRoomMap = new Map(
        doctors.map(d => [d.id, d.clinicRoom ?? d.room])
      );
      const departmentMap = new Map(departments.map(dept => [dept.id, dept.name]));

      // 狀態名稱對照
      const stateNameMap = {
        0: '未報到',
        1: '已報到',
        2: '已過號',
        3: '已看診'
      };

      // 只取此病患的掛號
      const patientAppointments = allAppointments.filter(app => app.patientID === patientId);

      // 產生 UI 模型：用醫師的 subject 映射科別名稱
      return patientAppointments.map(app => {
        const subjectId = doctorToSubjectMap.get(app.doctorID);
        const roomId = doctorToRoomMap.get(app.doctorID);
        return {
          id: app.id,
          date: new Date(app.time).toISOString().split('T')[0],
          time: new Date(app.time).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', hour12: false }),
          doctor: doctorMap.get(app.doctorID) || 'Unknown',
          department: departmentMap.get(subjectId) || 'Unknown',
          // 保留原始欄位
          patientId: app.patientID,
          doctorId: app.doctorID,
          state: app.state,
          stateName: stateNameMap[app.state] ?? String(app.state),
          roomId
        };
      });
    } catch (error) {
      console.error('Error in PatientService.getPatientHistory:', error);
      throw new Error('Failed to load registration history.');
    }
  },

  createHistory: async (patientId, historyData) => {
    try {
      const doctors = await DataService.getDoctors();
      const doctor = doctors.find(d => d.name === historyData.doctor);
      if (!doctor) throw new Error(`Doctor with name ${historyData.doctor} not found.`);

      const apiPayload = {
        patientID: patientId,
        doctorID: doctor.id,
        time: historyData.date, // 已經是 YYYY-MM-DDTHH:mm:ss+08:00
        state: 0,
      };
      return await PatientApi.createHistory(apiPayload);
    } catch (error) {
      console.error('Error in PatientService.createHistory:', error);
      throw error;
    }
  },

  updateHistory: async (patientId, historyId, historyData) => {
    try {
      const doctors = await DataService.getDoctors();
      const doctor = doctors.find(d => d.name === historyData.doctor);
      if (!doctor) throw new Error(`Doctor with name ${historyData.doctor} not found.`);

      const apiPayload = {
        id: historyId,
        patientID: patientId,
        doctorID: doctor.id,
        time: historyData.date, // 已經是 YYYY-MM-DDTHH:mm:ss+08:00
        state: historyData.state ?? 0,
      };
      return await PatientApi.updateHistory(apiPayload);
    } catch (error) {
      console.error('Error in PatientService.updateHistory:', error);
      throw error;
    }
  },

  deleteHistory: async (patientId, historyId) => {
    // patientId is no longer needed for the API call, but we keep it for consistency
    try {
      return await PatientApi.deleteHistory(historyId);
    } catch (error) {
      console.error('Error in PatientService.deleteHistory:', error);
      throw error;
    }
  }
};