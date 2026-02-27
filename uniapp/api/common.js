/*
 * @Author: xiaobin
 * @Date: 2025-08-15 17:58:08
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-10-09 15:16:22
 * @FilePath: \uni5\api\common.js
 * @Description: 注释
 */
import { upload } from '@/utils/request.js'
import { request } from '@/utils/request.js'
import { getToken, DEFAULT_BASE_URL } from '@/utils/request.js'

// export function upload(data) {
//   return request({
//     url: '/api/v1/system/upload',
//     method: 'POST',
//     data
//   })
// }

// 上传文件
export function uploadInfo(file) {
  return upload({
    url: '/api/v1/hospital/upload', // 补全域名如需
    filePath: file.path || file.tempFilePath,
    name: 'file',
    formData: {} // 如需额外参数可加
  })
}

// 获取当前语言设置的函数
function getLanguage() {
  const lang = uni.getStorageSync('userLanguage')
  return lang || 'en'
}

// 全局错误处理
function handleError(res, customError) {
  if (!customError) {
    uni.showToast({ title: res?.message || '请求失败', icon: 'none' })
  }
}

// 批量上传问诊图片专用上传函数（name 为 'files'）
function uploadInquiryFile(filePath) {
  const token = getToken()
  const language = getLanguage()
  const realHeader = {
    'Accept-Language': language
  }
  if (token) {
    realHeader['Authorization'] = token
  }
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: DEFAULT_BASE_URL + '/api/v1/hospital/uploadInquiry',
      filePath: filePath,
      name: 'files', // 使用 'files' 作为参数名
      formData: {},
      header: realHeader,
      success: res => {
        let data = res.data
        try {
          data = JSON.parse(res.data)
        } catch (e) {}
        if (res.statusCode === 200 && (data.code === 0 || data.success || data.code === 200)) {
          resolve(data)
        } else {
          handleError(data, true)
          reject(data)
        }
      },
      fail: err => {
        reject(err)
      }
    })
  })
}

// 批量上传问诊图片
// files 是文件路径数组，例如: ['path1', 'path2', ...]
export function uploadInquiry(files) {
  if (!files || files.length === 0) {
    return Promise.reject(new Error('文件列表为空'))
  }

  // 由于 uni.uploadFile 只支持单文件上传，我们需要循环调用
  // 但为了保持与后端接口返回格式一致，我们合并所有结果
  return Promise.all(
    files.map((filePath, index) =>
      uploadInquiryFile(filePath).catch(err => {
        console.error(`上传文件 ${index + 1} 失败:`, filePath, err)
        throw err
      })
    )
  ).then(results => {
    // 合并所有结果
    const allData = {
      name: [],
      size: [],
      save_name: [],
      url: [],
      task_id: []
    }

    results.forEach((result, index) => {
      if (result && result.result) {
        const resultData = result.result
        // 处理数组格式的返回
        if (Array.isArray(resultData.task_id)) {
          allData.name.push(...(resultData.name || []))
          allData.size.push(...(resultData.size || []))
          allData.save_name.push(...(resultData.save_name || []))
          allData.url.push(...(resultData.url || []))
          allData.task_id.push(...resultData.task_id)
        } else if (resultData.task_id) {
          // 单个文件的情况（可能是字符串）
          if (Array.isArray(resultData.name)) {
            allData.name.push(...resultData.name)
            allData.size.push(...(resultData.size || []))
            allData.save_name.push(...(resultData.save_name || []))
            allData.url.push(...(resultData.url || []))
          } else {
            allData.name.push(resultData.name)
            allData.size.push(resultData.size)
            allData.save_name.push(resultData.save_name)
            allData.url.push(resultData.url)
          }
          // task_id 可能是字符串或数组
          if (Array.isArray(resultData.task_id)) {
            allData.task_id.push(...resultData.task_id)
          } else {
            allData.task_id.push(resultData.task_id)
          }
        }
      } else {
        console.warn(`文件 ${index + 1} 上传结果异常:`, result)
      }
    })

    // 返回合并后的结果，格式与接口返回一致
    return {
      code: 200,
      success: true,
      message: 'success',
      result: allData
    }
  })
}

export function checkUpdate(data, showLoading = true) {
  return request({
    url: `/api/v1/public/check_update?app_type=${data.app_type}&version_name=${data.version_name}`,
    showLoading: showLoading,
    method: 'get',
    showLoading: false
  })
}

// 获取用户和隐私协议
export function getAgreement() {
  return request({
    url: `/api/v1/hospital/config/agreement`,
    method: 'get',
    showLoading: false
  })
}

// 获取处方配置
export function getRxConfig() {
  return request({
    url: `/api/v1/hospital/config/rxIsShow`,
    method: 'get',
    showLoading: false
  })
}

// 获取数据来源说明
export function getDataSource() {
  return request({
    url: `/api/v1/hospital/config/dataSource`,
    method: 'get',
    showLoading: true
  })
}

// 获取正确姿势指南
export function getPostureGuide(data) {
  const { type, lang } = data || {}
  let url = `/api/v1/public/example-image`
  if (type) {
    url += `?type=${type}`
  }

  return request({
    url,
    method: 'get',
    showLoading: false
  })
}