<template>
  <view class="container">
    <view class="content-card">
      <view class="content">
        <view class="section">
          <view v-if="loading" class="loading"><u-loading mode="flower" size="86"></u-loading> </view>
          <view v-else v-html="agreementHtml"></view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { getAgreement } from '@/api/common.js'
  import { onReady } from '@dcloudio/uni-app'
  import { ref } from 'vue'
  import { useI18n } from 'vue-i18n'

  const { t } = useI18n()
  const agreementHtml = ref('')
  const loading = ref(false)
  onReady(() => {
    // 动态设置页面标题以支持国际化
    uni.setNavigationBarTitle({
      title: t('agreement.title')
    })
    getData()
  })

  async function getData() {
    loading.value = true
    getAgreement()
      .then(res => {
        agreementHtml.value = res.result.user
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

  .title {
    text-align: center;
    font-size: 36rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 40rpx;
  }

  .content .section {
    margin-bottom: 30rpx;
  }

  .content .section-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 16rpx;
  }

  .content text {
    font-size: 28rpx;
    color: #666;
    line-height: 1.6;
    display: block; // 确保文本块能正确处理间距
  }
</style>
