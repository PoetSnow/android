<template>
  <view class="container">
    <!-- 日期筛选区域 -->
    <view class="date-filter-section">
      <picker mode="date" :value="selectedDate" @change="onDateChange">
        <view class="date-filter">
          <text class="date-label">{{ t('record.report.date') }}:</text>
          <view class="date-selector">
            <text class="date-text">{{ selectedDate }}</text>
            <text class="calendar-icon">📅</text>
          </view>
        </view>
      </picker>
    </view>

    <!-- 加载状态 -->
    <view v-if="loading && reportList.length === 0" class="loading"> </view>

    <!-- 错误状态 -->
    <view v-else-if="error && reportList.length === 0" class="error">
      <text class="error-text">{{ error }}</text>
      <button class="retry-btn" @click="loadData">{{ t('common.retry') }}</button>
    </view>

    <!-- 列表区域 -->
    <view class="list-section">
      <!-- 报告列表 -->
      <view class="report-list">
        <view v-for="(report, index) in reportList" :key="report.id || index" class="report-item">
          <view class="report-content">
            <view class="report-info">
              <text class="report-id">{{ t('record.report.report_id') }} #{{ report.id }}</text>
              <text class="report-date"
                >{{ t('record.report.detection_time') }}: {{ formatDate(report.report_date) }}</text
              >
            </view>

            <!-- 操作按钮 -->
            <view class="report-actions">
              <u-button size="medium" type="primary" @click.stop="viewReport(report)">
                {{ t('record.report.view_details') }}</u-button
              >
              <u-button size="medium" @click.stop="downloadReport(report)">
                {{ t('record.report.download_report') }}
              </u-button>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="reportList.length === 0 && !loading" class="empty-state">
        <text class="empty-text">{{ t('record.report.empty') }}</text>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <text class="loading-text">{{ t('common.loading') }}</text>
      </view>
    </view>

    <!-- 加载更多提示 -->
    <view v-if="reportList.length > 0" class="load-more-section">
      <view v-if="loading" class="loading-more">
        <text class="loading-text">{{ t('common.loading') }}</text>
      </view>
      <view v-else-if="hasMore" class="load-more-tip">
        <view class="load-more-button" @click="loadMore">
          <text class="tip-text">{{ t('order_list.loadMore') }}</text>
        </view>
      </view>
      <view v-else class="no-more">
        <text class="no-more-text">{{ t('common.no_more_data') }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { onReachBottom, onPullDownRefresh } from '@dcloudio/uni-app'
  import { getDiagnoseReportList, getPDFFile } from '@/api/order.js'
  import { formatDate } from '@/utils/date.js'

  const { t, locale } = useI18n()

  // 响应式数据
  const reportList = ref([])
  const loading = ref(false)
  const error = ref('')
  const currentPage = ref(1)
  const pageSize = ref(10)
  const hasMore = ref(true)
  const loadMoreStatus = ref('more')

  // 获取当前日期字符串
  const getCurrentDateString = () => {
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  // 日期选择相关
  const selectedDate = ref(getCurrentDateString())

  // 加载数据
  const loadData = async (isRefresh = false) => {
    if (loading.value) return

    try {
      loading.value = true
      error.value = ''

      if (isRefresh) {
        currentPage.value = 1
        reportList.value = []
        hasMore.value = true
      }

      const params = {
        page: currentPage.value,
        pageSize: pageSize.value,
        date: selectedDate.value
      }

      const response = await getDiagnoseReportList(params)

      // 处理不同的响应格式
      if (response.code === 0 || response.code === 200 || response.success) {
        const data = response.result || response.data || response
        const newReports = data.items || data.list || data || []
        if (isRefresh) {
          reportList.value = newReports
        } else {
          reportList.value.push(...newReports)
        }

        // 判断是否还有更多数据
        hasMore.value = newReports.length === pageSize.value
        loadMoreStatus.value = hasMore.value ? 'more' : 'noMore'
        console.log('数据加载完成:', {
          newReportsCount: newReports.length,
          pageSize: pageSize.value,
          hasMore: hasMore.value,
          totalCount: reportList.value.length
        })
      } else {
        console.error('API返回错误:', response)
        throw new Error(response.message || '加载失败')
      }
    } catch (err) {
      console.error('加载报告列表失败:', err)
      console.error('错误详情:', {
        message: err.message,
        stack: err.stack,
        response: err.response
      })
      error.value = err.message || t('common.data_load_failed')
      loadMoreStatus.value = 'more'
    } finally {
      loading.value = false
      uni.stopPullDownRefresh()
    }
  }

  // 加载更多
  const loadMore = () => {
    console.log('触发加载更多')
    console.log('当前状态:', { hasMore: hasMore.value, loading: loading.value, currentPage: currentPage.value })

    if (hasMore.value && !loading.value) {
      currentPage.value++
      console.log('页码增加到:', currentPage.value)
      loadData(false) // 传递 false 表示不是刷新，是加载更多
    }
  }

  // 查看报告详情
  const viewReport = report => {
    console.log('查看报告详情按钮被点击')
    console.log('报告数据:', report)
    uni.navigateTo({
      url: `/pages/report/index?id=${report.id}`
    })
  }

  // 日期选择处理
  const onDateChange = e => {
    selectedDate.value = e.detail.value
    // 选择日期后自动刷新数据
    currentPage.value = 1
    hasMore.value = true
    loadData(true)
  }

  // 清空日期
  const clearDate = () => {
    selectedDate.value = getCurrentDateString()
    currentPage.value = 1
    hasMore.value = true
    loadData(true)
  }

  const downloadReport = async report => {
    console.log('下载报告按钮被点击')
    console.log('报告数据:', report)

    if (!report.id) {
      uni.showToast({
        title: t('record.report.download_failed'),
        icon: 'none'
      })
      return
    }

    // 检查网络
    uni.getNetworkType({
      success: res => {
        if (res.networkType === 'none') {
          uni.showToast({
            title: t('record.report.check_network_connection'),
            icon: 'none'
          })
          return
        }

        uni.showLoading({
          title: t('record.report.downloading'),
          mask: true
        })

        // 调用后端 API 获取 PDF URL
        getPDFFile(report.id, locale.value)
          .then(response => {
            console.log('看看', response)
            if (response && response.success && response.result) {
              const pdfUrl = response.result
              console.log('PDF URL:', pdfUrl)

              // 下载文件到本地
              uni.downloadFile({
                url: pdfUrl,
                success: res => {
                  if (res.statusCode === 200) {
                    uni.openDocument({
                      filePath: res.tempFilePath,
                      fileType: 'pdf',
                      success: () => {
                        uni.showToast({
                          title: t('record.report.download_completed'),
                          icon: 'success'
                        })
                      },
                      fail: err => {
                        console.error('打开文件失败:', err)
                        uni.showToast({
                          title: t('record.report.file_open_failed'),
                          icon: 'none'
                        })
                      }
                    })
                  } else {
                    uni.showToast({
                      title: t('record.report.download_failed'),
                      icon: 'none'
                    })
                  }
                },
                fail: err => {
                  console.error('下载失败:', err)
                  uni.showToast({
                    title: t('record.report.download_failed'),
                    icon: 'none'
                  })
                },
                complete: () => {
                  uni.hideLoading()
                }
              })
            } else {
              uni.hideLoading()
              uni.showToast({
                title: t('record.report.download_failed'),
                icon: 'none'
              })
            }
          })
          .catch(error => {
            uni.hideLoading()
            console.error('API调用失败:', error)
            let errorMessage = t('record.report.service_unavailable')
            if (error.code === 401) {
              errorMessage = t('record.report.please_login_first')
            }
            uni.showToast({
              title: errorMessage,
              icon: 'none'
            })
          })
      },
      fail: () => {
        uni.showToast({
          title: t('record.report.network_check_failed'),
          icon: 'none'
        })
      }
    })
  }

  // 页面加载时获取数据
  onMounted(() => {
    console.log('报告列表页面已加载')
    // 设置页面标题
    uni.setNavigationBarTitle({
      title: t('record.report.title')
    })
    loadData(true)
  })
  onPullDownRefresh(() => {
    currentPage.value = 1
    hasMore.value = true
    loadData(true)
  })

  onReachBottom(() => {
    if (hasMore.value && !loading.value) {
      loadMore()
    } else {
      console.log('不满足加载条件:', { hasMore: hasMore.value, loading: loading.value })
    }
  })
  // 上拉加载更多
</script>

<style scoped>
  .container {
    min-height: 100vh;
    background-color: #f5f5f5;
  }

  .container * {
    box-sizing: border-box;
  }

  /* 日期筛选区域样式 */
  .date-filter-section {
    background-color: #fff;
    padding: 20rpx 30rpx;
    margin: 20rpx;
    border-radius: 12rpx;
  }

  .date-filter {
    display: flex;
    align-items: center;
    justify-content: space-between;
    cursor: pointer;
  }

  .date-label {
    font-size: 28rpx;
    color: #333;
  }

  .date-selector {
    display: flex;
    align-items: center;
    gap: 10rpx;
  }

  .date-text {
    font-size: 28rpx;
    color: #666;
  }

  .calendar-icon {
    font-size: 24rpx;
  }

  /* 列表区域样式 */
  .list-section {
    margin: 20rpx;
  }

  /* 报告列表样式 */
  .report-list {
    background-color: #fff;
    border-radius: 12rpx;
  }

  .report-item {
    padding: 30rpx;
    border-bottom: 1rpx solid #eee;
    cursor: pointer;
  }

  .report-item:last-child {
    border-bottom: none;
  }

  .report-item:active {
    background-color: #f8f8f8;
  }

  .report-content {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
  }

  .report-info {
    display: flex;
    flex-direction: column;
    gap: 10rpx;
  }

  .report-id {
    font-size: 32rpx;
    color: #333;
    font-weight: bold;
  }

  .report-date {
    font-size: 26rpx;
    color: #666;
  }

  /* 操作按钮样式 */
  .report-actions {
    display: flex;
    gap: 20rpx;
    margin-top: 10rpx;
  }
  .report-actions button {
    flex: 1;
    padding-left: 0;
    padding-right: 0;
  }

  .view-btn {
    background-color: #007aff;
    color: white;
  }

  .download-btn {
    background-color: white;
    color: #007aff;
    border: 2rpx solid #007aff;
  }

  .download-btn:disabled {
    background-color: #f5f5f5;
    color: #ccc;
    border-color: #ccc;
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
  .tip-text {
    font-size: 28rpx;
    color: #999;
  }

  .loading-text {
    color: #007aff;
  }

  .load-more-button {
    cursor: pointer;
    padding: 10rpx 20rpx;
    border-radius: 8rpx;
    background-color: #f8f8f8;
    transition: background-color 0.3s;
  }

  .load-more-button:active {
    background-color: #e8e8e8;
  }

  /* 日期选择器样式 */
  .date-text {
    font-size: 32rpx;
    color: #333;
  }

  .calendar-icon {
    font-size: 28rpx;
  }
  .no-more {
    padding: 20rpx;
    text-align: center;
    color: #999;
    font-size: 26rpx;
  }
</style>
