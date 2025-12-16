import { RegistrationApi } from '../api/RegistrationApi.js';

export const RegistrationService = {
  
  /**
   * 根據病患 ID 獲取其所有掛號紀錄
   */
  getRegistrationsByPatientId: async (patientId) => {
    try {
      const registrations = await RegistrationApi.getAll();
      
      // (註: 暫時在前端手動過濾，直到後端支援 ?patientId=...)
      // 欄位 'patient' 來自 RegisterData 資料表 [cite: image_4df64d.jpg]
      const filtered = registrations.filter(reg => 
        (reg.patient && reg.patient.id === patientId) || (reg.patient === patientId)
      );
      
      return filtered;
    } catch (error) {
      console.error('Error in RegistrationService.getRegistrationsByPatientId:', error);
      throw new Error('無法獲取掛號紀錄');
    }
  },

  /**
   * 新增掛號
   */
  createRegistration: async (data) => {
    try {
      // data 格式: { patient: 1, doctor: 1, time: "..." } [cite: user's message providing Postman JSON]
      const newRegistration = await RegistrationApi.create(data);
      return newRegistration;
    } catch (error) {
      console.error('Error in RegistrationService.createRegistration:', error);
      throw new Error('新增掛號失敗');
    }
  },
  
  /**
   * 更新掛號
   */
  updateRegistration: async (data) => {
    try {
      // data 格式: { id: 1, patient: 2, doctor: 3 } [cite: user's message providing Postman JSON]
      const updatedRegistration = await RegistrationApi.update(data);
      return updatedRegistration;
    } catch (error) {
      console.error('Error in RegistrationService.updateRegistration:', error);
      throw new Error('更新掛號失敗');
    }
  },

  /**
   * 刪除掛號
   */
  deleteRegistration: async (id) => {
    try {
      await RegistrationApi.delete(id);
      return true;
    } catch (error) {
      console.error('Error in RegistrationService.deleteRegistration:', error);
      throw new Error('刪除掛號失敗');
    }
  }
};