<template>
  <view class="settings-container">
    <!-- 个人资料表单 -->
    <view class="form-section">
      <view class="form-title">
        <text class="title-text">{{ t('settings.personal_info') }}</text>
      </view>

      <view class="form-content">
        <!-- 头像 -->
        <view class="form-item avatar-item">
          <text class="label">{{ t('settings.avatar') }}</text>
          <view class="avatar-container">
            <view class="avatar-upload-btn" @tap="uploadAvatar">
              <image v-if="formData.avatar_url" :src="formData.avatar_url" class="avatar-image" @error="onAvatarError">
              </image>
              <image v-else src="/static/icons/face-test.png" class="default-avatar"> </image>
            </view>
          </view>
        </view>

        <!-- 用户名（只读） -->
        <view class="form-item">
          <text class="label">{{ t('settings.username') }}</text>
          <text class="readonly-field">{{ userInfo.username || t('settings.not_set') }}</text>
        </view>

        <!-- 邮箱（只读） -->
        <view class="form-item">
          <text class="label">{{ t('settings.email') }}</text>
          <text class="readonly-field">{{ userInfo.email || t('settings.not_set') }}</text>
        </view>

        <!-- 姓氏 -->
        <view class="form-item">
          <text class="label">{{ t('settings.last_name') }}</text>
          <input
            class="input-field"
            v-model="formData.last_name"
            :placeholder="t('settings.enter_last_name')"
            maxlength="20" />
        </view>

        <!-- 名字 -->
        <view class="form-item">
          <text class="label">{{ t('settings.first_name') }}</text>
          <input
            class="input-field"
            v-model="formData.first_name"
            :placeholder="t('settings.enter_first_name')"
            maxlength="20" />
        </view>

        <!-- 出生日期 -->
        <view class="form-item">
          <text class="label">{{ t('settings.birthday') }}</text>
          <picker mode="date" :value="formData.date_of_birth" @change="onDateChange">
            <view class="date-picker">
              <text class="date-text">{{ formData.date_of_birth || t('settings.select_birthday') }}</text>
              <text class="calendar-icon">📅</text>
            </view>
          </picker>
        </view>

        <!-- 性别 -->
        <view class="form-item">
          <text class="label">{{ t('settings.gender') }}</text>
          <picker :value="genderIndex" :range="genderOptions" @change="onGenderChange">
            <view class="picker-field">
              <text class="picker-text">{{ genderOptions[genderIndex] }}</text>
              <!-- <text class="arrow-icon">▼</text> -->
            </view>
          </picker>
        </view>

        <!-- 电话 -->
        <view class="form-item">
          <text class="label">{{ t('settings.mobile') }}</text>
          <input
            class="input-field"
            v-model="formData.mobile"
            :placeholder="t('settings.enter_mobile')"
            type="number"
            maxlength="20" />
        </view>
      </view>

      <!-- 保存按钮 -->
      <view class="form-actions">
        <button class="save-btn" @click="saveUserInfo" :disabled="saving">
          {{ saving ? t('common.saving') : t('common.save') }}
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { onShow } from '@dcloudio/uni-app'
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'
  import { updateUserInfo } from '@/api/user.js'
  import { uploadInfoBase } from '@/api/order.js'

  const { t, locale } = useI18n()
  const userStore = useUserStore()

  // 响应式数据
  const formData = ref({
    name: '',
    first_name: '',
    last_name: '',
    email: '',
    date_of_birth: '',
    gender: '',
    mobile: '',
    avatar: '', // 存储文件ID
    avatar_url: '' // 存储文件URL用于显示
  })

  const saving = ref(false)

  // 性别选项
  const genderOptions = computed(() => [t('settings.male'), t('settings.female')])

  // 用户信息
  const userInfo = computed(() => userStore.userInfo)

  // 性别索引 - 简单直接
  const genderIndex = computed(() => {
    const gender = formData.value.gender
    // gender=1是男性，对应索引0；gender=0是女性，对应索引1
    // 如果gender为undefined/null，默认显示男性
    return gender === 1 ? 0 : 1
  })
  // 初始化表单数据
  const initFormData = () => {
    const info = userInfo.value
    // console.log('初始化表单数据，用户信息:', info)

    formData.value = {
      name: info.name || '',
      first_name: info.first_name || '',
      last_name: info.last_name || '',
      email: info.email || '',
      date_of_birth: info.date_of_birth || '',
      gender: info.gender, // 直接使用用户信息中的性别，不做默认值处理
      mobile: info.mobile || '',
      avatar: info.avatar || '',
      avatar_url: info.avatar_url || ''
    }

    // console.log('初始化后的表单数据:', formData.value)
    // console.log('性别索引:', genderIndex.value)
  }

  // 日期选择处理
  const onDateChange = e => {
    formData.value.date_of_birth = e.detail.value
  }

  // 性别选择处理 - 简单直接
  const onGenderChange = e => {
    const index = e.detail.value
    // console.log('*******性别选择处理，索引:', index)
    // 索引0是男性，索引1是女性
    formData.value.gender = index === 0 ? 1 : 0
  }

  // 上传头像
  const uploadAvatar = () => {
    uni.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album'],
      success(res) {
        const file = res.tempFiles[0]
        plus.io.resolveLocalFileSystemURL(file.tempFilePath, entry => {
          entry.file(file => {
            const reader = new plus.io.FileReader()
            reader.onloadend = e => {
              let base64Str = e.target.result // 获取完整的 Data URL

              // 关键步骤：移除 Base64 数据部分可能存在的换行符和回车符
              // 正则表达式 /\s/g 会匹配任何空白字符，包括空格、制表符、换行符等
              // 我们只清理逗号后面的数据部分，避免影响前面的 "data:image/jpeg;base64,"
              const parts = base64Str.split(',')
              const header = parts[0]
              const data = parts[1].replace(/\s/g, '') // 清理数据部分
              const cleanedBase64Str = header + ',' + data // 重新拼接

              uploadAndSaveAvatar(cleanedBase64Str)
            }
            reader.readAsDataURL(file)
          })
        })
      }
    })
  }

  // 上传并保存头像
  async function uploadAndSaveAvatar(file) {
    try {
      // 显示上传中提示
      uni.showLoading({
        title: '上传中...'
      })

      const res = await uploadInfoBase({
        data: file
      })

      if (res.code === 200 && res.result) {
        // 上传成功，保存服务器返回的URL
        formData.value.avatar = res.result.id
        formData.value.avatar_url = res.result.url

        uni.hideLoading()
        uni.showToast({
          title: '上传成功',
          icon: 'success'
        })
      } else {
        console.error('上传失败，返回数据:', res)
        throw new Error(res.message || '上传失败')
      }
    } catch (error) {
      console.error('上传头像失败', error)
      uni.hideLoading()
      uni.showToast({
        title: error.message || '上传失败',
        icon: 'none'
      })
    }
  }

  // 头像加载错误处理
  const onAvatarError = e => {
    console.error('头像加载失败:', e)
    console.error('头像URL:', formData.value.avatar_url)
    uni.showToast({
      title: '头像加载失败',
      icon: 'none'
    })
  }

  // 保存用户信息
  const saveUserInfo = async () => {
    // 验证表单 - 姓氏和名字至少填写一个
    if (!formData.value.last_name.trim() && !formData.value.first_name.trim()) {
      uni.showToast({
        title: t('settings.name_required'),
        icon: 'none'
      })
      return
    }

    // 验证出生日期
    if (formData.value.date_of_birth) {
      const dateObj = new Date(formData.value.date_of_birth)
      if (dateObj.toString() === 'Invalid Date') {
        uni.showToast({
          title: t('settings.invalid_date'),
          icon: 'none'
        })
        return
      }

      // 验证不能是未来日期
      const today = new Date()
      if (dateObj > today) {
        uni.showToast({
          title: locale.value === 'zh' ? '出生日期不能是未来日期' : 'Birth date cannot be in the future',
          icon: 'none'
        })
        return
      }
    }

    try {
      saving.value = true

      // 准备API请求数据，添加user_id，移除只读字段
      // 将姓氏和名字合并为完整姓名
      const fullName = `${formData.value.last_name.trim()} ${formData.value.first_name.trim()}`.trim()

      const apiData = {
        name: fullName,
        first_name: formData.value.first_name,
        last_name: formData.value.last_name,
        date_of_birth: formData.value.date_of_birth,
        gender: formData.value.gender,
        mobile: formData.value.mobile,
        avatar: formData.value.avatar,
        avatar_url: formData.value.avatar_url,
        user_id: userInfo.value.id || userInfo.value.user_id
      }
      // console.log('API请求数据:', apiData)

      // 调用API更新用户信息
      const response = await updateUserInfo(apiData)
      // console.log('API响应:', response)

      if (response.code === 200 || response.success) {
        // API调用成功，更新本地store
        await userStore.updateUserInfo(formData.value)

        uni.showToast({
          title: t('settings.update_success'),
          icon: 'none'
        })
      } else {
        throw new Error(response.message || '更新失败')
      }
    } catch (error) {
      console.error('保存用户信息失败:', error)
      uni.showToast({
        title: error.message || t('settings.update_failed'),
        icon: 'none'
      })
    } finally {
      saving.value = false
    }
  }

  // 页面显示时初始化数据
  onShow(() => {
    // console.log('设置页面显示，初始化表单数据')
    initFormData()
  })

  // 页面加载时设置标题
  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('settings.title')
    })
  })
