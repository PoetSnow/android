/**
 * 阿里云 OSS 上传工具
 * @description 通用的阿里云 OSS 文件上传方法
 */

/**
 * 获取国际化文本
 * @param {string} key - 国际化键
 * @param {Array} params - 参数数组（可选）
 * @returns {string} 国际化文本
 */
function t(key, params = []) {
  if (typeof uni !== 'undefined' && uni.$t) {
    if (params && params.length > 0) {
      return uni.$t(key, params)
    }
    return uni.$t(key)
  }
  return key
}

/**
 * 获取 OSS 上传凭证
 * @param {string} tokenUrl - 获取凭证的接口地址（可选，如果不提供则使用默认接口）
 * @param {string} folderPath - 文件夹路径（可选，如 face/YYYYMMdd，用于请求上传凭证）
 * @returns {Promise<Object>} 返回 OSS 上传凭证对象，包含 accessid, policy, signature, dir, host, expire 等
 */
async function getOSSCredentials(tokenUrl = '/api/v1/hospital/config/alyToken', folderPath = '') {
  try {
    const { request } = await import('@/utils/request.js')
    
    // 构建请求参数
    const params = {}
    if (folderPath) {
      params.folderPath = folderPath
    }
    
    const res = await request({
      url: tokenUrl,
      method: 'GET',
      data: params,
      showLoading: false
    })
    
    if (res.code === 200 || res.success) {
      const credentials = res.result || res.data
          return normalizeCredentials(credentials)
    }
    
    throw new Error(res.message || t('common.oss_system_error'))
  } catch (error) {
    console.error('获取 OSS 凭证失败:', error)
    throw error
  }
}

/**
 * 标准化 OSS 凭证格式
 * @param {Object} credentials - 原始凭证对象（可能是 STS 格式或 PostObject 格式）
 * @returns {Object} 标准化后的凭证对象
 */
function normalizeCredentials(credentials) {
  if (!credentials) {
    return credentials
  }
  
  // 如果已经是 PostObject 格式（有 accessid），直接返回
  if (credentials.accessid && credentials.policy && credentials.signature) {
    return credentials
  }
  
  // 如果是 STS 格式，转换为 PostObject 格式
  if (credentials.accessKeyId) {
    const normalized = {
      ...credentials,
      accessid: credentials.accessid || credentials.accessKeyId,
      policy: credentials.policy,
      signature: credentials.signature,
      securityToken: credentials.securityToken || credentials.security_token
    }
    
    // 设置 host 默认值（如果后端没有返回）
    if (!normalized.host) {
      normalized.host = "https://appadly-file.oss-accelerate.aliyuncs.com"
    }
    
    // dir 必须由后端返回，不设置默认值
    
    return normalized
  }
  
  return credentials
}

/**
 * 生成文件路径
 * @param {string} folder - 文件夹路径（可选）
 * @param {string} fileName - 文件名（可选，如果不提供则自动生成）
 * @returns {string} 文件路径
 */
function generateFilePath(folder = '', fileName = '') {
  if (fileName) {
    return folder ? `${folder}/${fileName}` : fileName
  }
  
  const timestamp = Date.now()
  const random = Math.random().toString(36).substring(2, 8)
  const ext = 'jpg'
  
  return folder ? `${folder}/${timestamp}_${random}.${ext}` : `${timestamp}_${random}.${ext}`
}

