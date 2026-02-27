<template>
  <view class="container">
    <!-- 加载状态 -->
    <view v-if="loading" class="loading-container">
      <text class="loading-text">{{ t('doctor.detail.loading_doctor_info') }}</text>
    </view>
    
    <!-- 医生基本信息 -->
    <view v-else class="doctor-header">
      <view class="doctor-avatar-container">
        <image :src="doctorInfo.avatar" class="doctor-avatar"></image>
      </view>
      <view class="doctor-basic-info">
        <view class="doctor-name-row">
          <text class="doctor-name">{{ doctorInfo.name }}</text>
          <text class="doctor-title">{{ doctorInfo.title }}</text>
        </view>
        <!-- <view class="doctor-dept">{{ doctorInfo.department }}</view> -->
        <view class="doctor-stats">
          <text class="clinic-name">{{ doctorInfo.clinicName }}</text>
          <text class="clinic-address">{{ doctorInfo.clinicAddress }}</text>
        </view>
      </view>
    </view>

    <!-- 简介 -->
    <view v-if="!loading" class="info-section">
      <view class="section-title">{{ t('doctor.detail.specialty') }}</view>
      <view class="specialty-content">{{ doctorInfo.specialty }}</view>
    </view>

    <!-- 详情 -->
    <view v-if="!loading" class="info-section">
      <view class="section-title">{{ t('doctor.detail.introduction') }}</view>
      <rich-text :nodes="doctorInfo.introduction" class="intro-content"></rich-text>
    </view>

    <!-- 联系方式 -->
    <view v-if="!loading" class="info-section">
      <view class="section-title">{{ t('doctor.detail.contact_info') }}</view>
      <view class="contact-list">
        <view class="contact-item" v-if="doctorInfo.mobile">
          <text class="contact-label">{{ t('doctor.detail.clinic_phone') }}</text>
          <text class="contact-value">{{ doctorInfo.mobile }}</text>
        </view>
        <view class="contact-item" v-if="doctorInfo.clinicAddress">
          <text class="contact-label">{{ t('doctor.detail.clinic_address') }}</text>
          <text class="contact-value">{{ doctorInfo.clinicAddress }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { useI18n } from 'vue-i18n'
import { getDoctorDetail } from '@/api/user'

export default {
  setup() {
    const { t } = useI18n()
    return { t }
  },
  data() {
    return {
      loading: false,
      doctorId: '',
      doctorInfo: {
        id: '',
        name: '',
        avatar: '/static/logo.png',
        title: '',
        department: '',
        specialty: '',
        introduction: '',
        clinicName: '',
        clinicAddress: '',
        mobile: '',
        email: '',
        signature: ''
      }
    }
  },
  methods: {
    // 加载医生详情
    async loadDoctorDetail() {
      if (!this.doctorId) {
        console.error(this.t('doctor.detail.doctor_id_empty'))
        return
      }
      
      try {
        this.loading = true
        const res = await getDoctorDetail(this.doctorId)
        
        if (res.code === 200 && res.result) {
          const data = res.result
          this.doctorInfo = {
            id: data.id || '',
            name: data.name || '',
            avatar: data.avatar_url || '',
            title: data.doctor_type_name || '',
            department: data.clinic_name || '',
            specialty: data.doctor_introduction || '',
            introduction: data.doctor_details || '',
            clinicName: data.clinic_name || '',
            clinicAddress: data.clinic_address || '',
            mobile: data.clinic_mobile || '',
            email: data.email || '',
            signature: data.signature_url || ''
          }
        } else {
          uni.showToast({
            title: this.t('doctor.detail.doctor_info_load_failed'),
            icon: 'none'
          })
        }
      } catch (error) {
        console.error(this.t('doctor.detail.load_doctor_detail_failed'), error)
        uni.showToast({
          title: this.t('doctor.detail.load_doctor_detail_failed'),
          icon: 'none'
        })
      } finally {
        this.loading = false
      }
    },
  },
  onLoad(options) {
    this.doctorId = options.id
    uni.setNavigationBarTitle({
      title: this.t('doctor.detail.title')
    })
    
    // 加载医生详细信息
    this.loadDoctorDetail()
  }
}
</script>

<style scoped lang="scss">
.container {
  padding: 20rpx;
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 120rpx; // 为底部操作栏留出空间
}

// 加载状态
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 400rpx;
  
  .loading-text {
    font-size: 28rpx;
    color: #999;
  }
}

// 医生基本信息
.doctor-header {
  display: flex;
  align-items: flex-start;
  padding: 30rpx;
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
  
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
  
  .doctor-basic-info {
    flex: 1;
    
    .doctor-name-row {
      display: flex;
      align-items: center;
      margin-bottom: 12rpx;
      
      .doctor-name {
        font-size: 36rpx;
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
      font-size: 28rpx;
      color: #999;
      margin-bottom: 16rpx;
    }
    
    .doctor-stats {
      display: flex;
      flex-direction: column;
      gap: 8rpx;
      
      .clinic-name {
        font-size: 24rpx;
        color: #333;
        font-weight: bold;
      }
      
      .clinic-address {
        font-size: 22rpx;
        color: #666;
        line-height: 1.4;
      }
    }
  }
}

// 信息区块
.info-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 20rpx;
  }
  
  .specialty-content {
    font-size: 28rpx;
    color: #666;
    line-height: 1.6;
  }
  
  .intro-content {
    font-size: 28rpx;
    color: #666;
    line-height: 1.6;
    
    // rich-text 组件样式
    :deep(p) {
      margin: 0 0 16rpx 0;
      font-size: 28rpx;
      color: #666;
      line-height: 1.6;
    }
    
    :deep(br) {
      line-height: 1.6;
    }
  }
}

// 联系方式
.contact-list {
  .contact-item {
    display: flex;
    align-items: center;
    padding: 16rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .contact-label {
      font-size: 28rpx;
      color: #333;
      font-weight: bold;
      min-width: 120rpx;
    }
    
    .contact-value {
      font-size: 28rpx;
      color: #666;
      flex: 1;
    }
  }
}

// 医生签名
.signature-container {
  display: flex;
  justify-content: center;
  padding: 20rpx 0;
  
  .signature-image {
    max-width: 300rpx;
    max-height: 200rpx;
    border: 1rpx solid #e0e0e0;
    border-radius: 8rpx;
  }
}

</style>
