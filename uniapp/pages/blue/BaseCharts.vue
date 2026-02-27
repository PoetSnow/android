<template>
  <view class="chart-container">
    <view style="width: 100%; height: 100%">
      <l-echart ref="chartRef"></l-echart>
    </view>
    <view v-if="!hasData" class="loading-placeholder">暂无数据</view>
  </view>
</template>

<script setup>
import * as echarts from "echarts";
import { ref, onMounted, watch, defineProps } from "vue";

// 1. 定义 props
const props = defineProps({
  chartData: {
    type: Array,
    default: () => [],
  },
  chartOption: {
    type: Object,
    default: () => ({}),
  },
});

const chartRef = ref(null);
let myChart = null;

// 2. 是否有数据判断
const hasData = props.chartData && props.chartData.length > 0;

// 3. 初始化图表
const initChart = async () => {
  if (!chartRef.value) return;
  myChart = await chartRef.value.init(echarts);

  const defaultOption = {
    tooltip: {
      trigger: "axis",
      axisPointer: { type: "shadow" },
      confine: true,
    },
    legend: { data: [] },
    grid: { left: 20, right: 20, bottom: 15, top: 40, containLabel: true },
    xAxis: [{ type: "value", axisLine: { lineStyle: { color: "#999" } }, axisLabel: { color: "#666" } }],
    yAxis: [
      {
        type: "category",
        axisTick: { show: false },
        data: [],
        axisLine: { lineStyle: { color: "#999" } },
        axisLabel: { color: "#666" },
        show: hasData, // 没数据隐藏 y 轴
      },
    ],
    series: [],
  };

  const finalOption = {
    ...defaultOption,
    ...props.chartOption,
    series: props.chartData,
  };

  myChart.setOption(finalOption);
};

// 4. 监听数据变化
watch(
  () => props.chartData,
  (newData) => {
    // 只有在图表实例存在时才更新
    if (myChart) {
      // 使用 setOption 只更新变化的数据部分，ECharts 会自动处理动画
      myChart.setOption({
        series: newData,
      });
    }
  },
  { deep: true }
);
onMounted(() => {
  initChart();
});
</script>

<style scoped>
.chart-container {
  width: 100%;
  height: 450rpx; /* 可通过父级样式覆盖 */
  position: relative;
}
.loading-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #999;
  font-size: 14px;
}
</style>
