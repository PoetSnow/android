<template>
  <view class="container">
    <view class="list-container">
      <view v-if="recordList.length === 0 && status !== 'loading'" class="empty-state">{{ t('acupoint.empty') }}</view>
      <view v-else class="record-card" v-for="item in recordList" :key="item.id" @click="goToDetail(item.appoint_no)">
        <view class="card-left">
          <view class="result"><img :src="item.pic_url" class="result-img" /></view>
          <text class="part-name-text">{{ item.part_name }}</text>
        </view>
        <view class="card-right">
          <text class="date-text">{{ item.update_datetime }}</text>
        </view>
      </view>

      <view class="custom-load-more">
        <view v-if="status === 'loading'">
          <text class="load-more-text">{{ t('acupoint.loading') }}</text>
        </view>
        <view v-if="status === 'noMore'">
          <text class="load-more-text">{{ t('acupoint.no_more') }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { onLoad, onShow, onReachBottom, onPullDownRefresh } from '@dcloudio/uni-app'
  import { acupointList } from '@/api/acupoint.js'

  // 国际化
  const { t } = useI18n()

  // 列表数据
  const recordList = ref([])
  const page = ref(1)
  const pageSize = ref(10)
  const status = ref('more') // 'more' | 'loading' | 'noMore'

  // 页面标题
  const setTitle = () => {
    uni.setNavigationBarTitle({
      title: t('acupoint.title')
    })
  }

  // 获取列表
  const getList = async () => {
    if (status.value !== 'more') return
    status.value = 'loading'

    try {
      const params = { page: page.value, pageSize: pageSize.value }
      const res = await acupointList(params)

      if (res.code === 200 && res.success) {
        const newList = res.result.items || []

        recordList.value = [...recordList.value, ...newList]

        if (newList.length < pageSize.value) status.value = 'noMore'
        else {
          status.value = 'more'
          page.value++
        }
      } else {
        uni.showToast({ title: res.message || t('common.data_load_failed'), icon: 'none' })
        status.value = 'more'
      }
    } catch (err) {
      console.error('API Error:', err)
      uni.showToast({ title: t('common.502BadRequest'), icon: 'none' })
      status.value = 'more'
    } finally {
      uni.stopPullDownRefresh()
    }
  }

  // 重置并重新加载
  const resetAndReload = () => {
    page.value = 1
    recordList.value = []
    status.value = 'more'
    getList()
  }

  // 上拉加载
  onReachBottom(() => {
    if (status.value === 'more') getList()
  })

  // 下拉刷新
  onPullDownRefresh(() => {
    resetAndReload()
  })

  // 页面生命周期
  onLoad(() => {
    getList()
    setTitle()
  })
  onShow(() => {
    setTitle()
  })

  // 跳转详情
  const goToDetail = appointNo => {
    uni.navigateTo({
      url: `/pages/record/detail/index?id=${appointNo}&source=acupoint`
    })
  }

  // 评分圆环（保留）
  const getCircleStyle = score => {
    if (!score) score = 0
    const angle = (score / 100) * 360
    return {
      background: `conic-gradient(#6C5FF8 ${angle}deg, #E6E6FA 0deg)`
    }
  }
</script>

<style lang="scss" scoped>
  /* 原有样式保持不变 */
  page {
    background-color: #f5f5f5;
  }
  .container {
    display: flex;
    flex-direction: column;
  }
  .list-container {
    padding: 24rpx;
  }
  .part-name-text {
    font-size: 24rpx;
  }
  .result {
    margin-right: 60rpx;
  }
  .record-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: #ffffff;
    border-radius: 16rpx;
    padding: 32rpx;
    margin-bottom: 24rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.04);
  }
  .card-left {
    flex: 1;
    display: flex;
    align-items: center;
    margin-right: 30rpx;
  }
  .result-img {
    height: 100rpx;
  }
  .card-right .date-text {
    font-size: 24rpx;
    color: #999999;
  }
  .empty-state {
    text-align: center;
    color: #999;
    padding-top: 200rpx;
    font-size: 28rpx;
  }
  .custom-load-more {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20rpx 0;
  }
  .load-more-text {
    font-size: 28rpx;
    color: #999999;
  }
</style>
