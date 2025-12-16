import http from './http.js'; 

export const RegistrationApi = {
  
  /**
   * 獲取所有掛號資料
   * (對應: GET /admin/registrations/get)
   */
  getAll: () => {
    // (註: 暫時先取得全部，未來後端應支援 ?patientId=... 查詢)
    return http.get('/admin/registrations/get'); // [cite: user's message providing Postman JSON]
  },

  /**
   * 新增掛號
   * (對應: POST /admin/registrations/create)
   */
  create: (registrationData) => {
    // registrationData 範例: { patient: 1, doctor: 1, time: "..." }
    const requestBody = {
      data: {
        RegisterData: registrationData // [cite: user's message providing Postman JSON]
      }
    };
    return http.post('/admin/registrations/create', requestBody); // [cite: user's message providing Postman JSON]
  },

  /**
   * 編輯掛號
   * (對應: PUT /admin/registrations/update)
   */
  update: (registrationData) => {
    const requestBody = {
      data: {
        RegisterData: registrationData // { id: 1, patient: 2, ... } [cite: user's message providing Postman JSON]
      }
    };
    return http.put('/admin/registrations/update', requestBody); // [cite: user's message providing Postman JSON]
  },

  /**
   * 刪除掛號
   * (對應: DELETE /admin/registrations/delete)
   */
  delete: (registrationId) => {
    const requestBody = {
      data: {
        RegisterData: {
          id: registrationId
        }
      }
    };
    return http.delete('/admin/registrations/delete', { data: requestBody }); // [cite: user's message providing Postman JSON]
  }
};