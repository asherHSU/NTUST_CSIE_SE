import http from './http.js'; 

export const PatientApi = {
  
  getAll: () => {
    return http.get('/admin/patients/get');
  },

  create: (patientData) => {
    const requestBody = {
      data: {
        Patient: patientData
      }
    };
    return http.post('/admin/patients/create', requestBody);
  },

  update: (patientData) => {
    const requestBody = {
      data: {
        Patient: patientData // { id: 1, name: "..." }
      }
    };
    return http.put('/admin/patients/update', requestBody);
  },

  delete: (patientId) => {
    const requestBody = {
      data: {
        Patient: {
          id: patientId
        }
      }
    };
    return http.delete('/admin/patients/delete', { data: requestBody });
  },

  getHistory: () => {
    return http.get('/admin/registrations/get');
  },

  createHistory: (historyData) => {
    const requestBody = {
      data: {
        RegisterData: historyData
      }
    };
    return http.post('/admin/registrations/create', requestBody);
  },

  updateHistory: (historyData) => {
    const requestBody = {
      data: {
        RegisterData: historyData
      }
    };
    return http.put('/admin/registrations/update', requestBody);
  },

  deleteHistory: (historyId) => {
    const requestBody = {
      data: {
        RegisterData: {
          id: historyId
        }
      }
    };
    return http.delete('/admin/registrations/delete', { data: requestBody });
  }
};