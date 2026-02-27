<template>
  <view class="reset-bg">
    <view class="reset-card">
      <view class="reset-logo">
        <image src="/static/icons/face-test.png" mode="aspectFill"></image>
      </view>
      <view class="reset-title">{{ t('resetpwd.title') }}</view>
      <view class="input-wrap">
        <input
          class="reset-input"
          v-model="email"
          :placeholder="t('resetpwd.email_placeholder')"
          placeholder-class="input-placeholder"
          maxlength="40" />
      </view>
      <view class="input-wrap code-row">
        <input
          class="reset-input"
          v-model="code"
          :placeholder="t('resetpwd.code_placeholder')"
          placeholder-class="input-placeholder"
          maxlength="6" />
        <button class="code-btn" :disabled="codeTimer > 0" @click="getCode">
          {{ codeTimer > 0 ? t('resetpwd.retry_code', [codeTimer]) : t('resetpwd.get_code') }}
        </button>
      </view>
      <view class="input-wrap">
        <input
          class="reset-input"
          v-model="new_password"
          type="password"
          :placeholder="t('resetpwd.new_password_placeholder')"
          placeholder-class="input-placeholder"
          maxlength="20" />
      </view>
      <view class="input-wrap">
        <input
          class="reset-input"
          v-model="confirmPassword"
          type="password"
          :placeholder="t('resetpwd.confirm_password_placeholder')"
          placeholder-class="input-placeholder"
          maxlength="20" />
      </view>
      <button class="reset-btn" @click="handleReset">{{ t('resetpwd.btn') }}</button>
      <view class="reset-bottom">
        <text class="login-text" @click="goLogin">{{ t('resetpwd.back_login') }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref, onUnmounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { onLoad } from '@dcloudio/uni-app'
  import { sendCode, resetPwd } from '@/api/user.js'

  const { t } = useI18n()

  // 响应式数据
  const email = ref('')
  const code = ref('')
  const new_password = ref('')
  const confirmPassword = ref('')
  const codeTimer = ref(0)
  let codeInterval = null

  // 获取验证码
  const getCode = async () => {
    if (!email.value) {
      uni.showToast({ title: t('resetpwd.email_placeholder'), icon: 'none' })
      return
    }

    await sendCode({ email: email.value })
    uni.showToast({ title: t('resetpwd.code_sent'), icon: 'success' })

    codeTimer.value = 60
    codeInterval = setInterval(() => {
      codeTimer.value--
      if (codeTimer.value <= 0) {
        clearInterval(codeInterval)
        codeInterval = null
      }
    }, 1000)
  }
  onLoad(() => {
    uni.setNavigationBarTitle({ title: t('resetpwd.title') })
  })
  // 提交重置
  const handleReset = async () => {
    if (!email.value || !code.value || !new_password.value || !confirmPassword.value) {
      uni.showToast({ title: t('resetpwd.fill_all'), icon: 'none' })
      return
    }
    if (new_password.value !== confirmPassword.value) {
      uni.showToast({ title: t('resetpwd.password_not_match'), icon: 'none' })
      return
    }

    try {
      const res = await resetPwd({
        email: email.value,
        email_code: code.value,
        new_password: new_password.value
      })

      if (res.code === 200) {
        uni.showToast({ title: t('resetpwd.reset_success'), icon: 'success' })
        setTimeout(() => {
          uni.reLaunch({ url: '/pages/login/index' })
        }, 500)
      } else {
        uni.showToast({ title: res.message || t('resetpwd.reset_failed'), icon: 'none' })
      }
    } catch (error) {
      uni.showToast({ title: t('resetpwd.request_failed'), icon: 'none' })
    }
  }

  // 返回登录页
  const goLogin = () => {
    uni.navigateTo({ url: '/pages/login/index' })
  }

  // 页面卸载清理定时器
  onUnmounted(() => {
    if (codeInterval) clearInterval(codeInterval)
  })
</script>

<style lang="scss">
  .reset-bg {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding-top: 60rpx;
  }
  .reset-card {
    background: #fff;
    border-radius: 16px;
    padding: 32px 20px 24px 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 92vw;
  }
  .reset-logo {
    width: 72px;
    height: 72px;
    border-radius: 50%;
    overflow: hidden;
    margin-bottom: 18px;
    background: #fffbe6;
    display: flex;
    align-items: center;
    justify-content: center;
    image {
      width: 60px;
      height: 60px;
    }
  }
  .reset-title {
    font-size: 20px;
    font-weight: bold;
    color: #222;
    margin-bottom: 26px;
    letter-spacing: 1px;
  }
  .input-wrap {
    width: 100%;
    margin-bottom: 16px;
    background: #fafafa;
    border: 1px solid #eee;
    border-radius: 10px;
    display: flex;
    align-items: center;
    height: 44px;
    box-sizing: border-box;
    &.code-row {
      padding-right: 0;
    }
  }
  .reset-input {
    flex: 1;
    height: 100%;
    border: none;
    background: transparent;
    font-size: 15px;
    padding: 0 14px;
  }
  .reset-input:focus {
    border-color: #ffd700;
    background: #fff;
  }
  .input-placeholder {
    color: #bbb;
    font-size: 15px;
  }
  .code-btn {
    height: 32px;
    min-width: 90px;
    margin-right: 8px;
    background: #1296db;
    color: #fff;
    border: none;
    border-radius: 8px;
    font-size: 14px;
    margin-left: 8px;
  }
  .code-btn:disabled {
    background: #eee;
    color: #bbb;
  }
  .reset-btn {
    width: 100%;
    background: #1296db;
    color: #fff;
    border: none;
    border-radius: 10px;
    font-size: 16px;
    font-weight: bold;
    margin-top: 6px;
    margin-bottom: 10px;
    box-shadow: 0 2px 8px rgba(255, 215, 0, 0.08);
    transition: background 0.2s;
  }
  .reset-btn:active {
    background: #19719f;
  }
  .reset-bottom {
    width: 100%;
    display: flex;
    justify-content: flex-end;
    margin-top: 4px;
  }
  .login-text {
    color: #ffb300;
    font-size: 14px;
    text-decoration: underline;
    cursor: pointer;
  }
</style>
