<template>
  <view class="analysis-container">
    <!-- 脉象信息 -->
    <view v-if="reportData.pulse_info" class="section">
      <view class="section-header" @click="toggleSection('pulse')">
        <text class="section-title">{{ t('report.pulse_info') }}</text>
        <view class="collapse-icon" :class="{ collapsed: collapsedSections.pulse }">
          <text class="icon-text">{{ collapsedSections.pulse ? '▲' : '▼' }}</text>
        </view>
      </view>
      <view v-show="!collapsedSections.pulse" class="section-content">
        <view class="pulse-info">
          <!-- 脉象图表 -->
          <view v-if="reportData.pulse_info" class="pulse-charts">
            <!-- 左右手脉象图表 Tab -->
            <view class="tabs-container">
              <view
                class="tab-button"
                :class="{ active: activePulseHandTab === 'left' }"
                v-if="hasLeftPulseData"
                @click="activePulseHandTab = 'left'">
                {{ t('report.left_pulse') }}
              </view>
              <view
                class="tab-button"
                :class="{ active: activePulseHandTab === 'right' }"
                v-if="hasRightPulseData"
                @click="activePulseHandTab = 'right'">
                {{ t('report.right_pulse') }}
              </view>
            </view>

            <!-- 寸关尺脉象图表 -->
            <view class="chart-wrapper" v-if="activePulseHandTab === 'left' && hasLeftPulseData">
              <BaseCharts :chart-option="pulseChartConfigLeft" :chart-data="pulseChartSeriesLeft" />
            </view>
            <view class="chart-wrapper" v-if="activePulseHandTab === 'right' && hasRightPulseData">
              <BaseCharts :chart-option="pulseChartConfigRight" :chart-data="pulseChartSeriesRight" />
            </view>
          </view>

          <!-- 脉象类型标签 -->
          <view
            class="pulse-result-box"
            v-if="
              (reportData.pulse_info.left_pulse_info.details &&
                reportData.pulse_info.left_pulse_info.details.length > 0) ||
              (reportData.pulse_info.right_pulse_info.details &&
                reportData.pulse_info.right_pulse_info.details.length > 0)
            ">
            <!-- [MODIFIED] Replaced <view> with <scroll-view> for horizontal scrolling -->
            <scroll-view scroll-x="true" :show-scrollbar="false" class="tabs-container-listwrap">
              <view
                v-for="(pulse, index) in pulseTypes"
                :key="index"
                class="tab-button"
                :class="{ active: activeTabIndex === index }"
                @click="setActiveTab(index)">
                {{ pulse.label }}<text class="tab-value">{{ pulse.value }}</text>
              </view>
            </scroll-view>

            <!-- 脉象详情描述 -->
            <view class="details-container" v-if="is_doctor_show">
              <text class="details-text">{{ activePulseDetail }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 调理建议（富文本展示） -->

		<view v-if="is_doctor_show">
    <view
	
      v-if="
        reportData.pulse_info &&
        (reportData.pulse_info.left_pulse_info?.details?.length > 0 ||
          reportData.pulse_info.right_pulse_info?.details?.length > 0)
      "
      class="section">
      <view class="section-header" @click="toggleSection('suggest')">
        <text class="section-title">{{ t('report.pulse_suggest') }}</text>
        <view class="collapse-icon" :class="{ collapsed: collapsedSections.suggest }">
          <text class="icon-text">{{ collapsedSections.suggest ? '▲' : '▼' }}</text>
        </view>
      </view>
      <view v-show="!collapsedSections.suggest" class="section-content">
        <view class="suggest-content">
          <rich-text v-if="firstPulseSuggest" :nodes="firstPulseSuggest" @error="handleRichTextError"></rich-text>
          <text v-else class="no-suggest-text">{{ t('report.no_suggest') }}</text>
        </view>
      </view>
    </view>
	</view>
  </view>
  <ReportFooter />
</template>

<script setup>
  // 1. 引入 onMounted 和 onUnload (或使用 uniapp 的 onLoad)
  import { ref, computed, onMounted, watch } from 'vue'
  import { useI18n } from 'vue-i18n'
  import BaseCharts from './BaseCharts.vue'
  import ReportFooter from '@/pages/common/ReportFooter.vue'
  import { onLoad, onBackPress } from '@dcloudio/uni-app'
  import {  getRxConfig } from '@/api/common.js'

  import { getPulseDiagnosisResult } from '@/api/acupoint.js'
  const is_doctor_show = ref(true)
  const normalizeBoolean = (value) => {
    if (typeof value === 'boolean') return value
    if (typeof value === 'number') return value === 1
    if (typeof value === 'string') {
      const lower = value.trim().toLowerCase()
      return lower === '1' || lower === 'true' || lower === 'yes'
    }
    return false
  }
  const { t } = useI18n()
  // --- 状态管理 ---
  const activeTabIndex = ref(0)
  const activePulseHandTab = ref('left')
  // --- 数据处理 ---
  // 3. 将 chartData 初始化为 null，等待从缓存加载
  const reportData = ref({})
  const appointNo = ref('')
  const fromPage = ref('')

  // 折叠状态管理
  const collapsedSections = ref({
    tongue: false, // 舌诊信息
    face: false, // 面诊信息
    pulse: false, // 脉诊信息
    suggest: false // 调理建议
  })

  onLoad(option => {
    appointNo.value = option.appointNo
    fromPage.value = option.from || ''
		  getRxConfig().then(res => {
		    console.log('处方配置', res)
		    if (res.code === 200) {
		      is_doctor_show.value = normalizeBoolean(res.result?.doctor_isShow)
		    }
		    console.log('处方配置', is_doctor_show.value)
		  })

  })

  // 4. 使用 onMounted 生命周期钩子从缓存获取数据
  onMounted(async () => {
    //new VConsole()

    uni.setNavigationBarTitle({
      title: t('pulseAnalysis.title')
    })
    try {
      uni.showLoading({ title: t('common.loading') })
      const res = await getPulseDiagnosisResult(appointNo.value)
      uni.hideLoading()

      if (res && res.result) {
        reportData.value = {
          pulse_info: res.result
        }
      } else {
        uni.showToast({
          title: t('pulseAnalysis.dataLoadFailed'),
          icon: 'none'
        })
      }
    } catch (error) {
      uni.hideLoading()
      uni.showToast({
        title: t('pulseAnalysis.dataLoadFailed'),
        icon: 'none'
      })
      console.error('getPulseDiagnosisResult error:', error)
    }
  })
  // 左右手数据可用性
  const hasLeftPulseData = computed(() => !!reportData.value?.pulse_info?.left_pulse_info)
  const hasRightPulseData = computed(() => !!reportData.value?.pulse_info?.right_pulse_info)
  // 当数据加载后，设置默认显示的手部 Tab
  watch(
    () => reportData.value?.pulse_info,
    () => {
      if (hasLeftPulseData.value) {
        activePulseHandTab.value = 'left'
      } else if (hasRightPulseData.value) {
        activePulseHandTab.value = 'right'
      }
    }
  )

  /**
   * 【修改点 3】: 修改图表数据构建函数
   * - 原函数 buildPulseChartOption 返回一个完整的 option 对象。
   * - 新函数 buildPulseChartParts 返回一个包含 option (配置) 和 series (数据) 的对象。
   *   这样可以分别传递给新组件的 props。
   */
  const buildPulseChartParts = pulseSideInfo => {
    if (!pulseSideInfo) return { option: null, series: [] }

    const cunData = pulseSideInfo.cun_data || []
    const guanData = pulseSideInfo.guan_data || []
    const chiData = pulseSideInfo.chi_data || []

    const maxLength = Math.max(cunData.length, guanData.length, chiData.length)
    const xAxisData = Array.from({ length: maxLength }, (_, i) => i + 1)

    const allData = [...cunData, ...guanData, ...chiData]
    if (allData.length === 0) return { option: null, series: [] }
    const dataMin = Math.min(...allData)
    const dataMax = Math.max(...allData)
    const yMin = Math.floor(dataMin / 20) * 20 - 20
    const yMax = Math.ceil(dataMax / 20) * 20 + 20

    // 1. 定义 series 数据
    const series = [
      {
        name: t('blueIndex.legendCun'),
        type: 'line',
        smooth: true,
        smoothMonotone: 'x',
        showSymbol: false,
        symbol: 'none',
        symbolSize: 0,
        data: cunData,
        lineStyle: { color: '#ff4757', width: 1.5 },
        itemStyle: { color: '#ff4757' },
        emphasis: {
          focus: 'series',
          lineStyle: { width: 2.0 },
          showSymbol: false,
          symbol: 'none',
          symbolSize: 0
        },
        animationDuration: 2000,
        animationEasing: 'cubicOut'
      },
      {
        name: t('blueIndex.legendGuan'),
        type: 'line',
        smooth: true,
        smoothMonotone: 'x',
        showSymbol: false,
        symbol: 'none',
        symbolSize: 0,
        data: guanData,
        lineStyle: { color: '#3742fa', width: 1.5 },
        itemStyle: { color: '#3742fa' },
        emphasis: {
          focus: 'series',
          lineStyle: { width: 2.0 },
          showSymbol: false,
          symbol: 'none',
          symbolSize: 0
        },
        animationDuration: 2000,
        animationEasing: 'cubicOut'
      },
      {
        name: t('blueIndex.legendChi'),
        type: 'line',
        smooth: true,
        smoothMonotone: 'x',
        showSymbol: false,
        symbol: 'none',
        symbolSize: 0,
        data: chiData,
        lineStyle: { color: '#2ed573', width: 1.5 },
        itemStyle: { color: '#2ed573' },
        emphasis: {
          focus: 'series',
          lineStyle: { width: 2.0 },
          showSymbol: false,
          symbol: 'none',
          symbolSize: 0
        },
        animationDuration: 2000,
        animationEasing: 'cubicOut'
      }
    ]

    // 2. 定义 option 配置 (不包含 series)
    const option = {
      legend: {
        data: [
          { name: t('blueIndex.legendCun'), icon: 'circle' },
          { name: t('blueIndex.legendGuan'), icon: 'circle' },
          { name: t('blueIndex.legendChi'), icon: 'circle' }
        ],
        top: '5%',
        left: 'center',
        itemWidth: 10,
        itemHeight: 10,
        textStyle: {
          fontSize: 12,
          color: '#333'
        },
        itemGap: 30
      },
      grid: {
        left: '13%',
        right: '5%',
        bottom: '10%',
        top: '25%',
        containLabel: false
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xAxisData,
        axisLine: {
          lineStyle: { color: '#ccc', width: 1 }
        },
        axisTick: {
          show: true,
          alignWithLabel: true,
          lineStyle: { color: '#ccc' }
        },
        axisLabel: {
          interval: (index, value) => index % Math.ceil(maxLength / 10) === 0,
          color: '#666',
          fontSize: 10
        }
      },
      yAxis: {
        type: 'value',
        min: yMin,
        max: yMax,
        interval: Math.ceil((yMax - yMin) / 6),
        axisLine: {
          show: true,
          lineStyle: { color: '#ccc', width: 1 }
        },
        axisTick: {
          lineStyle: { color: '#ccc' }
        },
        axisLabel: {
          color: '#666',
          fontSize: 10
        },
        splitLine: {
          show: false
        }
      }
      // 注意：这里没有 series 属性
    }

    // 3. 返回包含 option 和 series 的对象
    return { option, series }
  }

  /**
   * 【修改点 4】: 调整计算属性以匹配新的数据结构
   * - pulseChartPartsLeft/Right 先获取包含 option 和 series 的完整对象。
   * - pulseChartConfigLeft/Right 从中提取 option 部分。
   * - pulseChartSeriesLeft/Right 从中提取 series 部分。
   */
  const pulseChartPartsLeft = computed(() => {
    if (!hasLeftPulseData.value) return { option: null, series: [] }
    return buildPulseChartParts(reportData.value.pulse_info.left_pulse_info)
  })

  const pulseChartPartsRight = computed(() => {
    if (!hasRightPulseData.value) return { option: null, series: [] }
    return buildPulseChartParts(reportData.value.pulse_info.right_pulse_info)
  })

  // 左手图表配置 (传给 :chart-option)
  const pulseChartConfigLeft = computed(() => pulseChartPartsLeft.value.option)
  // 左手图表数据 (传给 :chart-data)
  const pulseChartSeriesLeft = computed(() => pulseChartPartsLeft.value.series)

  // 右手图表配置 (传给 :chart-option)
  const pulseChartConfigRight = computed(() => pulseChartPartsRight.value.option)
  // 右手图表数据 (传给 :chart-data)
  const pulseChartSeriesRight = computed(() => pulseChartPartsRight.value.series)

  // 提取脉象类型用于渲染标签（自动选择左右手有数据的）
  const pulseTypes = computed(() => {
    const leftDetails = reportData.value?.pulse_info?.left_pulse_info?.details || []
    const rightDetails = reportData.value?.pulse_info?.right_pulse_info?.details || []

    // 优先左手，有则用左手，否则用右手
    const details = leftDetails.length > 0 ? leftDetails : rightDetails
    if (!details.length) return []

    return details.map(detail => {
      const score = detail.score || detail.pulse_type || ''
      const label = score.replace(/[0-9]/g, '') // 移除数字得到文字
      const value = score.replace(/[^0-9]/g, '') // 移除文字得到数字
      return { label, value }
    })
  })

  // 获取当前激活的脉象描述（自动选择左右手有数据的）
  const activePulseDetail = computed(() => {
    const leftDetails = reportData.value?.pulse_info?.left_pulse_info?.details || []
    const rightDetails = reportData.value?.pulse_info?.right_pulse_info?.details || []

    // 优先左手，有则用左手，否则用右手
    const details = leftDetails.length > 0 ? leftDetails : rightDetails

    if (!details.length || activeTabIndex.value >= details.length) {
      return t('pulseAnalysis.noData')
    }

    return details[activeTabIndex.value]?.pulse_condition || t('pulseAnalysis.noData')
  })

  const activePulsepulse_suggest = computed(() => {
    // 已有的安全检查，无需改动
    if (!chartData.value || !chartData.value.details || activeTabIndex.value >= chartData.value.details.length) {
      return t('pulseAnalysis.noData')
    }

    return chartData.value.details[activeTabIndex.value].pulse_suggest
  })

  // 构建脉象图表配置（寸、关、尺三线）
  const buildPulseChartOption = pulseSideInfo => {
    if (!pulseSideInfo) return null

    const cunData = pulseSideInfo.cun_data || []
    const guanData = pulseSideInfo.guan_data || []
    const chiData = pulseSideInfo.chi_data || []

    const maxLength = Math.max(cunData.length, guanData.length, chiData.length)
    const xAxisData = Array.from({ length: maxLength }, (_, i) => i + 1)

    const allData = [...cunData, ...guanData, ...chiData]
    if (allData.length === 0) return null
    const dataMin = Math.min(...allData)
    const dataMax = Math.max(...allData)
    const yMin = Math.floor(dataMin / 20) * 20 - 20
    const yMax = Math.ceil(dataMax / 20) * 20 + 20

    return {
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#ddd',
        borderWidth: 1,
        textStyle: {
          color: '#333',
          fontSize: 12
        },
        formatter: function (params) {
          let result = `<div style="font-weight: bold; margin-bottom: 8px;">${t('report.pulse_info')}</div>`
          params.forEach(param => {
            result += `<div style="display: flex; justify-content: space-between; margin: 4px 0;">
            <span style=\"color: ${param.color}; margin-right: 10px;\">●</span>
            <span style=\"margin-right: 10px;\">${param.seriesName}:</span>
            <span style=\"font-weight: bold;\">${param.value}</span>
          </div>`
          })
          return result
        }
      },
      legend: {
        data: [
          { name: t('blueIndex.legendCun'), icon: 'circle' },
          { name: t('blueIndex.legendGuan'), icon: 'circle' },
          { name: t('blueIndex.legendChi'), icon: 'circle' }
        ],
        top: '5%',
        left: 'center',
        itemWidth: 10,
        itemHeight: 10,
        textStyle: {
          fontSize: 12,
          color: '#333'
        },
        itemGap: 30
      },
      grid: {
        left: '13%',
        right: '5%',
        bottom: '10%',
        top: '25%',
        containLabel: false
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xAxisData,
        axisLine: {
          lineStyle: { color: '#ccc', width: 1 }
        },
        axisTick: {
          show: true,
          alignWithLabel: true,
          lineStyle: { color: '#ccc' }
        },
        axisLabel: {
          interval: (index, value) => index % Math.ceil(maxLength / 10) === 0,
          color: '#666',
          fontSize: 10
        }
      },
      yAxis: {
        type: 'value',
        min: yMin,
        max: yMax,
        interval: Math.ceil((yMax - yMin) / 6),
        axisLine: {
          show: true,
          lineStyle: { color: '#ccc', width: 1 }
        },
        axisTick: {
          lineStyle: { color: '#ccc' }
        },
        axisLabel: {
          color: '#666',
          fontSize: 10
        },
        splitLine: {
          show: false
        }
      },
      series: [
        {
          name: t('blueIndex.legendCun'),
          type: 'line',
          smooth: true,
          smoothMonotone: 'x',
          showSymbol: false,
          symbol: 'none',
          symbolSize: 0,
          data: cunData,
          lineStyle: { color: '#ff4757', width: 1.5 },
          itemStyle: { color: '#ff4757' },
          emphasis: {
            focus: 'series',
            lineStyle: { width: 2.0 },
            showSymbol: false,
            symbol: 'none',
            symbolSize: 0
          },
          animationDuration: 2000,
          animationEasing: 'cubicOut'
        },
        {
          name: t('blueIndex.legendGuan'),
          type: 'line',
          smooth: true,
          smoothMonotone: 'x',
          showSymbol: false,
          symbol: 'none',
          symbolSize: 0,
          data: guanData,
          lineStyle: { color: '#3742fa', width: 1.5 },
          itemStyle: { color: '#3742fa' },
          emphasis: {
            focus: 'series',
            lineStyle: { width: 2.0 },
            showSymbol: false,
            symbol: 'none',
            symbolSize: 0
          },
          animationDuration: 2000,
          animationEasing: 'cubicOut'
        },
        {
          name: t('blueIndex.legendChi'),
          type: 'line',
          smooth: true,
          smoothMonotone: 'x',
          showSymbol: false,
          symbol: 'none',
          symbolSize: 0,
          data: chiData,
          lineStyle: { color: '#2ed573', width: 1.5 },
          itemStyle: { color: '#2ed573' },
          emphasis: {
            focus: 'series',
            lineStyle: { width: 2.0 },
            showSymbol: false,
            symbol: 'none',
            symbolSize: 0
          },
          animationDuration: 2000,
          animationEasing: 'cubicOut'
        }
      ]
    }
  }

  const pulseChartOptionLeft = computed(() => {
    if (!hasLeftPulseData.value) return null
    return buildPulseChartOption(reportData.value.pulse_info.left_pulse_info)
  })

  const pulseChartOptionRight = computed(() => {
    if (!hasRightPulseData.value) return null
    return buildPulseChartOption(reportData.value.pulse_info.right_pulse_info)
  })
  // 切换折叠状态
  const toggleSection = sectionKey => {
    collapsedSections.value[sectionKey] = !collapsedSections.value[sectionKey]
  }
  // --- 方法 ---
  function setActiveTab(index) {
    activeTabIndex.value = index
  }
  // 清理HTML内容，移除Office特有的标签
  const cleanHtml = html => {
    if (!html) return ''

    return (
      html
        // 移除Office特有的标签
        .replace(/<o:[^>]*>/g, '')
        .replace(/<\/o:[^>]*>/g, '')
        // 移除Word特有的注释
        .replace(/<!--\[if[^>]*>.*?<!\[endif\]-->/g, '')
        // 移除MsoNormal类名，保留p标签
        .replace(/class="MsoNormal"/g, '')
        // 移除font标签，保留内容
        .replace(/<font[^>]*>/g, '')
        .replace(/<\/font>/g, '')
        // 移除span标签，保留内容
        .replace(/<span[^>]*>/g, '')
        .replace(/<\/span>/g, '')
        // 移除b标签，保留内容
        .replace(/<b[^>]*>/g, '<strong>')
        .replace(/<\/b>/g, '</b>')
        // 移除h3标签，保留内容
        .replace(/<h3[^>]*>/g, '<h3>')
        .replace(/<\/h3>/g, '</h3>')
        // 清理多余的空白字符
        .replace(/\s+/g, ' ')
        // 清理多余的换行
        .replace(/\n+/g, '\n')
        // 确保HTML结构完整
        .replace(/<p[^>]*>\s*<\/p>/g, '') // 移除空段落
        .trim()
    )
  }

  // 获取第一个脉象建议（富文本，自动选择左右手有数据的）
  const firstPulseSuggest = computed(() => {
    const leftDetails = reportData.value?.pulse_info?.left_pulse_info?.details || []
    const rightDetails = reportData.value?.pulse_info?.right_pulse_info?.details || []

    // 优先左手，有则用左手，否则用右手
    const details = leftDetails.length > 0 ? leftDetails : rightDetails

    if (!details.length) {
      return null
    }

    const suggest = details[0]?.pulse_suggest || ''
    const cleanedSuggest = cleanHtml(suggest)

    return cleanedSuggest
  })

  // 处理富文本渲染错误
  const handleRichTextError = error => {
    console.error('Rich text rendering error:', error)
    // 如果富文本渲染失败，可以尝试显示纯文本
    uni.showToast({
      title: t('report.render_error'),
      icon: 'none',
      duration: 2000
    })
  }

  const openExternalLink = url => {
    // #ifdef H5
    window.open(url, '_blank')
    // #endif
    // #ifdef APP-PLUS
    plus.runtime.openURL(url)
    // #endif
    // #ifdef MP-WEIXIN
    uni.setClipboardData({
      data: url,
      success: () => {
        uni.showToast({
          title: t('common.copy_success') || 'Link copied',
          icon: 'none'
        })
      }
    })
    // #endif
  }


  onBackPress(options => {
    if (options.from === 'navigateBack') {
      console.log('PulseAnalysis: onBackPress from navigateBack, returning false.')
      return false // **关键：让 navigateBack 完成它的页面弹出操作**
    }
    handleGoBack()
    return true // 阻止系统默认返回
  })
  function handleGoBack() {
    if (fromPage.value === 'device') {
      // 从设备页面过来，直接返回首页
      // 在你的第三个页面中，将 uni.switchTab 替换为 uni.reLaunch

      uni.reLaunch({ url: '/pages/index/index' })
    } else {
      // 正常返回上一页
      uni.navigateBack()
    }
  }
</script>

<style lang="scss" scoped>
  page {
    background-color: #f0f0f0;
  }

  .analysis-container {
    padding: 20rpx;

    background-color: #f0f0f0;
    .section {
      background-color: white;
      border-radius: 10px;
      padding: 20px;
      margin-bottom: 15px;
      border: 1px solid #eee;

      .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        border-bottom: 1px solid #eee;
        padding-bottom: 10px;
        margin-bottom: 15px;
        cursor: pointer;
        user-select: none;

        .section-title {
          font-size: 18px;
          font-weight: bold;
          color: #333;
        }

        .collapse-icon {
          width: 24px;
          height: 24px;
          display: flex;
          align-items: center;
          justify-content: center;
          border-radius: 50%;
          background-color: #f5f5f5;
          transition: all 0.3s ease;

          .icon-text {
            font-size: 12px;
            color: #666;
            transition: transform 0.3s ease;
          }

          &.collapsed {
            .icon-text {
              transform: rotate(180deg);
            }
          }

          &:hover {
            background-color: #e9e9e9;
          }
        }
      }

      .section-content {
        transition: all 0.3s ease;
      }
    }
  }

  // 仿写顶部导航栏
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20rpx;
    background-color: #f8f8f8;
    border-bottom: 1rpx solid #eee;

    .back-button {
      font-size: 44rpx;
      color: #333;
      font-weight: bold;
    }

    .title {
      font-size: 34rpx;
      font-weight: bold;
      color: #000;
    }

    .right-icons {
      display: flex;
      align-items: center;
      gap: 30rpx;

      .icon-item {
        font-size: 40rpx;
        font-weight: bold;
      }

      .camera {
        width: 40rpx;
        height: 40rpx;
        border: 4rpx solid #000;
        border-radius: 50%;
        position: relative;

        &::after {
          content: '';
          position: absolute;
          top: 50%;
          left: 50%;
          transform: translate(-50%, -50%);
          width: 16rpx;
          height: 16rpx;
          background-color: #000;
          border-radius: 50%;
        }
      }
    }
  }

  .pulse-info {
    .pulse-charts {
      margin-bottom: 20px;

      .chart-wrapper {
        width: 100%;
        background-color: #fff;
        border-radius: 10px;
        margin-bottom: 15px;
        padding: 5px;
        box-sizing: border-box;
        border: 1px solid #eee;
      }
    }

    .pulse-result-box {
      background-color: #fff;
      border-radius: 10px;
      margin-bottom: 20px;
      padding: 20px;
      border: 1px solid #eee;
      padding-top: 10px;

      // [ADDED] Styles for the scrollable tabs
      // [MODIFIED] TARGET THE SCROLL-VIEW SPECIFICALLY
      // This rule will only apply to the scrollable tabs for pulse types.
      scroll-view.tabs-container-listwrap {
        // 1. Reset display property from the global style
        display: flex;
        justify-content: space-between; // Not needed without flex

        // 2. Key property to prevent inline-block elements from wrapping to the next line
        white-space: nowrap;

        // 3. Hide the scrollbar in Webkit browsers (H5).
        &::-webkit-scrollbar {
          display: none;
          width: 0;
          height: 0;
        }

        // 4. Style the children for horizontal layout
        .tab-button {
          // Key property to make elements sit side-by-side
          display: inline-block;
          // Add some horizontal spacing between tabs
          margin: 0px;
        }
      }
    }

    .tabs-container {
      display: flex;
      justify-content: space-around;
      border-bottom: 2px solid #f0f0f0;
      padding-bottom: 15px;
      margin-bottom: 15px;
    }

    .tab-button {
      padding: 8px 12px;
      font-size: 14px;
      color: #888;
      border-radius: 6px;
      background-color: transparent;
      transition: all 0.3s;
      border-bottom: 4px solid transparent;
      font-weight: 500;
      cursor: pointer;

      &.active {
        color: #333;
        border-bottom-color: #4e7afb;
        font-weight: bold;
      }

      .tab-value {
        font-size: 12px;
        margin-left: 2px;
      }
    }

    .details-container {
      padding-top: 10px;

      .details-text {
        font-size: 14px;
        line-height: 1.6;
        color: #666;
        text-align: justify;
      }
    }

    .suggest-content {
      padding-top: 10px;

      :deep(p) {
        margin: 8px 0;
        line-height: 1.6;
        color: #333;
      }

      :deep(strong) {
        font-weight: bold;
        color: #1296db;
      }

      :deep(em) {
        font-style: italic;
        color: #666;
      }

      :deep(ul),
      :deep(ol) {
        margin: 8px 0;
        padding-left: 20px;
      }

      :deep(li) {
        margin: 4px 0;
        line-height: 1.5;
      }

      :deep(h1),
      :deep(h2),
      :deep(h3),
      :deep(h4),
      :deep(h5),
      :deep(h6) {
        margin: 12px 0 8px 0;
        color: #333;
        font-weight: bold;
      }

      :deep(blockquote) {
        margin: 10px 0;
        padding: 10px 15px;
        background-color: #f8f9fa;
        border-left: 4px solid #1296db;
        border-radius: 4px;
      }

      :deep(code) {
        background-color: #f1f3f4;
        padding: 2px 6px;
        border-radius: 3px;
        font-family: 'Courier New', monospace;
        font-size: 12px;
      }

      :deep(a) {
        color: #1296db;
        text-decoration: none;

        &:hover {
          text-decoration: underline;
        }
      }

      .no-suggest-text {
        color: #999;
        font-style: italic;
        text-align: center;
        padding: 20px 0;
      }
    }

    .pulse-data {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 10px;

      .data-item {
        background-color: #f8f9fa;
        border-radius: 5px;
        padding: 10px;
        text-align: center;

        .data-label {
          display: block;
          font-size: 12px;
          color: #666;
          margin-bottom: 5px;
        }

        .data-value {
          display: block;
          font-size: 16px;
          font-weight: bold;
          color: #333;
        }
      }
    }
  }

  .tabs-container {
    display: flex;
    justify-content: space-around;
    border-bottom: 2rpx solid #f0f0f0;
    padding-bottom: 20rpx;
    margin-bottom: 20rpx;
  }

  .tab-button {
    padding: 8px 12px;
    font-size: 14px;
    color: #888;
    border-radius: 6px;
    background-color: transparent;
    transition: all 0.3s;
    border-bottom: 4px solid transparent;
    font-weight: 500;
    cursor: pointer;

    &.active {
      color: #333;
      border-bottom-color: #4e7afb;
      font-weight: bold;
    }

    .tab-value {
      font-size: 12px;
      margin-left: 2px;
    }
  }

  .details-container {
    padding-top: 10rpx;

    .details-text {
      font-size: 28rpx;
      line-height: 1.7;
      color: #666;
      text-align: justify;
    }
    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #1296db;
      margin: 10px 0;
      margin-top: 30px;
    }
  }

</style>
