package com.nxunai.aipulsedevice.utils

import android.content.Context
import android.hardware.usb.UsbManager
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * 设备序列号管理器
 * 用于在应用启动时读取并存储 Android 主板和传感器主板的 SN
 */
class DeviceSerialNumberManager(private val context: Context) {
    
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "device_serial_numbers")
    
    private val androidBoardSnKey = stringPreferencesKey("android_board_sn")
    private val sensorBoardSnKey = stringPreferencesKey("sensor_board_sn")
    
    companion object {
        private const val TAG = "DeviceSerialNumberManager"
    }
    
    /**
     * 初始化并读取设备序列号
     * 在应用启动时调用
     */
    suspend fun initialize() {
        try {
            Log.d(TAG, "开始读取设备序列号...")
            
            // 读取 Android 主板 SN（使用 Android ID 作为设备唯一标识）
            val androidBoardSn = DeviceInfoHelper.getDeviceUniqueId(context)
            if (androidBoardSn.isNotEmpty() && androidBoardSn != "unknown") {
                saveAndroidBoardSn(androidBoardSn)
                Log.i(TAG, "========== 设备序列号初始化 ==========")
                Log.i(TAG, "Android 主板 SN（Android ID）: $androidBoardSn")
            } else {
                Log.w(TAG, "未能获取到 Android ID")
            }
            
            // 读取传感器主板 SN（USB 设备）
            val sensorBoardSn = getSensorBoardSerialNumber()
            if (sensorBoardSn != null) {
                saveSensorBoardSn(sensorBoardSn)
                Log.i(TAG, "传感器主板 SN: $sensorBoardSn")
            } else {
                Log.w(TAG, "未能获取到传感器主板 SN")
                // 如果未获取到传感器序列号，清除缓存中的旧值，确保下次读取时不会返回旧值
                clearSensorBoardSn()
            }
            
            Log.i(TAG, "=====================================")
            Log.i(TAG, "设备序列号读取完成")
        } catch (e: Exception) {
            Log.e(TAG, "读取设备序列号失败: ${e.message}", e)
        }
    }
    
    /**
     * 获取传感器主板序列号
     * 直接读取USB设备的serialNumber属性
     * 只获取脉诊设备（VID: 0x0483, PID: 0x5740）的序列号
     * 排除UVC摄像头等其他USB设备
     */
    private suspend fun getSensorBoardSerialNumber(): String? {
        try {
            val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
                ?: return null
            
            // 脉诊设备的VID和PID
            val TARGET_VID = 0x0483
            val TARGET_PID = 0x5740
            
            val deviceList = usbManager.deviceList
            Log.d(TAG, "开始扫描 USB 设备，目标设备: VID=0x${TARGET_VID.toString(16).uppercase()}, PID=0x${TARGET_PID.toString(16).uppercase()}")
            Log.d(TAG, "当前连接的 USB 设备总数: ${deviceList.size}")
            
            for (device in deviceList.values) {
                // 输出设备的所有详细信息
                val vid = device.vendorId
                val pid = device.productId
                val serialNumber = device.serialNumber
                val deviceName = device.deviceName
                val productName = device.productName
                val manufacturerName = device.manufacturerName
                val deviceClass = device.deviceClass
                val deviceSubclass = device.deviceSubclass
                val deviceProtocol = device.deviceProtocol
                val version = device.version
                val configurationCount = device.configurationCount
                
                Log.d(TAG, "========== USB 设备详细信息 ==========")
                Log.d(TAG, "设备名称 (deviceName): $deviceName")
                Log.d(TAG, "供应商ID (vendorId/VID): 0x${vid.toString(16).uppercase()} ($vid)")
                Log.d(TAG, "产品ID (productId/PID): 0x${pid.toString(16).uppercase()} ($pid)")
                Log.d(TAG, "序列号 (serialNumber): $serialNumber")
                Log.d(TAG, "产品名称 (productName): $productName")
                Log.d(TAG, "制造商名称 (manufacturerName): $manufacturerName")
                Log.d(TAG, "设备类 (deviceClass): $deviceClass (0x${deviceClass.toString(16).uppercase()})")
                Log.d(TAG, "设备子类 (deviceSubclass): $deviceSubclass (0x${deviceSubclass.toString(16).uppercase()})")
                Log.d(TAG, "设备协议 (deviceProtocol): $deviceProtocol (0x${deviceProtocol.toString(16).uppercase()})")
                Log.d(TAG, "USB版本 (version): $version")
                Log.d(TAG, "配置数量 (configurationCount): $configurationCount")
                
                // 输出接口信息
                try {
                    for (i in 0 until configurationCount) {
                        val config = device.getConfiguration(i)
                        Log.d(TAG, "  配置[$i]: interfaceCount=${config.interfaceCount}")
                        for (j in 0 until config.interfaceCount) {
                            val usbInterface = config.getInterface(j)
                            Log.d(TAG, "    接口[$j]: id=${usbInterface.id}, interfaceClass=${usbInterface.interfaceClass}, interfaceSubclass=${usbInterface.interfaceSubclass}, interfaceProtocol=${usbInterface.interfaceProtocol}, endpointCount=${usbInterface.endpointCount}")
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "获取接口信息失败: ${e.message}")
                }
                
                Log.d(TAG, "=======================================")
                
                // 只获取脉诊设备的序列号，排除UVC摄像头等其他设备
                if (vid == TARGET_VID && pid == TARGET_PID) {
                    Log.i(TAG, "✅ 找到目标设备（脉诊设备）: VID=0x${vid.toString(16).uppercase()}, PID=0x${pid.toString(16).uppercase()}, serialNumber=$serialNumber")
                    if (!serialNumber.isNullOrEmpty()) {
                        Log.i(TAG, "成功获取传感器主板序列号: $serialNumber")
                        return serialNumber
                    } else {
                        Log.w(TAG, "目标设备序列号为空")
                    }
                }
            }
            
            Log.w(TAG, "未找到目标设备（VID=0x${TARGET_VID.toString(16).uppercase()}, PID=0x${TARGET_PID.toString(16).uppercase()}）")
            return null
        } catch (e: Exception) {
            Log.e(TAG, "获取传感器主板 SN 失败: ${e.message}", e)
            return null
        }
    }
    
    /**
     * 获取所有 USB 设备序列号（只获取脉诊设备）
     */
    private fun getAllSensorBoardSerialNumbers(): List<String> {
        try {
            val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
                ?: return emptyList()
            
            // 脉诊设备的VID和PID
            val TARGET_VID = 0x0483
            val TARGET_PID = 0x5740
            
            val deviceList = usbManager.deviceList
            val serialNumbers = mutableListOf<String>()
            
            for (device in deviceList.values) {
                // 只获取脉诊设备的序列号，排除UVC摄像头等其他设备
                if (device.vendorId == TARGET_VID && device.productId == TARGET_PID) {
                    val serialNumber = device.serialNumber
                    if (!serialNumber.isNullOrEmpty()) {
                        serialNumbers.add(serialNumber)
                    }
                }
            }
            
            return serialNumbers
        } catch (e: Exception) {
            Log.e(TAG, "获取所有 USB 设备 SN 失败: ${e.message}", e)
            return emptyList()
        }
    }
    
    /**
     * 保存 Android 主板 SN
     */
    private suspend fun saveAndroidBoardSn(sn: String) {
        context.dataStore.edit { preferences ->
            preferences[androidBoardSnKey] = sn
        }
    }
    
    /**
     * 保存传感器主板 SN
     */
    private suspend fun saveSensorBoardSn(sn: String) {
        context.dataStore.edit { preferences ->
            preferences[sensorBoardSnKey] = sn
        }
    }
    
    /**
     * 清除传感器主板 SN（当传感器未连接时）
     */
    private suspend fun clearSensorBoardSn() {
        context.dataStore.edit { preferences ->
            preferences.remove(sensorBoardSnKey)
        }
        Log.d(TAG, "已清除缓存中的传感器主板 SN")
    }
    
    /**
     * 获取 Android 主板 SN（从缓存）
     */
    suspend fun getAndroidBoardSn(): String? {
        return context.dataStore.data.map { preferences ->
            preferences[androidBoardSnKey]
        }.first()
    }
    
    /**
     * 获取传感器主板 SN（从缓存）
     */
    suspend fun getSensorBoardSn(): String? {
        return context.dataStore.data.map { preferences ->
            preferences[sensorBoardSnKey]
        }.first()
    }
    
    /**
     * 获取 Android 主板 SN（Flow，用于观察）
     */
    fun getAndroidBoardSnFlow(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[androidBoardSnKey]
        }
    }
    
    /**
     * 获取传感器主板 SN（Flow，用于观察）
     */
    fun getSensorBoardSnFlow(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[sensorBoardSnKey]
        }
    }
    
    /**
     * 重新读取并更新设备序列号
     * 可用于刷新 SN（例如 USB 设备重新连接后）
     */
    suspend fun refresh() {
        initialize()
    }
    
    /**
     * 获取设备序列号信息（同步方法，用于快速访问）
     * 注意：此方法会阻塞，建议在后台线程调用
     */
    suspend fun getDeviceSerialNumbers(): DeviceSerialNumbers {
        val androidSn = getAndroidBoardSn()
        val sensorSn = getSensorBoardSn()
        
        return DeviceSerialNumbers(
            androidBoardSn = androidSn,
            sensorBoardSn = sensorSn
        )
    }
}

/**
 * 设备序列号数据类
 */
data class DeviceSerialNumbers(
    val androidBoardSn: String?,
    val sensorBoardSn: String?,
    val allSensorBoardSns: List<String> = emptyList() // 所有 USB 设备序列号列表
) {
    /**
     * 检查是否已获取到所有序列号
     */
    fun isComplete(): Boolean {
        return !androidBoardSn.isNullOrEmpty() && !sensorBoardSn.isNullOrEmpty()
    }
    
    /**
     * 获取组合的唯一标识符
     */
    fun getCombinedId(): String {
        val android = androidBoardSn ?: "unknown_android"
        val sensor = sensorBoardSn ?: "unknown_sensor"
        return "${android}_${sensor}"
    }
}

