<template>
  <view class="container">
    <!-- 中医辅助 -->
    <view class="assist">
      <view class="section-title">{{ t('index.tcm_assist_diagnosis') }}</view>
      <view class="assist-list">
        <view class="assist-item" @tap="startPulseDiagnosis">
          <image src="@/static/icons/pulse_01.png" class="assist-icon"></image>
          <text>{{ t('index.pulse_diagnosis') }}</text>
        </view>
        <view class="assist-item" @tap="startDiagnosis">
          <image src="@/static/icons/acupoint_record.png" class="assist-icon"></image>
          <text>{{ t('acupoint.title') }}</text>
        </view>
        <view class="assist-item" @tap="tongue" v-if="is_doctor_show">
          <image src="@/static/icons/tongue-test.png" class="assist-icon"></image>
          <text>{{ t('index.tongue_diagnosis') }}</text>
        </view>
        <view class="assist-item" @click="face" v-if="is_doctor_show">
          <image src="@/static/icons/face-test.png" class="assist-icon"></image>
          <text>{{ t('index.face_diagnosis') }}</text>
        </view>
      </view>
    </view>

    <!-- 检测报告 -->
    <view class="diagnosis-card" @tap="composite_diagnosis">
      <image class="card-icon" src="/static/icons/body-test.png" mode="aspectFit"></image>
      <view class="text-group">
        <text class="title">{{ t('index.diagnosis_report') }}</text>
        <text class="subtitle">{{ t('index.composite_report_subtitle') }}</text>
      </view>
    </view>

    <!-- 轮播图 -->
    <view class="banner-swiper">
      <swiper class="swiper" :indicator-dots="false" :autoplay="true" :interval="3000" :duration="500" :circular="true">
        <swiper-item v-for="(item, index) in bannerList" :key="index">
          <view class="swiper-item" @click="handleBannerClick(item)">
            <image :src="item.image" class="swiper-img" mode="aspectFill"></image>
          </view>
        </swiper-item>
      </swiper>
    </view>

    <!-- 医生列表 -->
    <view class="doctor-section" v-if="is_doctor_show">
      <view class="section-header">
        <view class="section-title">{{ t('index.recommended_doctors') }}</view>
        <view class="more-btn" @tap="goToAllDoctors">{{ t('index.more') }}</view>
      </view>
      <view class="doctor-list">
        <view class="doctor-item" v-for="(doctor, index) in doctorList" :key="index" @tap="handleDoctorClick(doctor)">
          <view class="doctor-avatar-container">
            <image :src="doctor.avatar" class="doctor-avatar"></image>
          </view>
          <view class="doctor-info">
            <view class="doctor-name-row">
              <text class="doctor-name">{{ doctor.name }}</text>
              <text class="doctor-title">{{ doctor.title }}</text>
            </view>
            <view class="doctor-dept">{{ doctor.department }}</view>
            <view class="doctor-specialty">{{ t('index.introduction') }}：{{ doctor.specialty }}</view>
          </view>
        </view>
      </view>
    </view>

    <!-- 新增的 uView Modal 组件 -->
    <u-modal v-model="showModal" :title="t('index.modal.title')" :content="t('index.modal.not_detected_today')"
      :confirm-text="t('index.modal.go_detect')" :cancel-text="t('index.modal.history_record')" show-cancel-button
      :mask-close-able="true" @confirm="handleModalConfirm" @cancel="handleModalCancel"></u-modal>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { getDiagnoseReportStatus } from '@/api/order'
