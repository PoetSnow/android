package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import android.util.Log
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.utils.DeviceSerialNumbers
import com.nxunai.aipulsedevice.utils.NetworkChecker
import com.nxunai.aipulsedevice.data.model.DeviceConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 系统检查结果（保留用于向后兼容）
 * 新的代码应该使用 SystemStateManager 来管理不同的状态
 */
sealed class SystemCheckResult {
    object Success : SystemCheckResult()
    data class Error(val type: ErrorType, val message: String) : SystemCheckResult()
    
    enum class ErrorType {
        SERIAL_NUMBER_INCOMPLETE,  // 设备序列号不完整
        CONFIG_NOT_LOADED,          // 配置未加载
        CONFIG_FETCH_FAILED,        // 配置获取失败
        NOT_ACTIVATED,              // 设备未激活
        NO_NETWORK,                 // 无网络连接
        CAMERA_UNAVAILABLE          // 摄像头不可用
    }
}

/**
 * 系统检查辅助类
 * 封装系统检查逻辑，支持不同的检查策略
 */
class SystemCheckHelper(
    private val context: Context,
    private val deviceConfigViewModel: DeviceConfigViewModel,
    private val cameraManagerViewModel: CameraManagerViewModel? = null
) {
    
    companion object {
        private const val TAG = "SystemCheckHelper"
    }
    
    /**
     * 检查系统状态（基础检查）
     */
    suspend fun checkSystem(): SystemCheckResult {
        // 检查1：设备序列号
        val serialNumbers = deviceConfigViewModel.deviceSerialNumbers.value
        Log.d(TAG, "检查系统状态: serialNumbers=$serialNumbers, isComplete=${serialNumbers?.isComplete()}")
        if (serialNumbers?.isComplete() != true) {
            Log.w(TAG, "设备序列号不完整: androidBoardSn=${serialNumbers?.androidBoardSn}, sensorBoardSn=${serialNumbers?.sensorBoardSn}")
            return SystemCheckResult.Error(
                SystemCheckResult.ErrorType.SERIAL_NUMBER_INCOMPLETE,
                "设备序列号不完整，无法使用系统"
            )
        }
        
        // 检查2：配置是否已加载
        if (!deviceConfigViewModel.isConfigLoaded.value) {
            val isNetworkAvailable = NetworkChecker.isNetworkAvailable(context)
            if (isNetworkAvailable) {
                Log.w(TAG, "设备配置未加载（配置获取失败）")
                return SystemCheckResult.Error(
                    SystemCheckResult.ErrorType.CONFIG_FETCH_FAILED,
                    "设备配置未加载（配置获取失败），无法使用系统"
                )
            } else {
                Log.w(TAG, "无网络连接，无法获取配置")
                return SystemCheckResult.Error(
                    SystemCheckResult.ErrorType.NO_NETWORK,
                    "无网络连接，无法获取配置"
                )
            }
        }
        
        return SystemCheckResult.Success
    }
    
    /**
     * 检查系统状态（包含激活检查）
     */
    suspend fun checkSystemWithActivation(
        onNotActivated: suspend () -> Unit = {}
    ): SystemCheckResult {
        // 基础检查
        val baseCheck = checkSystem()
        if (baseCheck !is SystemCheckResult.Success) {
            return baseCheck
        }
        
        // 检查3：设备是否已激活
        if (!deviceConfigViewModel.isActivated) {
            Log.w(TAG, "设备未激活")
            // 尝试获取最新激活状态
            val latestConfig = deviceConfigViewModel.checkActivationStatus()
            if (latestConfig?.status == 2) {
                Log.d(TAG, "获取最新配置后，设备已激活")
                return SystemCheckResult.Success
            }
            
            onNotActivated()
            return SystemCheckResult.Error(
                SystemCheckResult.ErrorType.NOT_ACTIVATED,
                "设备未激活"
            )
        }
        
        // 检查4：网络连接（已激活的情况下）
        if (!NetworkChecker.isNetworkAvailable(context)) {
            Log.w(TAG, "无网络连接")
            return SystemCheckResult.Error(
                SystemCheckResult.ErrorType.NO_NETWORK,
                "无网络连接"
            )
        }
        
        return SystemCheckResult.Success
    }
    
    /**
     * 检查摄像头功能（只检查摄像头，不检查传感器）
     * 用于舌诊、面诊、穴位等只需要摄像头的功能
     */
    suspend fun checkCameraOnly(): SystemCheckResult {
        // 只检查摄像头是否存在
        val hasCamera = cameraManagerViewModel?.cameraState?.value?.hasCamera == true
        if (!hasCamera) {
            Log.w(TAG, "摄像头未连接")
            return SystemCheckResult.Error(
                SystemCheckResult.ErrorType.SERIAL_NUMBER_INCOMPLETE, // 复用错误类型，但实际是摄像头未连接
                context.getString(R.string.usb_camera_not_connected)
            )
        }
        
        return SystemCheckResult.Success
    }
    
    /**
     * 检查并执行操作（带回调）
     * @param scope 协程作用域
     * @param action 检查通过后执行的操作
     * @param onError 检查失败时的回调
     */
    fun checkAndExecute(
        scope: kotlinx.coroutines.CoroutineScope,
        action: () -> Unit,
        onError: (SystemCheckResult.Error) -> Unit
    ) {
        scope.launch(Dispatchers.IO) {
            val result = checkSystemWithActivation {
                // 设备未激活时，尝试获取最新配置
                val latestConfig = deviceConfigViewModel.checkActivationStatus()
                if (latestConfig?.status == 2) {
                    // 已激活，继续执行
                    return@checkSystemWithActivation
                }
            }
            
            when (result) {
                is SystemCheckResult.Success -> {
                    withContext(Dispatchers.Main) {
                        action()
                    }
                }
                is SystemCheckResult.Error -> {
                    withContext(Dispatchers.Main) {
                        onError(result)
                    }
                }
            }
        }
    }
    
    /**
     * 检查摄像头并执行操作（只检查摄像头，不检查传感器）
     * 用于舌诊、面诊、穴位等只需要摄像头的功能
     * @param scope 协程作用域
     * @param action 检查通过后执行的操作
     * @param onError 检查失败时的回调
     */
    fun checkCameraAndExecute(
        scope: kotlinx.coroutines.CoroutineScope,
        action: () -> Unit,
        onError: (SystemCheckResult.Error) -> Unit
    ) {
        scope.launch(Dispatchers.IO) {
            val result = checkCameraOnly()
            
            when (result) {
                is SystemCheckResult.Success -> {
                    withContext(Dispatchers.Main) {
                        action()
                    }
                }
                is SystemCheckResult.Error -> {
                    withContext(Dispatchers.Main) {
                        onError(result)
                    }
                }
            }
        }
    }
}
