<template>
  <view class="container">
    <view class="form-container">
      <!-- 页面标题 -->
      <view class="form-title">
        <text class="title-text">{{ t('settings.doctor_details') }}</text>
      </view>

      <!-- 表单内容 -->
      <view class="form-content">
        <!-- 行医注册编码 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.doctor_license_code') }}</view>
          <input
            v-model="formData.doctor_license_code"
            class="form-input"
            :placeholder="t('settings.doctor_license_code')"
            type="text" />
        </view>

        <!-- 医生类型 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.doctor_type') }}</view>
          <view class="form-select" @tap="showDoctorTypePicker = true">
            <text class="select-text" :class="{ placeholder: !selectedDoctorType.label }">
              {{ selectedDoctorType.label || t('settings.select_doctor_type') }}
            </text>
            <text class="select-arrow">></text>
          </view>
        </view>

        <!-- 诊所名称 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.clinic_name') }}</view>
          <input
            v-model="formData.clinic_name"
            class="form-input"
            :placeholder="t('settings.clinic_name')"
            type="text" />
        </view>

        <!-- 诊所ABN -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.clinic_abn') }}</view>
          <input v-model="formData.clinic_abn" class="form-input" :placeholder="t('settings.clinic_abn')" type="text" />
        </view>

        <!-- 诊所电话 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.clinic_mobile') }}</view>
          <input
            v-model="formData.clinic_mobile"
            class="form-input"
            :placeholder="t('settings.clinic_mobile')"
            type="tel" />
        </view>

        <!-- 诊所地址 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.clinic_address') }}</view>
          <textarea
            v-model="formData.clinic_address"
            class="form-textarea"
            :placeholder="t('settings.clinic_address')"
            maxlength="200"></textarea>
        </view>

        <!-- 诊所Logo -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.clinic_logo') }}</view>
          <view class="logo-upload-container">
            <view v-if="formData.clinic_logo_url" class="logo-preview">
              <image :src="formData.clinic_logo_url" class="logo-image" @error="onImageError"></image>
              <view class="logo-actions">
                <view class="logo-action-btn" @tap="removeLogo">删除</view>
              </view>
            </view>
            <view v-else class="logo-upload-btn" @tap="uploadLogo">
              <text class="upload-text">+ {{ t('settings.upload_clinic_logo') }}</text>
            </view>
          </view>
        </view>

        <!-- 医生简介 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.doctor_introduction') }}</view>
          <textarea
            v-model="formData.doctor_introduction"
            class="form-textarea"
            :placeholder="t('settings.doctor_introduction')"
            maxlength="500"></textarea>
        </view>

        <!-- 医生详情 -->
        <view class="form-item">
          <view class="form-label">{{ t('settings.doctor_details_text') }}</view>
          <textarea
            v-model="formData.doctor_details"
            class="form-textarea"
            :placeholder="t('settings.doctor_details_text')"
            maxlength="2000"></textarea>
        </view>
      </view>

      <!-- 保存按钮 -->
      <view class="save-btn-container">
        <button class="save-btn" @tap="saveDoctorDetailsHandler" :disabled="saving">
          {{ saving ? t('common.saving') : t('settings.save_doctor_details') }}
        </button>
      </view>
    </view>

    <!-- 医生类型选择器 -->
    <u-action-sheet
      v-model="showDoctorTypePicker"
      :list="doctorTypeActions"
      :tips="{ text: t('settings.doctor_type') }"
      @click="onDoctorTypeSelect"
      @close="showDoctorTypePicker = false"></u-action-sheet>
  </view>
</template>