/**
 * 上传文件到 OSS（使用文件路径，使用 PostObject 方式）
 * @param {string} filePath - 文件路径（本地临时文件路径）
 * @param {Object} options - 上传选项
 * @param {string} options.folderPath - 文件夹路径（可选，如 face/YYYYMMdd，用于请求上传凭证）
 * @param {string} options.folder - 文件夹路径（可选，已废弃，会追加到 dir 后面）
 * @param {string} options.fileName - 文件名（可选，如果不提供则自动生成）
 * @param {string} options.tokenUrl - 获取凭证的接口地址（可选）
 * @param {Object} options.credentials - 直接提供的 OSS 凭证对象（可选）
 *   支持两种格式：
 *   1. PostObject 格式：{ accessid, policy, signature, host, dir, securityToken }
 *   2. STS 格式：{ accessKeyId, accessKeySecret, securityToken, expiration }
 *   注意：如果使用 STS 格式，需要后端同时返回 policy 和 signature
 * @param {Function} options.onProgress - 上传进度回调（可选）
 * @param {boolean} options.showLoading - 是否显示加载提示（默认 false）
 * @returns {Promise<Object>} 返回上传结果，包含 url, path, name, key 等
 * 
 * @example
 * // 使用文件夹路径上传
 * await uploadFileToOSS(filePath, { folderPath: 'face/20241202' })
 * 
 * @example
 * // 使用 STS 凭证上传（需要后端返回完整的凭证，包含 policy 和 signature）
 * const stsCredentials = {
 *   accessKeyId: "STS.NYMUiJXoQqh4pxEHf1uwjXdyg",
 *   accessKeySecret: "FXVhui3dYmrfLh2UroxJ4T6N1PnnTUK2Uy3Lg3iTz4t9",
 *   securityToken: "CAISvwJ1q6Ft5B2yfSjIr5r4HtP+...",
 *   expiration: "2025-12-02T09:03:50Z",
 *   policy: "eyJleHBpcmF0aW9uIjoi...",  // 需要后端生成
 *   signature: "XHqcFUACveb41tR9/j39he62MCE=",  // 需要后端生成
 *   host: "https://appadly-file.oss-accelerate.aliyuncs.com",
 *   dir: "ai/202512/"
 * }
 * await uploadFileToOSS(filePath, { credentials: stsCredentials })
 */
async function uploadFileToOSS(filePath, options = {}) {
  const { folderPath = '', folder = '', fileName = '', tokenUrl, onProgress, showLoading = false, credentials: providedCredentials } = options
  
  try {
    if (showLoading) {
      uni.showLoading({
        title: t('common.uploading'),
        mask: true
      })
    }
    
    // 1. 获取 OSS 凭证
    // 如果 options 中直接提供了 credentials，则使用提供的凭证
    // 否则从后端接口获取
    let credentials = providedCredentials
    
    if (!credentials) {
      credentials = await getOSSCredentials(tokenUrl, folderPath)
    }
    
    // 标准化凭证格式（支持 STS 格式和 PostObject 格式）
    credentials = normalizeCredentials(credentials)
    
    // 验证必需的字段
    if (!credentials || !credentials.accessid || !credentials.policy || !credentials.signature || !credentials.dir) {
      throw new Error(t('common.oss_system_error'))
    }
    
    // 2. 生成文件路径
    const dir = credentials.dir
    
    // 生成文件名
    let finalFileName = fileName
    if (!finalFileName) {
      const ext = filePath.split('.').pop()?.toLowerCase() || 'jpg'
      finalFileName = `${Date.now()}_${Math.floor(Math.random() * 1000)}.${ext}`
    }
    
    // 构建 OSS key：使用后端返回的 dir + 前端生成的文件名
    const normalizedDir = dir.endsWith('/') ? dir : `${dir}/`
    const ossKey = `${normalizedDir}${finalFileName}`
    
    // 3. 构建表单数据
    const formData = {
      'key': ossKey,
      'policy': credentials.policy,
      'OSSAccessKeyId': credentials.accessid,
      'signature': credentials.signature,
      'success_action_status': '200'
    }
    
    // 添加 STS Token（如果存在）
    if (credentials.securityToken) {
      formData['x-oss-security-token'] = credentials.securityToken
    }
    
    // OSS 上传 URL
    const uploadUrl = credentials.host || ''
    
    // 4. 使用 uni.uploadFile 上传到 OSS
    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url: uploadUrl,
        filePath: filePath,
        name: 'file',
        formData: formData,
        success: (uploadRes) => {
          if (showLoading) {
            uni.hideLoading()
          }
          
          if (uploadRes.statusCode === 200) {
            // 构建文件访问 URL
            const fileUrl = uploadUrl.endsWith('/') 
              ? `${uploadUrl}${formData.key}`
              : `${uploadUrl}/${formData.key}`
            resolve({
              url: fileUrl,
              path: ossKey,
              name: finalFileName,
              key: ossKey
            })
          } else {
            console.error('OSS 上传失败，状态码:', uploadRes.statusCode)
            console.error('OSS 错误响应:', uploadRes.data)
            const errorMsg = t('common.oss_system_error')
            uni.showToast({
              title: errorMsg,
              icon: 'none',
              duration: 3000
            })
            reject(new Error(errorMsg))
          }
        },
        fail: (err) => {
          if (showLoading) {
            uni.hideLoading()
          }
          console.error('OSS 上传失败:', err)
          uni.showToast({
            title: t('common.oss_system_error'),
            icon: 'none',
            duration: 3000
          })
          reject(err)
        }
      })
    })
  } catch (error) {
    if (showLoading) {
      uni.hideLoading()
    }
    console.error('上传文件到 OSS 失败:', error)
    uni.showToast({
      title: t('common.oss_system_error'),
      icon: 'none'
    })
    throw error
  }
}

