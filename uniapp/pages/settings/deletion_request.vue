<template>
  <view class="deletion-request-container">
    <!-- 顶部：应用与服务方信息 -->
    <text class="app-name">NxunAi</text>
    <view class="header-card">
      <text class="provider">{{ t('settings.developerName') }}</text>
      <text class="contact">{{ t('settings.contactEmail') }}：cjc16888@126.com</text>
    </view>

    <!-- 说明：为何需要本页面 -->
    <view class="info-card">
      <text class="card-title">{{ t('settings.deletionAboutTitle') }}</text>
      <text class="card-content">{{ t('settings.deletionAboutIntro') }}</text>
    </view>

    <!-- 删除后果与范围 -->
    <view class="info-card">
      <text class="card-title">{{ t('settings.deletionConsequencesTitle') }}</text>
      <text class="card-content-intro">{{ t('settings.deletionConsequencesIntro') }}</text>
      <view class="data-list">
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.deletionConsequencesItem1') }}</text>
        </view>
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.deletionConsequencesItem2') }}</text>
        </view>
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.deletionConsequencesItem3') }}</text>
        </view>
        <view class="data-item">
          <text class="data-bullet">•</text>
          <text class="data-text">{{ t('settings.deletionConsequencesItem4') }}</text>
        </view>
      </view>
    </view>

    <!-- 删除申请方式 -->
    <view class="info-card">
      <text class="card-title">{{ t('settings.deletionHowToTitle') }}</text>
      <view class="data-list">
        <view class="data-item">
          <text class="data-bullet">1</text>
          <text class="data-text">{{ t('settings.deletionHowToApp') }}</text>
        </view>
        <view class="data-item">
          <text class="data-bullet">2</text>
          <text class="data-text">{{ t('settings.deletionHowToEmailPrefix') }} <text class="link" @tap="openEmail">cjc16888@126.com</text>{{ t('settings.deletionHowToEmailSuffix') }}</text>
        </view>
      </view>
      <text class="tip">{{ t('settings.deletionProcessingTip') }}</text>
    </view>

    <!-- 申请表单（最小必要信息） -->
    <view class="form-card">
      <view class="form-item">
        <text class="label">{{ t('settings.accountIdentifier') }}</text>
        <input class="input-field" v-model="form.email" :placeholder="emailPlaceholder" maxlength="100" />
      </view>
      <view class="form-item">
        <text class="label">{{ t('settings.deletionReason') }}</text>
        <input class="input-field" v-model="form.reason" :placeholder="t('settings.deletionReasonPlaceholder')" maxlength="200" />
      </view>
      <view class="confirm-row">
        <label class="checkbox-row" @tap="toggleConfirm">
          <view class="checkbox" :class="{ checked: confirmed }"></view>
          <text class="confirm-text">{{ t('settings.confirmDeletionText') }}</text>
        </label>
      </view>
    </view>

    <!-- 操作区 -->
    <view class="actions">
      <button class="primary-btn" :disabled="!canSubmit" @tap="submitDeletion">{{ t('settings.submitDeletionRequest') }}</button>
    </view>
  </view>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'
  import { deleteUser } from '@/api/user.js'

  const { t } = useI18n()
  const userStore = useUserStore()

  const form = ref({
    email: userStore?.userInfo?.email || '',
    reason: ''
  })
  const confirmed = ref(false)

  const emailPlaceholder = computed(() => {
    return form.value.email ? '' : t('settings.accountIdentifierPlaceholder')
  })

  const canSubmit = computed(() => {
    return confirmed.value && !!form.value.email
  })

  function toggleConfirm() {
    confirmed.value = !confirmed.value
  }

  function openEmail() {
    const subject = encodeURIComponent(t('settings.emailSubject'))
    const body = encodeURIComponent(`${t('settings.accountIdentifier')}：${form.value.email || ''}\n${t('settings.deletionReason')}：${form.value.reason || t('settings.emailBodyReasonDefault')}`)
    const mailto = `mailto:cjc16888@126.com?subject=${subject}&body=${body}`
    // H5/APP均支持基本 mailto，个别端可能需兼容
    window && window.location ? window.location.href = mailto : uni.navigateTo({ url: `/pages/common/webview?url=${encodeURIComponent(mailto)}` })
  }

  async function submitDeletion() {
    if (!canSubmit.value) {
      uni.showToast({ title: t('settings.toastFillRequired'), icon: 'none' })
      return
    }
    try {
      const payload = {
        name: form.value.email,
        reason: form.value.reason || '用户主动申请删除账号'
      }
      const res = await deleteUser(payload)
      if (res && (res.code === 0 || res.success)) {
        uni.showToast({ title: t('settings.submitSuccess'), icon: 'none' })
        setTimeout(() => {
          if (userStore && userStore.isLogin) {
            userStore.logout()
            uni.reLaunch({ url: '/pages/index/index' })
          } else {
            uni.navigateBack({ delta: 1 })
          }
        }, 800)
      } else {
        uni.showToast({ title: res?.message || t('settings.submitError'), icon: 'none' })
      }
    } catch (e) {
      uni.showToast({ title: t('common.request_failed'), icon: 'none' })
    }
  }

  onMounted(() => {
    uni.setNavigationBarTitle({ title: t('settings.deletionRequestTitle') })
  })
