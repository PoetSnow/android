<template>
  <view class="container">
    <!-- 多张照片列表 -->
    <view v-if="isMulti" class="photo-list">
      <view v-for="(item, index) in photoPaths" :key="index" class="photo-item">
        <text class="photo-label">{{ item.label }}</text>
        <image class="photo-thumb" :src="item.path" mode="aspectFill"></image>
      </view>
    </view>

    <!-- 单张照片大图 -->
    <view v-else-if="photoPaths.length === 1" class="single-photo">
      <image class="preview-image" :src="photoPaths[0].path" mode="aspectFit"></image>
    </view>

    <!-- 操作按钮 -->
    <view class="controls-wrapper">
      <button class="control-btn" :disabled="isLoading" @click="retakePhoto">{{ t('zhen.restart') }}</button>
      <button class="control-btn primary" :loading="isLoading" :disabled="isLoading" @click="confirmUpload">
        {{ t('zhen.confirm') }}
      </button>
    </view>
  </view>
</template>

<script setup>
  import { ref, computed } from 'vue'
  import { onLoad, onUnload } from '@dcloudio/uni-app'
  import { useUserStore } from '@/store/user.js'
  import { useConfigStore } from '@/store/config.js'
  import { useI18n } from 'vue-i18n'
  import { createAcupoint, checkStatus, createTonguet, createFaceDiagnosis } from '@/api/acupoint.js'
  import { uploadInquiry } from '@/api/common.js'

  const { t } = useI18n()
  const userStore = useUserStore()
  const configStore = useConfigStore()
  const userInfo = computed(() => userStore.userInfo)

  const isLoading = ref(false)
  const isMulti = ref(false)
  const isPolling = ref(false)

  const photoPaths = ref([])
  const acupoint_id = ref('')
  const appoint_no = ref('')
  const cameraSource = ref('tongue')

  // 轮询相关
  const pollTimer = ref(null)
  const pollCount = ref(0)
  const pollingRetryCount = ref(0)
  const maxPollCount = 10
  const interval = 3000

  onLoad(options => {
    console.log('收到参数:', options)
    cameraSource.value = options.cameraSource || 'tongue'
    if (options.acupoint_id) acupoint_id.value = options.acupoint_id

    // 设置页面标题
    setPageTitle()

    try {
      if (options.paths) {
        const paths = JSON.parse(decodeURIComponent(options.paths))
        isMulti.value = true
        photoPaths.value = paths.map(p => ({ label: p.label, path: p.path }))
      } else if (options.path) {
        isMulti.value = false
        photoPaths.value = [{ path: decodeURIComponent(options.path) }]
      } else {
        throw new Error('图片路径丢失')
      }
    } catch (e) {
      uni.showToast({ title: e.message || '图片路径错误', icon: 'error' })
      setTimeout(() => uni.navigateBack(), 1500)
    }
  })

  function retakePhoto() {
    uni.navigateBack()
  }

  // 设置页面标题
  function setPageTitle() {
    let title = t('zhen.preview.title') // 默认标题
    
    switch (cameraSource.value) {
      case 'tongue':
        title = t('zhen.preview.tongue_title')
        break
      case 'face':
        title = t('zhen.preview.face_title')
        break
      case 'acupoint':
        title = t('zhen.preview.acupoint_title')
        break
    }
    
    uni.setNavigationBarTitle({ title })
  }

  async function confirmUpload() {
    if (isLoading.value || !photoPaths.value.length) return

    isLoading.value = true
    uni.showLoading({ title: t('zhen.uploading'), mask: true })

    try {
      const photosToUpload = photoPaths.value.filter(p => p.path)
      if (photosToUpload.length === 0) {
        throw new Error(t('zhen.photo_upload_fail'))
      }

      // 使用新的批量上传接口
      uni.showLoading({
        title: t('zhen.uploading'),
        mask: true
      })

      // 准备文件路径数组
      const filePaths = photosToUpload.map(photo => photo.path)

      // 调用批量上传接口
      let uploadResult
      try {
        uploadResult = await uploadInquiry(filePaths)
      } catch (error) {
        console.error('批量上传失败:', error)
        throw new Error(error.message || t('zhen.photo_upload_fail'))
      }

      uni.hideLoading()

      // 检查上传结果
      if (!uploadResult.result || !uploadResult.result.task_id || uploadResult.result.task_id.length === 0) {
        throw new Error(t('zhen.photo_upload_fail'))
      }

      // 获取 task_ids 和 URLs
      const taskIds = uploadResult.result.task_id || []
      const photoUrls = uploadResult.result.url || []

      if (photoUrls.length === 0) {
        throw new Error(t('zhen.photo_upload_fail'))
      }

      uni.showLoading({ title: t('zhen.analyzing_smart'), mask: true })

      let params = {}
      if (cameraSource.value === 'tongue') {
        params = {
          tongueFrontImg: photoUrls[0],
          tongueBottomImg: photoUrls[1],
          user_id: userInfo.value.id,
          task_ids: taskIds
        }
        await handleTongue(params)
      }

      if (cameraSource.value === 'face') {
        params = {
          faceImgPath: photoUrls[0],
          faceLeftImgPath: photoUrls[1],
          faceRightImgPath: photoUrls[2],
          user_id: userInfo.value.id,
          task_ids: taskIds
        }
        await handleFace(params)
      }

      if (cameraSource.value === 'acupoint') {
        params = {
          acupoint_id: acupoint_id.value,
          pic_url: photoUrls[0],
          user_id: userInfo.value.id,
          task_ids: taskIds
        }
        await handleAcupoint(params)
      }
    } catch (err) {
      console.error('上传失败:', err)
      uni.showToast({ title: err.message || t('zhen.photo_upload_fail'), icon: 'error' })
      isLoading.value = false
      uni.hideLoading()
    } finally {
      // if (cameraSource.value !== 'acupoint') {
      //   isLoading.value = false
      //   uni.hideLoading()
      // }
    }
  }

  // 舌诊处理
  async function handleTongue(params) {
    isPolling.value = true

    try {
      const createRes = await createTonguet(params)
      appoint_no.value = createRes.result?.appoint_no || ''

      if (createRes.code === 200 && createRes.result) {
        if (createRes.result.subject?.length) {
          const questionnaireData = {
            tongue_id: createRes.result.tongue_id,
            id: createRes.result.id,
            questions: createRes.result.subject
          }
          uni.hideLoading()
          uni.redirectTo({
            url: `/pages/zhen/questionnaire?tongue_id=${createRes.result.tongue_id}&appoint_no=${
              appoint_no.value
            }&questionnaire=${encodeURIComponent(JSON.stringify(questionnaireData))}&cameraSource=tongue`
          })
        }
      } else {
        isLoading.value = false
        isPolling.value = false
        uni.hideLoading()
        
        // 显示弹窗提醒，等待用户点击确认后返回拍照页面
        const errorMsg = createRes.message || t('zhen.create_task_fail')
        uni.showModal({
          title: '提示',
          content: errorMsg,
          showCancel: false,
          confirmText: '确定',
          success: () => {
            // 用户点击确定后调用 retakePhoto 返回拍照页面
            // 弹窗会自动关闭
            retakePhoto()
          }
        })
      }
    } catch (err) {
      // 捕获接口调用异常
      console.error('舌诊接口调用失败:', err)
      isLoading.value = false
      isPolling.value = false
      uni.hideLoading()
      
      uni.showModal({
        title: '提示',
        content: err?.message || '请求失败，请重试',
        showCancel: false,
        confirmText: '确定',
        success: () => {
          retakePhoto()
        }
      })
    }
  }

  // 面诊处理
  async function handleFace(params) {
    isPolling.value = true

    try {
      const res = await createFaceDiagnosis(params)
      console.log('面诊处理', res)
      appoint_no.value = res.result?.appoint_no || ''

      if (res.code === 200 && res.result) {
        if (res.result.subject?.length) {
          const questionnaireData = {
            face_id: res.result.faceId,
            id: res.result.id,
            questions: res.result.subject
          }
          uni.hideLoading()
          isLoading.value = false
          uni.redirectTo({
            url: `/pages/zhen/questionnaire?face_id=${res.result.faceId}&appoint_no=${
              appoint_no.value
            }&questionnaire=${encodeURIComponent(JSON.stringify(questionnaireData))}&cameraSource=face`
          })
        }
      } else {
        isLoading.value = false
        isPolling.value = false
        uni.hideLoading()
        
        // 显示弹窗提醒，等待用户点击确认后返回拍照页面
        const errorMsg = res.message || t('zhen.create_task_fail')
        uni.showModal({
          title: '提示',
          content: errorMsg,
          showCancel: false,
          confirmText: '确定',
          success: () => {
            // 用户点击确定后调用 retakePhoto 返回拍照页面
            // 弹窗会自动关闭
            retakePhoto()
          }
        })
      }
    } catch (err) {
      // 捕获接口调用异常
      console.error('面诊接口调用失败:', err)
      isLoading.value = false
      isPolling.value = false
      uni.hideLoading()
      
      uni.showModal({
        title: '提示',
        content: err?.message || '请求失败，请重试',
        showCancel: false,
        confirmText: '确定',
        success: () => {
          retakePhoto()
        }
      })
    }
  }

  // 穴位处理
  async function handleAcupoint(params) {
    isPolling.value = true

    try {
      const res = await createAcupoint(params)
      if (res.result?.appoint_no) {
        appoint_no.value = res.result.appoint_no
        checkStatusfn()
      } else {
        isLoading.value = false
        isPolling.value = false
        uni.hideLoading()
        
        // 显示弹窗提醒，等待用户点击确认后返回拍照页面
        const errorMsg = res.message || '任务处理异常，请重试'
        uni.showModal({
          title: '提示',
          content: errorMsg,
          showCancel: false,
          confirmText: '确定',
          success: () => {
            // 用户点击确定后调用 retakePhoto 返回拍照页面
            // 弹窗会自动关闭
            retakePhoto()
          }
        })
      }
    } catch (err) {
      // 捕获接口调用异常
      console.error('穴位识别接口调用失败:', err)
      uni.showToast({ 
        title: err?.message || '请求失败，请重试', 
        icon: 'none',
        duration: 3000
      })
      isLoading.value = false
      isPolling.value = false
      uni.hideLoading()
    }
  }

  // 轮询
  async function checkStatusfn() {
    if (pollingRetryCount.value === 0) pollCount.value = 0
    if (pollTimer.value) clearTimeout(pollTimer.value)

    const loop = async () => {
      try {
        const res = await checkStatus(appoint_no.value)
        const status = res.result?.status

        if (status === '000') {
          clearTimer()
          uni.hideLoading()
          uni.redirectTo({ url: `/pages/record/detail/index?id=${appoint_no.value}&source=acupoint` })
          return
        }

        if (status === '101') {
          uni.showToast({ title: res.result.msg, icon: 'none' })
          clearTimer()
          return
        }

        pollCount.value++
        if (pollCount.value >= maxPollCount) {
          handlePollTimeout()
          return
        }
        pollTimer.value = setTimeout(loop, interval)
      } catch (err) {
        console.error(t('api_error'), err)
        clearTimer()
      }
    }

    isLoading.value = true
    loop()
  }

  function clearTimer() {
    if (pollTimer.value) {
      clearTimeout(pollTimer.value)
      pollTimer.value = null
    }
    pollingRetryCount.value = 0
    isLoading.value = false
  }

  function handlePollTimeout() {
    clearTimer()
    isPolling.value = false
    uni.hideLoading()
    isLoading.value = false
    if (pollingRetryCount.value >= 1) {
      uni.showModal({
        title: t('common.confirm'),
        content: t('zhen.analysis_still_in_progress'),
        showCancel: false,
        confirmText: t('zhen.back_to_home'),
        success: res => {
          isLoading.value = false
          uni.hideLoading()
          if (res.confirm) uni.reLaunch({ url: '/pages/index/index' })
        },
        fail: () => uni.reLaunch({ url: '/pages/index/index' })
      })
    } else {
      uni.showModal({
        title: t('common.confirm'),
        content: t('zhen.analysis_timeout'),
        confirmText: t('zhen.continue_waiting'),
        cancelText: t('zhen.check_later'),
        success: res => {
          if (res.confirm) {
            pollingRetryCount.value++
            pollCount.value = 0
            isLoading.value = true
            isPolling.value = true
            uni.showLoading({ mask: true })
            pollTimer.value = setTimeout(checkStatusfn, interval)
          } else {
            uni.reLaunch({ url: '/pages/index/index' })
          }
        },
        fail: () => uni.reLaunch({ url: '/pages/index/index' })
      })
    }
  }

  onUnload(() => {
    clearTimer()
    console.log('页面卸载，清除轮询定时器')
  })
