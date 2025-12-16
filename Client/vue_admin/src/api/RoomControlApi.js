import http from './http'

const RoomControlApi = {
  /**
   * 取得診間控制所需的相關資料
   * 註: 由於目前後端沒有單一 API 回傳所有聚合資料，
   * 這裡主要保留給未來擴充，目前主要透過 Service 層聚合。
   */
  getAllRoomData: () => {
    return http.get('/admin/clinic-control/all')
  },

  /**
   * 更新掛號狀態 (完成、過號、重叫號)
   * 對應後端: /admin/clinic-control/changeRegisterState
   * @param {Object} payload { id: registrationId, state: number }
   */
  changeRegisterState: (payload) => {
    return http.put('/admin/clinic-control/changeRegisterState', payload)
  },

  /**
   * 更新診間目前號碼 (跳號/插號)
   * 對應後端: /admin/clinic-control/gotoRegister
   * @param {Object} payload { clinic_id: roomId, number: targetNumber }
   */
  gotoRegister: (payload) => {
    return http.put('/admin/clinic-control/gotoRegister', payload)
  },
  
  /**
   * 更新診間資訊 (如: 啟用/停用)
   * 這裡複用 RoomApi 的路徑或專屬路徑
   */
  updateClinic: (payload) => {
    // 假設後端接收完整的 ClinicRoom 物件結構
    return http.post('/admin/clinics/update', { data: { ClinicRoom: payload } })
  }
}

export default RoomControlApi