import { getAdvertisementList } from '@/api/media'
import { getDoctorList } from '@/api/user'
import { useI18n } from 'vue-i18n'
import { onShow, onReady, onHide, onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user.js'
import { useConfigStore } from '@/store/config.js'

const { t } = useI18n()
// 1. 定义一个 ref 来控制 u-modal 的显示
const userStore = useUserStore()
const showModal = ref(false)

// 使用全局配置 store
const configStore = useConfigStore()
// 如果配置已加载（有缓存或接口返回），使用配置值；否则不显示（避免闪烁）
const is_doctor_show = computed(() => configStore.configLoaded ? configStore.is_doctor_show : false)
// 轮播图数据
const bannerList = ref([])

// 医生列表数据
const doctorList = ref([])

// 标记是否已经加载过数据
const hasLoadedData = ref(false)

// 加载广告列表
const loadAdvertisements = async () => {
  try {
    const res = await getAdvertisementList()
    if (res.code === 200 && res.result) {
      bannerList.value = res.result.map(item => ({
        id: item.id,
        image: item.image_url,
        title: item.title,
        details: item.details,
        link: item.link
      }))
    }
  } catch (error) {
    console.error(t('advertisement.load_failed'), error)
  }
}

// 加载推荐医生列表
const loadRecommendedDoctors = async () => {
  try {
    const res = await getDoctorList({
      pageSize: 10,
      page: 1,
      name: '',
      doctor_is_recommend: 1
    })
    if (res.code === 200 && res.result && res.result.items) {
      doctorList.value = res.result.items.map(item => ({
        id: item.id,
        name: item.name,
        avatar: item.avatar_url || '/static/logo.png',
        title: item.doctor_type_name || '医师',
        department: item.clinic_name || '中医科',
        specialty: item.doctor_introduction || '中医诊疗'
      }))
    }
  } catch (error) {
    console.error('加载推荐医生失败', error)
  }
}
// 配置已从全局 store 获取，无需单独调用接口

// 检查网络状态并加载数据
const checkNetworkAndLoadData = () => {
  uni.getNetworkType({
    success: res => {
      // console.log('网络状态:', res.networkType)
      // 当网络类型不是 'none' 时，表示有网络连接
      if (res.networkType !== 'none') {
        if (!hasLoadedData.value) {
          loadAdvertisements()
          loadRecommendedDoctors()
          // 配置已在应用启动时从全局 store 加载，这里直接使用即可
          hasLoadedData.value = true
        }
      } else {
        console.log('无网络连接，跳过接口请求')
      }
    },
    fail: err => {
      console.error('获取网络状态失败:', err)
      // 如果获取网络状态失败，为了保险起见，不请求接口
    }
  })
}

// 监听网络状态变化
const onNetworkStatusChange = () => {
  uni.getNetworkType({
    success: res => {
      // console.log('网络状态变化:', res.networkType)
      if (res.networkType !== 'none' && !hasLoadedData.value) {
        // console.log('网络已连接，开始加载数据')
        loadAdvertisements()
        loadRecommendedDoctors()
        // 配置已在应用启动时从全局 store 加载，这里直接使用即可
        hasLoadedData.value = true
      }
    }
  })
}

onShow(() => {
  uni.setNavigationBarTitle({
    title: t('tabBar.home')
  })
  checkNetworkAndLoadData()

  // 监听网络状态变化
  uni.onNetworkStatusChange(onNetworkStatusChange)
})
onLoad(() => {
  setTimeout(() => {
    uni.setNavigationBarTitle({ title: t('tabBar.home') })
  }, 50)
})

onHide(() => {
  // 页面隐藏时取消网络状态监听
  uni.offNetworkStatusChange(onNetworkStatusChange)
})

onReady(() => { })
uni.$once('logout', () => {
  userStore.logout()
})
const composite_diagnosis = () => {
  // 检查网络状态
  uni.getNetworkType({
    success: res => {
      // console.log('检测报告网络状态:', res.networkType)
      if (res.networkType !== 'none') {
        getDiagnoseReportStatus()
          .then(res => {
            // console.log(res)
            if (res.code == 200) {
              uni.navigateTo({
                url: '/pages/report/index'
              })
            } else {
              showModal.value = true // 只需把 v-model 的值设为 true 即可
            }
          })
          .finally(() => {
            uni.hideLoading()
          })
      } else {
        // console.log('无网络连接，无法获取检测报告状态')
        uni.showToast({
          title: '网络连接不可用',
          icon: 'none'
        })
      }
    },
    fail: err => {
      console.error('获取网络状态失败:', err)
      uni.showToast({
        title: '网络状态检查失败',
        icon: 'none'
      })
    }
  })
}

const startPulseDiagnosis = () => {
  uni.navigateTo({
    url: '/pages/blue/device'
  })
}

const startDiagnosis = () => {
  uni.navigateTo({
    url: '/pages/zhen/camera-acupoint'
  })
}

const tongue = () => {
  uni.navigateTo({
    url: '/pages/zhen/camera-tongue'
  })
}
const face = () => {
  uni.navigateTo({
    url: '/pages/zhen/camera-face'
  })
}

const startAIConsultation = () => {
  uni.navigateTo({
    url: '/pages/blue/device'
  })
}

const handleModalCancel = () => {
  showModal.value = false
  // 点击"历史记录"按钮
  uni.navigateTo({
    url: '/pages/record/report/index'
  })
}

const handleModalConfirm = () => {
  showModal.value = false
  // 点击"去检测"按钮
  uni.navigateTo({
    url: '/pages/blue/device'
  })
}

// 轮播图点击事件
const handleBannerClick = item => {
  // 跳转到广告详情页
  uni.navigateTo({
    url: `/pages/advertisement/index?id=${item.id}`
  })
}

// 医生点击事件
const handleDoctorClick = doctor => {
  uni.navigateTo({
    url: `/pages/doctor/detail?id=${doctor.id}`
  })
}

// 跳转到全部医生页面
const goToAllDoctors = () => {
  uni.navigateTo({
    url: '/pages/doctor/list'
  })
}

// 跳转到搜索页面
const goToSearch = () => {
  uni.showToast({
    title: '跳转到搜索页面',
    icon: 'none'
  })
  // TODO: 跳转到搜索页面
  // uni.navigateTo({
  //   url: '/pages/search/index'
  // })
}
</script>

<style scoped lang="scss">
.container {
  padding: 20rpx;
  background: #f5f5f5;
  min-height: 100vh;
}

// 搜索栏样式
.search-bar {
  margin-bottom: 20rpx;

  .search-input {
    display: flex;
    align-items: center;
    background: #fff;
    border-radius: 50rpx;
    padding: 20rpx 30rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);

    .search-icon {
      width: 32rpx;
      height: 32rpx;
      margin-right: 20rpx;
    }

    .search-placeholder {
      font-size: 28rpx;
      color: #999;
    }
  }
}

