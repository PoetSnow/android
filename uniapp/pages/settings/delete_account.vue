<template>
  <view class="delete-account-container">
    <!-- 账号注销风险 -->
    <view class="risk-section">
      <view class="risk-icon-wrapper">
        <text class="risk-icon">!</text>
      </view>
      <text class="risk-title">{{ t('settings.deleteAccountRiskTitle') }}</text>
      <text class="risk-content">{{ t('settings.deleteAccountRiskContent') }}</text>
    </view>

    <!-- 无法登录 -->
    <view class="info-card">
      <text class="card-title">{{ t('settings.cannotLoginTitle') }}</text>
      <text class="card-content">{{ t('settings.cannotLoginContent') }}</text>
    </view>

    <!-- 清空数据, 无法恢复 -->
    <view class="info-card">
      <text class="card-title">{{ t('settings.clearDataTitle') }}</text>
      <text class="card-content-intro">{{ t('settings.clearDataIntro') }}</text>
      <view class="data-list">
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.clearDataItem1') }}</text>
        </view>
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.clearDataItem2') }}</text>
        </view>
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.clearDataItem3') }}</text>
        </view>
      </view>
    </view>

    <!-- 申请注销按钮 -->
    <view class="footer-button-wrapper">
      <button class="delete-button" @tap="handleApplyForDeletion">{{ t('settings.applyForDeletionButton') }}</button>
    </view>
  </view>
</template>

<script setup>
  import { onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'

  const { t } = useI18n()
  const userStore = useUserStore()

  // 设置页面标题
  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('settings.deleteAccountTitle')
    })
  })

  // 申请注销
  const handleApplyForDeletion = () => {
    uni.navigateTo({
      url: '/pages/settings/deletion_request'
    })
  }
</script>

<style lang="scss" scoped>
  .delete-account-container {
    min-height: 100vh;
    background-color: #f8f8f8;
    padding: 30rpx;
    display: flex;
    flex-direction: column;
    box-sizing: border-box;

    .risk-section {
      background-color: #fff;
      border-radius: 16rpx;
      padding: 40rpx;
      margin-bottom: 30rpx;
      display: flex;
      flex-direction: column;
      align-items: center;
      text-align: center;

      .risk-icon-wrapper {
        width: 120rpx;
        height: 120rpx;
        background-color: #ff9900;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-bottom: 30rpx;

        .risk-icon {
          color: #fff;
          font-size: 80rpx;
          font-weight: bold;
        }
      }

      .risk-title {
        font-size: 36rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 20rpx;
      }

      .risk-content {
        font-size: 28rpx;
        color: #666;
        line-height: 1.6;
      }
    }

    .info-card {
      background-color: #fff;
      border-radius: 16rpx;
      padding: 40rpx;
      margin-bottom: 30rpx;
      display: flex;
      flex-direction: column;

      .card-title {
        font-size: 32rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 20rpx;
      }

      .card-content,
      .card-content-intro {
        font-size: 28rpx;
        color: #666;
        line-height: 1.6;
      }

      .data-list {
        margin-top: 10rpx;
        
        .data-item {
          display: flex;
          align-items: flex-start;
          margin-bottom: 10rpx;
          
          &:last-child {
            margin-bottom: 0;
          }

          .data-bullet {
            color: #666;
            font-size: 28rpx;
            margin-right: 15rpx;
            flex-shrink: 0;
            line-height: 1.6;
          }

          .data-text {
            font-size: 28rpx;
            color: #666;
            line-height: 1.6;
            flex: 1;
          }
        }
      }
    }

    .footer-button-wrapper {
      margin-top: auto;
      padding-top: 20rpx;

      .delete-button {
        width: 100%;
        height: 90rpx;
        background-color: #fa5151;
        color: #fff;
        font-size: 34rpx;
        font-weight: bold;
        border-radius: 45rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        line-height: 1;
        border: none;

        &:active {
          background-color: #e54d42;
          transform: translateY(2rpx);
        }
      }
    }
  }
</style>
