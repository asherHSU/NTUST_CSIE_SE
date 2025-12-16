import http from './http.js';

export const fetchRooms = () => http.get('/admin/clinics/get');
export const updateClinic = (id, data) => http.post(`/admin/clinics/update`, { id, ...data });
export const getClinicControl = (id) => http.get(`/admin/clinic-control/get?clinic_id=${id}`);
export const gotoRegister = (data) => http.post('/admin/clinic-control/gotoRegister', data);
export const changeRegisterState = (data) => http.post('/admin/clinic-control/changeRegisterState', data);

export const DataApi = {
  getRooms: fetchRooms,

  // 獲取科別 (從 /allData/get 解析 Subject)
  getDepartments: async () => {
    try {
      const res = await http.get('/allData/get');
      return res?.data?.Subject ?? [];
    } catch (e) {
      console.error("Failed to fetch departments", e);
      return [];
    }
  },

  getDoctors: () => {
    return http.get('/admin/doctors/get');
  },

  getPatients: () => {
    return http.get('/admin/patients/get');
  },

  /**
   * ✅ [修正] 直接從 /allData/get 取得醫師與診間的關聯
   * 對應後端 controller.py 中的 "DoctorClinicRelation" 欄位
   */
  getDoctorRoomAssociations: async () => {
    try {
      const res = await http.get('/allData/get');
      // 後端 controller.py 回傳的 key 是 "DoctorClinicRelation"
      return res?.data?.DoctorClinicRelation ?? [];
    } catch (e) {
      console.error("Failed to fetch doctor-room associations", e);
      return [];
    }
  }
};