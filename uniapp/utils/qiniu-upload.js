/**
 * 七牛云上传工具
 * @description 通用的七牛云文件上传方法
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
      // uni.$t 支持数组参数进行插值
      return uni.$t(key, params)
    }
    return uni.$t(key)
  }
  // 如果 uni.$t 不存在，返回 key 作为后备
  return key
}

/**
 * 获取七牛云上传token
 * @param {string} tokenUrl - 获取token的接口地址（可选，如果不提供则使用默认接口）
 * @returns {Promise<string>} 返回上传token
 */
async function getQiniuToken(tokenUrl = '/api/v1/hospital/config/qiniuToken') {
  try {
    const { request } = await import('@/utils/request.js')
    const res = await request({
      url: tokenUrl,
      method: 'GET',
      showLoading: false
    })
    
    if (res.code === 200 || res.success) {
      return res.result?.token || res.result || res.data?.token || res.data
    }
    
    throw new Error(res.message || t('common.qiniu_token_failed'))
  } catch (error) {
    console.error('获取七牛云token失败:', error)
    throw error
  }
}

/**
 * 上传文件到七牛云
 * @param {Object} options - 上传配置
 * @param {string} options.filePath - 要上传的文件路径（必填）
 * @param {string} options.token - 七牛云上传token（可选，如果不提供会自动获取）
 * @param {string} options.tokenUrl - 获取token的接口地址（可选，默认 '/api/v1/system/qiniu/token'）
 * @param {string} options.key - 文件在七牛云中的key，格式：文件夹名/文件名（必填，需要手动指定）
 * @param {string} options.folder - 文件夹名（可选，如果提供了folder和fileName，会自动拼接为key）
 * @param {string} options.fileName - 文件名（可选，如果提供了folder和fileName，会自动拼接为key）
 * @param {string} options.domain - CDN加速域名（必填，用于返回完整URL）
 * @param {Function} options.onProgress - 上传进度回调函数（可选）
 * @param {boolean} options.showLoading - 是否显示加载提示（默认 true）
 * @param {string} options.loadingText - 加载提示文字（默认 '上传中...'）
 * @returns {Promise<Object>} 返回上传结果，包含key和url（格式：domain/文件夹名/文件名）
 * 
 * @example
 * // 使用key参数（推荐）
 * const result = await uploadToQiniu({
 *   filePath: '/tmp/image.jpg',
 *   key: 'images/photo_001.jpg',  // 文件夹名/文件名
 *   domain: 'https://cdn.example.com'
 * })
 * console.log(result.url) // https://cdn.example.com/images/photo_001.jpg
 * 
 * @example
 * // 使用folder和fileName参数（自动拼接）
 * const result = await uploadToQiniu({
 *   filePath: '/tmp/image.jpg',
 *   folder: 'images',
 *   fileName: 'photo_001.jpg',
 *   domain: 'https://cdn.example.com'
 * })
 * console.log(result.url) // https://cdn.example.com/images/photo_001.jpg
 */
export async function uploadToQiniu(options = {}) {
  const {
    filePath,
    token: providedToken,
    tokenUrl,
    key: providedKey,
    folder = '',
    fileName = '',
    domain = '',
    onProgress,
    showLoading = true,
    loadingText = ''
  } = options

  // 参数验证
  if (!filePath) {
    throw new Error(t('common.qiniu_filepath_required'))
  }

  if (!domain) {
    throw new Error(t('common.qiniu_domain_required'))
  }

  try {
    // 显示加载提示
    if (showLoading) {
      uni.showLoading({
        title: loadingText || t('common.uploading'),
        mask: true
      })
    }

    // 获取上传token
    let uploadToken = providedToken
    if (!uploadToken) {
      uploadToken = await getQiniuToken(tokenUrl)
    }

    if (!uploadToken) {
      throw new Error(t('common.qiniu_token_failed'))
    }

    // 确定文件key（文件夹名/文件名）
    let fileKey = providedKey
    if (!fileKey) {
      // 如果提供了folder和fileName，自动拼接
      if (folder && fileName) {
        fileKey = `${folder}/${fileName}`
      } else {
        throw new Error(t('common.qiniu_key_required'))
      }
    }

    // 确保key格式正确（文件夹名/文件名）
    if (!fileKey.includes('/')) {
      throw new Error(t('common.qiniu_key_format_error'))
    }

    // 七牛云上传地址（华东区域，其他区域需要修改）
    const uploadUrl = 'https://upload-z2.qiniup.com'
    // 其他区域：
    // 华东: https://upload-z0.qiniup.com
    // 华北: https://upload-z1.qiniup.com
    // 华南: https://upload-z2.qiniup.com
    // 北美: https://upload-na0.qiniup.com
    // 东南亚: https://upload-as0.qiniup.com

    // 上传文件
    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url: uploadUrl,
        filePath: filePath,
        name: 'file',
        formData: {
          token: uploadToken,
          key: fileKey
        },
        success: (res) => {
          if (showLoading) {
            uni.hideLoading()
          }

          try {
            const data = JSON.parse(res.data)
            
            // 七牛云上传成功返回格式: { key: "xxx", hash: "xxx" }
            if (data.key || data.hash) {
              // 使用返回的key或指定的key
              const finalKey = data.key || fileKey
              
              // 构建完整URL：domain/文件夹名/文件名
              const fileUrl = `${domain.replace(/\/$/, '')}/${finalKey}`

              resolve({
                success: true,
                key: finalKey,
                hash: data.hash,
                url: fileUrl,
                originalResponse: data
              })
            } else {
              throw new Error(t('common.qiniu_server_error'))
            }
          } catch (error) {
            console.error('解析上传结果失败:', error, res.data)
            reject(new Error(t('common.qiniu_parse_failed')))
          }
        },
        fail: (err) => {
          if (showLoading) {
            uni.hideLoading()
          }
          
          console.error('七牛云上传失败:', err)
          uni.showToast({
            title: err.errMsg || t('common.qiniu_upload_failed'),
            icon: 'none'
          })
          reject(err)
        },
      })
    })
  } catch (error) {
    if (showLoading) {
      uni.hideLoading()
    }
    
    console.error('七牛云上传错误:', error)
    uni.showToast({
      title: error.message || t('common.qiniu_upload_failed'),
      icon: 'none'
    })
    throw error
  }
}

