import request from '@/api/request.js'

//获取所有用户信息
export const getAllRegion = function () {
  return request.get('/region/getRegionList', {
  })
}

export const addRegion = function (name) {
    return request.get('/region/addRegion/' + name, {
    })
  }

//删除用户
export const deleteRegion = function (regionId) {
  return request.get('/region/deleteRegion/' + regionId, {
  })
}

export const searchRegion = function (name) {
  return request.get('/region/searchRegion/' + name, {
    
  })
}