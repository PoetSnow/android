<template>
  <view class="device-container">
    <view class="content-box">
      <view class="chart-wrapper">
        <template v-if="hasChartData">
          <l-echart :chart-option="computedChartOption" :chart-data="computedChartData" />
        </template>
        <template v-else>
          <view class="no-data-text">
            {{ getNoDataText }}
          </view>
        </template>
      </view>
    </view>
    <view class="button-group">
      <u-button size="medium" class="btn btn-blue" @tap="startMonitoring" :disabled="isConnecting || isMonitoring || allMeasurementsDone">
        {{ getStartButtonText }}
      </u-button>
      <u-button size="medium" class="btn btn-red" @tap="stopMonitoring" :disabled="!isMonitoring">
        {{ t("blueIndex.stopMonitoring") }}
      </u-button>
      <u-button size="medium" class="btn btn-orange" @tap="handleViewResults">
        {{ t("blueIndex.viewResults") }}
      </u-button>
    </view>
  </view>
</template>

<script setup>
import { ref, onUnmounted, reactive, computed, onMounted } from "vue";
import { useI18n } from "vue-i18n";
import lEchart from "./BaseCharts.vue";
import { onLoad } from "@dcloudio/uni-app"; // [新增] 引入 onLoad
import { pulse_diagnosis } from "@/api/acupoint.js";
import { bleStore } from "@/utils/ble-store";

const { t } = useI18n();

// ------------------ 数据解析器（保持原样） ------------------
class BLEDataParser14Channel {
  // ... (内部代码未改变，为简洁省略)
  constructor() {
    this.FRAME_DATA_COUNT = 14;
    this.DATA_BYTES_PER_CHANNEL = 2;
    this.SEPARATOR_BYTE = 0x2c;
    this.BYTES_PER_FRAME = this.FRAME_DATA_COUNT * (this.DATA_BYTES_PER_CHANNEL + 1);
    this.CHANNEL_NAMES = [
      "通道1",
      "通道2",
      "通道3",
      "通道4",
      "通道5",
      "通道6",
      "通道7",
      "通道8",
      "通道9",
      "通道10",
      "通道11",
      "通道12",
      "气囊气压",
      "电压",
    ];
  }
  parseFrame(bytes) {
    const result = { success: false, error: null, data: null, hex: null, raw: bytes, timestamp: Date.now() };
    try {
      result.hex = this.bytesToHexString(bytes);
      if (bytes.length !== this.BYTES_PER_FRAME) {
        result.error = `数据长度不正确，期望${this.BYTES_PER_FRAME}字节，实际${bytes.length}字节`;
        return result;
      }
      const parsedData = this.parseDataFrame(bytes);
      if (parsedData) {
        result.success = true;
        result.data = parsedData;
      } else {
        result.error = "数据解析失败";
      }
    } catch (error) {
      result.error = `解析异常: ${error.message}`;
    }
    return result;
  }
  parseDataFrame(bytes) {
    const data = {};
    let offset = 0;
    try {
      for (let i = 0; i < this.FRAME_DATA_COUNT; i++) {
        if (offset + this.DATA_BYTES_PER_CHANNEL + 1 > bytes.length) {
          throw new Error(`数据长度不足，无法解析第${i + 1}个数据`);
        }
        const dataBytes = bytes.slice(offset, offset + this.DATA_BYTES_PER_CHANNEL);
        const value = this.bytesToInt16BigEndian(dataBytes);
        const separator = bytes[offset + this.DATA_BYTES_PER_CHANNEL];
        const channelName = this.CHANNEL_NAMES[i];
        data[channelName] = { value, rawBytes: dataBytes, hexValue: this.bytesToHexString(dataBytes), separator, index: i + 1 };
        offset += this.DATA_BYTES_PER_CHANNEL + 1;
      }
      return data;
    } catch (error) {
      console.error("解析数据帧内容失败:", error.message);
      return null;
    }
  }
  bytesToInt16BigEndian(bytes) {
    if (bytes.length !== 2) throw new Error("需要2个字节来转换为16位整数");
    return (bytes[0] << 8) | bytes[1];
  }
  bytesToHexString(bytes, separator = " ") {
    return Array.from(bytes)
      .map((b) => b.toString(16).padStart(2, "0").toUpperCase())
      .join(separator);
  }
  convertToOriginalFormat(data) {
    if (!data) return "";
    const values = [];
    for (let i = 1; i <= 12; i++) {
      values.push(data[`通道${i}`]?.value || 0);
    }
    values.push(data["气囊气压"]?.value || 0);
    values.push(data["电压"]?.value || 0);
    return values.join(",");
  }
}
const dataParser = new BLEDataParser14Channel();
// ------------------ end 解析器 ------------------

