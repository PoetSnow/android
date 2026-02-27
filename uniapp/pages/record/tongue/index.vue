<template>
  <view class="container">
    <!-- 列表 -->
    <view class="list-container">
      <view v-if="recordList.length === 0 && status !== 'loading'" class="empty-state">
        {{ t('acupoint.empty') }}
      </view>

      <view v-else class="record-card" v-for="item in recordList" :key="item.id" @click="goToDetail(item.appoint_no)">
        <view class="card-left">
          <text class="result-text">{{ item.explanation }}</text>
          <text class="date-text">{{ item.create_datetime }}</text>
        </view>
        <view class="card-right">
          <view class="score-circle" :style="getCircleStyle(item.medicine_total)">
            <text class="score-text">{{ item.medicine_total }}</text>
          </view>
        </view>
      </view>

      <view class="custom-load-more">
        <view v-if="status === 'loading'">
          <text class="load-more-text">{{ t('acupoint.loading') }}</text>
        </view>
        <view v-if="status === 'noMore'">
          <text class="load-more-text">—— {{ t('acupoint.no_more') }} ——</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { tonguetList } from '@/api/acupoint.js'
  import { onReachBottom, onPullDownRefresh } from '@dcloudio/uni-app'

  // i18n
  const { t } = useI18n()

  // Tab 状态
  const currentTab = ref('tongue')

  // 列表分页数据
  const recordList = ref([])
  const page = ref(1)
  const pageSize = 10
  const status = ref('more') // more, loading, noMore

  // 设置页面标题
  function setTitle() {
    uni.setNavigationBarTitle({ title: t('tongueDiagnosis.title') })
  }

  // 切换 Tab
  function changeTab(name) {
    if (currentTab.value === name) return
    currentTab.value = name
    resetAndReload()
  }

  // 重置并重新加载
  function resetAndReload() {
    page.value = 1
    recordList.value = []
    status.value = 'more'
    getList()
  }

  // 获取列表数据
  async function getList() {
    if (status.value !== 'more') return
    status.value = 'loading'

    try {
      const params = {
        page: page.value,
        pageSize,
        part_name: currentTab.value === 'tongue' ? '舌' : '脸部'
      }

      const res = await tonguetList(params)

      if (res.code === 200 && res.success) {
        const newList = res.result.items || []
        recordList.value = [...recordList.value, ...newList]

        if (newList.length < pageSize) {
          status.value = 'noMore'
        } else {
          status.value = 'more'
          page.value++
        }
      } else {
        uni.showToast({ title: res.message || '数据加载失败', icon: 'none' })
        status.value = 'more'
      }
    } catch (error) {
      console.error('API Error:', error)
      uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
      status.value = 'more'
    } finally {
      uni.stopPullDownRefresh()
    }
  }

  // 评分圆环样式
  function getCircleStyle(score = 0) {
    const angle = (score / 100) * 360
    return {
      background: `conic-gradient(#6C5FF8 ${angle}deg, #E6E6FA 0deg)`
    }
  }

  // 跳转详情
  function goToDetail(key) {
    uni.navigateTo({
      url: `/pages/record/detail/index?id=${key}&source=${currentTab.value}`
    })
  }

  // 生命周期
  onMounted(() => {
    setTitle()
    getList()
  })

  // 下拉刷新
  onPullDownRefresh(() => {
    page.value = 1
    recordList.value = []
    status.value = 'more'
    getList()
  })

  // 上拉触底
  onReachBottom(() => {
    if (status.value === 'more') getList()
  })
</script>

<style lang="scss" scoped>
  /* 样式保持原来不变 */
  page {
    background-color: #f5f5f5;
  }

  .container {
    display: flex;
    flex-direction: column;
  }

  .tabs-container {
    position: sticky;
    top: 0;
    left: 0;
    width: 100%;
    display: flex;
    background-color: #ffffff;
    z-index: 99;
    border-bottom: 1px solid #f0f0f0;

    .tab-item {
      flex: 1;
      text-align: center;
      padding: 24rpx 0;
      font-size: 30rpx;
      color: #666;
      position: relative;
      transition: color 0.3s;

      &.active {
        color: #333;
        font-weight: bold;

        &::after {
          content: '';
          position: absolute;
          bottom: 10rpx;
          left: 50%;
          transform: translateX(-50%);
          width: 60rpx;
          height: 6rpx;
          background-color: #6c5ff8;
          border-radius: 3rpx;
        }
      }
    }
  }

  .list-container {
    padding: 24rpx;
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
    flex-direction: column;
    margin-right: 30rpx;

    .result-text {
      font-size: 28rpx;
      color: #333333;
      line-height: 1.6;
      margin-bottom: 16rpx;
    }

    .date-text {
      font-size: 24rpx;
      color: #999999;
    }
  }

  .card-right {
    .score-circle {
      width: 100rpx;
      height: 100rpx;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;

      &::before {
        content: '';
        position: absolute;
        width: 80rpx;
        height: 80rpx;
        background: #ffffff;
        border-radius: 50%;
      }
    }

    .score-text {
      font-size: 32rpx;
      color: #333;
      font-weight: bold;
      position: relative;
      z-index: 1;
    }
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

    .load-more-text {
      font-size: 28rpx;
      color: #999999;
    }
  }
</style>