</script>

<style lang="scss" scoped>
  .settings-container {
    height: 100vh;
    background-color: #f5f5f5;
    padding: 20rpx;
  }

  .form-section {
    background-color: #fff;
    border-radius: 16rpx;
    margin-bottom: 20rpx;
    overflow: hidden;
  }

  .form-title {
    padding: 30rpx;
    border-bottom: 1rpx solid #f0f0f0;

    .title-text {
      font-size: 32rpx;
      font-weight: 600;
      color: #333;
    }
  }

  .form-content {
    padding: 0 30rpx;
  }

  .form-item {
    display: flex;
    align-items: center;
    padding: 30rpx 0;
    border-bottom: 1rpx solid #f8f8f8;

    &:last-child {
      border-bottom: none;
    }

    &.avatar-item {
      align-items: flex-start;
    }

    .label {
      width: 160rpx;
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

      &::placeholder {
        color: #999;
      }
    }

    .readonly-field {
      flex: 1;
      height: 60rpx;
      line-height: 60rpx;
      font-size: 28rpx;
      color: #333;
      background-color: transparent;
    }

    .date-picker,
    .picker-field {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 60rpx;
      padding: 0 20rpx;
      background-color: #f8f9fa;
      border-radius: 8rpx;
      border: 1rpx solid #e9ecef;

      .date-text,
      .picker-text {
        font-size: 28rpx;
        color: #333;
      }

      .calendar-icon,
      .arrow-icon {
        font-size: 24rpx;
        color: #666;
      }
    }
  }

  .form-actions {
    padding: 40rpx 30rpx;
    border-top: 1rpx solid #f0f0f0;

    .save-btn {
      width: 100%;
      height: 80rpx;
      background-color: #1296db;
      color: white;
      border: none;
      border-radius: 12rpx;
      font-size: 32rpx;
      font-weight: 600;

      &:disabled {
        background-color: #ccc;
      }

      &:active {
        background-color: #0f7bb8;
      }
    }
  }

  .other-settings {
    background-color: #fff;
    border-radius: 16rpx;
    overflow: hidden;
  }

  .setting-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 30rpx;
    border-bottom: 1rpx solid #f8f8f8;
    cursor: pointer;

    &:last-child {
      border-bottom: none;
    }

    &:active {
      background-color: #f8f8f8;
    }

    .setting-label {
      font-size: 28rpx;
      color: #333;
      font-weight: 500;
    }

    .setting-value {
      display: flex;
      align-items: center;
      gap: 10rpx;

      .value-text {
        font-size: 28rpx;
        color: #666;
      }

      .arrow-icon {
        font-size: 24rpx;
        color: #999;
      }
    }
  }

  .avatar-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: flex-start;

    .avatar-upload-btn {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 120rpx;
      height: 120rpx;
      border: 2rpx dashed #d1d5db;
      border-radius: 60rpx;
      background: #f8f9fa;
      transition: all 0.3s ease;
      overflow: hidden;
      cursor: pointer;

      &:active {
        background: #e9ecef;
        border-color: #1296db;
        transform: scale(0.95);
      }

      .avatar-image {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border-radius: 60rpx;
      }

      .default-avatar {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border-radius: 60rpx;
      }
    }
  }
</style>