// 状态
const isConnecting = ref(false);
const isMonitoring = ref(false);
const connectionStatus = ref("disconnected");
const connectionStatusText = ref(t("blueIndex.statusUnconnected"));

// 新增左右手测量状态
const currentMeasurementHand = ref("left"); // "left" 或 "right"
const isLeftHandDataComplete = ref(false);
const isRightHandDataComplete = ref(false);
const allMeasurementsDone = computed(() => isLeftHandDataComplete.value && isRightHandDataComplete.value);

// BLE 相关
const connectedDevice = ref(null); // 改为 ref
let notifyCharacteristicId = null;
let writeCharacteristicId = null;
let serviceId = null;
const deviceId = ref(null); // 改为 ref
let dataBuffer = new Uint8Array(0);
const COMM_SERVICE_UUID = "0000fff0-0000-1000-8000-00805f9b34fb";
const NOTIFY_CHARACTERISTIC_UUID = "0000fff1-0000-1000-8000-00805f9b34fb";
const WRITE_CHARACTERISTIC_UUID = "0000fff2-0000-1000-8000-00805f9b34fb";
const leftHandReceivedData = ref([]);
const rightHandReceivedData = ref([]);

const MONITORING_DURATION_SECONDS = 70; // 总监测时长（秒）
const CHART_SAMPLE_INTERVAL = 1000; // 图表采样间隔（毫秒）
const TOTAL_DATA_POINTS = (MONITORING_DURATION_SECONDS * 1000) / CHART_SAMPLE_INTERVAL;

const currentDataIndex = ref(0);

let lastChartSampleTime = 0;
let initialDataTimeoutId = null;

const chartSeriesData = reactive({
  data0: [],
  data1: [],
  data2: [],
});
const chartCategories = reactive({ data: [] });

const hasChartData = computed(() => chartSeriesData.data0.length > 0);

const computedChartData = computed(() => [
  { name: t("blueIndex.legendCun"), type: "line", smooth: true, showSymbol: false, data: chartSeriesData.data0, animation: true },
  { name: t("blueIndex.legendGuan"), type: "line", smooth: true, showSymbol: false, data: chartSeriesData.data1, animation: true },
  { name: t("blueIndex.legendChi"), type: "line", smooth: true, showSymbol: false, data: chartSeriesData.data2, animation: true },
]);

const computedChartOption = computed(() => {
  return {
    legend: { data: computedChartData.value.map((s) => s.name), top: "5%", left: "center", textStyle: { color: "#333" }, selectedMode: false }, // 关键，允许点击隐藏/显示线条 },
    grid: { left: "7%", right: "7%", bottom: "12%", top: "22%", containLabel: true },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: chartCategories.data,
      axisLine: { show: true },
      axisTick: { show: false },
      axisLabel: { show: false },
    },
    yAxis: [
      {
        type: "value",
        position: "left",
        min: 0,
        max: 5000,
        interval: 1000,
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: "#666" },
        splitLine: { show: true, lineStyle: { type: "dashed", color: "#eee" } },
      },
    ],
    tooltip: {
      trigger: "axis",
      axisPointer: { animation: false },
      backgroundColor: "rgba(50,50,50,0.7)",
      padding: [10, 15],
      textStyle: { color: "#fff", fontSize: 12 },
    },
  };
});
// [新增] onLoad 生命周期函数
onLoad((options) => {
  if (options.device) {
    try {
      console.log("收到页面参数", options.device);
      // 解析从 URL 传来的设备信息
      const device = JSON.parse(decodeURIComponent(options.device));
      if (device && device.deviceId) {
        // 在页面加载早期就设置好这些关键变量
        connectedDevice.value = device;
        deviceId.value = device.deviceId;

        // 同时也可以更新 bleStore，确保全局状态一致
        bleStore.setActiveDevice(device);

        console.log("设备信息已通过 onLoad 加载:", connectedDevice.value);
      }
    } catch (e) {
      console.error("解析设备信息失败:", e);
    }
  }
});

