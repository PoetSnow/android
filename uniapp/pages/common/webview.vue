<template>
  <!--
    代码的目标是动态设置 web-view 的位置，让它正好在导航栏下方。
  -->
  <view class="webview-page-container">
    <!-- web-view 组件 -->
    <web-view :src="url"></web-view>
  </view>
</template>

<script setup>
  import { ref, computed, getCurrentInstance } from 'vue'
  import { onLoad, onReady } from '@dcloudio/uni-app'

  // --- 状态和计算属性 (与之前一样) ---
  const url = ref('')
  const title = ref('加载中...')
  const statusBarHeight = ref(0)
  const screenHeight = ref(0)
  const navBarHeight = 44
  const totalHeaderHeight = computed(() => statusBarHeight.value + navBarHeight)

  onLoad(options => {
    url.value = options.url ? decodeURIComponent(options.url) : ''
    title.value = options.title || '网页'
    try {
      const sysInfo = uni.getSystemInfoSync()
      statusBarHeight.value = sysInfo.statusBarHeight || 0
      screenHeight.value = sysInfo.screenHeight || 0
    } catch (e) {}
  })

  const goBack = () => uni.navigateBack()

  // --- 核心修正部分 ---
  // #ifdef APP-PLUS
  onReady(() => {
    // 1. 在 <script setup> 中获取组件实例
    const { proxy } = getCurrentInstance()

    // 2. 使用 uni-app 提供的正确方法获取当前页面的原生 Webview
    const currentWebview = proxy.$scope.$getAppWebview()

    // 3. 使用更可靠的轮询机制代替固定的 setTimeout
    let retryCount = 0
    const maxRetries = 15
    const interval = 100

    const updateWebviewStyle = () => {
      const children = currentWebview.children()

      if (children && children.length > 0) {
        const wv = children[0]
        const webviewHeight = screenHeight.value - totalHeaderHeight.value

        // 4. 使用动态计算的值设置样式
        wv.setStyle({
          top: totalHeaderHeight.value + 'px',
          height: webviewHeight + 'px'
        })
      } else if (retryCount < maxRetries) {
        retryCount++
        setTimeout(updateWebviewStyle, interval)
      } else {
        console.error('获取子 Webview 超时，样式设置失败。')
      }
    }

    updateWebviewStyle()
  })
  // #endif
</script>

<style scoped>
  /* 样式与之前一致 */
  .webview-page-container {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
  }
  .app-header {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    background-color: #fff;
    z-index: 999;
    box-sizing: border-box;
    border-bottom: 1px solid #f0f0f0;
  }
  .header-content {
    position: relative;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .back-btn {
    position: absolute;
    left: 10px;
    top: 50%;
    transform: translateY(-50%);
    font-size: 24px;
    color: #333;
    padding: 5px 10px;
  }
  .title {
    font-size: 17px;
    font-weight: 600;
    color: #333;
  }
</style>
