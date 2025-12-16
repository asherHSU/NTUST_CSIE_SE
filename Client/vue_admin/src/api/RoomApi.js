import http from './http.js'; 

export const RoomApi = {
  
  /**
   * 獲取所有診間列表
   * (對應: GET /admin/clinics/get)
   */
  getAll: () => {
    return http.get('/admin/clinics/get');
  },

  /**
   * 新增診間
   * (對應: POST /admin/clinics/create)
   */
  create: (clinicRoomData) => {
    const requestBody = {
      data: {
        ClinicRoom: clinicRoomData // { name: "R001", subject: 2, ... } [cite: user's message providing Postman JSON]
      }
    };
    return http.post('/admin/clinics/create', requestBody); // [cite: user's message providing Postman JSON]
  },

  /**
   * 編輯診間
   * (對應: PUT /admin/clinics/update)
   */
  update: (clinicRoomData) => {
    const requestBody = {
      data: {
        ClinicRoom: clinicRoomData // { id: 1, subject: 3, ... } [cite: user's message providing Postman JSON]
      }
    };
    return http.put('/admin/clinics/update', requestBody); // [cite: user's message providing Postman JSON]
  },

  /**
   * 刪除診間
   * (對應: DELETE /admin/clinics/delete)
   */
  delete: (clinicRoomId) => {
    const requestBody = {
      data: {
        ClinicRoom: {
          id: clinicRoomId
        }
      }
    };
    return http.delete('/admin/clinics/delete', { data: requestBody }); // [cite: user's message providing Postman JSON]
  },

  /**
   * 重製診間號碼
   * (對應: POST /admin/clinics/reset)
   */
  resetNumber: (clinicRoomId) => {
    const requestBody = {
      data: {
        ClinicRoom: {
          id: clinicRoomId
        }
      }
    };
    return http.post('/admin/clinics/reset', requestBody); // [cite: user's message providing Postman JSON]
  }
};