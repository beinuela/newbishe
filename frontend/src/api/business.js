import request from '../utils/request'

// 需求相关
export function createRequest(data) {
    return request.post('/requests', data)
}

export function submitRequest(id) {
    return request.post(`/requests/${id}/submit`)
}

export function getMyRequests(status) {
    return request.get('/requests/mine', { params: { status } })
}

export function getRequestDetail(id) {
    return request.get(`/requests/${id}`)
}

export function getRequestsByStatus(status) {
    return request.get('/requests', { params: { status } })
}

// 审批相关
export function getTodoList(keyword, priority, pageNum = 1, pageSize = 10) {
    return request.get('/audit/todo', { params: { keyword, priority, pageNum, pageSize } })
}

export function auditRequest(id, data) {
    return request.post(`/audit/requests/${id}`, data)
}

// 库存相关
export function getStockList(warehouseId, itemId, pageNum = 1, pageSize = 10) {
    return request.get('/stock/list', { params: { warehouseId, itemId, pageNum, pageSize } })
}

export function inboundStock(data) {
    return request.post('/stock/inbound', data)
}

export function getItems(categoryId, keyword, pageNum = 1, pageSize = 50) {
    return request.get('/stock/items', { params: { categoryId, keyword, pageNum, pageSize } })
}

export function getRequesterLocations() {
    return request.get('/locations/requester')
}

// 分配相关
export function allocateRequest(requestId) {
    return request.post(`/allocations/requests/${requestId}/allocate`)
}

export function confirmAllocation(requestId) {
    return request.post(`/allocations/requests/${requestId}/confirm`)
}

export function getAllocation(requestId) {
    return request.get(`/allocations/requests/${requestId}`)
}

// 配送相关
export function createDelivery(requestId) {
    return request.post('/deliveries', null, { params: { requestId } })
}

export function assignCourier(taskId, courierId) {
    return request.post(`/deliveries/${taskId}/assign`, null, { params: { courierId } })
}

export function getDeliveryList(status, pageNum = 1, pageSize = 10) {
    return request.get('/deliveries', { params: { status, pageNum, pageSize } })
}

export function getDeliveryDetail(id) {
    return request.get(`/deliveries/${id}`)
}

export function startDelivery(id) {
    return request.post(`/deliveries/${id}/start`)
}

export function finishDelivery(id) {
    return request.post(`/deliveries/${id}/finish`)
}

export function signDelivery(taskId, signRemark) {
    return request.post(`/deliveries/${taskId}/sign`, null, { params: { signRemark } })
}

// 通过需求单ID签收（从"我的需求"页面调用）
export function signDeliveryByRequestId(requestId, signRemark) {
    return request.post(`/deliveries/by-request/${requestId}/sign`, null, { params: { signRemark } })
}

// 推荐配送员
export function getRecommendCouriers(taskId) {
    return request.get(`/deliveries/${taskId}/recommend-couriers`)
}

// 预警相关
export function getWarningList(status, type, pageNum = 1, pageSize = 10) {
    return request.get('/warnings', { params: { status, type, pageNum, pageSize } })
}

export function resolveWarning(id) {
    return request.post(`/warnings/${id}/resolve`)
}

export function detectLowStock() {
    return request.post('/warnings/detect-low-stock')
}

export function detectExpiring() {
    return request.post('/warnings/detect-expiring')
}

// 统计相关
export function getDeliveryTimeStats(startDate, endDate) {
    return request.get('/statistics/delivery-time', { params: { startDate, endDate } })
}

export function getExpiryConsumption() {
    return request.get('/statistics/expiry-consumption')
}

export function getFulfillmentRate(startDate, endDate) {
    return request.get('/statistics/fulfillment-rate', { params: { startDate, endDate } })
}

export function getStockRiskSummary() {
    return request.get('/statistics/stock-risk')
}

export function getItemConsumptionTop(limit, startDate, endDate) {
    return request.get('/statistics/item-consumption', { params: { limit, startDate, endDate } })
}

export function detectDemandSurge() {
    return request.post('/statistics/detect-demand-surge')
}

// 评估相关
export function evaluateRequest(requestId, algoType, save = true) {
    return request.post('/evaluations/evaluate', null, { params: { requestId, algoType, save } })
}

export function compareAllAlgorithms(requestId) {
    return request.post('/evaluations/compare', null, { params: { requestId } })
}

export function getEvaluationRuns(requestId) {
    return request.get('/evaluations/runs', { params: { requestId } })
}

export function getEvaluationDetail(runId) {
    return request.get(`/evaluations/${runId}`)
}

// 算法对比统计
export function getAlgoCompareStats(startDate, endDate) {
    return request.get('/statistics/algo-compare', { params: { startDate, endDate } })
}

// 库存释放
export function releaseStock(requestId) {
    return request.post('/stock/release', null, { params: { requestId } })
}

// 库存出库
export function outboundStock(requestId, remark) {
    return request.post('/stock/outbound', { requestId, remark })
}

// 需求预测
export function getDemandSurge() {
    return request.get('/statistics/demand-surge')
}

// 任务运行日志
export function getJobRuns(jobName, success, pageNum = 1, pageSize = 10) {
    const params = { pageNum, pageSize }
    if (jobName) params.jobName = jobName
    if (success !== null && success !== undefined && success !== '') params.success = success
    return request.get('/admin/jobs/runs', { params })
}

export function getJobRunDetail(id) {
    return request.get(`/admin/jobs/runs/${id}`)
}

// 系统字典
export function getSystemDicts() {
    return request.get('/system/dicts')
}