.assist {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);

  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
    color: #333;
  }

  .assist-list {
    display: flex;
    justify-content: space-around;

    .assist-item {
      display: flex;
      flex-direction: column;
      align-items: center;

      .assist-icon {
        width: 80rpx;
        height: 80rpx;
        margin-bottom: 8rpx;
      }

      text {
        font-size: 24rpx;
        color: #666;
      }
    }
  }
}

.diagnosis-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  width: 100%;
  box-sizing: border-box;
  background: linear-gradient(100deg, #9fc3e7 0%, #419fff 100%);
  border: 1px solid #f0f0f0;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);

  .card-icon {
    width: 64rpx;
    height: 64rpx;
    margin-right: 24rpx;
    flex-shrink: 0;
  }

  .text-group {
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .title {
      font-size: 32rpx;
      font-weight: 500;
      color: #303133;
      margin-bottom: 8rpx;
    }

    .subtitle {
      font-size: 24rpx;
      color: #606266;
    }
  }
}

// 轮播图样式
.banner-swiper {
  margin-bottom: 20rpx;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);

  .swiper {
    height: 300rpx;

    .swiper-item {
      position: relative;
      height: 100%;
      background: #fff;

      .swiper-img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }
  }
}

// 医生列表样式
.doctor-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;

    .section-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }

    .more-btn {
      font-size: 28rpx;
      color: #333;
      padding: 8rpx 16rpx;
      border-radius: 20rpx;
      background: #fff;
      border: 1rpx solid #e0e0e0;
      transition: all 0.3s;

      &:active {
        background: #f5f5f5;
      }
    }
  }

  .doctor-list {
    .doctor-item {
      display: flex;
      align-items: flex-start;
      padding: 30rpx;
      margin-bottom: 20rpx;
      background: #fff;
      border-radius: 16rpx;
      box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
      transition: all 0.3s;

      &:last-child {
        margin-bottom: 0;
      }

      &:active {
        transform: translateY(-2rpx);
        box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.12);
      }

      .doctor-avatar-container {
        position: relative;
        margin-right: 24rpx;
        flex-shrink: 0;

        .doctor-avatar {
          width: 120rpx;
          height: 120rpx;
          border-radius: 50%;
        }

        .online-badge {
          position: absolute;
          bottom: 0;
          right: 0;
          background: #00adef;
          color: #fff;
          font-size: 20rpx;
          padding: 4rpx 8rpx;
          border-radius: 20rpx;
          border: 2rpx solid #fff;
        }
      }

      .doctor-info {
        flex: 1;

        .doctor-name-row {
          display: flex;
          align-items: center;
          margin-bottom: 12rpx;

          .doctor-name {
            font-size: 32rpx;
            font-weight: bold;
            color: #333;
            margin-right: 16rpx;
          }

          .doctor-title {
            font-size: 24rpx;
            color: #00adef;
            background: rgba(0, 173, 239, 0.1);
            padding: 4rpx 12rpx;
            border-radius: 20rpx;
          }
        }

        .doctor-dept {
          font-size: 24rpx;
          color: #999;
          margin-bottom: 12rpx;
          line-height: 1.4;
        }

        .doctor-specialty {
          font-size: 22rpx;
          color: #666;
          line-height: 1.5;
          margin-bottom: 16rpx;
        }

        .doctor-stats {
          display: flex;
          align-items: center;
          margin-bottom: 16rpx;

          .rating {
            font-size: 24rpx;
            color: #333;
            margin-right: 24rpx;

            .star {
              color: #ffd700;
            }
          }

          .consult-count {
            font-size: 24rpx;
            color: #333;
            font-weight: bold;
          }
        }

        .consult-buttons {
          display: flex;
          gap: 16rpx;

          .consult-btn {
            padding: 12rpx 24rpx;
            font-size: 24rpx;
            border-radius: 30rpx;
            border: 1rpx solid #00adef;
            background: #fff;
            color: #00adef;
            transition: all 0.3s;

            &.free {
              border-color: #00adef;
              color: #00adef;
            }

            &:active {
              background: #00adef;
              color: #fff;
            }
          }
        }
      }
    }
  }
}
</style>
