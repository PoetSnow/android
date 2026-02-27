package com.nxunai.aipulsedevice.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay
import com.nxunai.aipulsedevice.data.api.ApiService
import com.nxunai.aipulsedevice.data.api.RetrofitClient
import com.nxunai.aipulsedevice.data.model.DeviceStatus
import com.nxunai.aipulsedevice.data.model.DeviceConfig
import com.nxunai.aipulsedevice.utils.DeviceInfoHelper
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 设备状态Repository
 */
class DeviceRepository(
    private val context: Context,
    private val apiService: ApiService = RetrofitClient.getConfigApiService(context)
) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "device_status")
    private val Context.deviceConfigDataStore: DataStore<Preferences> by preferencesDataStore(name = "device_config")
    
    private val deviceStatusKey = stringPreferencesKey("device_status")
    private val deviceConfigKey = stringPreferencesKey("device_config")
    private val deviceConfigLoadedKey = booleanPreferencesKey("device_config_loaded")
    private val configLoadFailureReasonKey = stringPreferencesKey("config_load_failure_reason")
    private val gson = Gson()
    
    /**
     * 从远程获取设备状态并缓存
     * 请求失败不影响应用启动
     */
    suspend fun fetchDeviceStatus() {
        try {
            val response = apiService.getDeviceStatus()
            if (response.isSuccessful && response.body() != null) {
                saveDeviceStatus(response.body()!!)
            }
        } catch (e: Exception) {
            // 静默处理错误，不影响应用启动
            e.printStackTrace()
        }
    }
    
    /**
     * 保存设备状态到缓存
     */
    private suspend fun saveDeviceStatus(deviceStatus: DeviceStatus) {
        context.dataStore.edit { preferences ->
            preferences[deviceStatusKey] = gson.toJson(deviceStatus)
        }
    }
    
    /**
     * 从缓存获取设备状态
     */
    fun getDeviceStatus(): Flow<DeviceStatus?> {
        return context.dataStore.data.map { preferences ->
            val json = preferences[deviceStatusKey]
            if (json != null) {
                try {
                    gson.fromJson(json, DeviceStatus::class.java)
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
        }
    }
    
    /**
     * 检查是否已读取过设备配置
     */
    suspend fun isDeviceConfigLoaded(): Boolean {
        return try {
            context.deviceConfigDataStore.data.first()[deviceConfigLoadedKey] ?: false
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * 根据设备信息获取设备配置
     * @param pulseDeviceSn 脉诊设备序列号（传感器主板SN）
     * @param forceRefresh 是否强制刷新（忽略已读取标记）
     * 注意：android_device_sn 参数使用 Android ID（设备唯一标识）
     */
    suspend fun fetchDeviceConfig(pulseDeviceSn: String, forceRefresh: Boolean = false): DeviceConfig? {
        // 获取 Android ID 作为设备唯一标识
        val androidDeviceId = DeviceInfoHelper.getDeviceUniqueId(context)
        // 参数重命名，保持接口兼容性
        val androidDeviceSn = androidDeviceId
        // 如果已读取过配置且不强制刷新，直接返回缓存的配置
        // 注意：只有已激活的设备配置才会被缓存
        if (!forceRefresh && isDeviceConfigLoaded()) {
            try {
                val cachedConfig = getDeviceConfig().first()
                // 再次确认缓存的配置是已激活的（双重检查）
                if (cachedConfig != null && cachedConfig.status == 2) {
                    return cachedConfig
                } else {
                    // 缓存的配置不是已激活的，清除缓存标记，重新获取
                    clearDeviceConfigLoaded()
                }
            } catch (e: Exception) {
                android.util.Log.w("DeviceRepository", "读取缓存配置失败: ${e.message}")
                // 清除缓存标记
                clearDeviceConfigLoaded()
            }
        }
        
        return try {
            // 添加重试机制，最多重试3次
            var lastException: Exception? = null
            var retryCount = 0
            val maxRetries = 3
            
            while (retryCount < maxRetries) {
                try {
                    val response = apiService.getDeviceConfig(androidDeviceSn, pulseDeviceSn)
                    
                    // 检查HTTP状态码
                    if (!response.isSuccessful) {
                        android.util.Log.e("DeviceRepository", "获取设备配置失败: HTTP ${response.code()} ${response.message()}")
                        // 如果不是最后一次重试，继续重试
                        if (retryCount < maxRetries - 1) {
                            retryCount++
                            delay(1000L * retryCount)
                            continue
                        }
                        return null
                    }
                    
                    // 检查响应体是否为空
                    if (response.body() == null) {
                        android.util.Log.e("DeviceRepository", "获取设备配置失败: 响应体为空")
                        if (retryCount < maxRetries - 1) {
                            retryCount++
                            delay(1000L * retryCount)
                            continue
                        }
                        return null
                    }
                    
                    val responseBody = response.body()!!
                    
                    // 检查响应体中的code字段（即使HTTP状态码是200，业务逻辑可能返回错误）
                    if (responseBody.code != 200) {
                        android.util.Log.e("DeviceRepository", "获取设备配置失败: code=${responseBody.code}, message=${responseBody.message}, success=${responseBody.success}")
                        // API返回业务错误（如设备不存在），不需要重试，直接返回null
                        return null
                    }
                    
                    // 检查result字段是否存在且为对象（不是数组）
                    if (responseBody.result == null) {
                        android.util.Log.e("DeviceRepository", "获取设备配置失败: result字段为空或为数组")
                        // result为空或为数组，可能是设备不存在，不需要重试
                        return null
                    }
                    
                    val result = responseBody.result!!
                    
                    // 转换为DeviceConfig并保存关键字段
                    val config = DeviceConfig(
                        productSn = result.productSn,
                        activateScene = result.activateScene,
                        status = result.status,
                        apiAddress = result.apiAddress,
                        activateUrl = result.activateUrl,
                        phone = result.phone,  // 联系电话
                        email = result.email   // 联系邮箱
                    )
                    
                    // 只有设备已激活（status=2）时才缓存配置，防止重复请求
                    if (config.status == 2) {
                        saveDeviceConfig(config)
                        // 标记已读取配置
                        markDeviceConfigLoaded()
                    }
                    
                    return config
                } catch (e: Exception) {
                    lastException = e
                    retryCount++
                    if (retryCount < maxRetries) {
                        android.util.Log.w("DeviceRepository", "请求设备配置失败，${1000 * retryCount}ms后重试: ${e.message}")
                        delay(1000L * retryCount) // 递增延迟：1s, 2s, 3s
                    } else {
                        android.util.Log.e("DeviceRepository", "获取设备配置异常（已重试${maxRetries}次）: ${e.message}", e)
                    }
                }
            }
            
            // 所有重试都失败
            android.util.Log.e("DeviceRepository", "获取设备配置失败（已重试${maxRetries}次）: ${lastException?.message}", lastException)
            null
        } catch (e: Exception) {
            android.util.Log.e("DeviceRepository", "获取设备配置异常: ${e.message}", e)
            null
        }
    }
    
    /**
     * 标记设备配置已读取
     */
    private suspend fun markDeviceConfigLoaded() {
        context.deviceConfigDataStore.edit { preferences ->
            preferences[deviceConfigLoadedKey] = true
        }
    }
    
    /**
     * 清除配置已加载标记（用于重新获取配置）
     */
    private suspend fun clearDeviceConfigLoaded() {
        context.deviceConfigDataStore.edit { preferences ->
            preferences[deviceConfigLoadedKey] = false
        }
    }
    
    /**
     * 保存设备配置到缓存
     */
    private suspend fun saveDeviceConfig(deviceConfig: DeviceConfig) {
        context.deviceConfigDataStore.edit { preferences ->
            preferences[deviceConfigKey] = gson.toJson(deviceConfig)
        }
    }
    
    /**
     * 从缓存获取设备配置
     */
    fun getDeviceConfig(): Flow<DeviceConfig?> {
        return context.deviceConfigDataStore.data.map { preferences ->
            val json = preferences[deviceConfigKey]
            if (json != null) {
                try {
                    gson.fromJson(json, DeviceConfig::class.java)
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
        }
    }
    
    /**
     * 保存配置加载失败原因到 DataStore
     */
    suspend fun saveConfigLoadFailureReason(reason: String) {
        context.deviceConfigDataStore.edit { preferences ->
            preferences[configLoadFailureReasonKey] = reason
        }
    }
    
    /**
     * 从 DataStore 读取配置加载失败原因
     */
    suspend fun getConfigLoadFailureReason(): String? {
        return try {
            context.deviceConfigDataStore.data.first()[configLoadFailureReasonKey]
        } catch (e: Exception) {
            null
        }
    }
}

