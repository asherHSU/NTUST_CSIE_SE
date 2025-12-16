import axios from 'axios';

// 1. 建立 Axios 實例
const http = axios.create({
  // 基礎路徑，指向您真實的後端伺服器
  baseURL: 'http://localhost:5000/api/v1', // 來自您的 Postman [cite: user's message providing Postman JSON] 和 server [cite: app.py (範例)]
  timeout: 10000, 
  headers: {
    'Content-Type': 'application/json',
  }
});

// 2. [新增] 請求攔截器 (Request Interceptor) - 用於快取控制
http.interceptors.request.use(
  (config) => {
    if (config.method === 'get') {
      // 為 GET 請求添加一個時間戳參數來防止快取
      if (!config.params) {
        config.params = {};
      }
      config.params['_t'] = new Date().getTime();
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 3. [修正] 回應攔截器 (Response Interceptor)
http.interceptors.response.use(
  (response) => {
    // API 回應成功，直接回傳整個 data 物件
    // 讓呼叫的 Service 自行處理需要的資料
    if (response.data) {
      return response.data;
    }
    // 如果沒有 data，回傳整個 response
    return response;
  },
  (error) => {
    // 統一的錯誤處理
    console.error('API Error:', error.response ? error.response.data : error.message);
    // 拋出一個更清晰的錯誤，可以包含後端訊息
    const errorMessage = (error.response && error.response.data && error.response.data.message) 
      ? error.response.data.message 
      : 'An unexpected API error occurred.';
    return Promise.reject(new Error(errorMessage));
  }
);

// 4. 匯出實例
export default http;