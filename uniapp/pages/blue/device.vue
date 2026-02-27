<template>
  <view class="device-list-container">
    <view class="device-grid">
      <!-- ... (existing device cards code is unchanged) ... -->
      <view
        v-for="device in savedDevices"
        :key="device.deviceId"
        class="device-card"
        :class="{
          'is-connected': device.connected,
          'is-connecting': device.isConnecting
        }"
        @click="handleDeviceClick(device)">
        <view class="device-icon-wrapper">
          <image class="device-icon" src="/static/default.png" />
          <view
            v-if="device.connected || device.isConnecting"
            class="status-indicator"
            :class="{ connected: device.connected }"></view>
        </view>
        <text class="device-name">{{ device.name }}</text>
        <text class="device-status">{{ getStatusText(device) }}</text>
        <button class="delete-btn" @click.stop="removeDevice(device.deviceId)">
          {{ t('blueDevice.delete') }}
        </button>
      </view>

      <!-- 添加设备 -->
      <view class="device-card add-new" @click="addNewDevice">
        <div class="add-box">
          <view class="add-icon">+</view>
        </div>
        <text class="add-text">{{ t('blueDevice.addNewDevice') }}</text>
      </view>
    </view>

    <!-- [NEW] Device Selection Modal -->
    <u-modal
      v-model="showDeviceModal"
      :title="t('blueDevice.selectDevice')"
      show-cancel-button
      :confirm-text="t('common.confirm')"
      :cancel-text="t('common.cancel')"
      :async-close="true"
      ref="uModalRef"
      @confirm="confirmDeviceSelection"
      @cancel="cancelDeviceSelection">
      <view class="modal-content">
        <view class="device-list">
          <view
            v-for="device in scannedDevices"
            :key="device.deviceId"
            class="device-item"
            @click="selectedDeviceId = device.deviceId"
            :class="{ active: selectedDeviceId === device.deviceId }">
            <view class="device-header">
              <text class="device-name">{{ device.name || 'Unnamed Device' }}</text>
              <u-icon name="checkmark-circle" v-if="selectedDeviceId === device.deviceId" color="#4CAF50" size="22" />
            </view>
          </view>
        </view>
      </view>
    </u-modal>
  </view>
</template>