/**
 * 批量上传文件到七牛云
 * @param {Array} files - 文件列表，每个文件必须包含 filePath 和 key（或 folder + fileName）
 * @param {Object} commonOptions - 公共配置（会合并到每个文件的配置中），必须包含 domain
 * @param {Function} onProgress - 上传进度回调函数，参数为 { current: 当前上传数量, total: 总数量, index: 当前文件索引, filePath: 当前文件路径 }
 * @param {boolean} stopOnError - 遇到错误时是否停止上传（默认 false，继续上传其他文件）
 * @returns {Promise<Object>} 返回上传结果对象，包含 success（成功列表）、failed（失败列表）和 all（全部结果）
 * 
 * @example
 * // 批量上传，每个文件手动指定key（文件夹名/文件名）
 * const results = await uploadMultipleToQiniu([
 *   { filePath: '/tmp/image1.jpg', key: 'images/photo_001.jpg' },
 *   { filePath: '/tmp/image2.jpg', key: 'images/photo_002.jpg' },
 *   { filePath: '/tmp/video1.mp4', key: 'videos/video_001.mp4' }
 * ], {
 *   domain: 'https://cdn.example.com',  // CDN加速域名
 *   token: 'your-upload-token',  // 可选，如果不提供会自动获取
 *   showLoading: true
 * })
 * // 返回的URL格式：https://cdn.example.com/images/photo_001.jpg
 * 
 * @example
 * // 使用folder和fileName自动拼接key
 * const results = await uploadMultipleToQiniu([
 *   { filePath: '/tmp/image1.jpg', folder: 'images', fileName: 'photo_001.jpg' },
 *   { filePath: '/tmp/image2.jpg', folder: 'images', fileName: 'photo_002.jpg' }
 * ], {
 *   domain: 'https://cdn.example.com',
 *   showLoading: true
 * })
 * 
 * @example
 * // 带进度回调
 * const results = await uploadMultipleToQiniu(
 *   [
 *     { filePath: '/tmp/image1.jpg', key: 'images/photo_001.jpg' },
 *     { filePath: '/tmp/image2.jpg', key: 'images/photo_002.jpg' }
 *   ],
 *   {
 *     domain: 'https://cdn.example.com',
 *     showLoading: true
 *   },
 *   (progress) => {
 *     console.log(`上传进度: ${progress.current}/${progress.total}`)
 *   }
 * )
 */
export async function uploadMultipleToQiniu(
  files = [],
  commonOptions = {},
  onProgress = null,
  stopOnError = false
) {
  if (!Array.isArray(files) || files.length === 0) {
    throw new Error(t('common.qiniu_files_required'))
  }

  const results = {
    success: [],
    failed: [],
    all: []
  }

  // 显示总进度loading
  if (commonOptions.showLoading) {
    uni.showLoading({
      title: `${t('common.uploading')} 0/${files.length}`,
      mask: true
    })
  }

  // 逐个上传文件
  for (let index = 0; index < files.length; index++) {
    const file = files[index]
    
    try {
      const options = {
        ...commonOptions,
        ...file,
        showLoading: false // 批量上传时不显示单个文件的loading
      }

      // 更新进度
      if (commonOptions.showLoading) {
        uni.showLoading({
          title: `${t('common.uploading')} ${index + 1}/${files.length}`,
          mask: true
        })
      }

      if (onProgress && typeof onProgress === 'function') {
        onProgress({
          current: index + 1,
          total: files.length,
          index: index,
          filePath: file.filePath || file.path
        })
      }

      // 上传文件
      const result = await uploadToQiniu(options)
      
      results.success.push({
        index,
        filePath: file.filePath || file.path,
        ...result
      })
      results.all.push({
        index,
        filePath: file.filePath || file.path,
        success: true,
        ...result
      })

    } catch (error) {
      const errorResult = {
        index,
        filePath: file.filePath || file.path,
        success: false,
        error: error.message || t('common.qiniu_upload_failed')
      }
      
      results.failed.push(errorResult)
      results.all.push(errorResult)

      // 如果设置了遇到错误停止，则抛出错误
      if (stopOnError) {
        if (commonOptions.showLoading) {
          uni.hideLoading()
        }
        throw error
      }
    }
  }

  // 隐藏loading
  if (commonOptions.showLoading) {
    uni.hideLoading()
  }

  // 如果有失败的文件，显示提示
  if (results.failed.length > 0) {
    uni.showToast({
      title: t('common.qiniu_files_upload_failed', [results.failed.length]),
      icon: 'none',
      duration: 2000
    })
  }

  return results
}

export default {
  uploadToQiniu,
  uploadMultipleToQiniu
}

