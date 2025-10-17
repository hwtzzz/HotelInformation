import request from '@/api/request.js'

//获取所有用户信息
export const getAllRoom = function () {
    return request.get('/room/getRoomList', {
    })
}

export const getRoomByHotelId = function (hotelId) {
    return request.get('/room/getRoomByHotelId/' + hotelId, {
    })
}

export const addRoom = function (roomInfo) {
    return request({
        url: '/room/addRoom',
        method: 'POST',
        data: roomInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

export const updateRoom = function (roomInfo) {
    return request({
        url: '/room/updateRoom',
        method: 'POST',
        data: roomInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

//删除用户
export const deleteRoom = function (roomId) {
    return request.get('/room/deleteRoom/' + roomId, {
    })
}


export const searchRoom = function (searchInfo) {
    return request({
        url: '/room/searchRoom',
        method: 'POST',
        data: searchInfo,
        header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
    })
}

export const getRoomType = function (hotelId) {
    return request.get('/room/getRoomType/' + hotelId, {
    })
}

export const getAllType = function () {
    return request.get('/roomType/getAllType', {
    })
}