const initChartData = () => {
  console.log(`初始化图表，总点数: ${TOTAL_DATA_POINTS}`);
  currentDataIndex.value = 0;
  chartCategories.data = Array.from({ length: TOTAL_DATA_POINTS }, (_, i) => i);
  chartSeriesData.data0 = new Array(TOTAL_DATA_POINTS).fill(null);
  chartSeriesData.data1 = new Array(TOTAL_DATA_POINTS).fill(null);
  chartSeriesData.data2 = new Array(TOTAL_DATA_POINTS).fill(null);
};

const processAndDisplayData = (values) => {
  const idx = currentDataIndex.value;

  if (idx >= TOTAL_DATA_POINTS) {
    console.warn(`数据点索引 (${idx}) 已超出图表总点数 (${TOTAL_DATA_POINTS})。`);
    return;
  }

  chartSeriesData.data0[idx] = values[0];
  chartSeriesData.data1[idx] = values[1];
  chartSeriesData.data2[idx] = values[2];

  currentDataIndex.value++;
};

function debounce(func, delay) {
  let timeout;
  const debounced = function (...args) {
    clearTimeout(timeout);
    timeout = setTimeout(() => func.apply(this, args), delay);
  };
  debounced.cancel = function () {
    clearTimeout(timeout);
  };
  return debounced;
}

// 修改防抖函数，根据当前测量手设置完成状态
const debouncedStopMonitoring = debounce(() => {
  if (currentMeasurementHand.value === "left") {
    isLeftHandDataComplete.value = true;
    // 弹出提示框，而不是直接停止，等待用户确认开始右手
    stopMonitoring(); // 停止监测但不要弹toast，等待用户点击确认
    uni.showModal({
      title: t("blueIndex.nextStep"),
      content: t("blueIndex.promptStartRightHand"),
      showCancel: false,
      confirmText: t("blueIndex.ok"),
      success: (res) => {
        if (res.confirm) {
          // 用户选择重试
          confirmStartRightHand();
        }
      },
    });
  } else {
    isRightHandDataComplete.value = true;
    uni.showToast({ title: t("blueIndex.rightHandDataFinished"), icon: "none" });
    stopMonitoring();
  }
}, 1000);

const stringToArrayBuffer = (str) => {
  const u8 = new Uint8Array(str.length);
  for (let i = 0; i < str.length; i++) u8[i] = str.charCodeAt(i);
  return u8.buffer;
};

