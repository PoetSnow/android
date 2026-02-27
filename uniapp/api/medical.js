/*
 * @Author: xiaobin
 * @Date: 2025-09-11 14:17:57
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-09-11 14:18:09
 * @FilePath: \uni5\api\medical.js
 * @Description: 注释
 */
import { request } from '@/utils/request.js'

// 获取选填信息
export function getOptionalInfo() {
  return request({
    url: `/api/v1/hospital/consent/optional/info`,
    method: 'get',
    showLoading: false
  })
}

// 获取中药列表
export function getDrugs(data) {
  return request({
    url: `/api/v1/hospital/drugs?pageSize=${data.pageSize}&page=${data.page}&name=${data.name}`,
    method: 'get',
    showLoading: false
  })
}

// 根据code获取字典
export function getDict(data) {
  return request({
    url: `/api/v1/hospital/dict?code=${data.code}`,
    method: 'get',
    showLoading: false
  })
}

// 获取疾病列表
export function getDisease(data) {
  return request({
    url: `/api/v1/hospital/disease?pageSize=${data.pageSize}&page=${data.page}&name=${data.name}`,
    method: 'get',
    showLoading: false
  })
}

// 提交中药处方
export function treatmentRecordChineseMedicine(data) {
  return request({
    url: '/api/v1/hospital/treatmentRecord/chinese/medicine',
    method: 'POST',
    data
  })
}

// 获取中药处方列表
export function getTreatmentRecordChineseMedicineList(data) {
  return request({
    url: `/api/v1/hospital/treatmentRecord/chinese/medicine?pageSize=${data.pageSize}&page=${data.page}`,
    method: 'get',
    data: data,
    showLoading: false
  })
}

// 获取中药处方详情
export function getTreatmentRecordChineseMedicineDetail(outpatient_no) {
  return request({
    url: `/api/v1/hospital/treatmentRecord/chinese/medicine/${outpatient_no}`,
    method: 'get',
    showLoading: false
  })
}

// 获取知情说明书
export function getConsentForm(id) {
  return request({
    url: `/api/v1/hospital/consent/${id}`,
    method: 'get',
    showLoading: false
  })
}

// 申请开票
export function applyInvoice(data) {
  return request({
    url: '/api/v1/hospital/invoice',
    method: 'POST',
    data
  })
}

// 获取开票记录列表
export function getInvoiceList(data) {
  let url = `/api/v1/hospital/invoice?pageSize=${data.pageSize}&page=${data.page}`

  // 如果有日期参数，添加到URL中
  if (data.start) {
    url += `&start=${data.start}`
  }
  if (data.end) {
    url += `&end=${data.end}`
  }
  if (data.status) {
    url += `&status=${data.status}`
  }
  return request({
    url: url,
    method: 'get',
    showLoading: false
  })
}

// 获取开票详情
export function getInvoiceDetail(id) {
  return request({
    url: `/api/v1/hospital/invoice/${id}`,
    method: 'get',
    showLoading: false
  })
}

// 审核通过开票
export function approveInvoice(id) {
  return request({
    url: `/api/v1/hospital/invoice/approve/${id}`,
    method: 'put'
  })
}

// 审核拒绝开票
export function rejectInvoice(id) {
  return request({
    url: `/api/v1/hospital/invoice/reject/${id}`,
    method: 'put'
  })
}

// 发票下载
export function downloadInvoice(data) {
  return request({
    url: `/api/v1/hospital/invoice/download/${data.id}`,
    method: 'get',
    data: data,
    showLoading: false
  })
}