import { request } from '@/utils/request.js'

// 登录
export function loginApi(data) {
  return request({
    url: '/api/v1/hospital/login',
    method: 'POST',
    data
  })
}

// 注册
export function registerApi(data) {
  return request({
    url: '/api/v1/hospital/register',
    method: 'POST',
    data
  })
}

// 发送验证码
export function sendCode(data) {
  return request({
    url: '/api/v1/hospital/sendCode',
    method: 'POST',
    data
  })
}

// 重置密码
export function resetPwd(data) {
  // "email": "string",
  // "new_password": "string",
  // "email_code": "string"

  return request({
    url: '/api/v1/hospital/resetPasswd',
    method: 'POST',
    data
  })
}

// 获取用户列表
export function getMembers(data) {
  return request({
    url: `/api/v1/hospital/member?pageSize=${data.pageSize}&page=${data.page}&username=${data.name}&name=${data.name}`,
    method: 'get',
    showLoading: false
  })
}
// 更新用户信息
export function updateUserInfo(data) {
  console.log('updateUserInfo', data.user_id)
  return request({
    url: `/api/v1/hospital/member/${data.user_id}`,
    method: 'put',
    data
  })
}

// 获取医生列表
export function getDoctorList(data) {
  let url = `/api/v1/hospital/doctor?pageSize=${data.pageSize}&page=${data.page}&name=${data.name}`
  
  // 只有当 doctor_is_recommend 参数存在且不为空时才添加到 URL
  if (data.doctor_is_recommend !== undefined && data.doctor_is_recommend !== '') {
    url += `&doctor_is_recommend=${data.doctor_is_recommend}`
  }
  
  // 只有当 doctor_type 参数存在且不为空时才添加到 URL
  if (data.doctor_type !== undefined && data.doctor_type !== '') {
    url += `&doctor_type=${data.doctor_type}`
  }
  
  return request({
    url: url,
    method: 'get',
    showLoading: false
  })
}

// 获取医生详情
export function getDoctorDetail(id) {
  return request({
    url: `/api/v1/hospital/doctor/${id}`,
    method: 'get',
    showLoading: false
  })
}

// 获取医生类型列表
export function getDoctorTypeList(data) {
  return request({
    url: `/api/v1/hospital/doctor/type/list`,
    method: 'get',
    showLoading: false
  })
}

// 保存医生详情
export function saveDoctorDetails(data) {
  return request({
    url: `/api/v1/hospital/doctor/${data.id}`,
    method: 'put',
    data
  })
}

// 重置签名
export function resetSignature(data) {
  return request({
    url: '/api/v1/hospital/resetSignature',
    method: 'POST',
    data
  })
}

// 上传签名
export function uploadSignature(data) {
  return request({
    url: '/api/v1/hospital/uploadSignature',
    method: 'POST',
    data
  })
}

// 注销账号
export function deleteUser(data) {
  return request({
    url: '/api/v1/public/delete_user',
    method: 'POST',
    data: data
  })
}

