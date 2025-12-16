import { DataApi } from '../api/DataApi.js';

const handleResponse = async (apiCall) => {
  try {
    const response = await apiCall();
    // 直接回傳陣列（如 Subject 清單）
    if (Array.isArray(response)) {
      return response;
    }
    // 一般 { status, data: [...] } 回傳
    if (response && Array.isArray(response.data)) {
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
