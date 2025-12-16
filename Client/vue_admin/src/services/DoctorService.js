import { DoctorApi } from '../api/DoctorApi.js';
import { DataApi } from '../api/DataApi.js';

const handleResponse = async (apiCall) => {
  try {
    const response = await apiCall();
    // 1) 直接回傳陣列（像 Subject 清單）
    if (Array.isArray(response)) {
      return response;
    }
    // 2) 一般情況：{ status, data: [...] }
    if (response && Array.isArray(response.data)) {
      //show response data in console for debugging
      console.log("Response data:", response.data);
      return response.data;
    }
    console.error("Data service did not receive a valid response:", response);
    return [];
  } catch (error) {
    console.error('Error in DataService:', error);
    throw error;
  }
};

export const DataService = {
  getRooms: () => handleResponse(DataApi.getRooms),
  getDepartments: () => handleResponse(DataApi.getDepartments),
  getDoctors: () => handleResponse(DataApi.getDoctors),
};

export const DoctorService = {

  

    getAllDoctors: async () => {

  

      try {

  

        const response = await DoctorApi.getAll();

  

        if (response && Array.isArray(response.data)) {

  
      // 將後端欄位映射成前端 UI 欄位
      return response.data.map(d => ({
        id: d.id,
        name: d.name,
        department: d.subject,   // 保留為數字 subject id
        room: d.clinicRoom       // 保留為數字房間 id
      }));
    } else {

  

          console.error("getAllDoctors did not receive a valid response:", response);

  

          return [];

  

        }

  

      } catch (error) {

  

        console.error('Error in DoctorService.getAllDoctors:', error);

  

        throw error; // Re-throw the original error

  

      }

  

    },



  createDoctor: async (formData) => {

    try {

      const apiDoctorData = { name: formData.name };

      const clinicRoomId = parseInt(formData.room, 10); 

      if (isNaN(clinicRoomId) || clinicRoomId <= 0) {

        throw new Error('無效的診間 ID (Room ID)');

      }

      return await DoctorApi.create(apiDoctorData, clinicRoomId);

    } catch (error) {

      console.error('Error in DoctorService.createDoctor:', error);

      throw error; // Re-throw the original error

    }

  },

  

  updateDoctor: async (id, formData) => {

    try {

      const apiDoctorData = { id: id, name: formData.name };

      const clinicRoomId = parseInt(formData.room, 10);

      if (isNaN(clinicRoomId) || clinicRoomId <= 0) {

        throw new Error('無效的診間 ID (Room ID)');

      }

      return await DoctorApi.update(apiDoctorData, clinicRoomId);

    } catch (error) {

      console.error('Error in DoctorService.updateDoctor:', error);

      throw error; // Re-throw the original error

    }

  },



  deleteDoctor: async (id) => {

    try {

      return await DoctorApi.delete(id);

    } catch (error) {

      console.error('Error in DoctorService.deleteDoctor:', error);

      throw error; // Re-throw the original error

    }

  }

};