/**
 * 上传 base64 数据到 OSS
 * @param {string} base64Data - base64 格式的文件数据（包含 data:image/jpeg;base64, 前缀）
 * @param {Object} options - 上传选项
 * @param {string} options.folderPath - 文件夹路径（可选，如 face/YYYYMMdd，用于请求上传凭证）
 * @param {string} options.folder - 文件夹路径（可选，已废弃，会追加到 dir 后面）
 * @param {string} options.fileName - 文件名（可选，如果不提供则自动生成）
 * @param {string} options.tokenUrl - 获取凭证的接口地址（可选）
 * @param {Function} options.onProgress - 上传进度回调（可选）
 * @param {boolean} options.showLoading - 是否显示加载提示（默认 false）
 * @returns {Promise<Object>} 返回上传结果，包含 url, path, name 等
 */
async function uploadBase64ToOSS(base64Data, options = {}) {
  const { folderPath = '', folder = '', fileName = '', tokenUrl, onProgress, showLoading = false } = options
  
  try {
    if (showLoading) {
      uni.showLoading({
        title: t('common.uploading'),
        mask: true
      })
    }
    
    // 解析 base64 数据
    const parts = base64Data.split(',')
    const mimeType = parts[0].match(/data:([^;]+)/)?.[1] || 'image/jpeg'
    const base64Content = parts[1] || base64Data
    
    // 根据 MIME 类型确定文件扩展名
    const extMap = {
      'image/jpeg': 'jpg',
      'image/jpg': 'jpg',
      'image/png': 'png',
      'image/gif': 'gif',
      'image/webp': 'webp',
      'application/pdf': 'pdf',
      'application/msword': 'doc',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document': 'docx',
      'application/vnd.ms-excel': 'xls',
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': 'xlsx',
      'application/vnd.ms-powerpoint': 'ppt',
      'application/vnd.openxmlformats-officedocument.presentationml.presentation': 'pptx'
    }
    const ext = extMap[mimeType] || 'jpg'
    
    // 生成文件名
    let finalFileName = fileName
    if (!finalFileName) {
      const timestamp = Date.now()
      const random = Math.random().toString(36).substring(2, 8)
      finalFileName = `${timestamp}_${random}.${ext}`
    }
    
    // 将 base64 转换为临时文件路径
    let filePath = null
    
    // #ifdef APP-PLUS
    filePath = await saveBase64ToTempFile(base64Content, ext)
    // #endif
    
    // #ifdef H5
    const blob = base64ToBlob(base64Content, mimeType)
    filePath = URL.createObjectURL(blob)
    // #endif
    
    // #ifndef APP-PLUS || H5
    filePath = await saveBase64ToTempFile(base64Content, ext)
    // #endif
    
    // 上传文件
    const result = await uploadFileToOSS(filePath, {
      folderPath,
      folder,
      fileName: finalFileName,
      tokenUrl,
      onProgress,
      showLoading: false
    })
    
    // 清理临时文件（H5 端）
    // #ifdef H5
    if (filePath && filePath.startsWith('blob:')) {
      URL.revokeObjectURL(filePath)
    }
    // #endif
    
    if (showLoading) {
      uni.hideLoading()
    }
    
    return result
  } catch (error) {
    if (showLoading) {
      uni.hideLoading()
    }
    console.error('上传 base64 到 OSS 失败:', error)
    uni.showToast({
      title: t('common.oss_system_error'),
      icon: 'none'
    })
    throw error
  }
}

/**
 * 读取文件为 base64
 * @param {string} filePath - 文件路径
 * @returns {Promise<string>} base64 字符串
 */
