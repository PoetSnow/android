<template>
  <view class="order-list-container">
    <!-- Tab切换区域 -->
    <view class="tab-section">
      <view class="tab-container">
        <view class="tab-item" :class="{ active: activeTab === 'physiotherapy' }" @click="switchTab('physiotherapy')">
          <text class="tab-text">{{ t('order_list.physiotherapy_prescription') }}</text>
        </view>
        <view
          class="tab-item"
          :class="{ active: activeTab === 'chinese_medicine' }"
          @click="switchTab('chinese_medicine')">
          <text class="tab-text">{{ t('order_list.chinese_medicine_prescription') }}</text>
        </view>
      </view>
    </view>

    <!-- 理疗处方内容 -->
    <view v-if="activeTab === 'physiotherapy'" class="tab-content">
      <!-- 搜索条件区域 -->
      <view class="search-section">
        <view class="search-form">
          <!-- 时间范围选择 -->
          <view class="form-item">
            <view class="date-range">
              <picker mode="date" :value="searchForm.start" @change="onstartChange">
                <view class="date-picker">
                  <text>{{ searchForm.start || t('order_list.startDate') }}</text>
                </view>
              </picker>
              <text class="separator">{{ t('order_list.to') }}</text>
              <picker mode="date" :value="searchForm.end" @change="onendChange">
                <view class="date-picker">
                  <text>{{ searchForm.end || t('order_list.endDate') }}</text>
                </view>
              </picker>
            </view>
          </view>

          <!-- 搜索按钮 -->
          <view class="search-buttons">
            <button class="search-btn" @click="handleSearch">{{ t('order_list.search') }}</button>
            <button class="reset-btn" @click="handleReset">{{ t('order_list.reset') }}</button>
          </view>
        </view>
      </view>

      <!-- 列表区域 -->
      <view class="list-section">
        <!-- 订单列表 -->
        <view class="order-list">
          <view
            v-for="(item, index) in orderList"
            :key="item.id || index"
            class="order-item"
            :class="{ 
              'selected': isSelected(item)
            }">
            <view class="order-content">
              <!-- 复选框 -->
              <view class="checkbox-wrapper" @click.stop="handleCheckboxClick(item)">
                <view class="checkbox" :class="{ 'checked': isSelected(item), 'disabled': isCheckboxDisabled(item) }">
                  <text v-if="isSelected(item)" class="checkbox-icon">✓</text>
                </view>
              </view>

              <view class="order-main-content" @click="handleOrderClick(item)">
                <view class="user-info">
                  <text class="username">{{ getDisplayUserName(item) }}</text>
                  <!-- 开票状态标签 -->
                  <view v-if="getInvoiceStatus(item.is_invoice)" class="invoice-status-badge" :class="getInvoiceStatusClass(item.is_invoice)">
                    <text>{{ getInvoiceStatusText(item.is_invoice) }}</text>
                  </view>
                </view>

                <view class="order-details">
                  <view class="product-list">
                    <view v-for="(product, index) in item.good_info" :key="product.id || index" class="product-item">
                      <text class="product-name">{{ t('order_list.treatment_method') }}：{{ product.name || 'N/A' }}</text>
                      <text class="product-price">$ {{ product.price || '0.00' }}</text>
                    </view>
                  </view>
                </view>

                <view class="order-time">
                  <text class="create-time">{{ t('order_list.createTime') }}{{ formatDate(item.create_datetime) }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="orderList.length === 0 && !loading" class="empty-state">
          <text class="empty-text">{{ t('order_list.noData') }}</text>
        </view>

        <!-- 加载状态 - 只在列表为空时显示 -->
        <view v-if="orderList.length === 0 && loading" class="loading-state">
          <text class="loading-text">{{ t('order_list.loading') }}</text>
        </view>
      </view>

      <!-- 加载更多提示 -->
      <view v-if="orderList.length > 0 && !loading" class="load-more-section">
        <view v-if="hasMore" class="load-more-tip">
          <text class="tip-text">{{ t('order_list.loadMore') }}</text>
        </view>
        <text v-else class="no-more-text">{{ t('order_list.noMoreData') }}</text>
      </view>
      <!-- 加载更多时的 loading 提示 -->
      <view v-if="orderList.length > 0 && loading && currentPage > 1" class="load-more-section">
        <view class="loading-more">
          <text class="loading-text">{{ t('common.loading') }}</text>
        </view>
      </view>
    </view>

    <!-- 中药处方内容 -->
    <view v-if="activeTab === 'chinese_medicine'" class="tab-content">
      <!-- 搜索条件区域（中药处方） -->
      <view class="search-section">
        <view class="search-form">
          <!-- 时间范围选择 -->
          <view class="form-item">
            <view class="date-range">
              <picker mode="date" :value="cmSearchForm.start" @change="onCmStartChange">
                <view class="date-picker">
                  <text>{{ cmSearchForm.start || t('order_list.startDate') }}</text>
                </view>
              </picker>
              <text class="separator">{{ t('order_list.to') }}</text>
              <picker mode="date" :value="cmSearchForm.end" @change="onCmEndChange">
                <view class="date-picker">
                  <text>{{ cmSearchForm.end || t('order_list.endDate') }}</text>
                </view>
              </picker>
            </view>
          </view>

          <!-- 搜索按钮 -->
          <view class="search-buttons">
            <button class="search-btn" @click="handleCmSearch">{{ t('order_list.search') }}</button>
            <button class="reset-btn" @click="handleCmReset">{{ t('order_list.reset') }}</button>
          </view>
        </view>
      </view>

      <view class="list-section">
        <view class="order-list">
          <view v-for="(item, index) in cmList" :key="item.id || index" class="order-item" :class="{ 
            'selected': isSelected(item)
          }">
            <view class="order-content">
              <!-- 复选框 -->
              <view class="checkbox-wrapper" @click.stop="handleCheckboxClick(item)">
                <view class="checkbox" :class="{ 'checked': isSelected(item), 'disabled': isCheckboxDisabled(item) }">
                  <text v-if="isSelected(item)" class="checkbox-icon">✓</text>
                </view>
              </view>

              <view class="order-main-content" @click="handleOrderClick(item)">
                <view class="user-info">
                  <text class="username">{{ getDisplayUserName(item) }}</text>
                  <!-- 开票状态标签 -->
                  <view v-if="getInvoiceStatus(item.is_invoice)" class="invoice-status-badge" :class="getInvoiceStatusClass(item.is_invoice)">
                    <text>{{ getInvoiceStatusText(item.is_invoice) }}</text>
                  </view>
                </view>

                <view class="order-details">
                  <view class="product-list">
                    <view class="product-item">
                      <text class="product-name">{{ t('order_list.createTime') }}{{ item.create_datetime || '-' }}</text>
                    </view>
                    <view class="product-item">
                      <text class="product-name">{{ t('order_list.diagnosis') }}：{{ getCmDiagnosis(item) }}</text>
                    </view>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="cmList.length === 0 && !cmLoading" class="empty-state">
          <text class="empty-text">{{ t('order_list.noData') }}</text>
        </view>

        <!-- 加载状态（只在首次加载且没有数据时显示） -->
        <view v-if="cmLoading && cmList.length === 0" class="loading-state">
          <text class="loading-text">{{ t('order_list.loading') }}</text>
        </view>
      </view>

      <!-- 加载更多提示 -->
      <view v-if="cmList.length > 0 && !cmLoading" class="load-more-section">
        <view v-if="cmHasMore" class="load-more-tip">
          <text class="tip-text">{{ t('order_list.loadMore') }}</text>
        </view>
        <text v-else class="no-more-text">{{ t('order_list.noMoreData') }}</text>
      </view>
      <!-- 加载更多时的 loading 提示 -->
      <view v-if="cmList.length > 0 && cmLoading && cmPage > 1" class="load-more-section">
        <view class="loading-more">
          <text class="loading-text">{{ t('common.loading') }}</text>
        </view>
      </view>
    </view>

    <!-- 悬浮开具发票按钮 - 仅对医生角色开放 -->
    <view 
      v-if="userStore.userInfo?.current_role_id === 2" 
      class="floating-invoice-btn" 
      :class="{ 'disabled': selectedItems.length === 0 }"
      @click="handleInvoiceRequest">
      <text class="invoice-btn-text">{{ t('order_list.apply_invoice') }}</text>
    </view>
  </view>
