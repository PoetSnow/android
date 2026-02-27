// store/config.js
import { defineStore } from 'pinia'
import { getRxConfig } from '@/api/common.js'

// 规范化布尔值的工具函数
const normalizeBoolean = (value) => {
  if (value === null || value === undefined) return false
  if (typeof value === 'boolean') return value
  if (typeof value === 'number') return value === 1
  if (typeof value === 'string') {
    const lower = value.trim().toLowerCase()
    return lower === '1' || lower === 'true' || lower === 'yes'
  }
  return false
}

export const useConfigStore = defineStore('config', {
  state: () => {
    // 尝试从缓存读取配置
    let cachedRxIsShow = true
    let cachedIsDoctorShow = true
    let cachedQiNiuMediaUrl = ''
    let hasCache = false
    
    try {
      // Pinia 持久化插件的 key 通常是 'config'
      const cached = uni.getStorageSync('config')
      if (cached) {
        const parsed = typeof cached === 'string' ? JSON.parse(cached) : cached
        if (parsed && parsed.state) {
          cachedRxIsShow = parsed.state.rxIsShow ?? true
          cachedIsDoctorShow = parsed.state.is_doctor_show ?? true
          cachedQiNiuMediaUrl = parsed.state.qiNiuMediaUrl || ''
          hasCache = true // 标记有缓存
        }
      }
    } catch (e) {
      console.warn('读取配置缓存失败，使用默认值', e)
    }
    
    return {
      // 处方相关配置 - 优先使用缓存值
      rxIsShow: cachedRxIsShow,
      is_doctor_show: cachedIsDoctorShow,
      // 七牛云CDN域名
      qiNiuMediaUrl: cachedQiNiuMediaUrl,
      // 配置加载状态：如果有缓存，认为已加载（避免闪烁）
      // 如果没有缓存，等待接口返回后再标记为已加载
      configLoaded: hasCache
    }
  },

  // 持久化配置到本地存储
  persist: {
    enabled: true,
    storage: {
      getItem: (key) => uni.getStorageSync(key),
      setItem: (key, value) => uni.setStorageSync(key, value),
      removeItem: (key) => uni.removeStorageSync(key)
    }
  },

  actions: {
    /**
     * 从接口获取配置并更新状态
     * @returns {Promise<void>}
     */
    async loadConfig() {
      try {
        const res = await getRxConfig()
        console.log('处方配置接口返回', res)
        
        // 根据 request.js 的逻辑，业务成功时 code === 0 或 success === true
        if (res && (res.code === 0 || res.success)) {
          // 立即更新配置，避免闪烁
          this.rxIsShow = normalizeBoolean(res.result?.rx_isShow)
          this.is_doctor_show = normalizeBoolean(res.result?.doctor_isShow)
          this.qiNiuMediaUrl = res.result?.qiNiuMediaUrl || ''
          this.configLoaded = true
          console.log('处方配置更新成功 - rxIsShow:', this.rxIsShow, 'is_doctor_show:', this.is_doctor_show, 'qiNiuMediaUrl:', this.qiNiuMediaUrl)
        } else {
          console.warn('处方配置接口返回异常:', res)
          // 如果接口返回异常，标记为已加载（使用缓存值）
          this.configLoaded = true
          this.loadFromCache()
        }
      } catch (error) {
        console.error('获取处方配置失败:', error)
        // 接口失败时，标记为已加载（使用缓存值）
        this.configLoaded = true
        this.loadFromCache()
      }
    },

    /**
     * 从本地缓存恢复配置（如果接口失败时使用）
     * 注意：Pinia 的持久化插件会自动从缓存恢复，此方法主要用于手动恢复
     */
    loadFromCache() {
      try {
        // Pinia 持久化插件会自动处理，这里主要是日志记录
        console.log('配置已从缓存自动恢复 - rxIsShow:', this.rxIsShow, 'is_doctor_show:', this.is_doctor_show)
      } catch (error) {
        console.error('从缓存恢复配置失败:', error)
        // 如果缓存也失败，保持默认值
      }
    },

    /**
     * 手动更新配置（可选，用于特殊情况）
     */
    updateConfig(rxIsShow, is_doctor_show) {
      this.rxIsShow = normalizeBoolean(rxIsShow)
      this.is_doctor_show = normalizeBoolean(is_doctor_show)
    }
  }
})