const startMonitoring = async () => {
  if (isMonitoring.value) return;
  if (!connectedDevice.value || !deviceId.value) {
    uni.showToast({ title: t("blueIndex.deviceNotConnected"), icon: "none" });
    return;
  }
  if (allMeasurementsDone.value) {
    uni.showToast({ title: t("blueIndex.allMeasurementsCompleted"), icon: "none" });
    return;
  }

  isConnecting.value = true;
  initChartData();
  dataBuffer = new Uint8Array(0);
  lastChartSampleTime = 0;

  try {
    if (!serviceId || !notifyCharacteristicId || !writeCharacteristicId) {
      console.log("设备的", deviceId);
      const servicesResult = await uni.getBLEDeviceServices({ deviceId: deviceId.value });
      if (!servicesResult || !Array.isArray(servicesResult.services)) throw new Error("getBLEDeviceServices 返回异常");
      const targetService = servicesResult.services.find((s) => (s.uuid || "").toLowerCase() === COMM_SERVICE_UUID);
      if (!targetService) throw new Error("未找到指定的蓝牙服务 (FFF0)");
      serviceId = targetService.uuid;

      const characteristicsResult = await uni.getBLEDeviceCharacteristics({ deviceId: deviceId.value, serviceId });
      let notifyChar = characteristicsResult.characteristics.find((c) => (c.uuid || "").toLowerCase() === NOTIFY_CHARACTERISTIC_UUID);
      let writeChar = characteristicsResult.characteristics.find((c) => (c.uuid || "").toLowerCase() === WRITE_CHARACTERISTIC_UUID);
      if (!notifyChar || !notifyChar.properties?.notify)
        notifyChar = characteristicsResult.characteristics.find((c) => c.properties && c.properties.notify);
      if (!writeChar || !(writeChar.properties && (writeChar.properties.write || writeChar.properties.writeWithoutResponse)))
        writeChar = characteristicsResult.characteristics.find((c) => c.properties && (c.properties.write || c.properties.writeWithoutResponse));

      if (!notifyChar) throw new Error("未找到支持 notify 的特征值");
      if (!writeChar) throw new Error("未找到支持 write 的特征值");

      notifyCharacteristicId = (notifyChar.uuid || "").toLowerCase();
      writeCharacteristicId = (writeChar.uuid || "").toLowerCase();
    }

    await uni.notifyBLECharacteristicValueChange({ deviceId: deviceId.value, serviceId, characteristicId: notifyCharacteristicId, state: true });
    uni.onBLECharacteristicValueChange(handleCharacteristicValueChanged);

    const startCommand = "mode=3\r\n";
    await writeCommand(deviceId.value, serviceId, writeCharacteristicId, startCommand);
    console.log("已发送开始命令:", startCommand);

    isMonitoring.value = true;
    uni.showToast({
      title: currentMeasurementHand.value === "left" ? t("blueIndex.monitoringLeft") : t("blueIndex.monitoringRight"),
      icon: "success",
    });

    initialDataTimeoutId = setTimeout(() => {
      if (isMonitoring.value) {
        console.error("启动后12秒内未收到任何数据，自动停止监测。");
        uni.showToast({ title: t("blueIndex.deviceNoResponse"), icon: "none" });
        stopMonitoring();
      }
    }, 12000);
  } catch (error) {
    console.error("启动监测失败:", error);
    uni.showToast({ title: t("blueIndex.operationFailed", [error.message || error.errMsg || "Unknown error"]), icon: "none" });
    isMonitoring.value = false;
  } finally {
    isConnecting.value = false;
  }
};

async function writeCommand(deviceId, serviceId, characteristicId, command) {
  const buffer = stringToArrayBuffer(command);
  await new Promise((resolve) => setTimeout(resolve, 800)); // sleep
  return new Promise((resolve, reject) => {
    uni.writeBLECharacteristicValue({ deviceId, serviceId, characteristicId, value: buffer, success: resolve, fail: reject });
  });
}

const stopMonitoring = async () => {
  if (!isMonitoring.value) return;
  if (initialDataTimeoutId) {
    clearTimeout(initialDataTimeoutId);
    initialDataTimeoutId = null;
  }
  debouncedStopMonitoring.cancel();
  isMonitoring.value = false;

  try {
    if (deviceId.value && serviceId && writeCharacteristicId) {
      const stopCommand = "mode=0\r\n";
      try {
        await writeCommand(deviceId.value, serviceId, writeCharacteristicId, stopCommand);
        console.log("已发送停止命令:", stopCommand);
      } catch (e) {
        console.warn("发送停止命令失败:", e);
      }
    }
  } catch (error) {
    console.error("停止监测过程中发生错误:", error);
    uni.showToast({ title: t("blueIndex.stopFailed", [error.message || error]), icon: "none" });
  }
};

const handleCharacteristicValueChanged = (res) => {
  const value = new Uint8Array(res.value || res.value.buffer || []);

  if (initialDataTimeoutId) {
    clearTimeout(initialDataTimeoutId);
    initialDataTimeoutId = null;
  }

  const newBuffer = new Uint8Array(dataBuffer.length + value.length);
  newBuffer.set(dataBuffer);
  newBuffer.set(value, dataBuffer.length);
  dataBuffer = newBuffer;

  while (dataBuffer.length >= dataParser.BYTES_PER_FRAME) {
    const frameBytes = dataBuffer.slice(0, dataParser.BYTES_PER_FRAME);
    const result = dataParser.parseFrame(frameBytes);
    if (result.success) {
      const lineString = dataParser.convertToOriginalFormat(result.data);
      if (currentMeasurementHand.value === "left") {
        leftHandReceivedData.value.push(lineString);
      } else {
        rightHandReceivedData.value.push(lineString);
      }
      const values = [result.data["通道1"]?.value || 0, result.data["通道4"]?.value || 0, result.data["通道7"]?.value || 0];

      const now = Date.now();
      if (now - lastChartSampleTime >= CHART_SAMPLE_INTERVAL) {
        lastChartSampleTime = now;
        processAndDisplayData(values);
      }
    } else {
      console.warn(`[数据丢弃] 解析失败: ${result.error}`);
    }
    dataBuffer = dataBuffer.slice(dataParser.BYTES_PER_FRAME);
  }
  debouncedStopMonitoring();
};

