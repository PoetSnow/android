<template>
  <view class="invoice-detail-container">
    <view v-if="loading" class="loading-state">
      <text class="loading-text">{{ t('common.loading') }}</text>
    </view>

    <view v-else-if="invoiceDetail" class="detail-content">
      <!-- 开票基本信息 -->
      <view class="info-card">
        <view class="card-title">{{ t('invoice.detail.title') }}</view>
        
        <view class="info-row">
          <text class="label">{{ t('invoice.detail.invoice_number') }}：</text>
          <text class="value">{{ invoiceDetail.bill_code || '-' }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('invoice.detail.invoice_date') }}：</text>
          <text class="value">{{ formatDate(invoiceDetail.create_datetime) }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('invoice.detail.status') }}：</text>
          <view class="status-badge" :class="getStatusClass(invoiceDetail.status)">
            {{ getStatusText(invoiceDetail.status) }}
          </view>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('invoice.detail.invoice_amount') }}：</text>
          <text class="value amount">${{ invoiceDetail.total_amount || '0.00' }}</text>
        </view>
      </view>

      <!-- 患者信息 -->
      <view class="info-card">
        <view class="card-title">{{ t('invoice.detail.patient_info') }}</view>
        
        <view class="info-row">
          <text class="label">{{ t('invoice.detail.patient_name') }}：</text>
          <text class="value">{{ getPatientName(invoiceDetail.patient_info) }}</text>
        </view>
      </view>

      <!-- 医生信息 -->
      <view class="info-card" v-if="invoiceDetail.doctor_info">
        <view class="card-title">{{ t('invoice.detail.doctor_info') }}</view>
        
        <view class="info-row">
          <text class="label">{{ t('invoice.detail.doctor_name') }}：</text>
          <text class="value">{{ getDoctorName(invoiceDetail.doctor_info) }}</text>
        </view>
      </view>

      <!-- 商品信息 -->
      <view class="info-card" v-if="invoiceDetail.goods_info && invoiceDetail.goods_info.length > 0">
        <view class="card-title">{{ t('invoice.detail.goods_list') }}</view>
        
        <view 
          v-for="(item, index) in invoiceDetail.goods_info" 
          :key="index" 
          class="goods-item">
          <view class="goods-header">
            <text class="goods-name">{{ item.good_info?.zh_name || item.good_info?.en_name || '-' }}</text>
            <text class="goods-amount">${{ item.good_info?.price || '0.00' }}</text>
          </view>
          <view class="goods-details">
            <text class="goods-count">{{ t('invoice.detail.quantity') }}：{{ item.good_num || 1 }}</text>
          </view>
        </view>
      </view>

      <!-- 药品信息 -->
      <view class="info-card" v-if="invoiceDetail.drugs_info && invoiceDetail.drugs_info.length > 0">
        <view class="card-title">{{ t('invoice.detail.drugs_list') }}</view>
        
        <view 
          v-for="(item, index) in invoiceDetail.drugs_info" 
          :key="index" 
          class="drugs-item">
          <view class="drugs-header">
            <text class="drugs-name">{{ getDrugName(item.drug_info) }}</text>
            <text class="drugs-amount">${{ item.drug_info?.drugs_price || '0.00' }}/{{ getDrugUnit(item.drug_info) }}</text>
          </view>
          <view class="drugs-details">
            <text class="drugs-quantity">{{ t('invoice.detail.quantity') }}：{{ getDrugQuantity(item.drug_quantity) }} {{ getDrugUnit(item.drug_info) }}</text>
            <text class="drugs-method">{{ t('invoice.detail.decoction_method') }}：{{ item.decoction_method?.[0] || '-' }}</text>
          </view>
        </view>
      </view>

      <!-- 总金额 -->
      <view class="info-card">
        <view class="total-row">
          <text class="total-label">{{ t('invoice.detail.total_amount') }}：</text>
          <text class="total-value">${{ invoiceDetail.total_amount || '0.00' }}</text>
        </view>
      </view>

      <!-- 备注 -->
      <view class="info-card" v-if="invoiceDetail.remarks">
        <view class="card-title">{{ t('invoice.detail.remarks') }}</view>
        <view class="remarks-content">{{ invoiceDetail.remarks }}</view>
      </view>
    </view>

    <view v-else class="empty-state">
      <text class="empty-text">{{ t('common.no_more_data') }}</text>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { getInvoiceDetail } from '@/api/medical.js'

  const { t, locale } = useI18n()

  const invoiceDetail = ref(null)
  const loading = ref(true)
  const invoiceId = ref('')


  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('invoice.detail.title')
    })
    
    // 获取路由参数（兼容多种方式）
    try {
      const pages = getCurrentPages()
      if (pages && pages.length > 0) {
        const currentPage = pages[pages.length - 1]
        // 尝试多种方式获取参数
        if (currentPage.options && currentPage.options.id) {
          invoiceId.value = currentPage.options.id
        } else if (currentPage.$page && currentPage.$page.options && currentPage.$page.options.id) {
          invoiceId.value = currentPage.$page.options.id
        }
      }
      
      console.log('获取到的 invoiceId:', invoiceId.value)
      
      if (invoiceId.value) {
        loadData()
      } else {
        console.error('未获取到开票记录ID')
        uni.showToast({
          title: '参数错误',
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('获取路由参数失败:', error)
      uni.showToast({
        title: '页面加载失败',
        icon: 'none'
      })
    }
  })

  // 加载详情数据
  const loadData = async () => {
    loading.value = true

    try {
      const res = await getInvoiceDetail(invoiceId.value)
      
      if (res.code === 0 || res.code === 200) {
        invoiceDetail.value = res.result || res.data
      } else {
        uni.showToast({
          title: res.message || t('common.request_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载开票详情失败:', error)
      uni.showToast({
        title: t('common.request_failed'),
        icon: 'none'
      })
    } finally {
      loading.value = false
    }
  }

  // 格式化日期
  const formatDate = (dateStr) => {
    if (!dateStr) return '-'
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hour = String(date.getHours()).padStart(2, '0')
    const minute = String(date.getMinutes()).padStart(2, '0')
    return `${year}-${month}-${day} ${hour}:${minute}`
  }

  // 获取患者姓名
  const getPatientName = (patientInfo) => {
    if (!patientInfo) return '-'
    const { first_name, last_name } = patientInfo
    if (first_name && last_name) {
      return `${last_name} ${first_name}`
    } else if (first_name) {
      return first_name
    } else if (last_name) {
      return last_name
    }
    return '-'
  }

  // 获取医生姓名
  const getDoctorName = (doctorInfo) => {
    if (!doctorInfo) return '-'
    // 优先使用 name 字段，如果没有则使用 first_name + last_name
    if (doctorInfo.name) {
      return doctorInfo.name
    }
    const { first_name, last_name } = doctorInfo
    if (first_name && last_name) {
      return `${last_name} ${first_name}`
    } else if (first_name) {
      return first_name
    } else if (last_name) {
      return last_name
    }
    return '-'
  }

  // 计算药品数量（求和）
  const getDrugQuantity = (drugQuantity) => {
    if (!drugQuantity || !Array.isArray(drugQuantity)) return 0
    return drugQuantity.reduce((sum, quantity) => sum + (parseFloat(quantity) || 0), 0)
  }

  // 根据语言获取药品名称
  const getDrugName = (drugInfo) => {
    if (!drugInfo) return '-'
    if (locale.value === 'en') {
      return drugInfo.drugs_name_en || drugInfo.drugs_alias_en || drugInfo.drugs_name || drugInfo.drugs_alias || '-'
    } else {
      return drugInfo.drugs_name || drugInfo.drugs_alias || drugInfo.drugs_name_en || drugInfo.drugs_alias_en || '-'
    }
  }

  // 根据语言获取药品单位
  const getDrugUnit = (drugInfo) => {
    if (!drugInfo) return 'g'
    if (locale.value === 'en') {
      return drugInfo.drugs_unit_en || drugInfo.drugs_unit || 'g'
    } else {
      return drugInfo.drugs_unit || drugInfo.drugs_unit_en || 'g'
    }
  }

  // 获取状态文本
  const getStatusText = (status) => {
    switch (status) {
      case 10: // 待审核
        return t('invoice.list.status_pending')
      case 20: // 申请通过
        return t('invoice.list.status_processing')
      case 30: // 已开票
        return t('invoice.list.status_invoiced')
      case 40: // 申请拒绝
        return t('invoice.list.status_failed')
      default:
        return '-'
    }
  }

  // 获取状态样式类
  const getStatusClass = (status) => {
    switch (status) {
      case 10: // 待审核
        return 'pending'
      case 20: // 申请通过
        return 'approved'
      case 30: // 已开票
        return 'invoiced'
      case 40: // 申请拒绝
        return 'rejected'
      default:
        return ''
    }
  }

  // 跳转到诊断详情
  const goToDiagnosisDetail = (diagnosisId) => {
    uni.navigateTo({
      url: `/pages/record/diagnosis/detail?id=${diagnosisId}`
    })
  }
</script>

<style scoped lang="scss">
.invoice-detail-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 100rpx 0;

  .loading-text {
    font-size: 28rpx;
    color: #999;
  }
}

.detail-content {
  .info-card {
    background: #fff;
    border-radius: 12rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);

    .card-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 24rpx;
      padding-bottom: 16rpx;
      border-bottom: 2rpx solid #f0f0f0;
    }

    .info-row {
      display: flex;
      align-items: center;
      margin-bottom: 20rpx;
      font-size: 28rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .label {
        color: #999;
        min-width: 180rpx;
      }

      .value {
        flex: 1;
        color: #333;

        &.amount {
          color: #ff6b35;
          font-weight: bold;
          font-size: 32rpx;
        }
      }

      .status-badge {
        padding: 8rpx 16rpx;
        border-radius: 20rpx;
        font-size: 22rpx;

        &.pending {
          background: #fff3e0;
          color: #ff9800;
        }

        &.approved {
          background: #e3f2fd;
          color: #1976d2;
        }

        &.invoiced {
          background: #e8f5e9;
          color: #4caf50;
        }

        &.rejected {
          background: #ffebee;
          color: #f44336;
        }
      }
    }

    .goods-item,
    .drugs-item {
      padding: 20rpx;
      background: #f8f8f8;
      border-radius: 8rpx;
      margin-bottom: 16rpx;

      &:last-child {
        margin-bottom: 0;
      }

      &:active {
        opacity: 0.8;
      }

      .goods-header,
      .drugs-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12rpx;

        .goods-name,
        .drugs-name {
          font-size: 28rpx;
          font-weight: bold;
          color: #333;
        }

        .goods-amount,
        .drugs-amount {
          font-size: 28rpx;
          color: #ff6b35;
          font-weight: bold;
        }
      }

      .goods-details,
      .drugs-details {
        display: flex;
        flex-direction: column;
        gap: 8rpx;

        .goods-count,
        .drugs-quantity,
        .drugs-method {
          font-size: 24rpx;
          color: #666;
        }
      }
    }

    .empty-diagnosis {
      text-align: center;
      padding: 40rpx 0;
      color: #999;
      font-size: 26rpx;
    }

    .total-row {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .total-label {
        font-size: 32rpx;
        font-weight: bold;
        color: #333;
      }

      .total-value {
        font-size: 40rpx;
        font-weight: bold;
        color: #ff6b35;
      }
    }

    .remarks-content {
      font-size: 28rpx;
      color: #666;
      line-height: 1.8;
      padding: 20rpx;
      background: #f8f8f8;
      border-radius: 8rpx;
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;

  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}
</style>

