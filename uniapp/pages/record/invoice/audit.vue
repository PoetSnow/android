<template>
  <view class="audit-container">
    <!-- Tab切换区域 -->
    <view class="tab-section">
      <view class="tab-container">
        <view class="tab-item" :class="{ active: activeTab === 'pending' }" @click="switchTab('pending')">
          <text class="tab-text">{{ t('invoice.audit.pending') }}</text>
        </view>
        <view class="tab-item" :class="{ active: activeTab === 'approved' }" @click="switchTab('approved')">
          <text class="tab-text">{{ t('invoice.audit.approved') }}</text>
        </view>
      </view>
    </view>

    <!-- 搜索条件区域 -->
    <view class="search-section">
      <view class="search-form">
        <!-- 时间范围选择 -->
        <view class="form-item">
          <view class="date-range">
            <picker mode="date" :value="searchForm.start" @change="onStartChange">
              <view class="date-picker">
                <text>{{ searchForm.start || t('invoice.audit.start_date') }}</text>
              </view>
            </picker>
            <text class="separator">{{ t('invoice.audit.to') }}</text>
            <picker mode="date" :value="searchForm.end" @change="onEndChange">
              <view class="date-picker">
                <text>{{ searchForm.end || t('invoice.audit.end_date') }}</text>
              </view>
            </picker>
          </view>
        </view>

        <!-- 搜索按钮 -->
        <view class="search-buttons">
          <button class="search-btn" @click="handleSearch">{{ t('invoice.audit.search') }}</button>
          <button class="reset-btn" @click="handleReset">{{ t('invoice.audit.reset') }}</button>
        </view>
      </view>
    </view>

    <!-- 列表区域 -->
    <view class="list-section">
      <!-- 发票列表 -->
      <view class="invoice-list">
        <view
          v-for="(item, index) in invoiceList"
          :key="item.id || index"
          class="invoice-item"
          @click="handleItemClick(item)">
          <view class="invoice-content">
            <!-- 发票基本信息 -->
            <view class="invoice-header">
              <view class="invoice-info">
                <text class="invoice-number">{{ item.bill_code || '-' }}</text>
                <view class="status-badge" :class="getStatusClass(item.status)">
                  {{ getStatusText(item.status) }}
                </view>
              </view>
              <text class="invoice-amount">${{ item.total_amount || '0.00' }}</text>
            </view>

            <!-- 患者信息 -->
            <view class="patient-info">
              <text class="patient-name">{{ t('invoice.audit.patient_name') }}：{{ getPatientName(item.patient_info) }}</text>
            </view>

            <!-- 医生信息 -->
            <view class="doctor-info" v-if="item.doctor_info">
              <text class="doctor-name">{{ t('invoice.audit.doctor_name') }}：{{ getDoctorName(item.doctor_info) }}</text>
            </view>

            <!-- 开票信息 -->
            <view class="invoice-details">
              <text class="create-time">{{ t('invoice.audit.create_time') }}：{{ formatDate(item.create_datetime) }}</text>
              <text class="diagnosis-count">{{ t('invoice.audit.diagnosis_count') }}：{{ item.outpatient_ids?.length || 0 }}</text>
            </view>

            <!-- 操作按钮 -->
            <view class="action-buttons" v-if="activeTab === 'pending'">
              <button class="approve-btn" @click.stop="handleApprove(item)">{{ t('invoice.audit.approve') }}</button>
              <button class="reject-btn" @click.stop="handleReject(item)">{{ t('invoice.audit.reject') }}</button>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="invoiceList.length === 0 && !loading" class="empty-state">
        <text class="empty-text">{{ t('invoice.audit.no_data') }}</text>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <text class="loading-text">{{ t('invoice.audit.loading') }}</text>
      </view>
    </view>

    <!-- 加载更多提示 -->
    <view v-if="invoiceList.length > 0" class="load-more-section">
      <view v-if="loading" class="loading-more">
        <text class="loading-text">{{ t('common.loading') }}</text>
      </view>
      <view v-else-if="hasMore" class="load-more-tip">
        <text class="tip-text">{{ t('invoice.audit.load_more') }}</text>
      </view>
      <view v-else class="no-more">
        <text class="no-more-text">{{ t('invoice.audit.no_more_data') }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { getInvoiceList, approveInvoice, rejectInvoice } from '@/api/medical.js'
  import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'

  const { t } = useI18n()

  // Tab状态
  const activeTab = ref('pending')

  // 搜索表单
  const searchForm = ref({
    start: '',
    end: ''
  })

  // 列表数据
  const invoiceList = ref([])
  const loading = ref(false)

  // 分页参数
  const page = ref(1)
  const pageSize = ref(10)
  const hasMore = ref(true)

  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('invoice.audit.title')
    })
    loadData()
  })

  // Tab切换
  function switchTab(tab) {
    activeTab.value = tab
    resetList()
    loadData()
  }

  // 加载数据
  async function loadData() {
    if (loading.value) return
    loading.value = true

    try {
      const params = {
        page: page.value,
        pageSize: pageSize.value,
        ...searchForm.value
      }

      // 根据tab设置status参数
      if (activeTab.value === 'pending') {
        params.status = 10 // 待审核
      } else if (activeTab.value === 'approved') {
        params.status = '30,40' // 审核通过(已开票)和申请拒绝
      }

      const res = await getInvoiceList(params)
      
      if (res.code === 200 || res.success) {
        const newList = res.result?.items || res.data?.items || []
        
        if (page.value === 1) {
          invoiceList.value = newList
        } else {
          invoiceList.value = [...invoiceList.value, ...newList]
        }
        
        hasMore.value = newList.length === pageSize.value
      } else {
        uni.showToast({
          title: res.message || t('invoice.audit.load_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载发票列表失败:', error)
      uni.showToast({
        title: t('invoice.audit.load_failed'),
        icon: 'none'
      })
    } finally {
      loading.value = false
      uni.stopPullDownRefresh()
    }
  }

  // 搜索
  function handleSearch() {
    page.value = 1
    hasMore.value = true
    loadData()
  }

  // 重置
  function handleReset() {
    searchForm.value = { start: '', end: '' }
    page.value = 1
    hasMore.value = true
    loadData()
  }

  // 重置列表
  function resetList() {
    page.value = 1
    hasMore.value = true
    invoiceList.value = []
  }

  // 加载更多
  async function loadMore() {
    if (loading.value || !hasMore.value) return
    page.value++
    await loadData()
  }

  // 刷新列表
  function refreshList() {
    resetList()
    loadData()
  }

  // 日期选择
  function onStartChange(e) {
    searchForm.value.start = e.detail.value
  }

  function onEndChange(e) {
    searchForm.value.end = e.detail.value
  }

  // 格式化日期
  function formatDate(dateStr) {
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
  function getPatientName(patientInfo) {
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
  function getDoctorName(doctorInfo) {
    if (!doctorInfo) return '-'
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

  // 获取状态文本
  function getStatusText(status) {
    switch (status) {
      case 10: // 待审核
        return t('invoice.list.status_pending')
      case 20: // 申请通过
        return t('invoice.list.status_approved')
      case 30: // 已开票
        return t('invoice.list.status_invoiced')
      case 40: // 申请拒绝
        return t('invoice.list.status_rejected')
      default:
        return '-'
    }
  }

  // 获取状态样式类
  function getStatusClass(status) {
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

  // 处理列表项点击
  function handleItemClick(item) {
    uni.navigateTo({
      url: `/pages/record/invoice/detail?id=${item.id}`
    })
  }

  // 审核通过
  async function handleApprove(item) {
    try {
      uni.showModal({
        title: t('invoice.audit.approve_confirm'),
        content: t('invoice.audit.approve_confirm_content'),
        success: async (res) => {
          if (res.confirm) {
            uni.showLoading({
              title: t('invoice.audit.approving'),
              mask: true
            })

            const response = await approveInvoice(item.id)
            
            if (response.code === 200 || response.success) {
              uni.showToast({
                title: t('invoice.audit.approve_success'),
                icon: 'success'
              })
              
              // 刷新页面数据
              refreshList()
            } else {
              uni.showToast({
                title: response.message || t('invoice.audit.approve_failed'),
                icon: 'none'
              })
            }
          }
        }
      })
    } catch (error) {
      console.error('审核通过失败:', error)
      uni.showToast({
        title: t('invoice.audit.approve_failed'),
        icon: 'none'
      })
    } finally {
      uni.hideLoading()
    }
  }

  // 审核拒绝
  async function handleReject(item) {
    try {
      uni.showModal({
        title: t('invoice.audit.reject_confirm'),
        content: t('invoice.audit.reject_confirm_content'),
        success: async (res) => {
          if (res.confirm) {
            uni.showLoading({
              title: t('invoice.audit.rejecting'),
              mask: true
            })

            const response = await rejectInvoice(item.id)
            
            if (response.code === 200 || response.success) {
              uni.showToast({
                title: t('invoice.audit.reject_success'),
                icon: 'success'
              })
              
              // 刷新页面数据
              refreshList()
            } else {
              uni.showToast({
                title: response.message || t('invoice.audit.reject_failed'),
                icon: 'none'
              })
            }
          }
        }
      })
    } catch (error) {
      console.error('审核拒绝失败:', error)
      uni.showToast({
        title: t('invoice.audit.reject_failed'),
        icon: 'none'
      })
    } finally {
      uni.hideLoading()
    }
  }

  // 下拉刷新
  onPullDownRefresh(() => {
    refreshList()
  })

  // 上拉加载更多
  onReachBottom(() => {
    if (hasMore.value && !loading.value) {
      loadMore()
    }
  })
</script>

<style scoped>
  .audit-container {
    min-height: 100vh;
    background-color: #f5f5f5;
  }

  /* Tab切换样式 */
  .tab-section {
    background-color: #fff;
    padding: 0 20rpx;
    margin: 20rpx 20rpx 0 20rpx;
    border-radius: 12rpx 12rpx 0 0;
  }

  .tab-container {
    display: flex;
    border-bottom: 1rpx solid #eee;
  }

  .tab-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 30rpx 20rpx;
    position: relative;
    cursor: pointer;
    transition: all 0.3s ease;
  }

  .tab-item.active {
    color: #007aff;
  }

  .tab-item.active::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 60rpx;
    height: 4rpx;
    background-color: #007aff;
    border-radius: 2rpx;
  }

  .tab-text {
    font-size: 28rpx;
    font-weight: 500;
    color: inherit;
  }

  /* 搜索区域样式 */
  .search-section {
    background-color: #fff;
    padding: 30rpx 20rpx;
    margin: 0 20rpx 20rpx 20rpx;
    border-radius: 0 0 12rpx 12rpx;
  }

  .search-form {
    display: flex;
    flex-direction: column;
    gap: 25rpx;
  }

  .form-item {
    display: flex;
    align-items: center;
    width: 100%;
  }

  .date-range {
    display: flex;
    align-items: center;
    gap: 20rpx;
    width: 100%;
    box-sizing: border-box;
  }

  .date-range picker {
    flex: 1;
    width: 100%;
  }

  .date-picker {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 18rpx 15rpx;
    background-color: #f8f8f8;
    border-radius: 8rpx;
    flex: 1;
    font-size: 28rpx;
    color: #666;
    text-align: center;
    min-height: 60rpx;
    box-sizing: border-box;
  }

  .separator {
    font-size: 28rpx;
    color: #999;
    padding: 0 10rpx;
    flex-shrink: 0;
  }

  .search-buttons {
    display: flex;
    gap: 20rpx;
    margin-top: 15rpx;
    width: 100%;
    box-sizing: border-box;
  }

  .search-btn,
  .reset-btn {
    flex: 1;
    padding: 12rpx;
    border-radius: 8rpx;
    font-size: 28rpx;
    border: none;
    height: 60rpx;
    line-height: 36rpx;
  }

  .search-btn {
    background-color: #007aff;
    color: #fff;
  }

  .reset-btn {
    background-color: #f0f0f0;
    color: #666;
  }

  /* 列表区域样式 */
  .list-section {
    margin: 20rpx;
  }

  .invoice-list {
    background-color: #fff;
    border-radius: 12rpx;
  }

  .invoice-item {
    padding: 30rpx;
    border-bottom: 1rpx solid #eee;
    cursor: pointer;
  }

  .invoice-item:last-child {
    border-bottom: none;
  }

  .invoice-item:active {
    background-color: #f8f8f8;
  }

  .invoice-content {
    display: flex;
    flex-direction: column;
    gap: 15rpx;
  }

  .invoice-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .invoice-info {
    display: flex;
    align-items: center;
    gap: 20rpx;
  }

  .invoice-number {
    font-size: 28rpx;
    color: #333;
    font-weight: bold;
  }

  .status-badge {
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
    font-size: 22rpx;
  }

  .status-badge.pending {
    background: #fff3e0;
    color: #ff9800;
  }

  .status-badge.approved {
    background: #e3f2fd;
    color: #1976d2;
  }

  .status-badge.invoiced {
    background: #e8f5e9;
    color: #4caf50;
  }

  .status-badge.rejected {
    background: #ffebee;
    color: #f44336;
  }

  .invoice-amount {
    font-size: 32rpx;
    color: #ff6b35;
    font-weight: bold;
  }

  .patient-info,
  .doctor-info {
    display: flex;
    align-items: center;
  }

  .patient-name,
  .doctor-name {
    font-size: 26rpx;
    color: #666;
  }

  .invoice-details {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  .create-time,
  .diagnosis-count {
    font-size: 24rpx;
    color: #999;
  }

  .action-buttons {
    display: flex;
    gap: 20rpx;
    margin-top: 10rpx;
  }

  .approve-btn,
  .reject-btn {
    flex: 1;
    padding: 12rpx 20rpx;
    border-radius: 8rpx;
    font-size: 26rpx;
    border: none;
    height: 60rpx;
    line-height: 36rpx;
  }

  .approve-btn {
    background-color: #4caf50;
    color: #fff;
  }

  .reject-btn {
    background-color: #f44336;
    color: #fff;
  }

  /* 空状态和加载状态 */
  .empty-state,
  .loading-state {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 100rpx 20rpx;
    background-color: #fff;
    border-radius: 12rpx;
  }

  .empty-text,
  .loading-text {
    font-size: 28rpx;
    color: #999;
  }

  /* 加载更多样式 */
  .load-more-section {
    padding: 30rpx 20rpx;
    text-align: center;
  }

  .loading-more,
  .load-more-tip,
  .no-more {
    padding: 20rpx;
    background-color: #fff;
    border-radius: 12rpx;
    margin: 0 20rpx;
  }

  .loading-text,
  .tip-text,
  .no-more-text {
    font-size: 28rpx;
    color: #999;
  }

  .loading-text {
    color: #007aff;
  }

  .no-more-text {
    color: #ccc;
  }
</style>
