<template>
  <view class="diagnosis-list-container">
    <!-- 搜索条件区域 -->
    <view class="search-section">
      <view class="search-form">
        <!-- 时间范围选择 -->
        <view class="form-item">
          <view class="date-range">
            <picker mode="date" :value="searchForm.start_date" @change="onStartDateChange">
              <view class="date-picker">
                <text>{{ searchForm.start_date || t('diagnosis.list.start_date') }}</text>
              </view>
            </picker>
            <text class="separator">{{ t('diagnosis.list.to') }}</text>
            <picker mode="date" :value="searchForm.end_date" @change="onEndDateChange">
              <view class="date-picker">
                <text>{{ searchForm.end_date || t('diagnosis.list.end_date') }}</text>
              </view>
            </picker>
          </view>
        </view>

        <!-- 搜索按钮 -->
        <view class="search-buttons">
          <button class="search-btn" @click="handleSearch">{{ t('diagnosis.list.search') }}</button>
          <button class="reset-btn" @click="handleReset">{{ t('diagnosis.list.reset') }}</button>
        </view>
      </view>
    </view>

    <!-- 列表区域 -->
    <view class="list-section">
      <!-- 诊断列表 -->
      <view class="diagnosis-list">
        <view
          v-for="(item, index) in diagnosisList"
          :key="item.id || index"
          class="diagnosis-item"
          :class="{ disabled: item.is_invoiced }"
          @click="handleItemClick(item)">
          <!-- 多选框（未开票的记录可选） -->
          <view v-if="!item.is_invoiced" class="checkbox-wrapper" @click.stop="toggleSelect(item)">
            <view class="checkbox" :class="{ checked: isSelected(item.id) }">
              <text v-if="isSelected(item.id)" class="check-icon">✓</text>
            </view>
          </view>
          
          <view class="diagnosis-content">
            <view class="header-row">
              <text class="patient-name">{{ item.patient_name }}</text>
              <view class="invoice-badge" :class="{ invoiced: item.is_invoiced }">
                {{ item.is_invoiced ? t('diagnosis.list.invoiced') : t('diagnosis.list.not_invoiced') }}
              </view>
            </view>
            
            <view class="info-row">
              <text class="label">{{ t('diagnosis.list.diagnosis_type') }}：</text>
              <text class="value">{{ item.diagnosis_type || '-' }}</text>
            </view>
            
            <view class="info-row" v-if="!isUser">
              <text class="label">{{ t('diagnosis.list.doctor_name') }}：</text>
              <text class="value">{{ item.doctor_name || '-' }}</text>
            </view>
            
            <view class="info-row">
              <text class="label">{{ t('diagnosis.list.amount') }}：</text>
              <text class="value amount">¥{{ item.amount || '0.00' }}</text>
            </view>
            
            <view class="info-row">
              <text class="label">{{ t('diagnosis.list.diagnosis_date') }}：</text>
              <text class="value">{{ formatDate(item.diagnosis_date) }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="diagnosisList.length === 0 && !loading" class="empty-state">
        <text class="empty-text">{{ t('diagnosis.list.no_data') }}</text>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <text class="loading-text">{{ t('diagnosis.list.loading') }}</text>
      </view>
    </view>

    <!-- 加载更多提示 -->
    <view v-if="diagnosisList.length > 0" class="load-more-section">
      <view v-if="loading" class="loading-more">
        <text class="loading-text">{{ t('common.loading') }}</text>
      </view>
      <view v-else-if="hasMore" class="load-more-tip" @click="loadMore">
        <text class="tip-text">{{ t('diagnosis.list.load_more') }}</text>
      </view>
      <view v-else class="no-more-tip">
        <text class="tip-text">{{ t('diagnosis.list.no_more') }}</text>
      </view>
    </view>

  <!-- 底部操作栏 -->
  <view class="bottom-actions">
      <view class="selected-count">
        {{ t('diagnosis.list.selected_count', [selectedItems.length]) }}
      </view>
      <button class="apply-btn" :disabled="selectedItems.length === 0" @click="handleApplyInvoice">
        {{ t('diagnosis.list.apply_invoice') }}
      </button>
    </view>
  </view>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'
  // import { getDiagnosisList, applyInvoice } from '@/api/order.js'

  const { t } = useI18n()
  const userStore = useUserStore()

  // 搜索表单
  const searchForm = ref({
    start_date: '',
    end_date: ''
  })

  // 列表数据
  const diagnosisList = ref([])
  const loading = ref(false)
  const page = ref(1)
  const pageSize = ref(10)
  const hasMore = ref(true)

  // 选中的项目
  const selectedItems = ref([])

  // 初始化
  onMounted(() => {
    console.log('===== 诊断列表页面初始化（用户端）=====')
    console.log('userInfo:', userStore.userInfo)
    
    uni.setNavigationBarTitle({
      title: t('diagnosis.list.title')
    })
    loadData(true)
  })

  // 日期选择
  const onStartDateChange = (e) => {
    if (searchForm.value) {
      searchForm.value.start_date = e.detail.value
    }
  }

  const onEndDateChange = (e) => {
    if (searchForm.value) {
      searchForm.value.end_date = e.detail.value
    }
  }

  // 搜索
  const handleSearch = () => {
    page.value = 1
    hasMore.value = true
    loadData(true)
  }

  // 重置
  const handleReset = () => {
    if (searchForm.value) {
      searchForm.value.start_date = ''
      searchForm.value.end_date = ''
    }
    page.value = 1
    hasMore.value = true
    selectedItems.value = []
    loadData(true)
  }

  // 模拟数据
  const mockDiagnosisList = [
    {
      id: 1,
      patient_name: '张三',
      diagnosis_type: '中医内科',
      doctor_name: '李医生',
      amount: 200,
      diagnosis_date: '2024-01-15 10:30:00',
      is_invoiced: false
    },
    {
      id: 2,
      patient_name: '李四',
      diagnosis_type: '针灸科',
      doctor_name: '王医生',
      amount: 150,
      diagnosis_date: '2024-01-14 14:20:00',
      is_invoiced: true,
      invoice_number: 'INV20240114001',
      invoice_date: '2024-01-14',
      invoice_amount: 150
    },
    {
      id: 3,
      patient_name: '王五',
      diagnosis_type: '推拿科',
      doctor_name: '赵医生',
      amount: 180,
      diagnosis_date: '2024-01-13 09:15:00',
      is_invoiced: false
    },
    {
      id: 4,
      patient_name: '赵六',
      diagnosis_type: '中医妇科',
      doctor_name: '李医生',
      amount: 220,
      diagnosis_date: '2024-01-12 16:45:00',
      is_invoiced: false
    },
    {
      id: 5,
      patient_name: '钱七',
      diagnosis_type: '中医儿科',
      doctor_name: '刘医生',
      amount: 160,
      diagnosis_date: '2024-01-11 11:00:00',
      is_invoiced: true,
      invoice_number: 'INV20240111001',
      invoice_date: '2024-01-11',
      invoice_amount: 160
    }
  ]

  // 加载数据
  const loadData = async (reset = false) => {
    if (loading.value) return
    if (!hasMore.value && !reset) return

    loading.value = true

    // 模拟网络延迟
    setTimeout(() => {
      try {
        // 使用模拟数据
        let filteredData = [...mockDiagnosisList]
        
        // 只显示当前用户的记录（模拟数据中为"张三"）
        // 实际使用时应根据 userStore.userInfo.username 过滤
        filteredData = filteredData.filter(item => item.patient_name === '张三')
        console.log('用户诊断记录，过滤后的数据:', filteredData)
        
        // 日期筛选
        if (searchForm.value && searchForm.value.start_date) {
          filteredData = filteredData.filter(item => {
            return new Date(item.diagnosis_date) >= new Date(searchForm.value.start_date)
          })
        }
        if (searchForm.value && searchForm.value.end_date) {
          filteredData = filteredData.filter(item => {
            return new Date(item.diagnosis_date) <= new Date(searchForm.value.end_date + ' 23:59:59')
          })
        }
        
        // 分页处理
        const start = (page.value - 1) * pageSize.value
        const end = start + pageSize.value
        const newData = filteredData.slice(start, end)
        
        if (reset) {
          diagnosisList.value = newData
        } else {
          diagnosisList.value = [...diagnosisList.value, ...newData]
        }

        // 判断是否还有更多数据
        hasMore.value = end < filteredData.length
        
      } catch (error) {
        console.error('加载诊断列表失败:', error)
        uni.showToast({
          title: t('common.request_failed'),
          icon: 'none'
        })
      } finally {
        loading.value = false
      }
    }, 500)

    /* 实际接口调用代码（已注释）
    try {
      const params = {
        page: page.value,
        pageSize: pageSize.value,
        start_date: searchForm.value.start_date,
        end_date: searchForm.value.end_date
      }

      const res = await getDiagnosisList(params)
      
      if (res.code === 0 || res.code === 200) {
        const newData = res.data?.list || res.result?.list || []
        
        if (reset) {
          diagnosisList.value = newData
        } else {
          diagnosisList.value = [...diagnosisList.value, ...newData]
        }

        hasMore.value = newData.length >= pageSize.value
      } else {
        uni.showToast({
          title: res.message || t('common.request_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载诊断列表失败:', error)
      uni.showToast({
        title: t('common.request_failed'),
        icon: 'none'
      })
    } finally {
      loading.value = false
    }
    */
  }

  // 加载更多
  const loadMore = () => {
    if (!loading.value && hasMore.value) {
      page.value++
      loadData(false)
    }
  }

  // 格式化日期
  const formatDate = (dateStr) => {
    if (!dateStr) return '-'
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  // 切换选择
  const toggleSelect = (item) => {
    if (item.is_invoiced) {
      uni.showToast({
        title: t('diagnosis.list.select_not_invoiced_only'),
        icon: 'none'
      })
      return
    }

    const index = selectedItems.value.findIndex(id => id === item.id)
    if (index > -1) {
      selectedItems.value.splice(index, 1)
    } else {
      selectedItems.value.push(item.id)
    }
  }

  // 判断是否选中
  const isSelected = (id) => {
    return selectedItems.value.includes(id)
  }

  // 点击项目
  const handleItemClick = (item) => {
    console.log('点击记录:', item)
    console.log('is_invoiced:', item.is_invoiced)
    
    // 如果未开票，点击进行选择/取消选择
    if (!item.is_invoiced) {
      console.log('执行多选操作')
      toggleSelect(item)
    } else {
      // 已开票的跳转到详情页
      console.log('跳转到详情页，ID:', item.id)
      uni.navigateTo({
        url: `/pages/record/diagnosis/detail?id=${item.id}`
      })
    }
  }

  // 申请开票
  const handleApplyInvoice = async () => {
    if (selectedItems.value.length === 0) {
      uni.showToast({
        title: t('diagnosis.list.select_items_first'),
        icon: 'none'
      })
      return
    }

    uni.showLoading({
      title: t('common.loading')
    })

    // 模拟网络请求
    setTimeout(() => {
      uni.hideLoading()
      
      // 模拟申请成功
      uni.showToast({
        title: t('diagnosis.list.apply_invoice_success'),
        icon: 'success'
      })

      // 更新本地数据状态（模拟已开票）
      diagnosisList.value = diagnosisList.value.map(item => {
        if (selectedItems.value.includes(item.id)) {
          return {
            ...item,
            is_invoiced: true,
            invoice_number: `INV${Date.now()}`,
            invoice_date: new Date().toISOString().split('T')[0],
            invoice_amount: item.amount
          }
        }
        return item
      })
      
      // 清空选中项
      selectedItems.value = []

      // 跳转到开票记录列表
      setTimeout(() => {
        uni.navigateTo({
          url: '/pages/record/invoice/list'
        })
      }, 1500)
    }, 1000)

    // 实际接口调用代码
    try {
      const res = await applyInvoice({
        diagnosis_ids: selectedItems.value
      })

      uni.hideLoading()

      if (res.code === 0 || res.code === 200) {
        // 检查是否有错误项目
        if (res.result && res.result.error && res.result.error.length > 0) {
          // 有部分失败，显示详细错误信息
          const errorMessages = res.result.error.map(err => {
            if (err.err === '票据已存在') {
              return `${t('diagnosis.list.invoice_already_exists')} (ID: ${err.outpatient_id})`
            }
            return `${err.err} (ID: ${err.outpatient_id})`
          }).join('\n')
          
          uni.showModal({
            title: t('diagnosis.list.apply_invoice_partial_success'),
            content: `${t('diagnosis.list.apply_invoice_error_items')}\n${errorMessages}`,
            showCancel: false,
            confirmText: t('common.confirm')
          })
        } else {
          // 全部成功
          uni.showToast({
            title: t('diagnosis.list.apply_invoice_success'),
            icon: 'success'
          })
        }

        // 更新本地数据状态
        diagnosisList.value = diagnosisList.value.map(item => {
          if (selectedItems.value.includes(item.id)) {
            return {
              ...item,
              is_invoiced: true,
              invoice_number: `INV${Date.now()}`,
              invoice_date: new Date().toISOString().split('T')[0],
              invoice_amount: item.amount
            }
          }
          return item
        })
        
        // 清空选中项
        selectedItems.value = []

        // 跳转到开票记录列表
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/record/invoice/list'
          })
        }, 1500)
      } else {
        uni.showToast({
          title: res.message || t('diagnosis.list.apply_invoice_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      uni.hideLoading()
      console.error('申请开票失败:', error)
      uni.showToast({
        title: t('diagnosis.list.apply_invoice_failed'),
        icon: 'none'
      })
    }
  }

</script>

<style scoped lang="scss">
.diagnosis-list-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
}

// 搜索区域
.search-section {
  background: #fff;
  padding: 20rpx;
  margin-bottom: 20rpx;

  .search-form {
    .form-item {
      margin-bottom: 20rpx;

      .date-range {
        display: flex;
        align-items: center;
        justify-content: space-between;

        .date-picker {
          flex: 1;
          padding: 20rpx;
          background: #f8f8f8;
          border-radius: 8rpx;
          text-align: center;

          text {
            font-size: 28rpx;
            color: #333;
          }
        }

        .separator {
          margin: 0 20rpx;
          font-size: 28rpx;
          color: #999;
        }
      }
    }

    .search-buttons {
      display: flex;
      gap: 20rpx;

      button {
        flex: 1;
        height: 70rpx;
        line-height: 70rpx;
        font-size: 28rpx;
        border-radius: 8rpx;
        border: none;
      }

      .search-btn {
        background: #00adef;
        color: #fff;
      }

      .reset-btn {
        background: #f5f5f5;
        color: #666;
      }
    }
  }
}

// 列表区域
.list-section {
  padding: 0 20rpx;

  .diagnosis-list {
    .diagnosis-item {
      display: flex;
      background: #fff;
      border-radius: 12rpx;
      padding: 24rpx;
      margin-bottom: 20rpx;
      box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
      transition: all 0.3s;

      &.disabled {
        opacity: 0.6;
      }

      &:active {
        transform: scale(0.98);
      }

      .checkbox-wrapper {
        display: flex;
        align-items: center;
        margin-right: 20rpx;

        .checkbox {
          width: 40rpx;
          height: 40rpx;
          border: 2rpx solid #ddd;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: all 0.3s;

          &.checked {
            background: #00adef;
            border-color: #00adef;

            .check-icon {
              color: #fff;
              font-size: 28rpx;
              font-weight: bold;
            }
          }
        }
      }

      .diagnosis-content {
        flex: 1;

        .header-row {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 16rpx;

          .patient-name {
            font-size: 32rpx;
            font-weight: bold;
            color: #333;
          }

          .invoice-badge {
            padding: 8rpx 16rpx;
            border-radius: 20rpx;
            font-size: 22rpx;
            background: #fff3e0;
            color: #ff9800;

            &.invoiced {
              background: #e8f5e9;
              color: #4caf50;
            }
          }
        }

        .info-row {
          display: flex;
          align-items: center;
          margin-bottom: 12rpx;
          font-size: 26rpx;

          .label {
            color: #999;
          }

          .value {
            color: #333;

            &.amount {
              color: #ff6b35;
              font-weight: bold;
            }
          }
        }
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

  .loading-state {
    display: flex;
    justify-content: center;
    padding: 40rpx 0;

    .loading-text {
      font-size: 28rpx;
      color: #999;
    }
  }
}

// 加载更多
.load-more-section {
  padding: 20rpx;
  text-align: center;

  .loading-more,
  .load-more-tip,
  .no-more-tip {
    .tip-text,
    .loading-text {
      font-size: 24rpx;
      color: #999;
    }
  }

  .load-more-tip {
    cursor: pointer;

    .tip-text {
      color: #00adef;
    }
  }
}

// 底部操作栏
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx;
  background: #fff;
  border-top: 1rpx solid #eee;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.08);

  .selected-count {
    font-size: 28rpx;
    color: #333;
  }

  .apply-btn {
    padding: 20rpx 40rpx;
    background: #00adef;
    color: #fff;
    font-size: 28rpx;
    border-radius: 8rpx;
    border: none;

    &[disabled] {
      opacity: 0.5;
    }
  }
}
</style>

