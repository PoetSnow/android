<template>
  <view class="container">
    <u-action-sheet v-model="show" :actions="languageActions" :cancelText="t('common.cancel')"
      :closeOnClickOverlay="true" :safeAreaInsetBottom="true" @select="handleLanguageSelect"
      @close="show = false"></u-action-sheet>

    <!-- 用户信息 -->
    <view class="card user-card">
      <view class="user-info-section" @click="goLogin">
        <image :src="isLogin && userInfo.avatar_url ? userInfo.avatar_url : '/static/icons/face-test.png'"
          class="avatar" @error="onAvatarError">
        </image>
        <view class="user-info">
          <view class="username"> {{ isLogin ? userInfo.username || t('my.name_empty') : t('my.not_login') }}</view>
        </view>
      </view>
      <!-- 医生详情按钮 -->
      <view v-if="isLogin && userInfo.current_role_id == 2" class="doctor-details-btn" @click.stop="goDoctorDetails">
        <text class="btn-icon">👨‍⚕️</text>
        <text class="btn-text">{{ t('settings.doctor_details') }}</text>
      </view>
    </view>

    <!-- 功能记录 -->
    <view class="card record-card">
      <view class="record-item" @tap="recordTongue" v-if="is_doctor_show">
        <image src="@/static/icons/tongue_record.png" class="record-icon"></image>
        <text>{{ t('my.tongue_record') }}</text>
      </view>
      <view class="record-item" @tap="recordFace" v-if="is_doctor_show">
        <image src="@/static/icons/face_diagnosis_record.png" class="record-icon"></image>
        <text>{{ t('my.face_record') }}</text>
      </view>
      <view class="record-item" @tap="acupointrRecord">
        <image src="@/static/icons/acupoint_record.png" class="record-icon"></image>
        <text>{{ t('my.acupoint_record') }}</text>
      </view>
      <view class="record-item" @tap="pulseRecord">
        <image src="@/static/icons/pulse_diagnosis_record.png" class="record-icon"></image>
        <text>{{ t('my.pluse_record') }}</text>
      </view>

      <!-- 用户端开票记录，医生端开票审核记录 -->
      <!-- 医生端开票审核 -->
     <!-- <view v-if="userInfo.current_role_id == 2 && rxIsShow" class="record-item" @tap="invoiceAudit">
        <image src="@/static/icons/invoice_audit.png" class="record-icon"></image>
        <text>{{ t('my.invoice_audit') }}</text>
      </view> -->
      <!-- 患者端开票记录 -->


      <!-- 医生端创建理疗处方 -->
      <view v-if="userInfo.current_role_id == 2 && rxIsShow" class="record-item" @tap="addRecord()">
        <image src="@/static/icons/treatment_record.png" class="record-icon"></image>
        <text>{{ t('my.add_prescription') }}</text>
      </view>
	  <!-- 医生端创建中药处方 -->
	  <view v-if="userInfo.current_role_id == 2 && rxIsShow" class="record-item" @tap="addRecordZhong()">
	    <image src="@/static/icons/treatment_record_zhong.png" class="record-icon"></image>
	    <text>{{ t('my.add_prescription_zhong') }}</text>
	  </view>
      <!-- 医生端处方记录 -->
      <view v-if="userInfo.current_role_id == 2 && rxIsShow" class="record-item" @tap="RecordList()">
        <image src="@/static/icons/detection-record.png" class="record-icon"></image>
        <text>{{ t('my.prescription_record') }}</text>
      </view>
  
	  <view v-if="userInfo.current_role_id == 2 && rxIsShow" class="record-item" @tap="invoiceRecord">
	    <image src="@/static/icons/invoice_record.png" class="record-icon"></image>
	    <text>{{ t('my.invoice_record') }}</text>
	  </view>
    </view>

    <!-- 设置块: 语言 / 隐私 / 用户协议 / 退出登录 -->
    <view class="card setting-card">
      <view class="setting-item" @tap="switchLanguage">
        <text>{{ t('settings.language') }}</text>
        <text class="lang-text">{{ t('language.name') }}</text>
      </view>
      <view class="setting-item" @tap="openPrivacyPolicy">
        <text>{{ t('privacy.title') }}</text>
      </view>
      <view class="setting-item" @tap="openUserAgreement">
        <text>{{ t('agreement.title') }}</text>
      </view>
      <view class="setting-item version" @tap="versionCheck">
        <text>{{ t('settings.version') }}</text>
        <text>{{ appVersion }}</text>
      </view>
      <view class="setting-item" v-if="isLogin" @tap="handleLogout">
        <text class="logout-text">{{ t('settings.logout') }}</text>
      </view>
    </view>

    <!-- 注销账号 - 单独放在页面最下方 -->
    <view class="delete-account-section">
      <view class="delete-account-btn" @tap="handleDeleteAccount">
        <text class="delete-account-text">{{ t('settings.deleteAccount') }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user.js'
import { useConfigStore } from '@/store/config.js'
import { changeLocale } from '@/i18n/index.js'
import { checkUpdate } from '@/api/common.js'
import { useI18n } from 'vue-i18n'

const appVersion = ref('1.0.0') // 默认值
const show = ref(false)

// 使用全局配置 store
const configStore = useConfigStore()
// 如果配置已加载（有缓存或接口返回），使用配置值；否则不显示（避免闪烁）
const rxIsShow = computed(() => configStore.configLoaded ? configStore.rxIsShow : false)
const is_doctor_show = computed(() => configStore.configLoaded ? configStore.is_doctor_show : false)
const { t, locale } = useI18n() // 必须在 setup() 里
const languageActions = ref([{ name: t('language.chinese') }, { name: t('language.english') }])

const goLogin = () => {
  if (!isLogin.value) {
    uni.navigateTo({
      url: '/pages/login/index'
    })
  } else {
    uni.navigateTo({
      url: '/pages/settings/index'
    })
  }
}

// 头像加载错误处理
const onAvatarError = (e) => {
  console.error('头像加载失败:', e)
  // 如果用户头像加载失败，可以在这里处理，比如显示默认头像
  // 由于我们已经在模板中使用了条件判断，这里主要是记录错误
}

const goDoctorDetails = () => {
  // 使用 Pinia store 获取用户信息
  // console.log('当前用户信息:', userInfo.value)

  if (userInfo.value && userInfo.value.id !== undefined && userInfo.value.id !== null) {
    uni.navigateTo({
      url: `/pages/settings/doctor_details?id=${userInfo.value.id}`
    })
  } else {
    uni.showToast({
      title: '用户信息获取失败',
      icon: 'none'
    })
  }
}
onLoad(() => {
  // 配置已在应用启动时从全局 store 加载，这里直接使用即可
  // 如果需要刷新配置，可以调用: configStore.loadConfig()

  uni.setNavigationBarTitle({
    title: t('tabBar.my')
  })
  // 如果是App环境，可以用 plus.runtime.version
  if (typeof plus !== 'undefined') {
    appVersion.value = plus.runtime.version
  } else {
    // H5或小程序环境，可用package.json或系统版本
    appVersion.value = '1.0.0' // H5默认版本
  }
})
// Pinia
const userStore = useUserStore()

// 组合式计算属性
const userInfo = computed(() => userStore.userInfo)
const isLogin = computed(() => userStore.isLogin)

async function versionCheck() {
  const systemInfo = uni.getSystemInfoSync()

  var res = await checkUpdate({
    app_type: systemInfo.platform,
    version_name: plus.runtime.version
  })
  if (res.result && !res.result.update) {
    return uni.showToast({
      title: t('common.last_version'),
      icon: 'none',
      duration: 2000
    })
  }

  // 1. 准备好你的更新信息对象
  const updateInfo = {
    version: res.result.version_name,
    content: res.result.changelog,
    isForce: !res.result.force,
    downloadUrl: res.result.download_url
  }

  // 3. 将整个对象转为 JSON 字符串
  const updateInfoString = JSON.stringify(updateInfo)

  // 4. 使用 Base64 对 JSON 字符串进行编码，确保URL安全
  const encodedInfo = btoa(encodeURIComponent(updateInfoString))

  // 5. 跳转并携带编码后的参数
  setTimeout(() => {
    uni.navigateTo({
      url: `/pages/common/u-full-screen?info=${encodedInfo}`
    })
  }, 0)
}
function recordTongue() {
  uni.navigateTo({
    url: '/pages/record/tongue/index'
  })
}
function acupointrRecord() {
  uni.navigateTo({
    url: '/pages/record/acupoint/index'
  })
}
function recordFace() {
  uni.navigateTo({
    url: '/pages/record/face/index'
  })
}
const pulseRecord = () => {
  uni.navigateTo({
    url: '/pages/record/pulse/index'
  })
}
const invoiceAudit = () => {
  uni.navigateTo({
    url: '/pages/record/invoice/audit'
  })
}
const invoiceRecord = () => {
  uni.navigateTo({
    url: '/pages/record/invoice/list'
  })
}
function addRecord() {
  //跳转
  uni.navigateTo({ url: '/pages/order/index' })
}
function addRecordZhong() {
  //跳转
  uni.navigateTo({
    url: '/pages/medicine/index'
  })
}
function RecordList() {
  //跳转
  uni.navigateTo({ url: '/pages/order/list' })
}
function openPrivacyPolicy() {
  uni.navigateTo({
    url: '/pages/extra/privacy'
  })
}
function openUserAgreement() {
  uni.navigateTo({
    url: '/pages/extra/agreement'
  })
}
function handleLogout() {
  uni.showModal({
    title: t('settings.title'),
    content: t('settings.logoutConfirm'),
    confirmText: t('common.confirm'),
    cancelText: t('common.cancel'),
    success: res => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: t('settings.loggedOut'), icon: 'none' })
        uni.reLaunch({ url: '/pages/index/index' })
      }
    }
  })
}