function readFileAsBase64(filePath) {
  return new Promise((resolve, reject) => {
    // #ifdef APP-PLUS
    plus.io.resolveLocalFileSystemURL(filePath, entry => {
      entry.file(file => {
        const reader = new plus.io.FileReader()
        reader.onloadend = e => {
          resolve(e.target.result)
        }
        reader.onerror = err => {
          reject(err)
        }
        reader.readAsDataURL(file)
      }, reject)
    }, reject)
    // #endif
    
    // #ifndef APP-PLUS
    uni.getFileSystemManager().readFile({
      filePath: filePath,
      encoding: 'base64',
      success: (res) => {
        // 根据文件路径确定 MIME 类型
        const ext = filePath.split('.').pop().toLowerCase()
        const mimeMap = {
          'jpg': 'image/jpeg',
          'jpeg': 'image/jpeg',
          'png': 'image/png',
          'gif': 'image/gif',
          'pdf': 'application/pdf'
        }
        const mimeType = mimeMap[ext] || 'application/octet-stream'
        resolve(`data:${mimeType};base64,${res.data}`)
      },
      fail: reject
    })
    // #endif
  })
}

/**
 * 将 base64 转换为 Blob（H5 端）
 * @param {string} base64 - base64 字符串
 * @param {string} mimeType - MIME 类型
 * @returns {Blob} Blob 对象
 */
function base64ToBlob(base64, mimeType) {
  const byteCharacters = atob(base64)
  const byteNumbers = new Array(byteCharacters.length)
  for (let i = 0; i < byteCharacters.length; i++) {
    byteNumbers[i] = byteCharacters.charCodeAt(i)
  }
  const byteArray = new Uint8Array(byteNumbers)
  return new Blob([byteArray], { type: mimeType })
}

/**
 * 将 base64 保存为临时文件（App 端）
 * @param {string} base64 - base64 字符串
 * @param {string} ext - 文件扩展名
 * @returns {Promise<string>} 临时文件路径
 */
function saveBase64ToTempFile(base64, ext) {
  return new Promise((resolve, reject) => {
    // #ifdef APP-PLUS
    const tempFileName = `temp_${Date.now()}_${Math.random().toString(36).substring(2, 8)}.${ext}`
    const tempDir = plus.io.convertLocalFileSystemURL('_doc/')
    
    plus.io.resolveLocalFileSystemURL(tempDir, entry => {
      entry.getFile(tempFileName, { create: true, exclusive: false }, fileEntry => {
        fileEntry.createWriter(writer => {
          writer.onwriteend = () => {
            resolve(fileEntry.fullPath)
          }
          writer.onerror = reject
          
          // 将 base64 转换为 Blob
          const byteCharacters = atob(base64)
          const byteNumbers = new Array(byteCharacters.length)
          for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i)
          }
          writer.write(new Blob([new Uint8Array(byteNumbers)]))
        }, reject)
      }, reject)
    }, reject)
    // #endif
    
    // #ifndef APP-PLUS
    const tempFileName2 = `temp_${Date.now()}_${Math.random().toString(36).substring(2, 8)}.${ext}`
    const fs = uni.getFileSystemManager()
    const tempFilePath = `${uni.env.USER_DATA_PATH}/${tempFileName2}`
    
    // 将 base64 转换为 ArrayBuffer
    const byteCharacters = atob(base64)
    const byteNumbers = new Array(byteCharacters.length)
    for (let i = 0; i < byteCharacters.length; i++) {
      byteNumbers[i] = byteCharacters.charCodeAt(i)
    }
    const uint8Array = new Uint8Array(byteNumbers)
    
    fs.writeFile({
      filePath: tempFilePath,
      data: uint8Array.buffer,
      success: () => resolve(tempFilePath),
      fail: reject
    })
    // #endif
  })
}

/**
 * 批量上传文件到 OSS
 * @param {Array<string>} filePaths - 文件路径数组
 * @param {Object} options - 上传选项
 * @returns {Promise<Array>} 返回上传结果数组
 */
async function uploadFilesToOSS(filePaths, options = {}) {
  const results = []
  for (const filePath of filePaths) {
    try {
      const result = await uploadFileToOSS(filePath, options)
      results.push({ success: true, data: result })
    } catch (error) {
      results.push({ success: false, error: error.message })
    }
  }
  return results
}

export {
  getOSSCredentials,
  uploadFileToOSS,
  uploadBase64ToOSS,
  uploadFilesToOSS,
  generateFilePath
}