<script setup>
  import { ref, reactive, onMounted } from 'vue'
  import { onLoad } from '@dcloudio/uni-app'
  import { useI18n } from 'vue-i18n'
  import { getDoctorTypeList, saveDoctorDetails, getDoctorDetail } from '@/api/user'
  import { uploadInfoBase } from '@/api/order'

  const { t, locale } = useI18n()

  // 表单数据
  const formData = reactive({
    doctor_introduction: '',
    doctor_details: '',
    doctor_license_code: '',
    doctor_type: '',
    clinic_name: '',
    clinic_abn: '',
    clinic_mobile: '',
    clinic_address: '',
    clinic_logo: '', // 存储文件ID
    clinic_logo_url: '' // 存储文件URL用于显示
  })

  // 当前医生ID
  const currentDoctorId = ref('')

  // 医生类型相关
  const showDoctorTypePicker = ref(false)
  const doctorTypes = ref([])
  const doctorTypeActions = ref([])
  const selectedDoctorType = reactive({ id: '', label: '' })

  // 状态
  const saving = ref(false)

  // 辅助函数：检查值是否有效（不为null、undefined或空字符串）
  const isValidValue = value => {
    return value !== null && value !== undefined && value !== ''
  }

  // 加载医生类型列表
  const loadDoctorTypes = async () => {
    try {
      const res = await getDoctorTypeList()

      if (res.code === 200 && res.result && Array.isArray(res.result)) {
        const activeTypes = res.result.filter(item => item.status === true)
        doctorTypes.value = activeTypes

        // 构建选择器数据 - 根据语言环境选择显示内容
        doctorTypeActions.value = activeTypes.map(item => ({
          text: item.label,
          id: item.id
        }))

        // 加载完医生类型后，如果有已保存的医生类型，则设置显示
        if (formData.doctor_type) {
          setSelectedDoctorType(formData.doctor_type)
        }
      }
    } catch (error) {
      console.error('加载医生类型失败', error)
      uni.showToast({
        title: '加载医生类型失败',
        icon: 'none'
      })
    }
  }

  // 加载医生详情
  const loadDoctorDetails = async () => {
    if (!currentDoctorId.value) {
      console.error('医生ID为空')
      return
    }

    try {
      const res = await getDoctorDetail(currentDoctorId.value)

      if (res.code === 200 && res.result) {
        const data = res.result

        // 填充表单数据
        formData.doctor_introduction = data.doctor_introduction || ''
        formData.doctor_details = data.doctor_details || ''
        formData.doctor_license_code = data.doctor_license_code || ''
        formData.doctor_type = data.doctor_type || ''
        formData.clinic_name = data.clinic_name || ''
        formData.clinic_abn = data.clinic_abn || ''
        formData.clinic_mobile = data.clinic_mobile || ''
        formData.clinic_address = data.clinic_address || ''
        // 只有当clinic_logo有效时才设置，避免覆盖现有值
        if (isValidValue(data.clinic_logo)) {
          formData.clinic_logo = data.clinic_logo
        }
        if (isValidValue(data.clinic_logo_url)) {
          formData.clinic_logo_url = data.clinic_logo_url
        }

        // 设置选中的医生类型 - 确保医生类型列表已加载
        if (data.doctor_type && doctorTypes.value.length > 0) {
          setSelectedDoctorType(data.doctor_type)
        } else if (data.doctor_type) {
          // 如果医生类型列表还没加载完成，等待一下再设置
          setTimeout(() => {
            if (doctorTypes.value.length > 0) {
              setSelectedDoctorType(data.doctor_type)
            }
          }, 500)
        }
      } else {
        console.error('API返回错误:', res)
        uni.showToast({
          title: '加载医生详情失败',
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载医生详情失败', error)
      uni.showToast({
        title: '加载医生详情失败',
        icon: 'none'
      })
    }
  }

  // 选择医生类型
  const onDoctorTypeSelect = index => {
    const selectedAction = doctorTypeActions.value[index]
    const selectedType = doctorTypes.value.find(type => type.id === selectedAction.id)

    if (selectedType) {
      selectedDoctorType.id = selectedType.id
      // 根据语言环境设置显示标签
      selectedDoctorType.label = selectedType.label
      formData.doctor_type = selectedType.id
    }

    showDoctorTypePicker.value = false
  }

  // 设置选中的医生类型
  const setSelectedDoctorType = doctorTypeId => {
    // 检查医生类型ID是否有效
    if (doctorTypeId === null || doctorTypeId === undefined || doctorTypeId === '' || doctorTypes.value.length === 0) {
      return
    }

    // 确保类型匹配 - doctorTypeId可能是字符串，需要转换为数字
    const numericDoctorTypeId = Number(doctorTypeId)

    // 检查转换后的数字是否有效
    if (isNaN(numericDoctorTypeId)) {
      return
    }

    // 尝试多种匹配方式
    let selectedType = doctorTypes.value.find(type => type.id === numericDoctorTypeId)

    // 如果直接匹配失败，尝试字符串匹配
    if (!selectedType) {
      selectedType = doctorTypes.value.find(type => String(type.id) === String(doctorTypeId))
    }

    // 如果还是没找到，尝试严格相等匹配
    if (!selectedType) {
      selectedType = doctorTypes.value.find(type => type.id == doctorTypeId)
    }

    if (selectedType) {
      selectedDoctorType.id = selectedType.id
      selectedDoctorType.label = selectedType.label
    } else {
    }
  }

  // 重新设置医生类型显示
  const resetDoctorTypeDisplay = () => {
    if (formData.doctor_type && doctorTypes.value.length > 0) {
      setSelectedDoctorType(formData.doctor_type)
    }
  }

  // 上传诊所Logo
  const uploadLogo = () => {
    uni.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album'],

      success(res) {
        const file = res.tempFiles[0]
        // 将图片转换为base64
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

              uploadAndSaveLogo(cleanedBase64Str)
            }
            reader.readAsDataURL(file)
          })
        })
      }
    })
  }

  // 上传并保存Logo
  async function uploadAndSaveLogo(file) {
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
        formData.clinic_logo = res.result.id
        formData.clinic_logo_url = res.result.url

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
      console.error('上传Logo失败', error)
      uni.hideLoading()
      uni.showToast({
        title: error.message || '上传失败',
        icon: 'none'
      })
    }
  }

  // 删除诊所Logo
  const removeLogo = () => {
    formData.clinic_logo = ''
    formData.clinic_logo_url = ''
  }

  // 图片加载错误处理
  const onImageError = e => {
    console.error('图片加载失败:', e)
    console.error('图片URL:', formData.clinic_logo_url)
    uni.showToast({
      title: '图片加载失败',
      icon: 'none'
    })
  }

  // 保存医生详情
  const saveDoctorDetailsHandler = async () => {
    // 验证必填字段
    if (!formData.doctor_introduction || !formData.doctor_details || !formData.doctor_type || !formData.clinic_name) {
      uni.showToast({
        title: t('settings.please_fill_required_fields'),
        icon: 'none'
      })
      return
    }

    try {
      saving.value = true

      // 准备提交数据，包含医生ID
      const submitData = {
        id: currentDoctorId.value,
        ...formData
      }

      // 如果clinic_logo为空字符串，从提交数据中移除该字段，避免覆盖服务器上的现有值
      if (submitData.clinic_logo === '') {
        delete submitData.clinic_logo
      }
      if (submitData.clinic_logo_url === '') {
        delete submitData.clinic_logo_url
      }

      const res = await saveDoctorDetails(submitData)

      if (res.code === 200) {
        uni.showToast({
          title: t('settings.doctor_details_saved'),
          icon: 'success'
        })

        // 返回上一页
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } else {
        uni.showToast({
          title: res.message || t('settings.doctor_details_save_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('保存医生详情失败', error)
      uni.showToast({
        title: t('settings.doctor_details_save_failed'),
        icon: 'none'
      })
    } finally {
      saving.value = false
    }
  }

  onLoad(async options => {
    uni.setNavigationBarTitle({
      title: t('settings.doctor_details')
    })

    // 从URL参数中获取医生ID
    if (options && options.id) {
      currentDoctorId.value = options.id
    } else {
      // 如果没有URL参数，尝试从用户信息中获取
      const userData = uni.getStorageSync('user')

      if (userData && userData.userInfo && userData.userInfo.id) {
        currentDoctorId.value = userData.userInfo.id
      } else {
        console.error('无法获取医生ID，用户数据结构:', userData)
        uni.showToast({
          title: '无法获取医生信息',
          icon: 'none'
        })
        return
      }
    }

    try {
      // 先加载医生类型列表
      await loadDoctorTypes()

      // 然后加载医生详情
      if (currentDoctorId.value) {
        await loadDoctorDetails()

        // 如果医生详情加载完成后，医生类型还没有正确设置，再次尝试设置
        if (formData.doctor_type && !selectedDoctorType.id && doctorTypes.value.length > 0) {
          setSelectedDoctorType(formData.doctor_type)
        }
      } else {
        console.error('医生ID为空，无法加载医生详情')
      }
    } catch (error) {
      console.error('页面初始化失败:', error)
      uni.showToast({
        title: '页面初始化失败',
        icon: 'none'
      })
    }
  })
</script>

<style lang="scss" scoped>
  .container {
    padding: 20rpx;
    background: #f5f5f5;
    min-height: 100vh;
  }

  .form-container {
    background: #fff;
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

  .form-item {
    display: flex;
    flex-direction: column;
    padding: 30rpx;
    border-bottom: 1rpx solid #f8f8f8;

    &:last-child {
      border-bottom: none;
    }

    .form-label {
      font-size: 28rpx;
      color: #333;
      font-weight: 600;
      margin-bottom: 16rpx;
    }

    .form-input {
      width: 95%;
      height: 60rpx;
      padding: 0 20rpx;
      border: 1rpx solid #e9ecef;
      border-radius: 12rpx;
      font-size: 28rpx;
      color: #333;
      background: #f8f9fa;
      outline: none;
      transition: all 0.3s ease;
      box-shadow: 0 1rpx 3rpx rgba(0, 0, 0, 0.05);

      &:focus {
        border-color: #00adef;
        background: #fff;
        box-shadow: 0 2rpx 8rpx rgba(0, 173, 239, 0.15);
        transform: translateY(-1rpx);
      }

      &::placeholder {
        color: #999;
      }
    }

    .form-textarea {
      width: 95%;
      padding: 20rpx;
      border: 1rpx solid #e9ecef;
      border-radius: 12rpx;
      font-size: 28rpx;
      color: #333;
      background: #f8f9fa;
      min-height: 120rpx;
      resize: none;
      outline: none;
      transition: all 0.3s ease;
      box-shadow: 0 1rpx 3rpx rgba(0, 0, 0, 0.05);

      &:focus {
        border-color: #00adef;
        background: #fff;
        box-shadow: 0 2rpx 8rpx rgba(0, 173, 239, 0.15);
        transform: translateY(-1rpx);
      }

      &::placeholder {
        color: #999;
      }
    }

    .form-select {
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 60rpx;
      padding: 0 20rpx;
      border: 1rpx solid #e9ecef;
      border-radius: 12rpx;
      background: #f8f9fa;
      transition: all 0.3s ease;
      box-shadow: 0 1rpx 3rpx rgba(0, 0, 0, 0.05);

      &:active {
        background: #f0f0f0;
        transform: translateY(1rpx);
        box-shadow: 0 1rpx 2rpx rgba(0, 0, 0, 0.1);
      }

      .select-text {
        font-size: 28rpx;
        color: #333;

        &.placeholder {
          color: #999;
        }
      }

      .select-arrow {
        font-size: 24rpx;
        color: #666;
        transition: transform 0.3s ease;
      }

      &:active .select-arrow {
        transform: rotate(90deg);
      }
    }
  }

  .logo-upload-container {
    display: flex;
    flex-direction: column;
    align-items: flex-start;

    .logo-preview {
      position: relative;
      width: 200rpx;
      height: 200rpx;
      border: 1rpx solid #e9ecef;
      border-radius: 12rpx;
      overflow: hidden;
      box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);

      .logo-image {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      .logo-actions {
        position: absolute;
        top: 8rpx;
        right: 8rpx;
        background: rgba(255, 0, 0, 0.8);
        border-radius: 6rpx;

        .logo-action-btn {
          padding: 8rpx 12rpx;
          font-size: 22rpx;
          color: #fff;
          font-weight: 500;
        }
      }
    }

    .logo-upload-btn {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 200rpx;
      height: 200rpx;
      border: 2rpx dashed #d1d5db;
      border-radius: 12rpx;
      background: #f8f9fa;
      transition: all 0.3s ease;

      &:active {
        background: #e9ecef;
        border-color: #00adef;
      }

      .upload-text {
        font-size: 24rpx;
        color: #6b7280;
        text-align: center;
        font-weight: 500;
      }
    }
  }

  .save-btn-container {
    padding: 40rpx 30rpx;
    border-top: 1rpx solid #f0f0f0;

    .save-btn {
      width: 100%;
      height: 80rpx;
      background: linear-gradient(135deg, #00adef 0%, #0099d4 100%);
      color: #fff;
      border: none;
      border-radius: 12rpx;
      font-size: 32rpx;
      font-weight: 600;
      box-shadow: 0 4rpx 12rpx rgba(0, 173, 239, 0.3);
      transition: all 0.3s ease;

      &:disabled {
        background: #ccc;
        box-shadow: none;
      }

      &:active {
        transform: translateY(2rpx);
        box-shadow: 0 2rpx 8rpx rgba(0, 173, 239, 0.4);
      }
    }
  }
</style>
