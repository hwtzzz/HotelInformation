import request from '@/api/request.js'


//   http://127.0.0.1:8888/service/getServiceList
export const getServiceList = function (hotelId) {
    return request.get('/service/getServiceList/' + hotelId, {
    })
}

export const addService = function (serviceInfo) {
    return request({
        url: '/service/addService',
        method: 'POST',
        data: serviceInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

export const deleteService = function (serviceId) {
    return request.get('/service/deleteService/' + serviceId, {
    })
}

export const updateService = function (serviceInfo) {
    return request({
        url: '/service/updateService',
        method: 'POST',
        data: serviceInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}