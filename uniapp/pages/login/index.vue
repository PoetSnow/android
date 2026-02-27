<template>
  <view class="container">
    <!-- 头像 -->
    <image src="@/static/icons/face-test.png" class="avatar"></image>
    <view class="welcome-text">{{ t('login.title') }}</view>

    <!-- 表单 -->
    <view class="form">
      <input
        ref="usernameInput"
        :focus="isFocus"
        class="input"
        type="text"
        :placeholder="t('login.userName')"
        v-model="username" />
      <input class="input" type="password" :placeholder="t('login.password')" v-model="password" />
      <button class="login-btn" @tap="handleLogin">{{ t('login.btn') }}</button>
      
      <!-- 免责声明同意 -->
      <view class="agreement-section">
        <u-checkbox v-model="agreed" shape="circle" active-color="#00adef">
          <text class="agreement-text">
            {{ t('login.agree') }}
            <text class="agreement-link" @click.stop="showDisclaimer">{{ t('login.disclaimer') }}</text>
          </text>
        </u-checkbox>
      </view>
    </view>

    <!-- 底部链接 -->
    <view class="links">
      <text class="link" @click="forgotPwd">{{ t('login.forgotPassword') }}</text>
      <text class="link" @click="register">{{ t('login.register') }}</text>
    </view>

    <!-- 免责声明弹窗 -->
    <u-modal
      v-model="showDisclaimerModal"
      :title="disclaimerTitle"
      :show-cancel-button="true"
      :confirm-text="t('login.agree_btn')"
      :cancel-text="t('common.cancel')"
      :mask-close-able="false"
      @confirm="handleAgreeDisclaimer"
      @cancel="handleCancelDisclaimer">
      <view class="disclaimer-content">
        <scroll-view scroll-y class="disclaimer-scroll">
          <view class="disclaimer-text">
            <!-- <view class="disclaimer-title">{{ t('login.disclaimer_title') }}</view> -->
            <view class="disclaimer-paragraph">
              <text class="disclaimer-line">{{ t('login.disclaimer_line1') }}</text>
              <text class="disclaimer-line">{{ t('login.disclaimer_line2') }}</text>
              <view class="disclaimer-line">
                <text>{{ t('login.disclaimer_line3_prefix') }}</text>
                <text class="disclaimer-link" @click="goToAgreement">{{ t('login.disclaimer_line3_agreement') }}</text>
                <text>{{ t('login.disclaimer_line3_and') }}</text>
                <text class="disclaimer-link" @click="goToPrivacy">{{ t('login.disclaimer_line3_privacy') }}</text>
                <text v-if="hasDisclaimerSuffix">{{ t('login.disclaimer_line3_suffix') }}</text>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>
    </u-modal>
  </view>
</template>

