<template>
  <view class="advertisement-container">
    <view v-if="loading" class="loading-container">
      <text class="loading-text">{{ t('advertisement.loading') }}</text>
    </view>
    
    <view v-else-if="advertisement" class="content">
      <!-- 标题 -->
      <view class="title-section">
        <text class="title">{{ displayTitle }}</text>
      </view>
      
      <!-- 富文本内容 -->
      <view class="details-section">
        <rich-text :nodes="displayDetails" class="rich-text"></rich-text>
      </view>
    </view>
    
    <view v-else class="empty-container">
      <text class="empty-text">{{ t('advertisement.no_content') }}</text>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted, computed } from 'vue'
  import { onLoad } from '@dcloudio/uni-app'
  import { useI18n } from 'vue-i18n'
  import { getAdvertisementDetail } from '@/api/media'

  const { t, locale } = useI18n()
  const loading = ref(true)
  const advertisement = ref(null)
  const advertisementId = ref('')

  // 根据语言环境获取标题
  const displayTitle = computed(() => {
    if (!advertisement.value) return ''
    return advertisement.value.title
  })

  // 根据语言环境获取详情内容
  const displayDetails = computed(() => {
    if (!advertisement.value) return ''
    return advertisement.value.details
  })

  // 加载广告详情
  const loadAdvertisementDetail = async (id) => {
    try {
      loading.value = true
      const res = await getAdvertisementDetail(id)
      
      if (res.code === 200 && res.result) {
        advertisement.value = {
          id: res.result.id,
          title: res.result.title,
          title_en: res.result.title_en,
          details: res.result.details,
          details_en: res.result.details_en,
          image_url: res.result.image_url,
          create_datetime: res.result.create_datetime
        }
      }
    } catch (error) {
      console.error('加载广告详情失败:', error)
      uni.showToast({
        title: t('advertisement.load_failed'),
        icon: 'none'
      })
    } finally {
      loading.value = false
    }
  }

  onLoad((options) => {
    if (options.id) {
      advertisementId.value = options.id
      loadAdvertisementDetail(options.id)
      
      // 设置导航栏标题
      uni.setNavigationBarTitle({
        title: t('advertisement.title')
      })
    }
  })
</script>

<style lang="scss" scoped>
  .advertisement-container {
    min-height: 100vh;
    background-color: #f5f5f5;
  }

  .loading-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 200rpx 0;
    
    .loading-text {
      font-size: 28rpx;
      color: #999;
    }
  }

  .empty-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 200rpx 0;
    
    .empty-text {
      font-size: 28rpx;
      color: #999;
    }
  }

  .content {
    background-color: #fff;
    
    .title-section {
      padding: 40rpx 30rpx;
      border-bottom: 1rpx solid #f0f0f0;
      
      .title {
        font-size: 36rpx;
        font-weight: bold;
        color: #333;
        line-height: 1.5;
        display: block;
        margin-bottom: 16rpx;
      }
    }
    
    .details-section {
      padding: 30rpx;
      
      .rich-text {
        font-size: 28rpx;
        color: #666;
        line-height: 1.8;
        
        // 富文本内图片样式
        :deep(img) {
          max-width: 100% !important;
          height: auto !important;
          display: block;
          margin: 20rpx 0;
          border-radius: 8rpx;
        }
        
        :deep(p) {
          margin: 20rpx 0;
          word-break: break-all;
        }
        
        :deep(strong) {
          font-weight: bold;
          color: #333;
        }
      }
    }
  }
</style>