</script>

<style lang="scss" scoped>
  .deletion-request-container {
    min-height: 100vh;
    background-color: #f8f8f8;
    padding: 30rpx;
    display: flex;
    flex-direction: column;
    box-sizing: border-box;

    .app-name {
      font-size: 36rpx;
      font-weight: 700;
      color: #111;
      text-align: center;
      align-self: center;
      width: 100%;
      margin-bottom: 20rpx;
    }

    .header-card {
      background-color: #fff;
      border-radius: 16rpx;
      padding: 36rpx;
      margin-bottom: 30rpx;
      display: flex;
      flex-direction: column;
      gap: 10rpx;
      .provider,
      .contact {
        font-size: 28rpx;
        color: #555;
      }
    }

    .info-card {
      background-color: #fff;
      border-radius: 16rpx;
      padding: 36rpx;
      margin-bottom: 30rpx;
      display: flex;
      flex-direction: column;

      .card-title {
        font-size: 32rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 16rpx;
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
          margin-bottom: 12rpx;

          &:last-child {
            margin-bottom: 0;
          }

          .data-bullet {
            color: #666;
            font-size: 26rpx;
            margin-right: 16rpx;
            flex-shrink: 0;
            line-height: 1.6;
            width: 28rpx;
            text-align: center;
          }
          .data-text {
            font-size: 28rpx;
            color: #666;
            line-height: 1.6;
            flex: 1;
          }
        }
      }
      .tip {
        margin-top: 10rpx;
        font-size: 26rpx;
        color: #888;
      }
      .link {
        color: #1296db;
      }
    }

    .form-card {
      background-color: #fff;
      border-radius: 16rpx;
      padding: 20rpx 30rpx;
      margin-bottom: 24rpx;

      .form-item {
        display: flex;
        align-items: center;
        padding: 20rpx 0;
        border-bottom: 1rpx solid #f0f0f0;

        &:last-child { border-bottom: none; }

        .label {
          width: 180rpx;
          font-size: 28rpx;
          color: #333;
          font-weight: 500;
        }
        .input-field {
          flex: 1;
          height: 60rpx;
          font-size: 28rpx;
          color: #333;
          background-color: #f8f9fa;
          border: 1rpx solid #e9ecef;
          border-radius: 8rpx;
          padding: 0 20rpx;
          outline: none;
        }
      }

      .confirm-row {
        padding: 10rpx 0 0 0;
        display: flex;
        align-items: center;
        justify-content: flex-start;

        .checkbox-row {
          display: flex;
          align-items: center;
          gap: 16rpx;
          cursor: pointer;
        }
        .checkbox {
          width: 36rpx;
          height: 36rpx;
          border-radius: 6rpx;
          border: 2rpx solid #ccc;
          background: #fff;
        }
        .checkbox.checked {
          border-color: #1296db;
          background: #1296db;
        }
        .confirm-text {
          font-size: 26rpx;
          color: #555;
        }
      }
    }

    .actions {
      margin-top: auto;
      display: flex;
      flex-direction: column;
      gap: 16rpx;

      .primary-btn {
        width: 100%;
        height: 90rpx;
        background-color: #fa5151;
        color: #fff;
        font-size: 32rpx;
        font-weight: bold;
        border-radius: 45rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        line-height: 1;
        border: none;
      }
      .primary-btn:disabled {
        background-color: #f1a3a3;
      }
      .ghost-btn {
        width: 100%;
        height: 90rpx;
        background-color: #fff;
        color: #1296db;
        font-size: 32rpx;
        font-weight: 600;
        border-radius: 45rpx;
        display: flex;
        justify-content: center;
        align-items: center;
        line-height: 1;
        border: 2rpx solid #e6f2fb;
      }
      .policy-row {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 8rpx;
        margin-top: 8rpx;

        .policy-text { font-size: 24rpx; color: #888; }
        .policy-link { font-size: 24rpx; color: #1296db; }
      }
    }
  }
</style>

