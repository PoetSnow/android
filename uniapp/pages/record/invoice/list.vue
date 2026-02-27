<template>
  <view class="invoice-list-container">
    <!-- 搜索条件区域 -->
    <view class="search-section">
      <view class="search-form">
        <!-- 时间范围选择 -->
        <view class="form-item">
          <view class="date-range">
            <picker mode="date" :value="searchForm.start" @change="onStartDateChange">
              <view class="date-picker">
                <text>{{ searchForm.start || t('invoice.list.start_date') }}</text>
              </view>
            </picker>
            <text class="separator">{{ t('invoice.list.to') }}</text>
            <picker mode="date" :value="searchForm.end" @change="onEndDateChange">
              <view class="date-picker">
                <text>{{ searchForm.end || t('invoice.list.end_date') }}</text>
              </view>
            </picker>
          </view>
        </view>

        <!-- 搜索按钮 -->
        <view class="search-buttons">
          <button class="search-btn" @click="handleSearch">{{ t('invoice.list.search') }}</button>
          <button class="reset-btn" @click="handleReset">{{ t('invoice.list.reset') }}</button>
        </view>
      </view>
    </view>

    <!-- 列表区域 -->
    <view class="list-section">
      <!-- 开票列表 -->
      <view class="invoice-list">
        <view v-for="(item, index) in invoiceList" :key="item.id || index" class="invoice-item">
          <view class="invoice-content" @click="handleItemClick(item)">
            <view class="header-row">
              <text class="invoice-number">{{ item.bill_code || '-' }}</text>
              <view class="status-badge" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </view>
            </view>

            <view class="info-row">
              <text class="label">{{ t('invoice.list.doctor_name') }}：</text>
              <text class="value">{{ getDoctorName(item.doctor_info) }}</text>
            </view>

            <view class="info-row">
              <text class="label">{{ t('invoice.list.diagnosis_count') }}：</text>
              <text class="value">{{ item.outpatient_ids?.length || 0 }} {{ t('invoice.list.items') }}</text>
            </view>

            <view class="info-row">
              <text class="label">{{ t('invoice.list.invoice_amount') }}：</text>
              <text class="value amount">${{ item.total_amount || '0.00' }}</text>
            </view>

            <view class="info-row">
              <text class="label">{{ t('invoice.list.invoice_date') }}：</text>
              <text class="value">{{ formatDate(item.create_datetime) }}</text>
            </view>
          </view>

          <!-- 操作按钮区域 -->
          <view class="action-buttons" @click.stop>
            <!-- 医生端：审核按钮（仅待审核的显示） -->
            <view v-if="!isUser && item.status === 10" class="action-row">
              <button class="action-btn approve-btn" @click="handleApprove(item)">
                {{ t('invoice.list.approve') }}
              </button>
              <button class="action-btn reject-btn" @click="handleReject(item)">
                {{ t('invoice.list.reject') }}
              </button>
            </view>
          </view>

          <!-- 用户端：下载按钮（仅已开票的显示，右下角） -->
          <view v-if="isUser && item.status === 30" class="download-btn-container">
            <button class="download-btn-small" @click="handleDownload(item)">
              {{ t('invoice.list.download') }}
            </button>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="invoiceList.length === 0 && !loading" class="empty-state">
        <text class="empty-text">{{ t('invoice.list.no_data') }}</text>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <text class="loading-text">{{ t('invoice.list.loading') }}</text>
      </view>
    </view>

    <!-- 加载更多提示 -->
    <view v-if="invoiceList.length > 0" class="load-more-section">
      <view v-if="loading" class="loading-more">
        <text class="loading-text">{{ t('common.loading') }}</text>
      </view>
      <view v-else-if="hasMore" class="load-more-tip" @click="loadMore">
        <text class="tip-text">{{ t('invoice.list.load_more') }}</text>
      </view>
      <view v-else class="no-more-tip">
        <text class="tip-text">{{ t('invoice.list.no_more') }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'
  import { getInvoiceList, approveInvoice, rejectInvoice, downloadInvoice } from '@/api/medical.js'
  import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'

  const { t } = useI18n()
  const userStore = useUserStore()

  // 搜索表单
  const searchForm = ref({
    start: '',
    end: ''
  })

  // 列表数据
  const invoiceList = ref([])
  const loading = ref(false)
  const page = ref(1)
  const pageSize = ref(10)
  const hasMore = ref(true)

  // 判断是否是普通用户（医生角色ID是1，其他为普通用户）
  const isUser = computed(() => {
    return userStore.userInfo.current_role_id !== 1
  })

  // 初始化
  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('invoice.list.title')
    })
    loadData(true)
  })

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

  // 日期选择
  const onStartDateChange = e => {
    if (searchForm.value) {
      searchForm.value.start = e.detail.value
    }
  }

  const onEndDateChange = e => {
    if (searchForm.value) {
      searchForm.value.end = e.detail.value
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
      searchForm.value.start = ''
      searchForm.value.end = ''
    }
    page.value = 1
    hasMore.value = true
    loadData(true)
  }

  // 刷新列表
  const refreshList = () => {
    page.value = 1
    hasMore.value = true
    loadData(true)
  }

  // 加载数据
  const loadData = async (reset = false) => {
    if (loading.value) return
    if (!hasMore.value && !reset) return

    loading.value = true

    try {
      const params = {
        page: page.value,
        pageSize: pageSize.value
      }

      // 添加日期筛选参数
      if (searchForm.value.start) {
        params.start = searchForm.value.start
      }
      if (searchForm.value.end) {
        params.end = searchForm.value.end
      }

      const res = await getInvoiceList(params)

      if (res.code === 0 || res.code === 200) {
        const newData = res.result?.items || res.data?.items || []

        if (reset) {
          invoiceList.value = newData
        } else {
          invoiceList.value = [...invoiceList.value, ...newData]
        }

        hasMore.value = newData.length >= pageSize.value
      } else {
        uni.showToast({
          title: res.message || t('common.request_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载开票列表失败:', error)
      uni.showToast({
        title: t('common.request_failed'),
        icon: 'none'
      })
    } finally {
      loading.value = false
      uni.stopPullDownRefresh()
    }
  }

  // 加载更多
  const loadMore = () => {
    if (!loading.value && hasMore.value) {
      page.value++
      loadData(false)
    }
  }

  // 格式化日期
  const formatDate = dateStr => {
    if (!dateStr) return '-'
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  // 获取医生姓名
  const getDoctorName = doctorInfo => {
    if (!doctorInfo) return '-'
    const { name, first_name, last_name } = doctorInfo
    if (name) {
      return name
    } else if (first_name && last_name) {
      return `${last_name} ${first_name}`
    } else if (first_name) {
      return first_name
    } else if (last_name) {
      return last_name
    }
    return '-'
  }

  // 获取状态文本
  const getStatusText = status => {
    switch (status) {
      case 10: // 待审核
        return t('invoice.list.status_pending')
      case 20: // 开票中
        return t('invoice.list.status_processing')
      case 30: // 已开票
        return t('invoice.list.status_invoiced')
      case 40: // 开票失败
        return t('invoice.list.status_failed')
      default:
        return '-'
    }
  }

  // 获取状态样式类
  const getStatusClass = status => {
    switch (status) {
      case 10: // 待审核
        return 'pending'
      case 20: // 开票中
        return 'processing'
      case 30: // 已开票
        return 'invoiced'
      case 40: // 开票失败
        return 'failed'
      default:
        return ''
    }
  }

  // 点击项目
  const handleItemClick = item => {
    uni.navigateTo({
      url: `/pages/record/invoice/detail?id=${item.id}`
    })
  }

  // 下载发票（仅用户端，且仅已开票的）
  const handleDownload = item => {
    if (item.status !== 30) {
      uni.showToast({
        title: t('invoice.list.download_only_invoiced'),
        icon: 'none'
      })
      return
    }

    // 显示格式选择弹窗
    uni.showActionSheet({
      title: t('invoice.list.select_format'),
      itemList: [t('invoice.list.download_pdf'), t('invoice.list.download_word')],
      success: res => {
        const fileType = res.tapIndex === 0 ? 'pdf' : 'docx'
        downloadInvoiceFile(item.id, fileType)
      }
    })
  }

  // 下载发票文件
  const downloadInvoiceFile = async (invoiceId, fileType) => {
    uni.showLoading({
      title: t('invoice.list.downloading')
    })

    try {
      // 调用下载API，传递id和file_type参数
      const res = await downloadInvoice({
        id: invoiceId,
        file_type: fileType
      })

      if (res.code === 0 || res.code === 200) {
        // 处理下载逻辑
        const fileUrl = res.result
        if (fileUrl) {
          // 下载文件
          uni.downloadFile({
            url: fileUrl,
            success: downloadRes => {
              if (downloadRes.statusCode === 200) {
                uni.openDocument({
                  filePath: downloadRes.tempFilePath,
                  success: () => {
                    uni.showToast({
                      title: t('invoice.list.download_success'),
                      icon: 'success'
                    })
                  },
                  fail: () => {
                    uni.showToast({
                      title: t('invoice.list.file_open_failed'),
                      icon: 'none'
                    })
                  }
                })
              } else {
                uni.showToast({
                  title: t('invoice.list.download_failed'),
                  icon: 'none'
                })
              }
            },
            fail: () => {
              uni.showToast({
                title: t('invoice.list.download_failed'),
                icon: 'none'
              })
            }
          })
        } else {
          uni.showToast({
            title: t('invoice.list.invalid_file_url'),
            icon: 'none'
          })
        }
      } else {
        uni.showToast({
          title: res.message || t('invoice.list.download_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('下载失败:', error)
      uni.showToast({
        title: t('invoice.list.download_failed'),
        icon: 'none'
      })
    } finally {
      uni.hideLoading()
    }
  }

  // 医生审核通过
  const handleApprove = item => {
    uni.showModal({
      title: t('invoice.list.approve_confirm'),
      content: `${t('invoice.list.approve_confirm')} ${item.invoice_number}？`,
      success: async res => {
        if (res.confirm) {
          uni.showLoading({ title: t('invoice.list.processing') })

          try {
            const response = await approveInvoice(item.id)
            if (response.code === 0 || response.code === 200) {
              // 更新本地数据
              const index = invoiceList.value.findIndex(i => i.id === item.id)
              if (index > -1) {
                invoiceList.value[index].status = 20 // 开票中
              }

              uni.showToast({
                title: t('invoice.list.approve_success'),
                icon: 'success'
              })
            } else {
              uni.showToast({
                title: response.message || t('invoice.list.approve_failed'),
                icon: 'none'
              })
            }
          } catch (error) {
            console.error('审核失败:', error)
            uni.showToast({
              title: t('invoice.list.approve_failed'),
              icon: 'none'
            })
          } finally {
            uni.hideLoading()
          }
        }
      }
    })
  }

  // 医生审核拒绝
  const handleReject = item => {
    uni.showModal({
      title: t('invoice.list.reject_confirm'),
      content: `${t('invoice.list.reject_confirm')} ${item.invoice_number}？`,
      success: async res => {
        if (res.confirm) {
          uni.showLoading({ title: t('invoice.list.processing') })

          try {
            const response = await rejectInvoice(item.id)
            if (response.code === 0 || response.code === 200) {
              // 更新本地数据
              const index = invoiceList.value.findIndex(i => i.id === item.id)
              if (index > -1) {
                invoiceList.value[index].status = 40 // 开票失败
              }

              uni.showToast({
                title: t('invoice.list.reject_success'),
                icon: 'success'
              })
            } else {
              uni.showToast({
                title: response.message || t('invoice.list.approve_failed'),
                icon: 'none'
              })
            }
          } catch (error) {
            console.error('审核失败:', error)
            uni.showToast({
              title: t('invoice.list.approve_failed'),
              icon: 'none'
            })
          } finally {
            uni.hideLoading()
          }
        }
      }
    })
  }
</script>

<style scoped lang="scss">
  .invoice-list-container {
    min-height: 100vh;
    background: #f5f5f5;
    padding-bottom: 40rpx;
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

    .invoice-list {
      .invoice-item {
        position: relative;
        background: #fff;
        border-radius: 12rpx;
        padding: 24rpx;
        margin-bottom: 20rpx;
        box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
        transition: all 0.3s;

        .invoice-content {
          &:active {
            opacity: 0.8;
          }
        }

        .action-buttons {
          margin-top: 20rpx;
          padding-top: 20rpx;
          border-top: 1rpx solid #f0f0f0;

          .action-row {
            display: flex;
            gap: 16rpx;
            justify-content: flex-end;

            .action-btn {
              padding: 16rpx 32rpx;
              font-size: 26rpx;
              border-radius: 8rpx;
              border: none;
              transition: all 0.3s;

              &.approve-btn {
                background: #4caf50;
                color: #fff;

                &:active {
                  background: #45a049;
                }
              }

              &.reject-btn {
                background: #f44336;
                color: #fff;

                &:active {
                  background: #da190b;
                }
              }
            }
          }
        }

        // 下载按钮容器（右下角）
        .download-btn-container {
          position: absolute;
          bottom: 20rpx;
          right: 20rpx;
          z-index: 10;

          .download-btn-small {
            padding: 12rpx 20rpx;
            font-size: 22rpx;
            border-radius: 20rpx;
            border: none;
            background: #00adef;
            color: #fff;
            box-shadow: 0 2rpx 8rpx rgba(0, 173, 239, 0.3);
            transition: all 0.3s;

            &:active {
              background: #0099d9;
              transform: scale(0.95);
            }
          }
        }

        .invoice-content {
          .header-row {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 16rpx;

            .invoice-number {
              font-size: 32rpx;
              font-weight: bold;
              color: #333;
            }

            .status-badge {
              padding: 8rpx 16rpx;
              border-radius: 20rpx;
              font-size: 22rpx;

              &.pending {
                background: #fff3e0;
                color: #ff9800;
              }

              &.processing {
                background: #fff3e0;
                color: #ff9800;
              }

              &.invoiced {
                background: #e8f5e9;
                color: #4caf50;
              }

              &.failed {
                background: #ffebee;
                color: #f44336;
              }
            }
          }

          .info-row {
            display: flex;
            align-items: center;
            margin-bottom: 12rpx;
            font-size: 26rpx;

            &:last-child {
              margin-bottom: 0;
            }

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
</style>