const confirmStartRightHand = () => {
  currentMeasurementHand.value = "right";
  initChartData(); // 清空图表准备显示右手数据
};

const handleViewResults = async () => {
  if (!allMeasurementsDone.value) {
    uni.showToast({ title: t("blueIndex.completeBothHands"), icon: "none" });
    return;
  }
  if (isMonitoring.value) {
    uni.showToast({ title: t("blueIndex.stopBeforeUpload"), icon: "none" });
    return;
  }

  uni.showLoading({ title: t("blueIndex.uploading") });
  try {
    const payload = {
      left_data: leftHandReceivedData.value, // 左手数据
      right_data: rightHandReceivedData.value, // 右手数据
    };

    // Attempt to upload both hands' data together
    const uploadResult = await pulse_diagnosis(payload);

    uni.hideLoading();

    if (uploadResult.code === 200) {
      uni.showToast({ title: t("blueIndex.uploadSuccess"), icon: "success" });
      if (uploadResult.result && (uploadResult.result.left_status == "000" || uploadResult.result.right_status === "000")) {
        uni.navigateTo({
          url: `/pages/blue/PulseAnalysis?appointNo=${uploadResult.result.appoint_no}&from=device`,
        });
      } else {
        uni.showToast({ title: "请重新检测", icon: "none" });
      }
    } else {
      throw new Error(`HTTP 错误 ${uploadResult.statusCode} 或 ${uploadResult.msg}`);
    }
  } catch (e) {
    uni.hideLoading();
    uni.showToast({ title: t("blueIndex.uploadFailed"), icon: "none" });
    console.error("处理查看结果并上传数据失败:", e);
  }
};

const closeBLEConnection = async () => {
  if (deviceId) {
    if (notifyCharacteristicId) {
      try {
        await uni.notifyBLECharacteristicValueChange({ deviceId, serviceId, characteristicId: notifyCharacteristicId, state: false });
      } catch (e) {
        console.warn("停止通知失败:", e.message);
      }
    }
    try {
      await uni.closeBLEConnection({ deviceId });
    } catch (e) {
      console.warn("关闭BLE连接失败:", e.message);
    }
  }
  resetBluetoothState();
};

const onDisconnected = (res) => {
  if (res.deviceId !== deviceId) return;
  if (!isMonitoring.value) {
    resetBluetoothState();
    return;
  }
  debouncedStopMonitoring.cancel();
  uni.showToast({ title: t("blueIndex.connectionInterrupted"), icon: "none" });
  resetBluetoothState();
  connectionStatus.value = "error";
  connectionStatusText.value = t("blueIndex.statusInterrupted");
};

const resetBluetoothState = () => {
  isConnecting.value = false;
  isMonitoring.value = false;
  connectionStatus.value = "disconnected";
  connectionStatusText.value = t("blueIndex.statusUnconnected");
  connectedDevice.value = null;
  deviceId = null;
  serviceId = null;
  notifyCharacteristicId = null;
  writeCharacteristicId = null;
  dataBuffer = new Uint8Array(0);
};

// 根据状态显示不同的按钮文本
const getStartButtonText = computed(() => {
  if (isMonitoring.value) {
    return currentMeasurementHand.value === "left" ? t("blueIndex.monitoringLeft") : t("blueIndex.monitoringRight");
  } else if (allMeasurementsDone.value) {
    return t("blueIndex.allDone");
  } else {
    return currentMeasurementHand.value === "left" ? t("blueIndex.startMonitoringLeft") : t("blueIndex.startMonitoringRight");
  }
});