<script setup>
  import { ref, onMounted, computed } from 'vue'
  import { loginApi } from '@/api/user.js'

  import { useUserStore } from '@/store/user.js'
  import { onLoad } from '@dcloudio/uni-app'
  import { useI18n } from 'vue-i18n'
  const { t, locale } = useI18n()
  const username = ref('')
  const password = ref('')
  const userStore = useUserStore()
  const isFocus = ref(false)
  const agreed = ref(false)
  const showDisclaimerModal = ref(false)
  const pendingLogin = ref(false) // 标记是否有待执行的登录请求
  
  const disclaimerTitle = computed(() => t('login.disclaimer_title'))
  const hasDisclaimerSuffix = computed(() => {
    const suffix = t('login.disclaimer_line3_suffix')
    return suffix && suffix.trim() !== ''
  })
  
  const showDisclaimer = () => {
    showDisclaimerModal.value = true
  }
  
  const goToAgreement = () => {
    uni.navigateTo({
      url: '/pages/extra/agreement'
    })
  }
  
  const goToPrivacy = () => {
    uni.navigateTo({
      url: '/pages/extra/privacy'
    })
  }
  
  // 处理同意免责声明
  const handleAgreeDisclaimer = () => {
    agreed.value = true
    showDisclaimerModal.value = false
    // 如果有待执行的登录请求，则执行登录
    if (pendingLogin.value) {
      pendingLogin.value = false
      doLogin()
    }
  }
  
  // 处理取消免责声明
  const handleCancelDisclaimer = () => {
    showDisclaimerModal.value = false
    pendingLogin.value = false
  }

  onLoad(() => {
    uni.setNavigationBarTitle({
      title: t('login.title') // 这里用你的多语言 key
    })
  })

  onMounted(() => {
    setTimeout(() => {
      isFocus.value = true
    }, 300)
  })
  const handleLogin = () => {
    // 如果未同意免责声明，打开弹窗并标记待登录
    if (!agreed.value) {
      pendingLogin.value = true
      showDisclaimerModal.value = true
      return
    }
    // 如果已同意，直接执行登录
    doLogin()
  }
  
  // 执行登录请求
  const doLogin = async () => {
    // 验证用户名和密码
    if (!username.value.trim()) {
      uni.showToast({ title: t('login.user_name_empty'), icon: 'none' })
      return
    }
    if (!password.value) {
      uni.showToast({ title: t('login.password_empty'), icon: 'none' })
      return
    }
    if (username.value.trim().length < 3) {
      uni.showToast({ title: t('login.user_name_length'), icon: 'none' })
      return
    }
    if (password.value.length < 6) {
      uni.showToast({ title: t('login.usepassword_lengthr_name_length'), icon: 'none' })
      return
    }

    try {
      const res = await loginApi({ username: username.value.trim(), password: password.value })

      if (res.code === 200) {
        userStore.loginSuccess(res.result)
        uni.showToast({ title: t('login.Login_successful'), icon: 'none' })

        setTimeout(() => {
          uni.reLaunch({
            url: '/pages/index/index',
            success: function () {
              uni.setNavigationBarTitle({
                title: t('tabBar.home')
              })
            }
          })
        }, 200)
      } else {
        uni.showToast({ title: res.message || t('login.Login_failed'), icon: 'error' })
      }
    } catch (e) {
      console.error('登录异常:', e)
      uni.showToast({ title: t('common.502BadRequest'), icon: 'none' })
    }
  }

  const forgotPwd = () => {
    uni.navigateTo({ url: '/pages/login/reset-password' })
  }

  const register = () => {
    uni.navigateTo({ url: '/pages/register/index' })
  }
</script>

<style scoped lang="scss">
  .container {
    background: #fff;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .nav-bar {
    width: 100%;
    padding: 20rpx;
    display: flex;
    align-items: center;
    .back {
      font-size: 36rpx;
      margin-right: 20rpx;
    }
    .nav-title {
      font-size: 32rpx;
      font-weight: bold;
    }
  }

  .avatar {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    margin-top: 40rpx;
  }

  .welcome-text {
    margin-top: 20rpx;
    font-size: 32rpx;
    font-weight: bold;
  }

  .form {
    margin-top: 80rpx;
    width: 80%;
    .input {
      width: 100%;
      height: 100rpx;
      background: #f5f6f8;
      border-radius: 16rpx;
      margin-bottom: 40rpx;
      padding-left: 20rpx;
      font-size: 28rpx;
    }
    .login-btn {
      width: 100%;
      height: 80rpx;
      background: #00adef;
      color: #fff;
      border-radius: 8rpx;
      font-size: 28rpx;
      margin-bottom: 20rpx;
      &.disabled {
        background: #ccc;
        color: #999;
      }
    }
    .agreement-section {
      width: 100%;
      margin-top: 20rpx;
      .agreement-text {
        font-size: 24rpx;
        color: #666;
        line-height: 1.6;
        .agreement-link {
          color: #00adef;
          text-decoration: underline;
        }
      }
    }
  }
  
  .disclaimer-content {
    max-height: 60vh;
    padding: 0 20rpx;
    .disclaimer-scroll {
      max-height: 60vh;
    }
    .disclaimer-text {
      padding: 30rpx 40rpx;
      .disclaimer-title {
        font-size: 32rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 30rpx;
        text-align: center;
      }
      .disclaimer-paragraph {
        .disclaimer-line {
          display: block;
          font-size: 26rpx;
          color: #666;
          line-height: 1.8;
          margin-bottom: 20rpx;
          word-wrap: break-word;
          word-break: break-all;
          .disclaimer-link {
            color: #00adef;
            text-decoration: underline;
            cursor: pointer;
          }
        }
      }
    }
  }

  .links {
    width: 80%;
    display: flex;
    justify-content: space-between;
    margin-top: 20rpx;
    .link {
      font-size: 26rpx;
      color: #ff9800;
    }
  }
</style>
