package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nxunai.aipulsedevice.data.model.DeviceConfig
import com.nxunai.aipulsedevice.data.model.VersionCheckResponse
import com.nxunai.aipulsedevice.data.model.VersionCheckResult
import com.nxunai.aipulsedevice.data.repository.DeviceRepository
import com.nxunai.aipulsedevice.data.api.RetrofitClient
import com.nxunai.aipulsedevice.utils.DeviceSerialNumberManager
import com.nxunai.aipulsedevice.utils.DeviceSerialNumbers
import com.nxunai.aipulsedevice.utils.NetworkChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 设备配置 ViewModel
 * 统一管理设备序列号和配置的获取、缓存和状态
 */
class DeviceConfigViewModel(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
    val deviceSerialNumberManager: DeviceSerialNumberManager
) : ViewModel() {
    
    companion object {
        private const val TAG = "DeviceConfigViewModel"
        // 本次启动的设备序列号检测状态（使用 Application 级别的单例来管理）
        // 每次启动时，第一个 ViewModel 实例会重新检测，其他实例从 DataStore 读取
        @Volatile
        private var isDeviceSerialNumberCheckedInThisProcess: Boolean = false
        
        /**
         * 重置检测状态（每次 APP 启动时调用，由 Application 或第一个 ViewModel 实例调用）
         */
        fun resetDetectionState() {
            isDeviceSerialNumberCheckedInThisProcess = false
        }
    }
    
    // 实例变量：标记当前 ViewModel 实例是否已检测（用于防止同一个实例重复检测）
    private var isCheckedInThisInstance = false
    
    // 设备序列号状态
    private val _deviceSerialNumbers = MutableStateFlow<DeviceSerialNumbers?>(null)
    val deviceSerialNumbers: StateFlow<DeviceSerialNumbers?> = _deviceSerialNumbers.asStateFlow()

    // 设备配置状态
    private val _deviceConfig = MutableStateFlow<DeviceConfig?>(null)
    val deviceConfig: StateFlow<DeviceConfig?> = _deviceConfig.asStateFlow()

    // 配置是否已加载
    private val _isConfigLoaded = MutableStateFlow(false)
    val isConfigLoaded: StateFlow<Boolean> = _isConfigLoaded.asStateFlow()

    // 配置获取是否失败
    private val _configFetchFailed = MutableStateFlow(false)
    val configFetchFailed: StateFlow<Boolean> = _configFetchFailed.asStateFlow()
    
    // 配置加载失败原因
    enum class ConfigLoadFailureReason {
        NONE,           // 未失败
        NO_NETWORK,     // 无网络连接
        NETWORK_ERROR,  // 网络错误（有网络但请求失败）
        API_ERROR,      // API返回错误（如设备不存在、解析错误等）
        OTHER_ERROR     // 其他错误
    }
    
    private val _configLoadFailureReason = MutableStateFlow(ConfigLoadFailureReason.NONE)
    val configLoadFailureReason: StateFlow<ConfigLoadFailureReason> = _configLoadFailureReason.asStateFlow()

    // 已移除 init 中的自动初始化
    // 现在由 SplashActivity 在启动页渲染后手动调用 loadDeviceSerialNumbers() 和 fetchConfigIfNeeded()
    // 这样可以确保启动页先显示，然后再获取配置
    
    /**
     * 加载设备序列号（每次启动都重新检测）
     * 检测完成后保存到 DataStore，用于本次启动过程中不同 Activity 之间共享状态
     */
    fun loadDeviceSerialNumbers() {
        // 如果本次启动已经检测过（在同一个进程中的其他 ViewModel 实例），从 DataStore 读取
        if (isDeviceSerialNumberCheckedInThisProcess) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val serialNumbers = deviceSerialNumberManager.getDeviceSerialNumbers()
                    withContext(Dispatchers.Main) {
                        _deviceSerialNumbers.value = serialNumbers
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "从 DataStore 读取设备序列号失败: ${e.message}", e)
                }
            }
            return
        }
        
        // 如果当前实例已经检测过，直接返回（防止同一个实例重复检测）
        if (isCheckedInThisInstance) {
            return
        }
        
        // 每次启动都重新检测设备序列号（第一个调用此方法的 ViewModel 实例会执行检测）
        viewModelScope.launch(Dispatchers.IO) {
            try {
                isCheckedInThisInstance = true
                isDeviceSerialNumberCheckedInThisProcess = true
                
                // 重新检测设备序列号（initialize 会重新读取硬件，不依赖上次的缓存）
                deviceSerialNumberManager.initialize()
                
                // 从 DataStore 读取检测结果（initialize 已经更新了 DataStore，用于本次启动过程中不同 Activity 之间共享）
                val serialNumbers = deviceSerialNumberManager.getDeviceSerialNumbers()
                
                // 确保在主线程更新状态
                withContext(Dispatchers.Main) {
                    _deviceSerialNumbers.value = serialNumbers
                }
            } catch (e: Exception) {
                Log.e(TAG, "检测设备序列号失败: ${e.message}", e)
                isDeviceSerialNumberCheckedInThisProcess = true // 即使失败也标记为已检测，避免重复尝试
                withContext(Dispatchers.Main) {
                    _deviceSerialNumbers.value = DeviceSerialNumbers(null, null)
                }
            }
        }
    }
    
    /**
     * 设置配置加载失败原因（供外部调用，例如启动页检测到无网络时）
     * 同时保存到 DataStore，确保不同 Activity 的 ViewModel 实例能共享状态
     */
    fun setConfigLoadFailureReason(reason: ConfigLoadFailureReason) {
        _configLoadFailureReason.value = reason
        _configFetchFailed.value = (reason != ConfigLoadFailureReason.NONE)
        
        // 保存到 DataStore，确保不同 Activity 的 ViewModel 实例能共享状态
        viewModelScope.launch(Dispatchers.IO) {
            try {
                deviceRepository.saveConfigLoadFailureReason(reason.name)
            } catch (e: Exception) {
                Log.e(TAG, "保存配置加载失败原因失败: ${e.message}", e)
            }
        }
    }
    
    /**
     * 从 DataStore 加载配置加载失败原因（在 ViewModel 初始化时调用）
     */
    private fun loadConfigLoadFailureReason() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val reasonName = deviceRepository.getConfigLoadFailureReason()
                if (reasonName != null) {
                    val reason = try {
                        ConfigLoadFailureReason.valueOf(reasonName)
                    } catch (e: Exception) {
                        ConfigLoadFailureReason.NONE
                    }
                    withContext(Dispatchers.Main) {
                        _configLoadFailureReason.value = reason
                        _configFetchFailed.value = (reason != ConfigLoadFailureReason.NONE)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "加载配置加载失败原因失败: ${e.message}", e)
            }
        }
    }
    
    init {
        // 初始化时从 DataStore 加载失败原因（用于本次启动过程中不同 Activity 之间共享）
        loadConfigLoadFailureReason()
        // 注意：不在 init 中加载设备序列号，因为每次启动都必须重新检测
        // 设备序列号由启动页（SplashActivity）调用 loadDeviceSerialNumbers() 进行检测
        // 首页（HomeScreen）如果启动页已经检测过，会从 DataStore 读取（本次启动的缓存）
    }
    
    /**
     * 从缓存加载配置
     * 改为 public，供外部调用（例如首页需要从缓存读取配置时）
     */
    fun loadCachedConfig() {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = deviceRepository.isDeviceConfigLoaded()
            _isConfigLoaded.value = loaded
            
            if (loaded) {
                try {
                    val config = deviceRepository.getDeviceConfig().first()
                    withContext(Dispatchers.Main) {
                        _deviceConfig.value = config
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "从缓存读取配置失败: ${e.message}", e)
                }
            }
        }
    }
    
    /**
     * 获取配置（如果需要）
     * @param forceRefresh 是否强制刷新
     * @return 是否成功获取配置
     */
    suspend fun fetchConfigIfNeeded(forceRefresh: Boolean = false): Boolean {
        return withContext(Dispatchers.IO) {
            
            val serialNumbers = _deviceSerialNumbers.value
            if (serialNumbers == null || !serialNumbers.isComplete()) {
                Log.e(TAG, "设备序列号不完整，无法获取配置")
                return@withContext false
            }
            
            val pulseDeviceSn = serialNumbers.sensorBoardSn
            if (pulseDeviceSn.isNullOrEmpty()) {
                Log.e(TAG, "传感器序列号为空，无法获取配置")
                return@withContext false
            }
            
            // 如果不强制刷新，检查配置是否已加载
            if (!forceRefresh && _isConfigLoaded.value) {
                val config = deviceRepository.getDeviceConfig().first()
                withContext(Dispatchers.Main) {
                    _deviceConfig.value = config
                }
                return@withContext true
            }
            
            // 获取配置
            try {
                // 检查网络状态
                val hasNetwork = NetworkChecker.isNetworkAvailable(context)
                if (!hasNetwork) {
                    withContext(Dispatchers.Main) {
                        _configFetchFailed.value = true
                        _configLoadFailureReason.value = ConfigLoadFailureReason.NO_NETWORK
                    }
                    Log.e(TAG, "配置获取失败：无网络连接")
                    return@withContext false
                }
                
                val config = deviceRepository.fetchDeviceConfig(pulseDeviceSn, forceRefresh)
                withContext(Dispatchers.Main) {
                    if (config != null) {
                        _deviceConfig.value = config
                        _isConfigLoaded.value = true
                        _configFetchFailed.value = false
                        _configLoadFailureReason.value = ConfigLoadFailureReason.NONE
                        // 配置成功加载，清除失败原因
                        viewModelScope.launch(Dispatchers.IO) {
                            try {
                                deviceRepository.saveConfigLoadFailureReason(ConfigLoadFailureReason.NONE.name)
                            } catch (e: Exception) {
                                Log.e(TAG, "清除配置加载失败原因失败: ${e.message}", e)
                            }
                        }
                    } else {
                        _configFetchFailed.value = true
                        // 有网络但获取配置失败，可能是API错误（如设备不存在、解析错误等）
                        _configLoadFailureReason.value = ConfigLoadFailureReason.API_ERROR
                        // 保存失败原因
                        viewModelScope.launch(Dispatchers.IO) {
                            try {
                                deviceRepository.saveConfigLoadFailureReason(ConfigLoadFailureReason.API_ERROR.name)
                            } catch (e: Exception) {
                                Log.e(TAG, "保存配置加载失败原因失败: ${e.message}", e)
                            }
                        }
                        Log.e(TAG, "配置获取失败，返回null")
                    }
                }
                config != null
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _configFetchFailed.value = true
                    // 判断异常类型
                    val hasNetwork = NetworkChecker.isNetworkAvailable(context)
                    if (hasNetwork) {
                        // 有网络但获取失败，可能是API错误（如设备不存在、解析错误等）
                        _configLoadFailureReason.value = ConfigLoadFailureReason.API_ERROR
                        viewModelScope.launch(Dispatchers.IO) {
                            try {
                                deviceRepository.saveConfigLoadFailureReason(ConfigLoadFailureReason.API_ERROR.name)
                            } catch (ex: Exception) {
                                Log.e(TAG, "保存配置加载失败原因失败: ${ex.message}", ex)
                            }
                        }
                    } else {
                        _configLoadFailureReason.value = ConfigLoadFailureReason.NO_NETWORK
                        viewModelScope.launch(Dispatchers.IO) {
                            try {
                                deviceRepository.saveConfigLoadFailureReason(ConfigLoadFailureReason.NO_NETWORK.name)
                            } catch (ex: Exception) {
                                Log.e(TAG, "保存配置加载失败原因失败: ${ex.message}", ex)
                            }
                        }
                    }
                }
                Log.e(TAG, "配置获取异常: ${e.message}", e)
                false
            }
        }
    }
    
    /**
     * 检查并获取最新激活状态（用于未激活设备）
     * @return 最新配置，如果获取失败返回null
     */
    suspend fun checkActivationStatus(): DeviceConfig? {
        return withContext(Dispatchers.IO) {
            if (!NetworkChecker.isNetworkAvailable(context)) {
                return@withContext null
            }
            
            val serialNumbers = _deviceSerialNumbers.value
            if (serialNumbers == null || !serialNumbers.isComplete()) {
                Log.e(TAG, "设备序列号不完整，无法检查激活状态")
                return@withContext null
            }
            
            val pulseDeviceSn = serialNumbers.sensorBoardSn
            if (pulseDeviceSn.isNullOrEmpty()) {
                Log.e(TAG, "传感器序列号为空，无法检查激活状态")
                return@withContext null
            }
            
            try {
                val config = deviceRepository.fetchDeviceConfig(pulseDeviceSn, forceRefresh = true)
                if (config != null) {
                    withContext(Dispatchers.Main) {
                        _deviceConfig.value = config
                        if (config.status == 2) {
                            _isConfigLoaded.value = true
                        }
                    }
                }
                config
            } catch (e: Exception) {
                Log.e(TAG, "检查激活状态失败: ${e.message}", e)
                null
            }
        }
    }
    
    /**
     * 监听网络状态变化并自动获取配置
     * 当网络恢复时，如果配置未加载，会自动获取配置
     */
    fun onNetworkAvailable() {
        viewModelScope.launch(Dispatchers.IO) {
            val configAlreadyLoaded = _isConfigLoaded.value || _deviceConfig.value != null
            
            // 如果之前因为无网络导致配置未加载，现在网络恢复了，重新获取配置
            if (!configAlreadyLoaded || _configLoadFailureReason.value == ConfigLoadFailureReason.NO_NETWORK) {
                // 如果设备序列号未加载，从缓存读取（不重新检测）
                if (_deviceSerialNumbers.value == null) {
                    try {
                        val cached = deviceSerialNumberManager.getDeviceSerialNumbers()
                        withContext(Dispatchers.Main) {
                            _deviceSerialNumbers.value = cached
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "从缓存读取设备序列号失败: ${e.message}", e)
                    }
                }
                // 重新获取配置
                fetchConfigIfNeeded(forceRefresh = true)
            } else {
                loadCachedConfig()
            }
        }
    }
    
    /**
     * 检查设备是否已激活
     */
    val isActivated: Boolean
        get() = _deviceConfig.value?.status == 2
    
    /**
     * 检查系统是否就绪（序列号完整 + 配置已加载）
     */
    val isSystemReady: Boolean
        get() = _deviceSerialNumbers.value?.isComplete() == true && _isConfigLoaded.value
    
    /**
     * 检查最新版本
     * 使用从配置中获取的 api_address，如果配置未加载则使用配置接口地址
     * @return 版本检查响应，如果检查失败返回null
     */
    suspend fun checkVersion(): VersionCheckResponse? {
        return withContext(Dispatchers.IO) {
            try {
                if (!NetworkChecker.isNetworkAvailable(context)) {
                    return@withContext null
                }
                
                // 尝试从配置中获取 api_address
                val apiAddress = try {
                    _deviceConfig.value?.apiAddress
                } catch (e: Exception) {
                    null
                }
                
                // 使用从配置中获取的 api_address，如果为空则无法检查版本
                val apiService = RetrofitClient.getApiServiceWithAddress(context, apiAddress)
                    ?: return@withContext null
                
                val response = apiService.checkVersion()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success && body.code == 200) {
                        return@withContext body
                    } else if (body.code == 400) {
                        // 400 错误表示没有找到版本信息，当作已是最新版本处理
                        return@withContext VersionCheckResponse(
                            code = 200,
                            success = true,
                            message = body.message,
                            result = VersionCheckResult(forceUpdate = false)
                        )
                    } else {
                        Log.e(TAG, "版本检查失败: code=${body.code}, message=${body.message}")
                        return@withContext null
                    }
                } else {
                    Log.e(TAG, "版本检查失败: ${response.code()}")
                    null
                }
            } catch (e: Exception) {
                // 如果是 JSON 解析错误（result 是数组而不是对象），当作已是最新版本处理
                val errorMessage = e.message ?: ""
                if (errorMessage.contains("BEGIN_ARRAY") || 
                    errorMessage.contains("BEGIN_OBJECT") ||
                    errorMessage.contains("IllegalStateException") ||
                    e is IllegalStateException) {
                    return@withContext VersionCheckResponse(
                        code = 200,
                        success = true,
                        message = "已是最新版本",
                        result = VersionCheckResult(forceUpdate = false)
                    )
                }
                Log.e(TAG, "版本检查异常: $errorMessage", e)
                null
            }
        }
    }
}
