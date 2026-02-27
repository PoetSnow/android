package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.utils.NetworkChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 系统状态管理器
 * 分别管理不同的系统状态：设备序列号、激活状态、网络状态、摄像头状态等
 */
class SystemStateManager(
    private val context: Context,
    private val deviceConfigViewModel: DeviceConfigViewModel,
    private val cameraManagerViewModel: CameraManagerViewModel?
) {
    
    // ========== 1. 设备序列号状态 ==========
    /**
     * 设备序列号检查结果
     */
    sealed class DeviceSerialNumberState {
        object Checking : DeviceSerialNumberState()
        data class Complete(val hasAndroidBoard: Boolean, val hasSensor: Boolean) : DeviceSerialNumberState()
        data class Incomplete(val hasAndroidBoard: Boolean, val hasSensor: Boolean, val message: String) : DeviceSerialNumberState()
    }
    
    private val _deviceSerialNumberState = MutableStateFlow<DeviceSerialNumberState>(DeviceSerialNumberState.Checking)
    val deviceSerialNumberState: StateFlow<DeviceSerialNumberState> = _deviceSerialNumberState.asStateFlow()
    
    /**
     * 检查设备序列号状态
     */
    fun checkDeviceSerialNumber() {
        val serialNumbers = deviceConfigViewModel.deviceSerialNumbers.value
        if (serialNumbers == null) {
            _deviceSerialNumberState.value = DeviceSerialNumberState.Checking
            return
        }
        
        val hasAndroidBoard = !serialNumbers.androidBoardSn.isNullOrEmpty()
        val hasSensor = !serialNumbers.sensorBoardSn.isNullOrEmpty()
        
        if (hasAndroidBoard && hasSensor) {
            _deviceSerialNumberState.value = DeviceSerialNumberState.Complete(hasAndroidBoard, hasSensor)
        } else {
            val message = when {
                !hasAndroidBoard && !hasSensor -> "未检测到安卓主板和传感器，请检查设备连接"
                !hasAndroidBoard -> "未检测到安卓主板，请检查设备"
                !hasSensor -> "未检测到传感器主板，请连接传感器后重试"
                else -> "设备序列号不完整"
            }
            _deviceSerialNumberState.value = DeviceSerialNumberState.Incomplete(hasAndroidBoard, hasSensor, message)
        }
    }
    
    // ========== 2. 激活状态 ==========
    /**
     * 设备激活状态
     */
    sealed class ActivationState {
        object Unknown : ActivationState()
        object Activated : ActivationState()
        data class NotActivated(val message: String = "设备未激活") : ActivationState()
        object Checking : ActivationState()
    }
    
    private val _activationState = MutableStateFlow<ActivationState>(ActivationState.Unknown)
    val activationState: StateFlow<ActivationState> = _activationState.asStateFlow()
    
    /**
     * 检查激活状态
     */
    fun checkActivationState() {
        val isActivated = deviceConfigViewModel.isActivated
        if (isActivated) {
            _activationState.value = ActivationState.Activated
        } else {
            _activationState.value = ActivationState.NotActivated()
        }
    }
    
    /**
     * 刷新激活状态（从网络获取最新状态）
     */
    suspend fun refreshActivationState() {
        _activationState.value = ActivationState.Checking
        val latestConfig = deviceConfigViewModel.checkActivationStatus()
        if (latestConfig?.status == 2) {
            _activationState.value = ActivationState.Activated
        } else {
            _activationState.value = ActivationState.NotActivated()
        }
    }
    
    // ========== 3. 配置加载状态 ==========
    /**
     * 配置加载状态
     */
    sealed class ConfigState {
        object NotLoaded : ConfigState()
        object Loading : ConfigState()
        data class Loaded(val isActivated: Boolean) : ConfigState()
        data class Failed(val message: String) : ConfigState()
    }
    
    private val _configState = MutableStateFlow<ConfigState>(ConfigState.NotLoaded)
    val configState: StateFlow<ConfigState> = _configState.asStateFlow()
    
    /**
     * 检查配置状态
     */
    fun checkConfigState() {
        val isConfigLoaded = deviceConfigViewModel.isConfigLoaded.value
        val isActivated = deviceConfigViewModel.isActivated
        val configFetchFailed = deviceConfigViewModel.configFetchFailed.value
        val deviceConfig = deviceConfigViewModel.deviceConfig.value
        val configLoadFailureReason = deviceConfigViewModel.configLoadFailureReason.value
        
        // 如果已有配置数据，即使 isConfigLoaded 为 false，也认为配置已加载
        // 这可以避免在配置刚获取成功但状态还未更新时显示错误
        val hasConfigData = deviceConfig != null
        
        if (isConfigLoaded || hasConfigData) {
            _configState.value = ConfigState.Loaded(isActivated)
        } else {
            // 如果配置正在加载中（有配置数据但还未标记为已加载），显示 Loading
            // 或者如果设备序列号不完整，也显示 Loading（等待序列号检测完成）
            val serialNumbers = deviceConfigViewModel.deviceSerialNumbers.value
            val isSerialNumberComplete = serialNumbers?.isComplete() == true
            
            // 【优先级最高】优先检查启动页记录的失败原因（无论设备序列号是否完成）
            if (configLoadFailureReason == DeviceConfigViewModel.ConfigLoadFailureReason.NO_NETWORK) {
                // 启动时无网络，立即标记为失败（即使设备序列号未完成）
                _configState.value = ConfigState.Failed("无网络连接，无法获取配置")
            } else if (configLoadFailureReason == DeviceConfigViewModel.ConfigLoadFailureReason.NETWORK_ERROR) {
                // 启动时有网络但请求失败
                _configState.value = ConfigState.Failed("配置获取失败，请重试")
            } else if (!isSerialNumberComplete) {
                // 设备序列号未完整，等待检测完成
                _configState.value = ConfigState.Loading
            } else if (configFetchFailed) {
                // 配置获取明确失败
                val isNetworkAvailable = NetworkChecker.isNetworkAvailable(context)
                if (isNetworkAvailable) {
                    _configState.value = ConfigState.Failed("配置获取失败，请重试")
                } else {
                    _configState.value = ConfigState.Failed("无网络连接，无法获取配置")
                }
            } else {
                // 配置正在加载中
                _configState.value = ConfigState.Loading
            }
        }
    }
    
    // ========== 4. 摄像头状态 ==========
    /**
     * 摄像头状态
     */
    sealed class CameraState {
        object Unknown : CameraState()
        object Available : CameraState()
        data class Unavailable(val message: String) : CameraState()
    }
    
    private val _cameraState = MutableStateFlow<CameraState>(CameraState.Unknown)
    val cameraState: StateFlow<CameraState> = _cameraState.asStateFlow()
    
    /**
     * 检查摄像头状态
     * 注意：传感器设备（VID: 0x0483, PID: 0x5740）的连接不应影响摄像头状态
     */
    fun checkCameraState() {
        if (cameraManagerViewModel == null) {
            _cameraState.value = CameraState.Unknown
            return
        }
        
        val cameraStateValue = cameraManagerViewModel.cameraState.value
        val hasCamera = cameraStateValue.hasCamera
        val isLoading = cameraStateValue.isLoading
        val currentDevice = cameraStateValue.currentDevice
        
        // 如果当前设备是传感器设备，不应该影响摄像头状态
        // 传感器设备：VID: 0x0483, PID: 0x5740
        // 传感器和摄像头完全独立，互不影响
        if (currentDevice != null && currentDevice.vendorId == 0x0483 && currentDevice.productId == 0x5740) {
            // 如果isLoading=true，说明库内部可能操作了传感器设备，需要清除这个状态
            // 但我们可以保持之前的摄像头状态，不更新为Unknown
            if (isLoading && _cameraState.value is CameraState.Available) {
                return
            }
            // 忽略传感器设备，保持之前的摄像头状态不变
            return
        }
        
        // 正常的摄像头状态检查逻辑
        if (isLoading) {
            // 如果之前摄像头可用，保持可用状态，不改为 Unknown
            if (_cameraState.value is CameraState.Available) {
                return
            }
            _cameraState.value = CameraState.Unknown
        } else if (hasCamera) {
            _cameraState.value = CameraState.Available
        } else {
            _cameraState.value = CameraState.Unavailable(
                message = context.getString(R.string.usb_camera_not_connected)
            )
        }
    }
    
    // ========== 5. 网络状态 ==========
    /**
     * 网络状态（从 StatusBarViewModel 获取，这里只是封装）
     */
    fun isNetworkAvailable(): Boolean {
        return NetworkChecker.isNetworkAvailable(context)
    }
    
    // ========== 综合检查方法 ==========
    /**
     * 检查所有状态（用于启动时）
     * 注意：摄像头检测已延迟，不在此处检测
     */
    fun checkAllStates() {
        checkDeviceSerialNumber()
        checkActivationState()
        checkConfigState()
        // 摄像头检测已延迟到系统启动完成后再执行，不在此处检测
        // checkCameraState()
    }
}
