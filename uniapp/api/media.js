import { request } from '@/utils/request.js'

// 广告列表
export function getAdvertisementList(data) {
  return request({
    url: `/api/v1/hospital/advertisement`,
    method: 'get',
    showLoading: false
  })
}

export function getAdvertisementDetail(id) {
  return request({
    url: `/api/v1/hospital/advertisement/${id}`,
    method: 'get',
    showLoading: false
  })
}