</script>

<style lang="scss" scoped>
  .container {
    display: flex;
    flex-direction: column;
    height: 100vh;
    background-color: #f5f5f5;
  }

  .photo-list {
    flex: 1;
    padding: 20rpx;
  }
  .single-photo {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20rpx;
    background-color: #000;
  }

  .preview-image {
    /*
    核心修改：
    让图片填满容器的宽度或高度，具体取决于哪边更短。
    配合 mode="aspectFill"，多余的部分会被裁剪。
  */
    width: 100%;
    height: 100%;
  }

  .photo-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background-color: #fff;
    border-radius: 16rpx;
    padding: 20rpx;
    margin-bottom: 20rpx;
    overflow: hidden; /* 防止子元素撑出 */
  }

  .photo-label {
    font-size: 28rpx;
    color: #333;
    flex: 1; /* 文字占据剩余空间 */
    white-space: nowrap; /* 不换行 */
    overflow: hidden; /* 超出隐藏 */
    text-overflow: ellipsis; /* 超出显示省略号 */
  }

  .photo-thumb {
    flex-shrink: 0; /* 图片不被压缩 */
    width: 220rpx;
    height: 220rpx;
    border-radius: 8rpx;
    background-color: #000;
  }

  .controls-wrapper {
    width: 100%;
    display: flex;
    justify-content: space-between;
    gap: 30rpx;
    padding: 40rpx;
    box-sizing: border-box;
    background-color: #f5f5f5;
  }

  .control-btn {
    flex: 1;
    height: 90rpx;
    line-height: 90rpx;
    font-size: 32rpx;
    border-radius: 45rpx;
    background-color: #ffffff;
    color: #333333;

    &.primary {
      background-color: #007aff;
      color: #ffffff;
    }
  }
</style>
