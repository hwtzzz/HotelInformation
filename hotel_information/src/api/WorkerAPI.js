import request from '@/api/request.js'

export const workerLogin = function (username, password) {
    return request.get('/worker/login/' + username + '/' + password, {
    })
}

export const getWorkerList = function (currentPage, pageSize) {
    return request.get('/worker/getWorkerList/' + currentPage + '/' + pageSize, {
    })
}

//添加用户信息
export const addWorker = function (workerInfo) {
    return request({
        url: '/worker/addWorker',
        method: 'POST',
        data: workerInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

//修改用户信息
export const updateWorker = function (workerInfo) {
    return request({
        url: '/worker/updateWorker',
        method: 'POST',
        data: workerInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

//删除用户
export const deleteWorker = function (workerId) {
    return request.get('/worker/deleteWorker/' + workerId, {
    })
}

export const searchWorker = function (name, hotelId) {
    return request.post('/worker/searchWorker', {
        name, hotelId
    })
}

export const resetPassword = function (workerId) {
    return request.get('/worker/resetPassword/' + workerId, {
    })
}

//酒店管理人员
export const getHotelWorkerList = function (currentPage, pageSize, hotelId) {
    return request.get('/worker/getHotelWorkerList/' + currentPage + '/' + pageSize + '/' + hotelId, {
    })
}

export const getDataInfo = function (hotelId) {
    return request.get('/worker/getDataInfo/' + hotelId, {
    })
}