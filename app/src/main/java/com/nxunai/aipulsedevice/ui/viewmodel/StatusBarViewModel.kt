package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.telephony.TelephonyManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nxunai.aipulsedevice.utils.LocaleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 状态栏 ViewModel
 * 管理网络状态、电池电量、语言信息
 */
class StatusBarViewModel(private val context: Context) : ViewModel() {
    
    // 网络状态
    private val _networkStatus = MutableStateFlow<NetworkStatus>(NetworkStatus.Unknown)
    val networkStatus: StateFlow<NetworkStatus> = _networkStatus.asStateFlow()
    
    // 网络是否可用（用于触发配置获取）
    private val _isNetworkAvailable = MutableStateFlow<Boolean>(false)
    val isNetworkAvailable: StateFlow<Boolean> = _isNetworkAvailable.asStateFlow()
    
    // 信号强度 (0-3: 0=无信号, 1=弱, 2=中, 3=强)
    private val _signalStrength = MutableStateFlow<Int>(0)
    val signalStrength: StateFlow<Int> = _signalStrength.asStateFlow()
    
    // 电池电量
    private val _batteryLevel = MutableStateFlow<Int>(0)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()
    
    // 电池充电状态
    private val _isCharging = MutableStateFlow<Boolean>(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()
    
    // 当前语言
    private val _currentLanguage = MutableStateFlow<LocaleHelper.Language>(LocaleHelper.Language.CHINESE)
    val currentLanguage: StateFlow<LocaleHelper.Language> = _currentLanguage.asStateFlow()
    
    // 电池广播接收器
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val batteryPct = if (level >= 0 && scale > 0) {
                    (level * 100 / scale)
                } else {
                    0
                }
                _batteryLevel.value = batteryPct
                
                // 检查充电状态
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                _isCharging.value = isCharging
            }
        }
    }
    
    // 网络回调（Android 7使用）
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            updateNetworkStatus()
        }
        
        override fun onLost(network: Network) {
            updateNetworkStatus()
        }
        
        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            updateNetworkStatus()
        }
    }
    
    init {
        // 初始化网络状态
        updateNetworkStatus()
        
        // 初始化电池状态
        updateBatteryStatus()
        
        // 加载当前语言
        loadCurrentLanguage()
        
        // 注册电池监听
        registerBatteryReceiver()
        
        // 注册网络监听
        registerNetworkListener()
    }
    
    /**
     * 更新网络状态
     * Android 7 (API 24) 使用 NetworkCapabilities
     */
    private fun updateNetworkStatus() {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return
        
        val network = connectivityManager.activeNetwork ?: run {
            _networkStatus.value = NetworkStatus.Disconnected
            _signalStrength.value = 0
            _isNetworkAvailable.value = false
            return
        }
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: run {
            _networkStatus.value = NetworkStatus.Disconnected
            _signalStrength.value = 0
            _isNetworkAvailable.value = false
            return
        }
        
        // 检查网络是否可用（有互联网连接能力）
        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        _isNetworkAvailable.value = hasInternet
        
        val status = when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                updateWiFiSignalStrength()
                NetworkStatus.WiFi
            }
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                updateMobileSignalStrength()
                NetworkStatus.Mobile
            }
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                _signalStrength.value = 3 // 以太网始终满格
                NetworkStatus.Ethernet
            }
            else -> {
                _signalStrength.value = 2 // 其他连接类型，默认中等信号
                NetworkStatus.Connected
            }
        }
        
        _networkStatus.value = status
    }
    
    /**
     * 更新WiFi信号强度
     * 根据RSSI值转换为0-3级信号强度
     */
    private fun updateWiFiSignalStrength() {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val wifiInfo = wifiManager?.connectionInfo
            val rssi = wifiInfo?.rssi ?: -100
            
            // RSSI范围：-100到-50，转换为0-3级
            // -100到-85: 0级（无信号）
            // -85到-70: 1级（弱信号）
            // -70到-55: 2级（中等信号）
            // -55以上: 3级（强信号）
            val strength = when {
                rssi >= -55 -> 3
                rssi >= -70 -> 2
                rssi >= -85 -> 1
                else -> 0
            }
            _signalStrength.value = strength
        } catch (e: Exception) {
            // 如果无法获取WiFi信号强度，默认设置为中等信号
            _signalStrength.value = 2
        }
    }
    
    /**
     * 更新移动网络信号强度
     * 根据TelephonyManager获取信号强度
     */
    private fun updateMobileSignalStrength() {
        try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val signalStrength = telephonyManager?.let { tm ->
                // 尝试使用反射获取信号强度（Android 7可能不支持直接获取）
                try {
                    val method = tm.javaClass.getMethod("getSignalStrength")
                    val signal = method.invoke(tm) as? android.telephony.SignalStrength
                    signal?.let { s ->
                        // SignalStrength.level 返回 0-4，转换为 0-3
                        val level = try {
                            val levelMethod = s.javaClass.getMethod("getLevel")
                            levelMethod.invoke(s) as? Int ?: 2
                        } catch (e: Exception) {
                            2 // 默认中等信号
                        }
                        (level * 3 / 4).coerceIn(0, 3)
                    } ?: 2
                } catch (e: Exception) {
                    // 如果无法获取，默认中等信号
                    2
                }
            } ?: 2
            
            _signalStrength.value = signalStrength
        } catch (e: Exception) {
            // 如果无法获取移动网络信号强度，默认设置为中等信号
            _signalStrength.value = 2
        }
    }
    
    /**
     * 更新电池状态
     */
    private fun updateBatteryStatus() {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        batteryIntent?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = if (level >= 0 && scale > 0) {
                (level * 100 / scale)
            } else {
                0
            }
            _batteryLevel.value = batteryPct
            
            val status = it.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            _isCharging.value = isCharging
        }
    }
    
    /**
     * 加载当前语言
     */
    private fun loadCurrentLanguage() {
        viewModelScope.launch {
            _currentLanguage.value = LocaleHelper.getLanguage(context)
        }
    }
    
    /**
     * 注册电池监听
     */
    private fun registerBatteryReceiver() {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)
    }
    
    /**
     * 注册网络监听
     * Android 7 (API 24) 使用 NetworkCallback
     */
    private fun registerNetworkListener() {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return
        
        // Android 7 (API 24) 使用 NetworkCallback
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
    }
    
    /**
     * 刷新语言状态（当语言改变时调用）
     */
    fun refreshLanguage() {
        loadCurrentLanguage()
    }
    
    override fun onCleared() {
        super.onCleared()
        // 取消注册接收器
        try {
            context.unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // 可能已经取消注册
        }
        
        try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            connectivityManager?.unregisterNetworkCallback(networkCallback)
        } catch (e: Exception) {
            // 可能已经取消注册
        }
    }
    
    /**
     * 网络状态枚举
     */
    enum class NetworkStatus {
        Unknown,        // 未知
        Disconnected,   // 未连接
        WiFi,          // WiFi
        Mobile,        // 移动网络
        Ethernet,      // 以太网
        Connected      // 已连接（其他类型）
    }
}