<script setup>
  import { ref, onMounted, onUnmounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  // 1. 确保引入了 bleStore
  import { bleStore } from '@/utils/ble-store' // 请确认路径是否正确
  const { t } = useI18n()
  const savedDevices = ref([])
  const STORAGE_KEY = 'nx_app_bluetooth_devices'
  const SCAN_SERVICE_UUID = 'FFF0'

  // Refs for Modal and Scanning State
  const showDeviceModal = ref(false)
  const scannedDevices = ref([])
  const selectedDeviceId = ref(null)
  const uModalRef = ref(null)
  const isPageActive = ref(true) // ✅ 页面存活标志
  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('blueDevice.title')
    })
    loadDevicesFromStorage()
    // [新增] 监听蓝牙连接状态变化
    uni.onBLEConnectionStateChange(res => {
      console.log(`全局监听到设备 ${res.deviceId} 连接状态变化: ${res.connected}`)
      const device = savedDevices.value.find(d => d.deviceId === res.deviceId)
      if (device) {
        device.connected = res.connected
        if (!res.connected) {
          // 如果断开连接，也把 isConnecting 状态复位
          device.isConnecting = false
        }
      }
    })
  })

  onUnmounted(() => {
    // Make sure to stop discovery if it's running when the page is left
    isPageActive.value = false //  页面退出
    uni.closeBluetoothAdapter()
    uni.stopBluetoothDevicesDiscovery()
    cleanupConnections()
  })

  // The onBluetoothDeviceFound callback function
  const onDeviceFoundCallback = res => {
    res.devices.forEach(deviceInfo => {
      if (!deviceInfo || !deviceInfo.name || !deviceInfo.name.trim()) return

      // Check for duplicates before adding
      const isDuplicate = scannedDevices.value.some(d => d.deviceId === deviceInfo.deviceId)
      if (!isDuplicate) {
        scannedDevices.value.push(deviceInfo)
      }
    })
  }

  /**
   * 添加新设备（扫描并选择）- (CORRECTED)
   */
  const addNewDevice = async () => {
    try {
      await ensureBluetoothReady()

      uni.showLoading({ title: t('blueDevice.scanning'), mask: true })

      // Clear previous scan results
      scannedDevices.value = []
      selectedDeviceId.value = null

      // Start listening for found devices
      uni.onBluetoothDeviceFound(onDeviceFoundCallback)

      // Start discovery
      uni.startBluetoothDevicesDiscovery({
        services: [SCAN_SERVICE_UUID],
        success() {
          console.log(`Scanning for devices with service UUID: ${SCAN_SERVICE_UUID}...`)
        },
        fail(err) {
          console.error('Discovery failed:', err)
          uni.hideLoading()
          console.log('danchu')
          if (!isPageActive.value) return
          uni.showToast({ title: getBluetoothErrorMsg(err), icon: 'none' })
        }
      })

      // Stop scanning after a timeout and show results
      setTimeout(() => {
        uni.hideLoading()
        uni.stopBluetoothDevicesDiscovery() // This automatically stops the onDeviceFoundCallback from firing.

        if (scannedDevices.value.length > 0) {
          showDeviceModal.value = true // Open the modal with found devices
        } else {
          if (!isPageActive.value) return
          uni.showToast({ title: t('blueDevice.noDevicesFound'), icon: 'none' })
        }
      }, 10000) // 10 second scan duration
    } catch (error) {
      console.log('Bluetooth not ready, scanning cancelled.')
    }
  }

  /**
   * User confirms device selection from the modal
   */
  const confirmDeviceSelection = () => {
    if (!selectedDeviceId.value) {
      uni.showToast({ title: t('blueDevice.pleaseSelectDevice'), icon: 'none' })

      showDeviceModal.value = false // Also manually set the v-model state
      return
    }

    const deviceToConnect = scannedDevices.value.find(d => d.deviceId === selectedDeviceId.value)

    if (deviceToConnect) {
      const isAlreadySaved = savedDevices.value.some(d => d.deviceId === deviceToConnect.deviceId)

      let deviceInstance
      if (!isAlreadySaved) {
        // Add new device to the saved list
        deviceInstance = {
          deviceId: deviceToConnect.deviceId,
          name: deviceToConnect.name,
          connected: false,
          isConnecting: false
        }
        savedDevices.value.push(deviceInstance)
        saveDevicesToStorage()
      } else {
        // Find existing instance in the saved list
        deviceInstance = savedDevices.value.find(d => d.deviceId === deviceToConnect.deviceId)
      }

      connectToDevice(deviceInstance)
    }

    // Close modal and reset state

    showDeviceModal.value = false // Also manually set the v-model state
    scannedDevices.value = []
    selectedDeviceId.value = null
  }

  /**
   * User cancels device selection
   */
  const cancelDeviceSelection = () => {
    scannedDevices.value = []
    selectedDeviceId.value = null
    showDeviceModal.value = false
  }

  // --- The rest of your script remains the same ---

  /**
   * 确保蓝牙适配器可用
   */
  const ensureBluetoothReady = () => {
    return new Promise((resolve, reject) => {
      uni.openBluetoothAdapter({
        success: res => {
          console.log('Bluetooth adapter is ready.')
          resolve(res)
        },
        fail: err => {
          console.error('Failed to init bluetooth adapter:', err)
          const errorMsg = getBluetoothErrorMsg(err)
          uni.showToast({ title: errorMsg, icon: 'none' })
          reject(err)
        }
      })
    })
  }

  /** 获取设备状态文本 */
  const getStatusText = device => {
    if (device.connected) return t('blueDevice.statusOnline')
    if (device.isConnecting) return t('blueDevice.statusConnecting')
    return t('blueDevice.statusClickToConnect')
  }

  /** 从本地存储加载 */
  const loadDevicesFromStorage = () => {
    try {
      const devicesJson = uni.getStorageSync(STORAGE_KEY)
      if (devicesJson) {
        const devices = JSON.parse(devicesJson)
        savedDevices.value = devices.map(d => ({
          ...d,
          connected: false,
          isConnecting: false
        }))
      }
    } catch (e) {
      console.error('Failed to load devices:', e)
    }
  }

  /** 保存到本地存储 */
  const saveDevicesToStorage = () => {
    try {
      const devicesToStore = savedDevices.value.map(({ deviceId, name }) => ({ deviceId, name }))
      uni.setStorageSync(STORAGE_KEY, JSON.stringify(devicesToStore))
    } catch (e) {
      console.error('Failed to save devices:', e)
    }
  }

  /** 点击设备 */
  const handleDeviceClick = device => {
    if (device.connected) {
      uni.showToast({ title: t('blueDevice.deviceOnlineRedirecting'), icon: 'none' })
      // [新增] 同样需要设置活动设备
      bleStore.setActiveDevice(device)
      const deviceJson = encodeURIComponent(JSON.stringify(device))
      uni.navigateTo({ url: `/pages/blue/index?device=${deviceJson}` })
      return
    }
    connectToDevice(device)
  }

  const getBluetoothErrorMsg = err => {
    if (!err) return 'Unknown error'
    const { code, errMsg } = err
    console.log('Bluetooth error code:', code)
    switch (code) {
      case 10000:
        return t('blueDevice.bluetooth_unavailable')
      case 10001:
        return t('blueDevice.bluetooth_not_initialized')
      case 10002:
        return t('blueDevice.bluetooth_permission_denied')
      case 10003:
        return t('blueDevice.bluetooth_device_not_found')
      case 10004:
        return t('blueDevice.connection_failed')
      case 10005:
        return t('blueDevice.service_not_found')
      case 10006:
        return t('blueDevice.characteristic_not_found')
      case 10007:
        return t('blueDevice.descriptor_not_found')
      case 10008:
        return t('blueDevice.operation_timeout')
      case 10009:
        return t('blueDevice.bluetooth_off')
      default:
        return errMsg || t('blueDevice.unknown_error')
    }
  }

  /**
   * 连接设备 - (MODIFIED)
   */
  const connectToDevice = async device => {
    // Make the function async
    if (!device || device.connected || device.isConnecting) return

    // --- [THE FIX] ---
    // Ensure the bluetooth adapter is ready before attempting to connect.
    try {
      await ensureBluetoothReady()
    } catch (error) {
      console.log('Bluetooth not ready, connection aborted.', error)
      // The toast is already shown inside ensureBluetoothReady, so we just stop here.
      return
    }
    // --- [END OF FIX] ---

    const deviceIndex = savedDevices.value.findIndex(d => d.deviceId === device.deviceId)
    if (deviceIndex === -1) return

    savedDevices.value[deviceIndex].isConnecting = true

    uni.createBLEConnection({
      deviceId: device.deviceId,
      success: () => {
        // [新增] 在跳转前，将当前设备设置为活动设备
        // [修改] 将设备信息通过 URL 参数传递
        const deviceJson = encodeURIComponent(JSON.stringify(device))
        bleStore.setActiveDevice(device)
        savedDevices.value[deviceIndex].connected = true
        uni.navigateTo({ url: `/pages/blue/index?device=${deviceJson}` })
      },
      fail: err => {
        console.error('Connect failed:', err)
        uni.showToast({ title: t('blueDevice.connectionFailed', { deviceName: device.name }), icon: 'none' })
      },
      complete: () => {
        savedDevices.value[deviceIndex].isConnecting = false
      }
    })
  }

  /** 断开设备 */
  const disconnectFromDevice = device => {
    uni.closeBLEConnection({
      deviceId: device.deviceId,
      success: () => {
        onDisconnected(device.deviceId)
      }
    })
  }

  /** 删除设备 */
  const removeDevice = deviceId => {
    const index = savedDevices.value.findIndex(d => d.deviceId === deviceId)
    if (index > -1) {
      disconnectFromDevice(savedDevices.value[index])
      savedDevices.value.splice(index, 1)
      saveDevicesToStorage()
      uni.showToast({ title: t('blueDevice.deviceDeleted'), icon: 'success' })
    }
  }

  /** 断开回调 */
  const onDisconnected = deviceId => {
    const index = savedDevices.value.findIndex(d => d.deviceId === deviceId)
    if (index > -1) {
      savedDevices.value[index].connected = false
      savedDevices.value[index].isConnecting = false
    }
  }

  /** 清理连接 */
  const cleanupConnections = () => {
    savedDevices.value.forEach(device => {
      if (device.connected) disconnectFromDevice(device)
    })
  }
