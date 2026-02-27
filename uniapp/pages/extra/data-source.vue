<template>
  <view class="container">
    <view class="content-card">
      <view class="content">
        <view class="section">
          <view v-html="dataSourceHtml"></view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { getDataSource } from '@/api/common.js'
import { onReady } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const dataSourceHtml = ref('')
const loading = ref(false)

// 在外部浏览器打开链接
function openExternalLink(url) {
  // #ifdef H5
  window.open(url, '_blank')
  // #endif
  // #ifdef APP-PLUS
  plus.runtime.openURL(url)
  // #endif
  // #ifdef MP-WEIXIN
  uni.setClipboardData({
    data: url,
    success: () => {
      uni.showToast({
        title: t('common.copy_success') || '链接已复制，请在浏览器打开',
        icon: 'none'
      })
    }
  })
  // #endif
}

// 设置链接点击处理器
function setupLinkClickHandlers() {
  // #ifdef H5
  const contentElement = document.getElementById('html-content')
  if (contentElement) {
    const links = contentElement.querySelectorAll('a[data-external-link]')
    links.forEach(link => {
      link.addEventListener('click', function(e) {
        e.preventDefault()
        e.stopPropagation()
        const url = this.getAttribute('data-external-link') || this.getAttribute('href') || this.href
        if (url) {
          openExternalLink(url)
        }
      })
    })
  }
  // #endif
}

// 处理容器点击事件（事件委托，作为备用方案）
function handleContainerClick(e) {
  // #ifdef H5
  // H5 端已经在 setupLinkClickHandlers 中处理了
  // #endif
  // #ifdef APP-PLUS || MP-WEIXIN
  // 其他平台可能需要通过事件委托处理
  // #endif
}

onReady(() => {
  // 动态设置页面标题以支持国际化
  uni.setNavigationBarTitle({
    title: t('dataSource.title')
  })
  getData()
})

async function getData() {
  loading.value = true
  getDataSource()
    .then(res => {
      if (res.code === 200 && res.result && res.result.dataSource) {
        // 处理 HTML 字符串
        let html = res.result.dataSource
        // 移除 ol 标签中的 padding-left 内联样式，让列表靠左对齐
        html = html.replace(/<ol([^>]*)style="([^"]*)"([^>]*)>/gi, (match, before, style, after) => {
          // 移除 padding-left 相关的样式
          let newStyle = style.replace(/padding-left:\s*[^;]+;?/gi, '')
          newStyle = newStyle.replace(/margin-left:\s*[^;]+;?/gi, '')
          newStyle = newStyle.trim()
          // 如果还有其他样式，保留；否则移除 style 属性
          if (newStyle) {
            return `<ol${before}style="${newStyle}"${after}>`
          } else {
            return `<ol${before}${after}>`
          }
        })
        // 给所有链接添加点击事件，在外部浏览器打开（APP端）
        html = html.replace(/<a([^>]*)href="([^"]*)"([^>]*)>/gi, (match, before, href, after) => {
          // 移除原有的 onclick
          before = before.replace(/onclick="[^"]*"/gi, '')
          after = after.replace(/onclick="[^"]*"/gi, '')
          // 转义 href 中的单引号，用于 onclick
          const escapedHref = href.replace(/'/g, "\\'")
          return `<a${before}href="javascript:void(0)"${after} onclick="plus.runtime.openURL('${escapedHref}')">`
        })
        dataSourceHtml.value = html
      } else {
        uni.showToast({
          title: res.message || t('common.data_load_failed'),
          icon: 'none'
        })
      }
    })
    .catch(err => {
      console.error('获取数据来源失败:', err)
      uni.showToast({
        title: t('common.data_load_failed'),
        icon: 'none'
      })
    })
    .finally(() => {
      loading.value = false
    })
}

</script>

<style>
page {
  background-color: #fff;
}
</style>

<style lang="scss" scoped>
.container {
  padding: 24rpx;
}

.loading {
  padding-top: 100px;
  text-align: center;
}

.content-card {
  background-color: white;
  border-radius: 16rpx;
  padding: 40rpx 30rpx;
}

.content .section {
  margin-bottom: 30rpx;
  
  // 覆盖 HTML 内联样式，让列表靠左对齐
  :deep(ol) {
    padding-left: 0 !important;
    margin-left: 0 !important;
    list-style-position: inside;
  }
  
  :deep(li) {
    margin-left: 0 !important;
    padding-left: 0 !important;
  }
  
  :deep(h3) {
    margin-left: 0 !important;
    padding-left: 0 !important;
  }
  
  :deep(p) {
    margin-left: 0 !important;
    padding-left: 0 !important;
  }
  
  :deep(div) {
    margin-left: 0 !important;
    padding-left: 0 !important;
  }
}

.content text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
  display: block;
}
</style>

