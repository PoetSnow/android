/*
 * @Author: xiaobin
 * @Date: 2025-08-15 17:58:08
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-09-11 14:20:41
 * @FilePath: \uni5\api\order.js
 * @Description: 注释
 */
import { request } from '@/utils/request.js'

//获取助手数据
export function getAssistant(type) {
  return request({
    url: `/api/v1/hospital/assistant?type=${type}`,
    method: 'get',
    showLoading: false
  })
}

//获取产品列表
export function getProducts(data) {
  return request({
    url: `/api/v1/hospital/goods?pageSize=${data.pageSize}&page=${data.page}&en_name=${data.name}&zh_name=${data.name}&type=${data.type}`,
    method: 'get',
    showLoading: false
  })
}

// 提交治疗记录
export function treatmentRecord(data) {
  return request({
    url: '/api/v1/hospital/treatmentRecord',
    method: 'POST',
    data
  })
}
//获取治疗记录列表
export function getOrderList(data) {
  return request({
    url: `/api/v1/hospital/treatmentRecord?pageSize=${data.pageSize}&page=${data.page}`,
    method: 'get',
    data: data,
    showLoading: false
  })
}

//获取治疗记录详情
export function getOrderDetail(outpatient_no) {
  return request({
    url: `/api/v1/hospital/treatmentRecord/${outpatient_no}`,
    method: 'get',
    showLoading: false
  })
}

//获取诊断报告状态
export function getDiagnoseReportStatus() {
  return request({
    url: `/api/v1/hospital/diagnoseReport/status`,
    method: 'get',
    showLoading: false
  })
}

// 创建诊断报告
export function createDiagnoseReport() {
  return request({
    url: `/api/v1/hospital/diagnoseReport`,
    method: 'post',
    showLoading: false
  })
}

// 获取诊断报告
export function getDiagnoseReport(rep_id) {
  return request({
    url: `/api/v1/hospital/diagnoseReport/${rep_id}`,
    method: 'get',
    showLoading: false
  })
}

// 获取诊断报告列表
export function getDiagnoseReportList(data) {
  let url = `/api/v1/hospital/diagnoseReport?pageSize=${data.pageSize}&page=${data.page}`

  // 如果有日期参数，添加到URL中
  if (data.date) {
    url += `&date=${data.date}`
  }

  return request({
    url: url,
    method: 'get',
    data: data,
    showLoading: false
  })
}

// 获取诊断报告PDF文件
export function getPDFFile(rep_id) {
  return request({
    url: `/api/v1/hospital/diagnoseReport/file?rep_id=${rep_id}`,
    method: 'get',
    showLoading: false
  })
}

export function uploadInfoBase(data) {
  return request({
    url: '/api/v1/hospital/uploadBase', // 补全域名如需
    method: 'post',
    data
  })
}

// 获取诊断记录列表
export function getDiagnosisList(data) {
  return request({
    url: `/api/v1/hospital/diagnosis?pageSize=${data.pageSize}&page=${data.page}&start_date=${data.start_date || ''}&end_date=${data.end_date || ''}`,
    method: 'get',
    showLoading: false
  })
}

// 获取诊断记录详情
export function getDiagnosisDetail(id) {
  return request({
    url: `/api/v1/hospital/diagnosis/${id}`,
    method: 'get',
    showLoading: false
  })
}
