import request from '@/api/request.js'

//获取所有用户信息
export const getAllHotel = function () {
    return request.get('/hotel/getHotelList', {
    })
}

export const getAllType = function () {
    return request.get('/roomType/getAllType', {
    })
}

export const getApplyList = function () {
    return request.get('/hotel/getApplyList', {
    })
}


export const addHotel = function (hotelInfo) {
    return request({
        url: '/hotel/addHotel',
        method: 'POST',
        data: hotelInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

export const updateHotel = function (hotelInfo) {
    return request({
        url: '/hotel/updateHotel',
        method: 'POST',
        data: hotelInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

//删除用户
export const deleteHotel = function (hotelId) {
    return request.get('/hotel/deleteHotel/' + hotelId, {
    })
}

export const searchHotel = function (applyStatus) {
    return request.get('/hotel/searchHotel/' + applyStatus, {
    })
}

export const getHotelById = function (hotelId) {
    return request.get('/hotel/getHotelById/' + hotelId, {
    })
}

export const updateMyHotel = function (hotelInfo) {
    return request({
        url: '/hotel/updateMyHotel',
        method: 'POST',
        data: hotelInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

//申请酒店入驻
export const applicationHotel = function (hotelInfo) {
    return request({
        url: '/hotel/applicationHotel',
        method: 'POST',
        data: hotelInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}