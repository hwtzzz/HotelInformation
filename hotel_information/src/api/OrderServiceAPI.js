import request from '@/api/request.js'

export const addServiceOrder = function (orderInfo) {
    return request({
        url: '/orderServe/addServiceOrder',
        method: 'POST',
        data: orderInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

//酒店获取所有服务订单
export const getAllServiceOrder = function (hotelId) {
    return request.get('/orderServe/getAllServiceOrder/' + hotelId, {
    })
}

export const updateServiceOrderStatus = function (orderServiceId) {
    return request.get('/orderServe/updateServiceOrderStatus/' + orderServiceId, {
    })
}