import http from './http.js'; 

export const DoctorApi = {
  /**
   * 獲取所有醫生列表
   * (對應: GET /admin/doctors/get)
   */
  getAll: () => {
    return http.get('/admin/doctors/get'); // [cite: user's last message]
  },

  /**
   * 新增醫師 (同時傳入 doctorData 和 clinicRoomId)
   * (對應: POST /admin/doctors/create)
   */
  create: (doctorData, clinicRoomId) => {
    const mergedDoctor = {
      ...doctorData,
      ...(clinicRoomId != null ? { roomID: clinicRoomId } : {})
    };
    return http.post('/admin/doctors/create', {
      data: {
        Doctor: mergedDoctor
      }
    });
  },

  /**
   * 編輯醫師 (同時傳入 doctorData 和 clinicRoomId)
   * (對應: PUT /admin/doctors/update)
   */
  update: (doctorData, clinicRoomId) => {
    const mergedDoctor = {
      ...doctorData,
      ...(clinicRoomId != null ? { roomID: clinicRoomId } : {})
    };
    return http.put('/admin/doctors/update', {
      data: {
        Doctor: mergedDoctor
      }
    });
  },

  /**
   * 刪除醫師
   * (對應: DELETE /admin/doctors/delete)
   */
  delete: (doctorId) => {
    const requestBody = {
      data: {
        Doctor: {
          id: doctorId
        }
      }
    };
    return http.delete('/admin/doctors/delete', { data: requestBody }); // [cite: user's last message]
  }
};