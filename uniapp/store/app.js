// /store/update.js
import { defineStore } from 'pinia'

export const useUpdateStore = defineStore('update', {
  state: () => ({
    // 控制弹窗是否显示
    showModal: false,
    // 弹窗的详细信息
    info: {
      title: '发现新版本',
      content: '',
      isForce: false,
      downloadUrl: ''
    }
  }),
  actions: {
    /**
     * 显示更新弹窗 (这是全局调用的核心)
     * @param {object} payload - 更新信息，例如 { title, content, isForce, downloadUrl }
     */
    show(payload) {
      this.info = { ...this.info, ...payload }
      this.showModal = true
    },

    /**
     * 隐藏弹窗
     */
    hide() {
      this.showModal = false
    }
  }
})