const getNoDataText = computed(() => {
  if (isMonitoring.value) {
    return t("blueIndex.receivingData");
  } else if (currentMeasurementHand.value === "left" && !isLeftHandDataComplete.value) {
    return t("blueIndex.clickToMonitorLeft");
  } else if (currentMeasurementHand.value === "right" && !isRightHandDataComplete.value) {
    return t("blueIndex.clickToMonitorRight");
  } else if (allMeasurementsDone.value) {
    return t("blueIndex.allMeasurementsCompleted");
  }
  return t("blueIndex.clickToMonitor");
});

onMounted(() => {
  uni.setNavigationBarTitle({ title: t("blueIndex.title") });

  // [修改] onMounted 中的逻辑现在作为一种验证和补充
  // 主要的数据源来自 onLoad
  if (!connectedDevice.value || !deviceId.value) {
    // 如果 onLoad 没能成功获取设备，再尝试从 store 中获取作为备用方案
    const deviceFromStore = bleStore.getActiveDevice();
    if (deviceFromStore && deviceFromStore.deviceId) {
      connectedDevice.value = deviceFromStore;
      deviceId.value = deviceFromStore.deviceId;
    } else {
      // 如果都没有，说明真的出错了
      uni.showToast({ title: t("blueIndex.connectDeviceInList"), icon: "none" });
      // 可以考虑返回上一页
      // uni.navigateBack();
      return;
    }
  }

  connectionStatusText.value = t("blueIndex.statusConnected", { deviceName: connectedDevice.name || "未知设备" });
  uni.onBLEConnectionStateChange(onDisconnected);

  initChartData();
});

onUnmounted(async () => {
  // 停止正在进行的监测（如果还在监测）
  if (isMonitoring.value) {
    await stopMonitoring();
  }

  // 清理定时器和防抖
  debouncedStopMonitoring.cancel();
  if (initialDataTimeoutId) {
    clearTimeout(initialDataTimeoutId);
    initialDataTimeoutId = null;
  }
});
</script>

<style lang="scss" scoped>
// Page container styles to match the image
page {
  background-color: #f0f0f0;
}

.device-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f0f0f0; // Light gray background from image

  box-sizing: border-box;
}

.content-box {
  flex-grow: 1;
  background-color: #ffffff;
  border-radius: 12rpx;
  margin: 40rpx; // 增加上下左右外边距
  height: 400rpx; // 保持图表高度
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05); // 增加阴影效果
}

.chart-wrapper {
  width: 100%;
  height: 100%;
  .chart-container {
    height: 600rpx;
  }
}

.button-group {
  display: flex;
  justify-content: space-between;
  gap: 20rpx;
  flex-shrink: 0;
  padding: 0 40rpx 40rpx; // 底部增加内边距
  width: 100%;

  .btn {
    flex: 1;
    margin: 0;
    padding: 24rpx 10rpx; // 增加按钮高度
    border-radius: 12rpx;
    font-size: 30rpx; // 增大字体
    color: white;
    border: none;
    box-shadow: 0 4rpx 8rpx rgba(0, 0, 0, 0.1); // 按钮阴影

    &::after {
      border: none;
    }

    &:disabled {
      opacity: 0.5;
      background-color: #ccc !important; // 禁用状态颜色
      color: #999;
      cursor: not-allowed;
    }
  }

  .btn-blue {
    background-color: #3c82f6;
  }

  .btn-red {
    background-color: #eb4d4b;
  }

  .btn-orange {
    background-color: #f39c12;
  }
}

.no-data-text {
  color: #999;
  font-size: 32rpx; // 增大字体
  text-align: center;
  padding: 40rpx; // 增加内边距
}

.popup-content {
  background-color: #fff;
  padding: 40rpx;
  border-radius: 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  width: 500rpx; // 弹窗宽度
  box-sizing: border-box;

  .popup-title {
    font-size: 36rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 20rpx;
  }

  .popup-message {
    font-size: 30rpx;
    color: #666;
    margin-bottom: 40rpx;
  }

  .popup-button {
    width: 80%;
    padding: 20rpx 0;
    border-radius: 12rpx;
    background-color: #3c82f6;
    color: white;
    font-size: 32rpx;
    border: none;
  }
}
</style>
