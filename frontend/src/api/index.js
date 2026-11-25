import request from './request'

/* ---------------- 认证与个人信息 ---------------- */
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getProfile = () => request.get('/auth/profile')
export const updateProfile = (data) => request.put('/auth/profile', data)
export const changePassword = (data) => request.put('/auth/password', data)
export const getMenus = () => request.get('/auth/menus')
export const getNoticeList = (params) => request.get('/notice/list', { params })
export const getDict = (type) => request.get(`/dict/${type}`)

/* ---------------- 系列与款式（公共） ---------------- */
export const getSeriesList = (params) => request.get('/series/list', { params })
export const getSeries = (id) => request.get(`/series/${id}`)
export const getFigures = (id) => request.get(`/series/${id}/figures`)
export const checkProbability = (seriesId) => request.get('/stat/probability', { params: { seriesId } })

/* ---------------- 玩家端 ---------------- */
export const playerHome = () => request.get('/player/home')
export const doDraw = (data) => request.post('/draw', data)
export const playerRecords = (params) => request.get('/player/records', { params })
export const duplicates = () => request.get('/player/duplicates')
export const doExchange = (data) => request.post('/exchange', data)
export const playerExchanges = (params) => request.get('/player/exchanges', { params })
export const playerCollection = () => request.get('/player/collection')
export const collectionDetail = (seriesId) => request.get(`/collection/${seriesId}`)
export const buyBox = (data) => request.post('/order/box', data)
export const playerOrders = (params) => request.get('/player/orders', { params })
export const confirmOrder = (id) => request.put(`/player/orders/${id}/confirm`)
export const cancelOrder = (id) => request.put(`/player/orders/${id}/cancel`)

/* ---------------- 管理员 ---------------- */
export const adminDashboard = () => request.get('/admin/dashboard')
export const adminUsers = (params) => request.get('/admin/users', { params })
export const toggleUser = (id) => request.put(`/admin/users/${id}/status`)
export const resetPassword = (id) => request.put(`/admin/users/${id}/password`)
export const adminRoles = () => request.get('/admin/roles')
export const adminMenus = () => request.get('/admin/menus')
export const adminAllMenus = () => request.get('/admin/menus/all')
export const roleMenus = (id) => request.get(`/admin/roles/${id}/menus`)
export const assignMenus = (id, menuIds) => request.put(`/admin/roles/${id}/menus`, { menuIds })
export const adminNotices = (params) => request.get('/admin/notices', { params })
export const saveNotice = (data) => request.post('/admin/notices', data)
export const noticeStatus = (id, status) => request.put(`/admin/notices/${id}/status`, { status })
export const adminLogs = (params) => request.get('/admin/logs', { params })

/* ---------------- 运营 ---------------- */
export const operatorBoard = () => request.get('/operator/board')
export const operatorSeries = (params) => request.get('/operator/series', { params })
export const saveSeries = (data) => request.post('/operator/series', data)
export const toggleSeries = (id) => request.put(`/operator/series/${id}/status`)
export const operatorFigures = (params) => request.get('/operator/figures', { params })
export const figuresOfSeries = (id) => request.get(`/operator/series/${id}/figures`)
export const saveFigure = (data) => request.post('/operator/figures', data)
export const deleteFigure = (id) => request.delete(`/operator/figures/${id}`)
export const operatorProbability = (seriesId) => request.get('/operator/probability', { params: { seriesId } })
export const operatorExchanges = (params) => request.get('/operator/exchanges', { params })
export const auditExchange = (id, data) => request.put(`/operator/exchanges/${id}/audit`, data)
export const operatorOrders = (params) => request.get('/operator/orders', { params })
export const operatorNotices = (params) => request.get('/operator/notices', { params })
export const operatorSaveNotice = (data) => request.post('/operator/notices', data)
export const operatorNoticeStatus = (id, status) => request.put(`/operator/notices/${id}/status`, { status })
export const operatorRecords = (params) => request.get('/operator/records', { params })

/* ---------------- 仓库 ---------------- */
export const warehouseBoard = () => request.get('/warehouse/board')
export const warehouseSeries = () => request.get('/warehouse/series')
export const warehouseStock = (params) => request.get('/warehouse/stock', { params })
export const syncStock = (id, data) => request.put(`/warehouse/stock/${id}`, data)
export const replenishStock = (id, quantity) => request.put(`/warehouse/stock/${id}/replenish`, { quantity })
export const replenishList = () => request.get('/warehouse/replenish')
export const shipments = (params) => request.get('/warehouse/shipments', { params })
export const shipOrder = (id, expressNo) => request.put(`/warehouse/shipments/${id}/ship`, { expressNo })

/* ---------------- 文件上传 ---------------- */
export const uploadFile = (file, bizType = 'common') => {
  const form = new FormData()
  form.append('file', file)
  form.append('bizType', bizType)
  return request.post('/file/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