</script>

<style scoped>
  /* 样式保持不变 */
  .modal-content {
    display: flex;
    width: 100%;
    flex-direction: column;
    padding: 20rpx;
  }
  .device-radio {
    /* Add some spacing between radio buttons */
    margin-bottom: 20rpx;
  }
  .device-list-container {
    padding: 20rpx;
    background-color: #f7f7f7;
    min-height: 100vh;
    box-sizing: border-box;
  }
  .device-grid {
    display: flex;
    flex-wrap: wrap; /* 自动换行 */
  }
  .device-card {
    background-color: #ffffff;
    border-radius: 16rpx;
    padding: 30rpx 20rpx;
    display: flex;
    width: 50%; /* 每个占一半 */
    box-sizing: border-box; /* 避免 padding 撑开 */
    width: calc(50% - 20rpx); /* 每个 50% 减去一半间距 */
    margin: 10rpx; /* 四周间距 */
    flex-direction: column;
    align-items: center;
    justify-content: space-between;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
    transition: all 0.2s ease-in-out;
    border: 2rpx solid transparent;
  }
  .device-card.is-connected {
    border-color: #28a745;
  }
  .device-card.is-connecting {
    border-color: #f39c12;
  }
  .device-icon-wrapper {
    position: relative;
    margin-bottom: 20rpx;
  }
  .device-icon {
    width: 100rpx;
    height: 100rpx;
  }
  .status-indicator {
    position: absolute;
    bottom: 5rpx;
    right: 5rpx;
    width: 20rpx;
    height: 20rpx;
    border-radius: 50%;
    border: 2rpx solid white;
    background-color: #f39c12;
  }
  .status-indicator.connected {
    background-color: #28a745;
  }
  .device-name {
    font-size: 28rpx;
    font-weight: bold;
    color: #333;
    word-break: break-all;
    text-align: center;
  }
  .device-status {
    font-size: 24rpx;
    margin-top: 10rpx;
    color: #555;
  }
  .delete-btn {
    margin-top: 20rpx;
    font-size: 24rpx;
    padding: 8rpx 30rpx;
    background-color: #ff4d4f;
    color: white;
    border-radius: 30rpx;
  }
  .device-card.add-new {
    border: 2rpx dashed #cccccc;
  }
  .add-icon {
    font-size: 80rpx;
    color: #cccccc;
  }
  .add-text {
    margin-top: 10rpx;
    font-size: 28rpx;
    color: #888;
  }
  .device-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
    width: 100%;
    margin-top: 10px;
  }

  .device-item {
    background: #fff;
    border-radius: 10px;
    width: 100%;
    padding: 12px 14px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
    border: 1px solid #eee;
    transition: all 0.2s ease;
    cursor: pointer;

    &:active {
      transform: scale(0.98);
    }

    &.active {
      border-color: #007aff;
      box-shadow: 0 0 2px #007aff;
    }

    .device-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .device-name {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }
  }
</style>