function handleDeleteAccount() {
  uni.navigateTo({
    url: '/pages/settings/delete_account'
  })
}

function switchLanguage() {
  uni.showActionSheet({
    itemList: [t('language.chinese'), t('language.english')],
    success: res => {
      let targetLocale = ''
      if (res.tapIndex === 0) targetLocale = 'zh'
      else if (res.tapIndex === 1) targetLocale = 'en'

      if (targetLocale && targetLocale !== locale.value) {
        locale.value = targetLocale
        uni.setStorageSync('userLanguage', targetLocale)
        uni.showToast({ title: t('settings.languageSwitched'), icon: 'none' })
        uni.setNavigationBarTitle({
          title: t('tabBar.my')
        })
        uni.setLocale(targetLocale)
        // 刷新页面
        changeLocale(targetLocale)
      }
    }
  })
}
</script>

<style scoped lang="scss">
.container {
  padding: 20rpx;
  display: flex;
  flex-direction: column;
  flex: 1; // 让容器撑满父容器
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.user-card {
  position: relative;

  .user-info-section {
    display: flex;
    align-items: center;
    padding-right: 200rpx;

    .avatar {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
      margin-right: 20rpx;
    }

    .username {
      font-size: 28rpx;
      font-weight: bold;
    }
  }

  .doctor-details-btn {
    background: #f5f5f5;
    padding: 12rpx 24rpx;
    border-radius: 30rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s ease;
    border: 1rpx solid #e0e0e0;
    position: absolute;
    right: 20rpx;
    top: 50%;
    transform: translateY(-50%);

    &:active {
      background: #ebebeb;
    }

    .btn-icon {
      font-size: 24rpx;
      margin-right: 8rpx;
    }

    .btn-text {
      font-size: 24rpx;
      color: #666;
      font-weight: 500;
    }
  }
}

.record-card {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-start;

  .record-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin: 20rpx 0;
    width: 25%;

    .record-icon {
      width: 60rpx;
      height: 60rpx;
      margin-bottom: 10rpx;
    }

    text {
      font-size: 24rpx;
      color: #333;
      text-align: center;
    }
  }
}

.lang-card {
  .lang-row {
    display: flex;
    justify-content: space-between;
    font-size: 28rpx;

    .lang-text {
      color: #333;
    }
  }
}

.setting-card {
  .setting-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30rpx 10rpx;
    font-size: 28rpx;
    border-bottom: 1rpx solid #eee;

    &:last-child {
      border-bottom: none;
    }

    .lang-text {
      color: #333;
    }

    .logout-text {
      color: #fa5151;
    }
  }

  .version {
    display: flex;
    justify-content: space-between;
  }
}

.language-popup {
  padding: 20rpx;
}

.popup-item {
  padding: 30rpx;
  text-align: center;
  border-bottom: 1px solid #eee;
}

.delete-account-section {
  margin-top: 40rpx;
  padding: 0 20rpx;
  text-align: center;

  .delete-account-btn {
    display: inline-block;
    padding: 10rpx 20rpx;

    .delete-account-text {
      color: #666;
      font-size: 24rpx;
      font-weight: normal;
    }
  }
}
</style>
