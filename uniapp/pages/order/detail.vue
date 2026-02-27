<template>
  <view class="order-detail-container">
    <!-- 基本信息 -->
    <view class="detail-content">
      <view class="section-title">{{ t('order_detail.orderDetail') }}</view>
      <view class="info-section">
        <view class="info-item">
          <text class="label">{{ t('order_detail.orderNumber') }}：</text>
          <text class="value">{{ orderInfo.outpatient_no || '' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.createData') }}：</text>
          <text class="value">{{ formatDate(orderInfo.create_datetime) }}</text>
        </view>
      </view>
    </view>

    <!-- 医生信息 -->
    <view class="detail-content">
      <view class="section-title">{{ t('order_detail.doctorName') }}</view>
      <view class="info-section">
        <view class="info-item">
          <text class="label">{{ t('order_detail.doctorName') }}：</text>
          <text class="value">{{ orderInfo.doctor_info?.name || orderInfo.doctor_info?.username || '' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.doctorEmail') }}：</text>
          <text class="value">{{ orderInfo.doctor_info?.email || '' }}</text>
        </view>
      </view>
    </view>

    <!-- 患者信息 -->
    <view class="detail-content">
      <view class="section-title">{{ t('order_detail.patientName') }}</view>
      <view class="info-section">
        <view class="info-item">
          <text class="label">{{ t('order_detail.userName') }}：</text>
          <text class="value">{{ orderInfo.patient_info?.username || '' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.patientName') }}：</text>
          <text class="value">{{ orderInfo.patient_info?.name || '' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.email') }}：</text>
          <text class="value">{{ orderInfo.patient_info?.email || '' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.patientBirthday') }}：</text>
          <text class="value">{{ formatDate(orderInfo.patient_info?.date_of_birth) || '' }}</text>
        </view>
      </view>
    </view>

    <!-- 产品信息 -->
    <view class="detail-content">
      <view class="section-title">{{ t('order_detail.productName') }}</view>
      <view class="products-section">
        <view v-for="(product, index) in orderInfo.good_info" :key="product.id || index" class="product-item">
          <view class="product-header">
            <text class="product-title">{{ product.name || 'N/A' }}</text>
            <text class="product-index">#{{ index + 1 }}</text>
          </view>

          <view class="product-details">
            <view class="info-section">
              <view class="info-item">
                <text class="label">{{ t('order_detail.productDescription') }}：</text>
                <text class="value">{{ product.describe || 'N/A' }}</text>
              </view>
              <view class="info-item">
                <text class="label">{{ t('order_detail.productDuration') }}：</text>
                <text class="value">{{ product.duration || '0' }} {{ t('order_detail.minutes') }}</text>
              </view>
              <view class="info-item">
                <text class="label">{{ t('order_detail.productPrice') }}：</text>
                <text class="value amount">$ {{ product.price || '0.00' }}</text>
              </view>
              <view class="info-item" v-if="product.show_img">
                <text class="label">{{ t('order_detail.productImage') }}：</text>
                <view class="value">
                  <image :src="product.show_img" class="product-image" mode="aspectFit" />
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 诊断信息 -->
    <view class="detail-content">
      <view class="section-title">{{ t('order_detail.diagnosis') }}</view>
      <view class="info-section">
        <view class="info-item">
          <text class="label">{{ t('order_detail.mainComplaint') }}：</text>
          <text class="value">{{ orderInfo.main_complaint || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.inspect') }}：</text>
          <text class="value">{{ orderInfo.inspect || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.symptom') }}：</text>
          <text class="value">{{ orderInfo.symptom || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.part') }}：</text>
          <text class="value">{{ orderInfo.part || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.method') }}：</text>
          <text class="value">{{ orderInfo.method || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.result') }}：</text>
          <text class="value">{{ orderInfo.result || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.describe') }}：</text>
          <text class="value">{{ orderInfo.describe || 'N/A' }}</text>
        </view>
      </view>
    </view>

    <!-- 治疗计划 -->
    <view class="detail-content">
      <view class="section-title">{{ t('order_detail.plan') }}</view>
      <view class="info-section">
        <view class="info-item">
          <text class="label">{{ t('order_detail.objective') }}：</text>
          <text class="value">{{ orderInfo.objective || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.painMode') }}：</text>
          <text class="value">{{ orderInfo.pain_mode || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.painValue') }}：</text>
          <text class="value">{{ orderInfo.pain_value || 'N/A' }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.sleepDifficulty') }}：</text>
          <text class="value">{{
            orderInfo.type === true ? t('order_detail.yes') : orderInfo.type === false ? t('order_detail.no') : 'N/A'
          }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.planDay') }}：</text>
          <text class="value">{{ orderInfo.plan_day || '0' }} {{ t('order_detail.days') }}</text>
        </view>
        <view class="info-item">
          <text class="label">{{ t('order_detail.planTimes') }}：</text>
          <text class="value">{{ orderInfo.plan_ce || '0' }} {{ t('order_detail.times') }}</text>
        </view>
      </view>
    </view>

    <!-- 附件 -->
    <view class="detail-content" v-if="orderInfo.attachments && orderInfo.attachments.length > 0">
      <view class="section-title">{{ t('order_detail.attachments') }}</view>
      <view class="info-section">
        <view class="info-item" v-for="(attachment, index) in orderInfo.attachments" :key="attachment.id">
          <text class="label">{{ t('order_detail.attachments') }} {{ index + 1 }}：</text>
          <view class="value">
            <view class="file-item" @click="handleAttachmentClick(attachment, index)">
              <view class="file-header">
                <text class="file-name">{{ attachment.name || attachment.save_name }}</text>
                <text class="file-action">{{ getFileActionText(attachment) }}</text>
              </view>
              <view class="file-info">
                <text class="file-size">{{ formatFileSize(attachment.size) }}</text>
                <text class="file-type">{{ getFileType(attachment.save_name || attachment.name) }}</text>
              </view>
            </view>
            <image
              v-if="isImageFile(attachment.save_name || attachment.name)"
              :src="attachment.url"
              class="attachment-image"
              mode="aspectFit"
              @click.stop="previewImage(attachment.url, index)"
              @error="handleImageError"
              lazy-load />
          </view>
        </view>
      </view>
    </view>

    <!-- 签名 -->
    <view class="detail-content" v-if="orderInfo.signature">
      <view class="section-title">{{ t('order_detail.signature') }}</view>
      <view class="info-section">
        <view class="info-item">
          <text class="label">{{ t('order_detail.signature') }}：</text>
          <view class="value">
            <image :src="orderInfo.signature" class="signature-image" mode="aspectFit" />
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref } from 'vue'
  import { onLoad } from '@dcloudio/uni-app'
  import { formatDate } from '@/utils/date.js'
  import { getOrderDetail } from '@/api/order.js'
  import { useI18n } from 'vue-i18n'
  const orderInfo = ref({})
  const outpatient_no = ref('')
  const { t } = useI18n()
  // 设置标题
  const setTitle = () => {
    if (typeof uni !== 'undefined') {
      uni.setNavigationBarTitle({
        title: t('order_detail.orderDetail')
      })
    }
  }

  // 加载订单详情
  const loadOrderDetail = async () => {
    const response = await getOrderDetail(outpatient_no.value)
    if (response.message === 'success') {
      orderInfo.value = response.result
    }
  }

  const formatFileSize = bytes => {
    if (!bytes) return '0 B'
    const k = 1024
    const sizes = ['B', 'KB', 'MB', 'GB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
  }

  const isImageFile = fileName => {
    if (!fileName) return false
    const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp']
    const extension = fileName.toLowerCase().substring(fileName.lastIndexOf('.'))
    return imageExtensions.includes(extension)
  }

  // 获取文件类型
  const getFileType = fileName => {
    if (!fileName) return 'Unknown'
    const ext = fileName.toLowerCase().substring(fileName.lastIndexOf('.'))
    const typeMap = {
      '.pdf': 'PDF',
      '.doc': 'Word',
      '.docx': 'Word',
      '.xls': 'Excel',
      '.xlsx': 'Excel',
      '.ppt': 'PowerPoint',
      '.pptx': 'PowerPoint',
      '.txt': 'Text',
      '.zip': 'ZIP',
      '.rar': 'RAR',
      '.jpg': 'Image',
      '.jpeg': 'Image',
      '.png': 'Image',
      '.gif': 'Image'
    }
    return typeMap[ext] || 'File'
  }

  // 获取文件操作文本
  const getFileActionText = attachment => {
    const fileName = attachment.save_name || attachment.name || ''
    if (isImageFile(fileName)) {
      return t('order_detail.preview') || '预览'
    } else if (fileName.toLowerCase().endsWith('.pdf')) {
      return t('order_detail.open') || '打开'
    } else {
      return t('order_detail.download') || '下载'
    }
  }

  // 处理附件点击
  const handleAttachmentClick = async (attachment, index) => {
    const fileName = attachment.save_name || attachment.name || ''
    const fileUrl = attachment.url

    if (!fileUrl) {
      uni.showToast({
        title: t('order_detail.file_url_error') || '文件地址错误',
        icon: 'none'
      })
      return
    }

    // 图片文件：预览
    if (isImageFile(fileName)) {
      previewImage(fileUrl, index)
      return
    }

    // PDF 文件：尝试打开
    if (fileName.toLowerCase().endsWith('.pdf')) {
      await openFile(fileUrl, fileName)
      return
    }

    // 其他文件：下载
    await downloadFile(fileUrl, fileName)
  }

  // 预览图片
  const previewImage = (url, index) => {
    if (!url) {
      uni.showToast({
        title: t('order_detail.file_url_error') || '图片地址错误',
        icon: 'none'
      })
      return
    }

    // 获取所有图片附件
    const imageUrls = orderInfo.value.attachments
      .filter(att => {
        const fileName = att.save_name || att.name || ''
        return isImageFile(fileName) && att.url
      })
      .map(att => {
        // 确保 URL 是完整的
        let imgUrl = att.url
        // 如果是相对路径，尝试转换为完整URL（根据实际情况调整）
        if (imgUrl && !imgUrl.startsWith('http://') && !imgUrl.startsWith('https://') && !imgUrl.startsWith('file://')) {
          // 如果后端返回的是相对路径，可能需要拼接基础URL
          // 这里先保持原样，如果还是有问题，可能需要根据实际情况处理
        }
        return imgUrl
      })
      .filter(url => url) // 过滤掉空值
    
    if (imageUrls.length === 0) {
      uni.showToast({
        title: t('order_detail.no_image') || '没有可预览的图片',
        icon: 'none'
      })
      return
    }
    
    const currentIndex = imageUrls.findIndex(imgUrl => imgUrl === url)
    
    // 如果找不到当前URL，使用传入的index，如果index也无效，使用0
    const finalIndex = currentIndex >= 0 ? currentIndex : (index >= 0 && index < imageUrls.length ? index : 0)
    
    uni.previewImage({
      urls: imageUrls,
      current: finalIndex,
      fail: (err) => {
        console.error('预览图片失败:', err)
        uni.showToast({
          title: t('order_detail.preview_failed') || '预览失败',
          icon: 'none'
        })
      }
    })
  }

  // 打开文件（PDF等）
  const openFile = async (url, fileName) => {
    try {
      uni.showLoading({ title: t('order_detail.opening') || '正在打开...', mask: true })
      
      // App 端：对于远程 URL，先下载再打开
      if (url.startsWith('http://') || url.startsWith('https://')) {
        // 下载远程文件
        uni.downloadFile({
          url: url,
          success: (res) => {
            if (res.statusCode === 200) {
              // 使用 uni.openDocument 打开下载的文件
              uni.openDocument({
                filePath: res.tempFilePath,
                fileType: 'pdf',
                success: () => {
                  uni.hideLoading()
                },
                fail: (err) => {
                  uni.hideLoading()
                  console.error('打开文件失败:', err)
                  uni.showToast({
                    title: t('order_detail.open_failed') || '打开失败',
                    icon: 'none'
                  })
                }
              })
            } else {
              uni.hideLoading()
              uni.showToast({
                title: t('order_detail.download_failed') || '下载失败',
                icon: 'none'
              })
            }
          },
          fail: (err) => {
            uni.hideLoading()
            console.error('下载文件失败:', err)
            // 如果下载失败，尝试使用 plus.runtime.openURL 直接打开
            plus.runtime.openURL(url, (error) => {
              console.error('直接打开URL失败:', error)
              uni.showToast({
                title: t('order_detail.open_failed') || '打开失败',
                icon: 'none'
              })
            })
          }
        })
      } else {
        // 本地文件路径，直接打开
        uni.openDocument({
          filePath: url,
          fileType: 'pdf',
          success: () => {
            uni.hideLoading()
          },
          fail: (e) => {
            uni.hideLoading()
            console.error('打开文件失败:', e)
            uni.showToast({
              title: t('order_detail.open_failed') || '打开失败',
              icon: 'none'
            })
          }
        })
      }
    } catch (error) {
      uni.hideLoading()
      console.error('打开文件失败:', error)
      uni.showToast({
        title: t('order_detail.open_failed') || '打开失败',
        icon: 'none'
      })
    }
  }

  // 下载文件
  const downloadFile = async (url, fileName) => {
    try {
      uni.showLoading({ title: t('order_detail.downloading') || '正在下载...', mask: true })
      
      const downloadResult = await new Promise((resolve, reject) => {
        uni.downloadFile({
          url: url,
          success: resolve,
          fail: reject
        })
      })

      if (downloadResult.statusCode === 200) {
        // App 端保存文件
        const filePath = downloadResult.tempFilePath
        plus.gallery.save(filePath, {
          success: () => {
            uni.hideLoading()
            uni.showToast({
              title: t('order_detail.download_success') || '下载成功',
              icon: 'success'
            })
          },
          fail: (err) => {
            uni.hideLoading()
            console.error('保存文件失败:', err)
            // 尝试使用文件管理器保存
            plus.io.resolveLocalFileSystemURL(filePath, (entry) => {
              uni.showToast({
                title: t('order_detail.file_saved') || '文件已保存',
                icon: 'success'
              })
            }, (err) => {
              uni.showToast({
                title: t('order_detail.download_failed') || '下载失败',
                icon: 'none'
              })
            })
          }
        })
      } else {
        uni.hideLoading()
        uni.showToast({
          title: t('order_detail.download_failed') || '下载失败',
          icon: 'none'
        })
      }
    } catch (error) {
      uni.hideLoading()
      console.error('下载文件失败:', error)
      uni.showToast({
        title: t('order_detail.download_failed') || '下载失败',
        icon: 'none'
      })
    }
  }

  // 处理图片加载错误
  const handleImageError = (e) => {
    console.error('图片加载失败:', e)
    // 可以在这里设置默认图片或显示错误提示
  }

  // 生命周期
  onLoad(options => {
    setTitle()
    outpatient_no.value = options.outpatient_no
    loadOrderDetail()
  })
</script>

<style scoped>
  /* 样式保持不变 */
</style>

<style scoped>
  .order-detail-container {
    min-height: 100vh;
    background-color: #f5f5f5;
    padding: 20rpx;
  }

  .detail-content {
    background-color: #fff;
    border-radius: 12rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
  }

  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #1976d2;
    margin-bottom: 20rpx;
    padding-bottom: 10rpx;
    border-bottom: 2rpx solid #e3eaf7;
  }

  .info-section {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
  }

  .info-item {
    display: flex;
    align-items: flex-start;
    padding: 15rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
  }

  .info-item:last-child {
    border-bottom: none;
  }

  .label {
    font-size: 28rpx;
    color: #666;
    min-width: 180rpx;
    flex-shrink: 0;
  }

  .value {
    font-size: 28rpx;
    color: #333;
    flex: 1;
    word-break: break-all;
  }

  .amount {
    color: #ff6b35;
    font-weight: bold;
  }

  .product-image {
    width: 200rpx;
    height: 150rpx;
    border-radius: 8rpx;
    margin-top: 10rpx;
  }

  .attachment-image {
    width: 300rpx;
    height: 200rpx;
    border-radius: 8rpx;
    margin-top: 10rpx;
  }

  .signature-image {
    width: 400rpx;
    height: 120rpx;
    border-radius: 8rpx;
    margin-top: 10rpx;
  }

  .file-item {
    cursor: pointer;
    padding: 15rpx;
    border-radius: 8rpx;
    background-color: #f8f9fa;
    transition: background-color 0.3s;
  }

  .file-item:active {
    background-color: #e9ecef;
  }

  .file-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 10rpx;
  }

  .file-name {
    font-weight: bold;
    color: #1976d2;
    flex: 1;
    word-break: break-all;
  }

  .file-action {
    font-size: 24rpx;
    color: #1976d2;
    padding: 4rpx 12rpx;
    background-color: #e3f2fd;
    border-radius: 4rpx;
    margin-left: 10rpx;
    flex-shrink: 0;
  }

  .file-info {
    display: flex;
    align-items: center;
    gap: 10rpx;
    margin-bottom: 10rpx;
  }

  .file-size {
    font-size: 24rpx;
    color: #888;
    background-color: #f5f5f5;
    padding: 4rpx 8rpx;
    border-radius: 4rpx;
  }

  .file-type {
    font-size: 24rpx;
    color: #666;
    background-color: #fff;
    padding: 4rpx 8rpx;
    border-radius: 4rpx;
    border: 1rpx solid #e0e0e0;
  }
</style>
