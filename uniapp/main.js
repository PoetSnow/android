// main.js (修正后的最佳实践)

import { createSSRApp } from 'vue'
import App from './App.vue'

import pinia from '@/store' // 导入的是已经创建并安装好插件的 pinia 实例
import i18n from '@/i18n'
import uView from './uni_modules/vk-uview-ui'
import { setupPermission } from '@/permission.js'

export function createApp() {
  const app = createSSRApp(App)

  // 先挂载 Pinia，让状态管理系统就绪
  app.use(pinia)

  // 然后设置路由守卫，此时守卫内部已经可以安全地访问 Pinia
  setupPermission()
  app.use(i18n)
  // 最后挂载 i18n
  app.use(uView)
  // 4. 挂载 uni.$t 到全局，nvue 页面可直接用
  uni.$t = key => i18n.global.t(key)
  return {
    app
  }
}
