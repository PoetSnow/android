package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nxunai.aipulsedevice.data.model.DeviceStatus
import com.nxunai.aipulsedevice.data.model.VersionCheckResponse
import com.nxunai.aipulsedevice.data.repository.DeviceRepository
import com.nxunai.aipulsedevice.utils.ApkInstaller
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 首页ViewModel
 */
class HomeViewModel(
    private val deviceRepository: DeviceRepository,
    private val deviceConfigViewModel: DeviceConfigViewModel
) : ViewModel() {
    
    private val _deviceStatus = MutableStateFlow<DeviceStatus?>(null)
    val deviceStatus: StateFlow<DeviceStatus?> = _deviceStatus.asStateFlow()
    
    // 版本检查相关状态
    private val _showForceUpdateDialog = MutableStateFlow(false)
    val showForceUpdateDialog: StateFlow<Boolean> = _showForceUpdateDialog.asStateFlow()
    
    private val _forceUpdateResponse = MutableStateFlow<VersionCheckResponse?>(null)
    val forceUpdateResponse: StateFlow<VersionCheckResponse?> = _forceUpdateResponse.asStateFlow()
    
    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()
    
    private val _downloadProgress = MutableStateFlow(0)
    val downloadProgress: StateFlow<Int> = _downloadProgress.asStateFlow()
    
    // 标记是否已经检测过版本
    private var hasCheckedVersion = false
    
    // 已注释：APP启动时不读取设备配置，直接渲染UI
    // 设备状态可以在需要时再加载（例如在设备信息页面）
    // init {
    //     loadDeviceStatus()
    // }
    
    /**
     * 加载设备状态
     * 可以在需要时手动调用此方法
     */
    fun loadDeviceStatus() {
        viewModelScope.launch {
            deviceRepository.getDeviceStatus().collect { status ->
                _deviceStatus.value = status
            }
        }
    }
    
    /**
     * 检查强制更新
     * @param currentVersionName 当前版本号
     * @return true 如果已检查过或正在检查，false 如果开始新的检查
     */
    fun checkForceUpdate(currentVersionName: String): Boolean {
        // 只在APP启动时检测一次
        if (hasCheckedVersion) {
            return false
        }
        
        // 检查 api_address 是否为空
        val deviceConfig = deviceConfigViewModel.deviceConfig.value
        if (deviceConfig?.apiAddress.isNullOrBlank()) {
            return false
        }
        
        hasCheckedVersion = true // 标记为已检测，避免重复检测
        
        viewModelScope.launch {
            try {
                val response = deviceConfigViewModel.checkVersion()
                if (response != null && response.success && response.code == 200) {
                    val result = response.result
                    if (result != null && result.versionName != null && result.versionName != currentVersionName) {
                        // 有新版本，判断是否强制更新
                        if (result.forceUpdate) {
                            // 强制更新，显示强制更新对话框
                            _forceUpdateResponse.value = response
                            _showForceUpdateDialog.value = true
                        }
                        // 非强制更新在设置页面处理，这里不处理
                    }
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "检查强制更新失败: ${e.message}", e)
                // 检查失败不影响正常使用
            }
        }
        
        return false
    }
    
    /**
     * 下载并安装更新
     * @param context Context
     * @param downloadUrl 下载链接
     * @param onProgressUpdate 进度更新回调
     */
    fun downloadAndInstallUpdate(
        context: Context,
        downloadUrl: String,
        onProgressUpdate: (Int) -> Unit = {}
    ) {
        if (_isDownloading.value) {
            return // 如果正在下载，不重复下载
        }
        
        viewModelScope.launch {
            _isDownloading.value = true
            _downloadProgress.value = 0
            
            try {
                val apkFile = ApkInstaller.downloadApk(context, downloadUrl) { progress ->
                    _downloadProgress.value = progress
                    onProgressUpdate(progress)
                }
                
                if (apkFile != null) {
                    // 下载成功，开始安装
                    ApkInstaller.installApk(context, apkFile)
                } else {
                    Log.e("HomeViewModel", "下载失败")
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "下载异常: ${e.message}", e)
            } finally {
                _isDownloading.value = false
                _downloadProgress.value = 0
            }
        }
    }
    
    /**
     * 关闭强制更新对话框
     */
    fun dismissForceUpdateDialog() {
        _showForceUpdateDialog.value = false
    }
}

