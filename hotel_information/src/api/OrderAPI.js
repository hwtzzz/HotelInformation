import request from '@/api/request.js'

//添加用户信息
export const addBooking = function (orderInfo) {
  return request({
    url: '/order/addBooking',
    method: 'POST',
    data: orderInfo,
    header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
  })
}

export const updateOrderStatus = function (orderId, orderStatus) {
  return request.get('/order/updateOrderStatus/' + orderId + '/' + orderStatus, {
  })
}

export const getAllOrder = function (hotelId) {
  return request.get('/order/getAllOrder/' + hotelId, {
  })
}

export const addInit = function (orderId) {
  return request.get('/order/addInit/' + orderId, {
  })
}

export const userAddBooking = function (orderInfo) {
  return request({
    url: '/order/userAddBooking',
    method: 'POST',
    data: orderInfo,
    header: { 'Content-Type': 'multipart/form-data; boundary=----WebKitFormBoundaryVCFSAonTuDbVCoAN' }
  })
}

export const getMyOrder = function (userId) {
  return request.get('/order/getMyOrder/' + userId, {
  })
}

export const updateOrderAppraise = function (star, appraise, orderId) {
  return request.get('/order/updateOrderAppraise/' + star + '/' + appraise + '/' + orderId, {
  })
}

export const cancelOrder = function (orderId) {
  return request.get('/order/cancelOrder/' + orderId, {
  })
}