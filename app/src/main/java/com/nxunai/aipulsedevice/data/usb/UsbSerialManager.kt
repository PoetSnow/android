package com.nxunai.aipulsedevice.data.usb

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Handler
import android.os.Looper
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.hoho.android.usbserial.util.SerialInputOutputManager
import com.nxunai.aipulsedevice.utils.UsbDeviceFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * USB串口管理器
 */
class UsbSerialManager(
    private val context: Context
) {
    private val usbManager: UsbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    
    private val _deviceList = MutableStateFlow<List<UsbSerialDriver>>(emptyList())
    val deviceList: StateFlow<List<UsbSerialDriver>> = _deviceList.asStateFlow()
    
    private val _selectedDriver = MutableStateFlow<UsbSerialDriver?>(null)
    val selectedDriver: StateFlow<UsbSerialDriver?> = _selectedDriver.asStateFlow()
    
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    
    // 数据采集状态
    private val _isCollecting = MutableStateFlow(false)
    val isCollecting: StateFlow<Boolean> = _isCollecting.asStateFlow()
    
    private var serialPort: UsbSerialPort? = null
    private var ioManager: SerialInputOutputManager? = null
    
    // 数据接收相关
    private val recvBuffer = ByteArray(8192)
    private var bufferSize = 0
    private val frameQueue = ConcurrentLinkedQueue<IntArray>()
    private val collectedFrames = mutableListOf<IntArray>()
    private val parseExecutor = Executors.newSingleThreadExecutor()
    private val isCollectingAtomic = AtomicBoolean(false)
    
    // 统计信息
    private var totalFramesReceived = 0
    private var totalFramesParsed = 0
    private var totalFramesFailed = 0
    private var samplingStartTime = 0L
    private val SAMPLING_FREQUENCY = 100 // 100Hz
    
    // 数据流
    private val _frameDataFlow = MutableStateFlow<IntArray?>(null)
    val frameDataFlow: StateFlow<IntArray?> = _frameDataFlow.asStateFlow()
    
    val actionPermission: String = "${context.packageName}.USB_PERMISSION"
    
    private val usbPermissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                actionPermission -> {
                    synchronized(this) {
                        val device: UsbDevice? = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            device?.let {
                                val prober = UsbSerialProber.getDefaultProber()
                                val driver = prober.probeDevice(it)
                                if (driver != null) {
                                    _selectedDriver.value = driver
                                    connectToDevice(driver)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    init {
        val filter = IntentFilter(actionPermission)
        context.registerReceiver(usbPermissionReceiver, filter)
    }
    
    /**
     * 搜索USB设备
     */
    fun searchDevices(): List<UsbSerialDriver> {
        val prober = UsbSerialProber.getDefaultProber()
        val drivers = prober.findAllDrivers(usbManager)
        _deviceList.value = drivers
        return drivers
    }
    
    /**
     * 根据 VID 和 PID 查找设备
     */
    fun findDeviceByVidPid(vid: Int, pid: Int): UsbSerialDriver? {
        val prober = UsbSerialProber.getDefaultProber()
        val drivers = prober.findAllDrivers(usbManager)
        return drivers.firstOrNull { driver ->
            driver.device.vendorId == vid && driver.device.productId == pid
        }
    }
    
    /**
     * 请求USB权限
     */
    fun requestPermission(driver: UsbSerialDriver, pendingIntent: android.app.PendingIntent) {
        val device = driver.device
        if (usbManager.hasPermission(device)) {
            _selectedDriver.value = driver
            connectToDevice(driver)
        } else {
            usbManager.requestPermission(device, pendingIntent)
        }
    }
    
    /**
     * 如果已有权限，直接连接设备（不需要 PendingIntent）
     * 用于在后台自动连接设备
     */
    fun connectIfHasPermission(): Boolean {
        val driver = findDeviceByVidPid(UsbDeviceFilter.SENSOR_VID, UsbDeviceFilter.SENSOR_PID)
            ?: return false
        
        val device = driver.device
        if (usbManager.hasPermission(device)) {
            _selectedDriver.value = driver
            connectToDevice(driver)
            return _isConnected.value
        }
        return false
    }
    
    /**
     * 连接到设备
     */
    private fun connectToDevice(driver: UsbSerialDriver) {
        try {
            if (driver.ports.isEmpty()) {
                android.util.Log.w("UsbSerialManager", "设备没有可用端口")
                _isConnected.value = false
                return
            }
            
            serialPort = driver.ports[0]
            val connection = usbManager.openDevice(driver.device)
            
            if (connection == null) {
                android.util.Log.w("UsbSerialManager", "无法打开设备连接")
                _isConnected.value = false
                return
            }
            
            serialPort?.open(connection)
            serialPort?.setParameters(115200, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
            
            _isConnected.value = true
        } catch (e: Exception) {
            android.util.Log.e("UsbSerialManager", "连接设备失败: ${e.message}", e)
            _isConnected.value = false
            try {
                serialPort?.close()
            } catch (ex: Exception) {
                android.util.Log.e("UsbSerialManager", "关闭串口失败: ${ex.message}", ex)
            }
            serialPort = null
        }
    }
    
    /**
     * 断开连接
     */
    fun disconnect() {
        _isConnected.value = false
        ioManager?.stop()
        ioManager = null
        isCollectingAtomic.set(false)
        _isCollecting.value = false
        
        Thread.sleep(100)
        
        synchronized(this) {
            while (frameQueue.isNotEmpty()) {
                collectedFrames.add(frameQueue.poll())
            }
        }
        
        try {
            serialPort?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        serialPort = null
        _selectedDriver.value = null
    }
    
    /**
     * 发送命令（用于需要持续接收数据的命令，如 mode=3）
     * 此方法会启动 ioManager 来持续接收数据流
     */
    fun sendCommand(command: String) {
        if (serialPort == null) {
            android.util.Log.w("UsbSerialManager", "串口未打开，无法发送命令")
            return
        }
        
        try {
            val bytes = parseTextString(command)
            serialPort?.write(bytes, 1000)
            
            // 对于需要持续接收数据的命令（如 mode=3），启动 ioManager
            if (ioManager == null) {
                startReceivingData()
            }
        } catch (e: Exception) {
            android.util.Log.e("UsbSerialManager", "发送命令失败: ${e.message}", e)
            Handler(Looper.getMainLooper()).post {
                _isConnected.value = false
            }
        }
    }
    
    /**
     * 开始接收数据
     */
    private fun startReceivingData() {
        if (serialPort == null || ioManager != null) {
            return
        }
        
        synchronized(this) {
            bufferSize = 0
            totalFramesReceived = 0
            totalFramesParsed = 0
            totalFramesFailed = 0
            frameQueue.clear()
            collectedFrames.clear()
            samplingStartTime = System.currentTimeMillis()
        }
        isCollectingAtomic.set(true)
        _isCollecting.value = true
        
        parseExecutor.execute {
            parseFramesLoop()
        }
        
        ioManager = SerialInputOutputManager(serialPort!!, object : SerialInputOutputManager.Listener {
            override fun onNewData(data: ByteArray) {
                try {
                    synchronized(this@UsbSerialManager) {
                        if (bufferSize + data.size > recvBuffer.size) {
                            if (data.size <= recvBuffer.size) {
                                System.arraycopy(data, 0, recvBuffer, 0, data.size)
                                bufferSize = data.size
                            } else {
                                System.arraycopy(data, data.size - recvBuffer.size, recvBuffer, 0, recvBuffer.size)
                                bufferSize = recvBuffer.size
                            }
                        } else {
                            System.arraycopy(data, 0, recvBuffer, bufferSize, data.size)
                            bufferSize += data.size
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("UsbSerialManager", "处理接收数据失败: ${e.message}", e)
                }
            }
            
            override fun onRunError(e: Exception) {
                android.util.Log.e("UsbSerialManager", "USB 读取错误: ${e.message}", e)
                Handler(Looper.getMainLooper()).post {
                    try {
                        isCollectingAtomic.set(false)
                        _isCollecting.value = false
                        _isConnected.value = false
                        ioManager?.stop()
                        ioManager = null
                    } catch (ex: Exception) {
                        android.util.Log.e("UsbSerialManager", "处理错误时发生异常: ${ex.message}", ex)
                    }
                }
            }
        })
        
        ioManager?.start()
    }
    
    /**
     * 解析帧循环
     */
    private fun parseFramesLoop() {
        val FRAME_SIZE = 42
        
        try {
            while (isCollectingAtomic.get()) {
                try {
                    synchronized(this) {
                        while (bufferSize >= FRAME_SIZE && isCollectingAtomic.get()) {
                            try {
                                val frame = recvBuffer.copyOfRange(0, FRAME_SIZE)
                                totalFramesReceived++
                                
                                System.arraycopy(recvBuffer, FRAME_SIZE, recvBuffer, 0, bufferSize - FRAME_SIZE)
                                bufferSize -= FRAME_SIZE
                                
                                try {
                                    val parsedFrame = parseFrame(frame)
                                    if (parsedFrame != null) {
                                        frameQueue.add(parsedFrame)
                                        totalFramesParsed++
                                        Handler(Looper.getMainLooper()).post {
                                            _frameDataFlow.value = parsedFrame
                                        }
                                    } else {
                                        totalFramesFailed++
                                    }
                                } catch (e: Exception) {
                                    totalFramesFailed++
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("UsbSerialManager", "处理帧数据失败: ${e.message}", e)
                                break // 跳出内层循环，避免无限循环
                            }
                        }
                    }
                    Thread.sleep(1)
                } catch (e: Exception) {
                    android.util.Log.e("UsbSerialManager", "解析循环异常: ${e.message}", e)
                    if (!isCollectingAtomic.get()) {
                        break
                    }
                    Thread.sleep(10) // 发生错误时稍长等待
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("UsbSerialManager", "解析帧循环严重错误: ${e.message}", e)
        } finally {
            // 当解析循环退出时，更新采集状态
            Handler(Looper.getMainLooper()).post {
                isCollectingAtomic.set(false)
                _isCollecting.value = false
            }
        }
    }
    
    /**
     * 解析一帧数据
     */
    private fun parseFrame(frame: ByteArray): IntArray? {
        if (frame.size != 42) {
            return null
        }
        
        val result = IntArray(14)
        for (i in 0 until 14) {
            val offset = i * 3
            if (offset + 2 >= frame.size) {
                return null
            }
            
            val byte0 = frame[offset].toInt() and 0xFF
            val byte1 = frame[offset + 1].toInt() and 0xFF
            val value = (byte0 shl 8) or byte1
            result[i] = value
        }
        
        return result
    }
    
    /**
     * 获取收集的数据
     */
    fun getCollectedData(): List<IntArray> {
        synchronized(this) {
            while (frameQueue.isNotEmpty()) {
                collectedFrames.add(frameQueue.poll())
            }
        }
        return collectedFrames.toList()
    }
    
    /**
     * 清空收集的数据
     */
    fun clearCollectedData() {
        synchronized(this) {
            collectedFrames.clear()
            frameQueue.clear()
        }
    }
    
    /**
     * 获取统计信息
     */
    fun getStatistics(): Statistics {
        val elapsedTime = System.currentTimeMillis() - samplingStartTime
        val samplingDuration = elapsedTime / 1000.0
        val actualFrequency = if (samplingDuration > 0) {
            (collectedFrames.size / samplingDuration).toInt()
        } else {
            0
        }
        
        return Statistics(
            totalFramesReceived = totalFramesReceived,
            totalFramesParsed = totalFramesParsed,
            totalFramesFailed = totalFramesFailed,
            collectedCount = collectedFrames.size,
            samplingDuration = samplingDuration,
            actualFrequency = actualFrequency,
            expectedFrequency = SAMPLING_FREQUENCY
        )
    }
    
    /**
     * 解析文本字符串
     */
    private fun parseTextString(text: String): ByteArray {
        return text
            .replace("\\r\\n", "\r\n")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\\", "\\")
            .toByteArray(Charsets.UTF_8)
    }
    
    /**
     * 释放资源
     */
    fun release() {
        disconnect()
        try {
            context.unregisterReceiver(usbPermissionReceiver)
        } catch (e: Exception) {
            // 接收器可能未注册
        }
        parseExecutor.shutdown()
    }
    
    data class Statistics(
        val totalFramesReceived: Int,
        val totalFramesParsed: Int,
        val totalFramesFailed: Int,
        val collectedCount: Int,
        val samplingDuration: Double,
        val actualFrequency: Int,
        val expectedFrequency: Int
    )
}

