import { RoomApi } from '../api/RoomApi.js';


export const RoomService = {
  
  getAllRooms: async () => {
    try {
      const response = await RoomApi.getAll();
      // The backend now returns the department name directly.
      if (response && Array.isArray(response.data)) {
        return response.data;
      } else {
        console.error("getAllRooms did not receive a valid response:", response);
        return [];
      }
    } catch (error) {
      console.error('Error in RoomService.getAllRooms:', error);
      throw error;
    }
  },

  createRoom: async (formData) => {
    try {
      // formData.department is now the department ID (subject)
      const apiData = {
        name: formData.name, 
        subject: formData.department, 
        nowNumber: 0,
        isActive: true
      };
      return await RoomApi.create(apiData);
    } catch (error) {
      console.error('Error in RoomService.createRoom:', error);
      throw error;
    }
  },
  
  updateRoom: async (roomData) => {
    try {
      // roomData.department is now the department ID (subject)
      const apiData = {
        id: roomData.id, 
        subject: roomData.department,
        nowNumber: roomData.currentNumber,
        isActive: roomData.status === 'active',
        name: roomData.name 
      };
      return await RoomApi.update(apiData);
    } catch (error) {
      console.error('Error in RoomService.updateRoom:', error);
      throw error;
    }
  },

  deleteRoom: async (id) => {
    try {
      return await RoomApi.delete(id);
    } catch (error) {
      console.error('Error in RoomService.deleteRoom:', error);
      throw error;
    }
  },

  resetRoomNumber: async (id) => {
    try {
      return await RoomApi.resetNumber(id);
    } catch (error) {
      console.error('Error in RoomService.resetRoomNumber:', error);
      throw error;
    }
  }
};