</template>

<script setup>
  import { ref, computed, onMounted, nextTick } from 'vue'
  import { getOrderList } from '@/api/order.js'
  import { onReachBottom, onPullDownRefresh, onLoad } from '@dcloudio/uni-app'
  import { getTreatmentRecordChineseMedicineList, applyInvoice } from '@/api/medical.js'
  import { formatDate } from '@/utils/date.js'
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'

  const { t } = useI18n()
  const userStore = useUserStore()

  // Tab状态
  const activeTab = ref('physiotherapy')

  // 搜索表单
  const searchForm = ref({
    start: '',
    end: '',
    username: ''
  })

  // 列表数据
  const orderList = ref([])
  const loading = ref(false)

  // 中药处方列表数据
  const cmList = ref([])
  const cmLoading = ref(false)

  // 中药处方分页参数
  const cmPage = ref(1)
  const cmPageSize = ref(10)
  const cmTotal = ref(0)
  const cmHasMore = ref(true)

  // 中药处方搜索表单
  const cmSearchForm = ref({
    start: '',
    end: ''
  })

  // 选择状态管理
  const selectedItems = ref([])
  const isSelectionMode = ref(true) // 默认进入选择模式

  // 分页参数
  const currentPage = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const hasMore = ref(true)

  // 排序参数
  const sortBy = ref('createTime')
  const sortOrder = ref('desc')

  // 计算总页数
  const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

  // 生命周期函数
  onMounted(() => {
    loadOrderList()
  })
  onLoad(() => {
    uni.setNavigationBarTitle({ title: t('order.treatment_record') })
  })
  // Tab切换
  function switchTab(tab) {
    activeTab.value = tab
    if (tab === 'physiotherapy') {
      refreshList()
    } else if (tab === 'chinese_medicine') {
      if (cmList.value.length === 0) {
        refreshChineseMedicineList()
      }
    }
  }

  // ---------------- 订单列表相关 ----------------
  async function loadOrderList(silent = false, force = false) {
    // 如果正在加载且不是强制加载，直接返回
    if (loading.value && !force) return
    if (!silent) {
      loading.value = true
    }
    try {
      const cleanedSearchForm = Object.fromEntries(Object.entries(searchForm.value).filter(([_, v]) => v !== ''))
      const params = {
        page: currentPage.value,
        pageSize: pageSize.value,
        ...cleanedSearchForm,
        sortBy: sortBy.value,
        sortOrder: sortOrder.value
      }
      const response = await getOrderList(params)
      if (response.code === 200 || response.success) {
        const newList = response.result?.items || []
        if (currentPage.value === 1) {
          orderList.value = newList
        } else {
          orderList.value = [...orderList.value, ...newList]
        }
        total.value = response.data?.total || 0
        // 立即更新 hasMore，避免状态切换闪烁
        hasMore.value = newList.length === pageSize.value
      } else {
        // 静默模式下不显示错误提示
        if (!silent) {
          uni.showToast({
            title: response.message || t('order_list.loadingListErr'),
            icon: 'none'
          })
        }
      }
    } catch (error) {
      console.error(t('order_list.loadingListErr'), error)
      uni.showToast({
        title: t('order_list.error'),
        icon: 'none'
      })
    } finally {
      if (!silent) {
        loading.value = false
      }
      uni.stopPullDownRefresh()
    }
  }

  async function handleSearch() {
    // 如果正在加载，直接返回
    if (loading.value) return
    
    currentPage.value = 1
    // 静默加载，不显示loading，直接替换数据，避免闪烁
    await loadOrderList(true)
    // 数据加载完成后，静默更新 hasMore 状态，避免闪烁
    // hasMore 已在 loadOrderList 中更新
  }

  async function handleReset() {
    // 如果正在加载，直接返回
    if (loading.value) return
    
    searchForm.value = { start: '', end: '', username: '' }
    currentPage.value = 1
    // 静默加载，不显示loading，直接替换数据，避免闪烁
    await loadOrderList(true)
    // 数据加载完成后，静默更新 hasMore 状态，避免闪烁
    // hasMore 已在 loadOrderList 中更新
  }

  function refreshList() {
    currentPage.value = 1
    hasMore.value = true
    orderList.value = [] // 先清空列表，避免显示多个 loading
    loadOrderList()
  }

  // 静默刷新列表（不清空列表，用于提交发票后更新状态）
  async function silentRefreshList() {
    // 如果正在加载，直接返回，避免重复请求
    if (loading.value) return
    
    currentPage.value = 1
    hasMore.value = true
    // 不清空列表，静默加载，不显示 loading 状态
    await loadOrderList(true)
  }

  async function loadMore() {
    if (loading.value || !hasMore.value) return
    currentPage.value++
    await loadOrderList()
  }

  function handleSort(field) {
    if (sortBy.value === field) {
      sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
    } else {
      sortBy.value = field
      sortOrder.value = 'desc'
    }
    currentPage.value = 1
    hasMore.value = true
    loadOrderList()
  }

  function onstartChange(e) {
    searchForm.value.start = e.detail.value
  }

  function onendChange(e) {
    searchForm.value.end = e.detail.value
  }

  function handleOrderClick(order) {
    uni.navigateTo({
      url: `/pages/order/detail?outpatient_no=${order.outpatient_no}`
    })
  }

  // 处理复选框点击
  function handleCheckboxClick(item) {
    // 如果已开票或开票失败则不允许选择
    if (!canSelect(item)) {
      const statusText = getInvoiceStatusText(item.is_invoice)
      uni.showToast({
        title: statusText ? `${statusText}${t('order_list.cannot_select')}` : t('order_list.already_invoiced'),
        icon: 'none'
      })
      return
    }
    toggleSelection(item)
  }

  // 处理列表项点击（选择模式或详情模式）
  function handleItemClick(item) {
    if (isSelectionMode.value) {
      // 在选择模式下，如果已开票或开票失败则不允许选择
      if (!canSelect(item)) {
        const statusText = getInvoiceStatusText(item.is_invoice)
        uni.showToast({
          title: statusText ? `${statusText}${t('order_list.cannot_select')}` : t('order_list.already_invoiced'),
          icon: 'none'
        })
        return
      }
      toggleSelection(item)
    } else {
      handleOrderClick(item)
    }
  }

  // 处理中药处方列表项点击
  function handleCmItemClick(item) {
    if (isSelectionMode.value) {
      // 在选择模式下，如果已开票或开票失败则不允许选择
      if (!canSelect(item)) {
        const statusText = getInvoiceStatusText(item.is_invoice)
        uni.showToast({
          title: statusText ? `${statusText}${t('order_list.cannot_select')}` : t('order_list.already_invoiced'),
          icon: 'none'
        })
        return
      }
      toggleSelection(item)
    } else {
      handleCmClick(item)
    }
  }

  // 切换选择状态
  function toggleSelection(item) {
    // 如果项目已开票或开票失败，不允许选择
    if (!canSelect(item)) {
      const statusText = getInvoiceStatusText(item.is_invoice)
      uni.showToast({
        title: statusText ? `${statusText}${t('order_list.cannot_select')}` : t('order_list.already_invoiced'),
        icon: 'none'
      })
      return
    }
    
    const index = selectedItems.value.findIndex(selected => selected.id === item.id)
    if (index > -1) {
      selectedItems.value.splice(index, 1)
    } else {
      selectedItems.value.push(item)
    }
  }

  // 检查是否已选择
  function isSelected(item) {
    return selectedItems.value.some(selected => selected.id === item.id)
  }

  // 获取开票状态（返回状态值，0表示未开票不显示）
  function getInvoiceStatus(status) {
    return status && status !== 0 ? status : null
  }

  // 获取开票状态文本
  function getInvoiceStatusText(status) {
    switch (status) {
      case 20:
        return t('order_list.invoice_status_processing') || '开票中'
      case 30:
        return t('order_list.invoice_status_invoiced') || '已开票'
      case 40:
        return t('order_list.invoice_status_failed') || '开票失败'
      default:
        return ''
    }
  }

  // 获取开票状态样式类
  function getInvoiceStatusClass(status) {
    switch (status) {
      case 20:
        return 'status-processing'
      case 30:
        return 'status-invoiced'
      case 40:
        return 'status-failed'
      default:
        return ''
    }
  }

  // 检查复选框是否应该禁用（已开票30和开票失败40禁用）
  function isCheckboxDisabled(item) {
    return item.is_invoice === 30 || item.is_invoice === 40
  }

  // 检查是否可以选择（只有未开票0可以选择）
  function canSelect(item) {
    return item.is_invoice === 0 || !item.is_invoice
  }

  // 处理申请开票按钮点击
  function handleInvoiceRequest() {
    // 如果没有选中项，按钮已禁用，不应该触发
    if (selectedItems.value.length === 0) {
      return
    }
    
    // 直接提交发票申请，不需要确认弹窗
    submitInvoiceRequest()
  }

  // 提交发票申请
  async function submitInvoiceRequest() {
    try {
      uni.showLoading({
        title: t('order_list.submitting_invoice'),
        mask: true
      })

      const outpatientIds = selectedItems.value.map(item => item.id)
      const response = await applyInvoice({
        outpatient_ids: outpatientIds
      })

      if (response.code === 200 || response.success) {
        // 检查是否有错误项目
        if (response.result && response.result.error && response.result.error.length > 0) {
          // 有部分失败，显示详细错误信息
          const errorMessages = response.result.error.map(err => {
            if (err.err === '票据已存在') {
              return `${t('order_list.invoice_already_exists')} (ID: ${err.outpatient_id})`
            }
            return `${err.err} (ID: ${err.outpatient_id})`
          }).join('\n')
          
          uni.showModal({
            title: t('order_list.invoice_partial_success'),
            content: `${t('order_list.invoice_error_items')}\n${errorMessages}`,
            showCancel: false,
            confirmText: t('common.confirm')
          })
        } else {
          // 全部成功
          uni.showToast({
            title: t('order_list.invoice_submitted_success'),
            icon: 'success',
            duration: 2000
          })
        }
        
        // 退出选择模式
        exitSelectionMode()
        
        // 延迟静默重新加载列表数据，更新开票状态（等待提示显示完成后再刷新，避免闪烁）
        setTimeout(() => {
          if (activeTab.value === 'chinese_medicine') {
            silentRefreshChineseMedicineList()
          } else {
            silentRefreshList()
          }
        }, 500)
      } else {
        uni.showToast({
          title: response.message || t('order_list.invoice_submit_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('申请开票失败:', error)
      uni.showToast({
        title: t('order_list.invoice_submit_failed'),
        icon: 'none'
      })
    } finally {
      uni.hideLoading()
    }
  }

  // 退出选择模式
  function exitSelectionMode() {
    isSelectionMode.value = false
    selectedItems.value = []
  }

  function formatDateFunc(dateString) {
    return formatDate(dateString)
  }

  function getTotalPrice(goodInfo) {
    if (!goodInfo || !Array.isArray(goodInfo) || goodInfo.length === 0) return '0.00'
    const totalPrice = goodInfo.reduce((sum, item) => sum + (parseFloat(item.price) || 0), 0)
    return totalPrice.toFixed(2)
  }

  // 根据用户角色显示不同的用户名
  function getDisplayUserName(item) {
    const currentRoleId = userStore.userInfo?.current_role_id
    if (currentRoleId === 3) {
      // 角色ID为3时显示医生信息
      const doctorInfo = item?.doctor_info
      if (doctorInfo) {
        const lastName = doctorInfo.last_name || ''
        const firstName = doctorInfo.first_name || ''
        const fullName = `${lastName} ${firstName}`
        return t('order_list.doctor_prefix') + fullName || t('order_list.doctor_prefix') + doctorInfo.username || t('order_list.unknownUser')
      }
    } else if (currentRoleId === 2) {
      // 角色ID为2时显示患者信息
      const patientInfo = item?.patient_info
      if (patientInfo) {
        const lastName = patientInfo.last_name || ''
        const firstName = patientInfo.first_name || ''
        const fullName = `${lastName}${firstName}`
        return t('order_list.patient_prefix') + fullName || t('order_list.patient_prefix') + patientInfo.username || t('order_list.unknownUser')
      }
    }
    
    // 默认显示患者信息（保持原有逻辑）
    return item?.patient_info?.username || t('order_list.unknownUser')
  }

  // ---------------- 中药处方相关 ----------------
  function getCmPatientName(item) {
    const lastName = item?.patient_info?.last_name || ''
    const firstName = item?.patient_info?.first_name || ''
    const name = `${lastName}${firstName}`.trim()
    return name || t('order_list.unknownUser')
  }

  function getCmDiagnosis(item) {
    const diagnosis = (item?.details?.diagnosis || '').trim()
    const dialectic = (item?.details?.dialectic || '').trim()
    return diagnosis || dialectic || '-'
  }

  async function loadChineseMedicineList(silent = false, force = false) {
    // 如果正在加载且不是强制加载，直接返回
    if (cmLoading.value && !force) return
    if (!silent) {
      cmLoading.value = true
    }
	
    try {
      const cleanedCmSearchForm = Object.fromEntries(Object.entries(cmSearchForm.value).filter(([_, v]) => v !== ''))
      const params = {
        page: cmPage.value,
        pageSize: cmPageSize.value,
        ...cleanedCmSearchForm
      }
      const response = await getTreatmentRecordChineseMedicineList(params)
      if (response.code === 200 || response.success) {
        const newList = response.result?.items || []
        if (cmPage.value === 1) {
          cmList.value = newList
        } else {
          cmList.value = [...cmList.value, ...newList]
        }
        cmTotal.value = response.result?.total || 0
        // 立即更新 cmHasMore，避免状态切换闪烁
        cmHasMore.value = newList.length === cmPageSize.value
      } else {
        // 静默模式下不显示错误提示
        if (!silent) {
          uni.showToast({
            title: response.message || t('order_list.loadingListErr'),
            icon: 'none'
          })
        }
      }
    } catch (error) {
      console.error(t('order_list.loadingListErr'), error)
      uni.showToast({
        title: t('order_list.error'),
        icon: 'none'
      })
    } finally {
      if (!silent) {
        cmLoading.value = false
      }
      uni.stopPullDownRefresh()
    }
  }

  function handleCmClick(item) {
    const outpatientNo = item?.outpatient_no
    if (!outpatientNo) return
    uni.navigateTo({
      url: `/pages/medicine/detail?outpatient_no=${outpatientNo}`
    })
  }

  function refreshChineseMedicineList() {
    cmPage.value = 1
    cmHasMore.value = true
    cmList.value = [] // 先清空列表，避免显示多个 loading
    loadChineseMedicineList()
  }

  // 静默刷新中药处方列表（不清空列表，用于提交发票后更新状态）
  async function silentRefreshChineseMedicineList() {
    // 如果正在加载，直接返回，避免重复请求
    if (cmLoading.value) return
    
    cmPage.value = 1
    cmHasMore.value = true
    // 不清空列表，静默加载，不显示 loading 状态
    await loadChineseMedicineList(true)
  }


  function onCmStartChange(e) {
    cmSearchForm.value.start = e.detail.value
  }

  function onCmEndChange(e) {
    cmSearchForm.value.end = e.detail.value
  }

  async function loadMoreChineseMedicine() {
    if (cmLoading.value || !cmHasMore.value) return
    cmPage.value++
    await loadChineseMedicineList()
  }

  async function handleCmSearch() {
    // 如果正在加载，直接返回
    if (cmLoading.value) return
  
    cmPage.value = 1
    // 静默加载，不显示loading，直接替换数据，避免闪烁
    await loadChineseMedicineList(true)
    // 数据加载完成后，静默更新 cmHasMore 状态，避免闪烁
    // cmHasMore 已在 loadChineseMedicineList 中更新
  }

  async function handleCmReset() {
    // 如果正在加载，直接返回
    if (cmLoading.value) return
    
    cmSearchForm.value = { start: '', end: '' }
    cmPage.value = 1
    // 静默加载，不显示loading，直接替换数据，避免闪烁
    await loadChineseMedicineList(true)
    // 数据加载完成后，静默更新 cmHasMore 状态，避免闪烁
    // cmHasMore 已在 loadChineseMedicineList 中更新
  }

  // ---------------- 下拉刷新 & 上拉加载 ----------------
  onPullDownRefresh(() => {
    if (activeTab.value === 'chinese_medicine') {
      refreshChineseMedicineList()
    } else {
      refreshList()
    }
  })

  onReachBottom(() => {
    if (activeTab.value === 'chinese_medicine') {
      if (cmHasMore.value && !cmLoading.value) loadMoreChineseMedicine()
    } else {
      if (hasMore.value && !loading.value) loadMore()
    }
  })

</script>

<style scoped>
  .order-list-container {
    min-height: 100vh;
    background-color: #f5f5f5;
  }

  .order-list-container * {
    box-sizing: border-box;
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

  .tab-content {
    flex: 1;
  }

  /* 中药处方占位样式 */
  .chinese-medicine-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 100rpx 20rpx;
    background-color: #fff;
    margin: 0 20rpx 20rpx 20rpx;
    border-radius: 0 0 12rpx 12rpx;
    min-height: 400rpx;
  }

  .placeholder-text {
    font-size: 32rpx;
    color: #333;
    font-weight: bold;
    margin-bottom: 20rpx;
  }

  .placeholder-desc {
    font-size: 28rpx;
    color: #999;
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

  .input {
    flex: 1;
    padding: 18rpx 15rpx;
    background-color: #f8f8f8;
    border-radius: 8rpx;
    font-size: 28rpx;
    width: 100%;
    min-height: 60rpx;
    box-sizing: border-box;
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

  /* 订单列表样式 */
  .order-list {
    background-color: #fff;
    border-radius: 12rpx;
  }

  .order-item {
    padding: 30rpx;
    border-bottom: 2rpx solid #eee;
    cursor: pointer;
  }

  .order-item:last-child {
    border-bottom: none;
  }


  .order-item:active {
    background-color: #f8f8f8;
  }

  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
  }

  .order-id {
    font-size: 28rpx;
    color: #333;
    font-weight: bold;
  }

  .order-status {
    font-size: 24rpx;
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
  }

  .status-pending {
    background-color: #fff3cd;
    color: #856404;
  }

  .status-paid {
    background-color: #d1ecf1;
    color: #0c5460;
  }

  .status-completed {
    background-color: #d4edda;
    color: #155724;
  }

  .status-cancelled {
    background-color: #f8d7da;
    color: #721c24;
  }

  .status-refunded {
    background-color: #e2e3e5;
    color: #383d41;
  }

  .status-unknown {
    background-color: #f8f9fa;
    color: #6c757d;
  }

  .order-content {
    display: flex;
    flex-direction: row;
    align-items: center;
    gap: 20rpx;
  }

  .checkbox-wrapper {
    flex-shrink: 0;
  }

  .checkbox {
    width: 40rpx;
    height: 40rpx;
    border: 2rpx solid #ddd;
    border-radius: 8rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #fff;
    transition: all 0.2s ease;
  }

  .checkbox.checked {
    background-color: #007aff;
    border-color: #007aff;
  }

  .checkbox.disabled {
    background-color: #f5f5f5;
    border-color: #ddd;
    opacity: 0.5;
  }

  .checkbox-icon {
    color: #fff;
    font-size: 24rpx;
    font-weight: bold;
  }

  .order-main-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 15rpx;
  }

  .user-info {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 30rpx;
  }

  .username {
    font-size: 28rpx;
    color: #333;
    font-weight: bold;
  }

  .phone {
    font-size: 28rpx;
    color: #666;
  }

  .order-details {
    display: flex;
    flex-direction: column;
    gap: 15rpx;
  }

  .product-list {
    flex: 1;
  }

  .product-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10rpx;
  }

  .product-item:last-child {
    margin-bottom: 0;
  }

  .product-name {
    font-size: 28rpx;
    color: #333;
    flex: 1;
  }

  .product-price {
    font-size: 28rpx;
    color: #666;
    flex-shrink: 0;
  }

  .total-section {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    padding-top: 10rpx;
    border-top: 1rpx solid #eee;
  }

  .total-label {
    font-size: 28rpx;
    color: #666;
    margin-right: 10rpx;
  }

  .amount {
    font-size: 32rpx;
    color: #ff6b35;
    font-weight: bold;
  }

  .order-time {
    font-size: 24rpx;
    color: #999;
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
  .load-more-tip {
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
    display: block;
    text-align: center;
    padding: 20rpx 0;
  }

  /* 悬浮申请开票按钮样式 */
  .floating-invoice-btn {
    position: fixed;
    bottom: 100rpx;
    right: 30rpx;
    width: 140rpx;
    height: 140rpx;
    background: linear-gradient(135deg, #007aff, #0056cc);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8rpx 24rpx rgba(0, 122, 255, 0.3);
    z-index: 999;
    transition: all 0.3s ease;
  }

  .floating-invoice-btn:active:not(.disabled) {
    transform: scale(0.95);
    box-shadow: 0 4rpx 12rpx rgba(0, 122, 255, 0.4);
  }

  .floating-invoice-btn.disabled {
    background: linear-gradient(135deg, #cccccc, #999999);
    opacity: 0.6;
    cursor: not-allowed;
    pointer-events: none;
  }

  .invoice-btn-text {
    color: #fff;
    font-size: 24rpx;
    font-weight: 500;
    text-align: center;
    line-height: 1.2;
    padding: 0 10rpx;
  }

  /* 选择状态样式 */
  .order-item.selected {
    background-color: #e3f2fd;
    border-left: 6rpx solid #007aff;
  }

  .order-item.selected .order-content {
    position: relative;
  }


  /* 开票状态标签样式 */
  .invoice-status-badge {
    padding: 4rpx 12rpx;
    border-radius: 12rpx;
    font-size: 20rpx;
    font-weight: 500;
    flex-shrink: 0;
  }

  .invoice-status-badge.status-processing {
    background-color: #ffc107;
    color: #fff;
  }

  .invoice-status-badge.status-invoiced {
    background-color: #28a745;
    color: #fff;
  }

  .invoice-status-badge.status-failed {
    background-color: #dc3545;
    color: #fff;
  }
</style>
