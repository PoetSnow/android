package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nxunai.aipulsedevice.data.api.ApiResult
import com.nxunai.aipulsedevice.data.api.PulseDiagnosisApi
import com.nxunai.aipulsedevice.data.model.LogMessage
import com.nxunai.aipulsedevice.data.model.LogType
import com.nxunai.aipulsedevice.data.usb.UsbSerialManager
import com.hoho.android.usbserial.driver.UsbSerialDriver
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

/**
 * 脉诊页面ViewModel
 */
class PulseDiagnosisViewModel(
    context: Context
) : ViewModel() {
    
    // 使用 Application 中的共享实例，如果不存在则创建新实例
    private val usbManager: UsbSerialManager = run {
        val app = context.applicationContext as? com.nxunai.aipulsedevice.AipulseApplication
        app?.usbSerialManager ?: UsbSerialManager(context)
    }
    private val api = PulseDiagnosisApi(context)
    
    private val _logMessages = MutableStateFlow<List<LogMessage>>(emptyList())
    val logMessages: StateFlow<List<LogMessage>> = _logMessages.asStateFlow()
    
    private val _uiState = MutableStateFlow(PulseDiagnosisUiState())
    val uiState: StateFlow<PulseDiagnosisUiState> = _uiState.asStateFlow()
    
    // USB相关状态
    val deviceList: StateFlow<List<UsbSerialDriver>> = usbManager.deviceList
    val selectedDriver: StateFlow<UsbSerialDriver?> = usbManager.selectedDriver
    val isConnected: StateFlow<Boolean> = usbManager.isConnected
    val isCollecting: StateFlow<Boolean> = usbManager.isCollecting
    val frameDataFlow: StateFlow<IntArray?> = usbManager.frameDataFlow
    
    // 图表数据：采样后的数据点（最多100个点）
    private val _chartData = MutableStateFlow<List<ChartDataPoint>>(emptyList())
    val chartData: StateFlow<List<ChartDataPoint>> = _chartData.asStateFlow()
    
    // 数据采样相关
    private var dataCounter = 0  // 数据计数器，用于每隔60条取一个点
    private val SAMPLE_INTERVAL = 60  // 采样间隔：每隔60条取一个点
    private val MAX_CHART_POINTS = 100  // 图表最多显示100个点
    
    // 数据流停止检测相关
    private var lastDataTime = 0L  // 最后一次收到数据的时间
    private val DATA_TIMEOUT_MS = 5000L // 5秒没有新数据认为已停止
    
    // 两段式检测：第一段数据（设备自动结束后保存，第二段开始时不清空，提交时与第二段合并）
    private var segment1Data: List<IntArray>? = null
    
    init {
        // 观察USB连接状态
        viewModelScope.launch {
            isConnected.collect { connected ->
                _uiState.value = _uiState.value.copy(isConnected = connected)
                if (connected) {
                    addLog("设备已连接", LogType.SUCCESS)
                } else {
                    // 如果连接断开，停止诊断状态
                    if (_uiState.value.isDiagnosing) {
                        _uiState.value = _uiState.value.copy(isDiagnosing = false)
                    }
                }
            }
        }
        
        // 观察数据采集状态（设备自动停止时：第一段完成弹请换手，第二段完成进入结果阶段）
        viewModelScope.launch {
            isCollecting.collect { collecting ->
                if (!collecting && _uiState.value.isDiagnosing) {
                    val phase = _uiState.value.detectionPhase
                    when (phase) {
                        PHASE_FIRST_COLLECTING -> {
                            segment1Data = usbManager.getCollectedData().map { it.copyOf() }
                            _uiState.value = _uiState.value.copy(
                                isDiagnosing = false,
                                detectionPhase = PHASE_FIRST_DONE,
                                showSwitchHandDialog = true
                            )
                            addLog("第一段检测完成，请换手进行第二段", LogType.INFO)
                        }
                        PHASE_SECOND_COLLECTING -> {
                            _uiState.value = _uiState.value.copy(
                                isDiagnosing = false,
                                detectionPhase = PHASE_BOTH_DONE
                            )
                            addLog("第二段检测完成，可查看结果", LogType.SUCCESS)
                        }
                        else -> _uiState.value = _uiState.value.copy(isDiagnosing = false)
                    }
                }
            }
        }
        
        // 观察帧数据
        viewModelScope.launch {
            frameDataFlow.collect { frame ->
                if (frame != null && frame.size >= 7) {
                    // 更新最后收到数据的时间
                    lastDataTime = System.currentTimeMillis()
                    
                    // 更新收集的数据计数
                    _uiState.value = _uiState.value.copy(
                        collectedDataCount = usbManager.getCollectedData().size
                    )
                    
                    // 数据采样：每隔60条取一个点
                    dataCounter++
                    if (dataCounter >= SAMPLE_INTERVAL) {
                        dataCounter = 0
                        
                        // 提取第1列（index 0）、第4列（index 3）、第7列（index 6）
                        val column1 = frame[0]
                        val column4 = frame[3]
                        val column7 = frame[6]
                        
                        // 添加调试日志（每10个点记录一次）
                        if (_chartData.value.size % 10 == 0) {
                        }
                        
                        // 添加到图表数据
                        val newPoint = ChartDataPoint(column1, column4, column7)
                        val updatedData = (_chartData.value + newPoint).takeLast(MAX_CHART_POINTS)
                        _chartData.value = updatedData
                    }
                }
            }
        }
        
        // 数据流停止检测：定期检查是否长时间没有新数据（与 isCollecting 一致做阶段处理）
        viewModelScope.launch {
            while (true) {
                delay(1000) // 每秒检查一次
                if (_uiState.value.isDiagnosing && lastDataTime > 0) {
                    val timeSinceLastData = System.currentTimeMillis() - lastDataTime
                    if (timeSinceLastData > DATA_TIMEOUT_MS) {
                        lastDataTime = 0
                        val phase = _uiState.value.detectionPhase
                        when (phase) {
                            PHASE_FIRST_COLLECTING -> {
                                segment1Data = usbManager.getCollectedData().map { it.copyOf() }
                                _uiState.value = _uiState.value.copy(
                                    isDiagnosing = false,
                                    detectionPhase = PHASE_FIRST_DONE,
                                    showSwitchHandDialog = true
                                )
                                addLog("第一段检测完成，请换手进行第二段", LogType.INFO)
                            }
                            PHASE_SECOND_COLLECTING -> {
                                _uiState.value = _uiState.value.copy(
                                    isDiagnosing = false,
                                    detectionPhase = PHASE_BOTH_DONE
                                )
                                addLog("第二段检测完成，可查看结果", LogType.SUCCESS)
                            }
                            else -> _uiState.value = _uiState.value.copy(isDiagnosing = false)
                        }
                    }
                }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        // 注意：不要在这里调用 usbManager.release()
        // 因为 usbSerialManager 是共享的（在 Application 中），
        // 如果在这里释放，会导致其他 ViewModel 或界面无法使用设备
        // 设备连接应该保持，直到应用退出或明确需要断开时
    }
    
    /**
     * 初始化数据
     */
    fun initData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = false)
            // 同步连接状态（从共享的 usbManager 读取）
            val currentConnected = usbManager.isConnected.value
            _uiState.value = _uiState.value.copy(isConnected = currentConnected)
            searchDevices()
        }
    }
    
    /**
     * 搜索USB设备
     */
    fun searchDevices() {
        viewModelScope.launch {
            try {
                val devices = usbManager.searchDevices()
                if (devices.isEmpty()) {
                    addLog("未找到USB串口设备", LogType.WARNING)
                } else {
                    addLog("找到 ${devices.size} 个USB串口设备", LogType.SUCCESS)
                }
            } catch (e: Exception) {
                addLog("搜索设备失败: ${e.message}", LogType.ERROR)
            }
        }
    }
    
    /**
     * 获取USB权限Action
     */
    fun getUsbPermissionAction(): String {
        return usbManager.actionPermission
    }
    
    /**
     * 请求USB权限（需要Activity调用）
     */
    fun requestPermission(driver: UsbSerialDriver, pendingIntent: android.app.PendingIntent) {
        usbManager.requestPermission(driver, pendingIntent)
    }
    
    /**
     * 断开设备
     */
    fun disconnect() {
        viewModelScope.launch {
            try {
                val stats = usbManager.getStatistics()
                addLog("断开连接 - 统计:", LogType.INFO)
                addLog("  采样时长: ${String.format("%.2f", stats.samplingDuration)}秒", LogType.INFO)
                addLog("  接收帧数: ${stats.totalFramesReceived}帧", LogType.INFO)
                addLog("  成功解析: ${stats.totalFramesParsed}帧", LogType.INFO)
                addLog("  收集数据: ${stats.collectedCount}条", LogType.INFO)
                addLog("  实际频率: ${stats.actualFrequency}Hz", LogType.INFO)
                
                usbManager.disconnect()
            } catch (e: Exception) {
                addLog("断开失败: ${e.message}", LogType.ERROR)
            }
        }
    }
    
    /** 每次检测时长约 XX 秒（用于检测须知文案） */
    val detectionDurationSeconds: Int = 60
    
    /**
     * 用户点击「开始检测」：先弹出检测须知（由 Screen 根据 showNoticeDialog 显示，用户点确定后调用 onNoticeConfirmed）
     * 中文流程使用此方法；英文若未做弹窗可调用 startDiagnosis() 直接开始第一段。
     */
    fun showNoticeDialog() {
        if (_uiState.value.detectionPhase != PHASE_IDLE || _uiState.value.isDiagnosing) return
        _uiState.value = _uiState.value.copy(showNoticeDialog = true)
    }
    
    /**
     * 直接开始第一段（供英文或未使用检测须知弹窗时调用，与 onNoticeConfirmed 效果相同）
     */
    fun startDiagnosis() {
        if (_uiState.value.detectionPhase != PHASE_IDLE || _uiState.value.isDiagnosing) return
        startFirstSegment()
    }
    
    /**
     * 用户确认检测须知后：关闭弹窗并开始第一段采集
     */
    fun onNoticeConfirmed() {
        _uiState.value = _uiState.value.copy(showNoticeDialog = false)
        startFirstSegment()
    }
    
    /**
     * 开始第一段采集
     */
    private fun startFirstSegment() {
        viewModelScope.launch {
            if (!isConnected.value) {
                addLog("设备未连接，无法启动", LogType.WARNING)
                return@launch
            }
            try {
                segment1Data = null
                usbManager.clearCollectedData()
                dataCounter = 0
                _chartData.value = emptyList()
                lastDataTime = 0
                _uiState.value = _uiState.value.copy(
                    isDiagnosing = true,
                    diagnosisResult = null,
                    collectedDataCount = 0,
                    requestError = null,
                    detectionPhase = PHASE_FIRST_COLLECTING
                )
                usbManager.sendCommand("mode=3\\r\\n")
                addLog("开始第一段脉诊检测", LogType.SUCCESS)
            } catch (e: Exception) {
                addLog("启动失败: ${e.message}", LogType.ERROR)
                _uiState.value = _uiState.value.copy(isDiagnosing = false, detectionPhase = PHASE_IDLE)
            }
        }
    }
    
    /**
     * 用户确认「请换手」后：关闭弹窗并自动开始第二段采集
     */
    fun onSwitchHandConfirmed() {
        _uiState.value = _uiState.value.copy(showSwitchHandDialog = false)
        startSecondSegment()
    }
    
    /**
     * 开始第二段采集（第一段数据已保存在 segment1Data）
     */
    private fun startSecondSegment() {
        viewModelScope.launch {
            if (!isConnected.value) {
                addLog("设备未连接，无法启动", LogType.WARNING)
                return@launch
            }
            try {
                usbManager.clearCollectedData()
                dataCounter = 0
                _chartData.value = emptyList()
                lastDataTime = 0
                _uiState.value = _uiState.value.copy(
                    isDiagnosing = true,
                    collectedDataCount = 0,
                    detectionPhase = PHASE_SECOND_COLLECTING
                )
                usbManager.sendCommand("mode=3\\r\\n")
                addLog("开始第二段脉诊检测", LogType.SUCCESS)
            } catch (e: Exception) {
                addLog("启动失败: ${e.message}", LogType.ERROR)
                _uiState.value = _uiState.value.copy(isDiagnosing = false)
            }
        }
    }
    
    /**
     * 停止脉诊（用户点击停止：不论第几段都作废，必须从第一段重新开始）
     */
    fun stopDiagnosis() {
        viewModelScope.launch {
            try {
                usbManager.sendCommand("mode=0\\r\\n")
                segment1Data = null
                usbManager.clearCollectedData()
                dataCounter = 0
                _chartData.value = emptyList()
                lastDataTime = 0
                _uiState.value = _uiState.value.copy(
                    isDiagnosing = false,
                    detectionPhase = PHASE_IDLE,
                    showSwitchHandDialog = false,
                    collectedDataCount = 0
                )
                addLog("已停止检测，请重新开始", LogType.INFO)
            } catch (e: Exception) {
                addLog("停止失败: ${e.message}", LogType.ERROR)
            }
        }
    }
    
    // 结果数据状态
    private val _resultData = MutableStateFlow<String?>(null)
    val resultData: StateFlow<String?> = _resultData.asStateFlow()
    
    private val _isLoadingResult = MutableStateFlow(false)
    val isLoadingResult: StateFlow<Boolean> = _isLoadingResult.asStateFlow()
    
    // 错误弹窗状态
    private val _errorDialogMessage = MutableStateFlow<String?>(null)
    val errorDialogMessage: StateFlow<String?> = _errorDialogMessage.asStateFlow()
    
    /**
     * 显示错误弹窗
     */
    fun showErrorDialog(message: String) {
        _errorDialogMessage.value = message
    }
    
    /**
     * 关闭错误弹窗
     */
    fun dismissErrorDialog() {
        _errorDialogMessage.value = null
    }
    
    /**
     * 查看结果 - 提交第一段+第二段合并数据，请求接口并返回结果
     */
    fun viewResult(onSuccess: (String) -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(requestError = null)
                val segment2 = usbManager.getCollectedData()
                val leftHandData = segment1Data?.map { it.copyOf() } ?: emptyList()
                val rightHandData = segment2.map { it.copyOf() }
                if (leftHandData.isEmpty() && rightHandData.isEmpty()) {
                    val errorMsg = "没有可查看的数据，请先完成两次检测"
                    addLog(errorMsg, LogType.WARNING)
                    _uiState.value = _uiState.value.copy(requestError = errorMsg)
                    onError(errorMsg)
                    return@launch
                }
                _isLoadingResult.value = true
                val logMsg = "正在请求结果，左手 ${leftHandData.size} 条、右手 ${rightHandData.size} 条..."
                addLog(logMsg, LogType.INFO)
                val result = api.submitPulseData(leftHandData, rightHandData)
                
                when (result) {
                    is ApiResult.Success -> {
                        val response = result.data
                        // 检查code和status
                        if (response.code == 200 && response.result != null && response.result.status == "000") {
                            val appointNo = response.result.appointNo
                            _resultData.value = appointNo
                            val successMsg = "提交成功"
                            addLog(successMsg, LogType.SUCCESS)
                            
                            // 清空错误信息
                            _uiState.value = _uiState.value.copy(requestError = null)
                            
                            // 只有成功时才跳转，传递appointNo
                            onSuccess(appointNo)
                        } else {
                            // code不是200或status不是000，显示错误信息
                            val errorMsg = response.message ?: "请求失败"
                            _resultData.value = null
                            addLog(errorMsg, LogType.ERROR)
                            _uiState.value = _uiState.value.copy(requestError = errorMsg)
                            onError(errorMsg)
                        }
                    }
                    is ApiResult.Error -> {
                        val errorMsg = result.message
                        _resultData.value = null
                        addLog(errorMsg, LogType.ERROR)
                        _uiState.value = _uiState.value.copy(requestError = errorMsg)
                        onError(errorMsg)
                    }
                }
            } catch (e: Exception) {
                val errorMsg = "请求异常: ${e.message ?: "未知错误"}"
                _resultData.value = null
                addLog(errorMsg, LogType.ERROR)
                _uiState.value = _uiState.value.copy(requestError = errorMsg)
                onError(errorMsg)
            } finally {
                _isLoadingResult.value = false
            }
        }
    }
    
    /**
     * 清空结果数据
     */
    fun clearResult() {
        _resultData.value = null
    }
    
    /**
     * 清空图表数据
     */
    fun clearChartData() {
        _chartData.value = emptyList()
        dataCounter = 0
    }
    
    /**
     * 重置检测界面所有状态
     */
    fun resetDiagnosisState() {
        viewModelScope.launch {
            try {
                // 停止诊断（如果正在运行）
                if (_uiState.value.isDiagnosing) {
                    usbManager.sendCommand("mode=0\\r\\n")
                }
                
                // 清空所有数据
                usbManager.clearCollectedData()
                clearChartData()
                clearResult()
                
                segment1Data = null
                _uiState.value = PulseDiagnosisUiState(
                    isLoading = false,
                    isDiagnosing = false,
                    diagnosisResult = null,
                    isConnected = _uiState.value.isConnected,
                    collectedDataCount = 0,
                    requestError = null,
                    detectionPhase = PHASE_IDLE,
                    showNoticeDialog = false,
                    showSwitchHandDialog = false
                )
                dataCounter = 0
                lastDataTime = 0
                addLog("已重置检测界面状态", LogType.INFO)
            } catch (e: Exception) {
                addLog("重置状态失败: ${e.message}", LogType.ERROR)
            }
        }
    }
    
    /**
     * 提交数据
     */
    fun submitData() {
        viewModelScope.launch {
            try {
                val data = usbManager.getCollectedData()
                if (data.isEmpty()) {
                    addLog("没有可提交的数据", LogType.WARNING)
                    return@launch
                }
                addLog("准备提交数据: ${data.size} 条", LogType.INFO)
                addLog("数据量较大，传输可能需要较长时间，请耐心等待...", LogType.INFO)
                val result = api.submitPulseData(emptyList(), data)
                
                when (result) {
                    is ApiResult.Success -> {
                        addLog("提交成功: ${result.data}", LogType.SUCCESS)
                        usbManager.clearCollectedData()
                        _uiState.value = _uiState.value.copy(collectedDataCount = 0)
                    }
                    is ApiResult.Error -> {
                        addLog("提交失败: ${result.message}", LogType.ERROR)
                    }
                }
            } catch (e: Exception) {
                addLog("提交数据错误: ${e.message}", LogType.ERROR)
            }
        }
    }
    

    
    /**
     * 清空日志
     */
    fun clearLogs() {
        _logMessages.value = emptyList()
    }
    
    /**
     * 添加日志
     */
    private fun addLog(message: String, type: LogType) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        _logMessages.value = (_logMessages.value + LogMessage(timestamp, message, type))
            .takeLast(100) // 限制最多100条
    }
}

/** 检测阶段：0=未开始, 1=第一段采集中, 2=第一段完成待换手, 3=第二段采集中, 4=两段都完成 */
const val PHASE_IDLE = 0
const val PHASE_FIRST_COLLECTING = 1
const val PHASE_FIRST_DONE = 2
const val PHASE_SECOND_COLLECTING = 3
const val PHASE_BOTH_DONE = 4

/**
 * 脉诊页面UI状态
 */
data class PulseDiagnosisUiState(
    val isLoading: Boolean = true,
    val isDiagnosing: Boolean = false,
    val diagnosisResult: String? = null,
    val isConnected: Boolean = false,
    val collectedDataCount: Int = 0,
    val requestError: String? = null,  // 请求错误信息
    val detectionPhase: Int = PHASE_IDLE,           // 检测阶段
    val showNoticeDialog: Boolean = false,          // 检测须知弹窗（点击开始时显示）
    val showSwitchHandDialog: Boolean = false       // 请换手弹窗（第一段设备自动结束后显示）
)

/**
 * 图表数据点
 * 包含第1列、第4列、第7列的数据
 */
data class ChartDataPoint(
    val column1: Int,  // 第1列数据
    val column4: Int,  // 第4列数据
    val column7: Int   // 第7列数据
)

