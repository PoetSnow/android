package com.nxunai.aipulsedevice.utils

import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * WiFi管理器
 * 用于扫描和连接WiFi网络
 */
class WifiManagerHelper(private val context: Context) {
    private val wifiManager: WifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    /**
     * WiFi网络信息
     */
    data class WifiNetwork(
        val ssid: String,
        val bssid: String,
        val capabilities: String,
        val level: Int, // 信号强度 (dBm)
        val frequency: Int,
        val isSecured: Boolean, // 是否需要密码
        val isConnected: Boolean = false
    )

    /**
     * 检查WiFi是否启用
     */
    fun isWifiEnabled(): Boolean {
        return wifiManager.isWifiEnabled
    }

    /**
     * 启用WiFi
     */
    fun enableWifi(): Boolean {
        return try {
            wifiManager.isWifiEnabled = true
            true
        } catch (e: SecurityException) {
            android.util.Log.w("WifiManagerHelper", "启用WiFi失败，权限不足: ${e.message}")
            false
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "启用WiFi失败: ${e.message}", e)
            false
        }
    }
    
    /**
     * 禁用WiFi
     */
    fun disableWifi(): Boolean {
        return try {
            wifiManager.isWifiEnabled = false
            true
        } catch (e: SecurityException) {
            android.util.Log.w("WifiManagerHelper", "禁用WiFi失败，权限不足: ${e.message}")
            false
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "禁用WiFi失败: ${e.message}", e)
            false
        }
    }
    
    /**
     * 切换WiFi开关状态
     */
    fun toggleWifi(): Boolean {
        return if (isWifiEnabled()) {
            disableWifi()
        } else {
            enableWifi()
        }
    }
    
    /**
     * 获取已保存的WiFi网络列表
     */
    @Suppress("DEPRECATION")
    fun getSavedNetworks(): List<WifiNetwork> {
        return try {
            val configuredNetworks = wifiManager.configuredNetworks ?: return emptyList()
            val connectedSsid = getConnectedWifi()?.ssid
            
            configuredNetworks.mapNotNull { config ->
                try {
                    val ssid = config.SSID?.removeSurrounding("\"") ?: return@mapNotNull null
                    WifiNetwork(
                        ssid = ssid,
                        bssid = config.BSSID ?: "",
                        capabilities = config.allowedKeyManagement.toString(),
                        level = 0,
                        frequency = 0,
                        isSecured = config.preSharedKey != null,
                        isConnected = ssid == connectedSsid
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "获取已保存网络失败: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * 忘记WiFi网络（移除已保存的网络）
     */
    @Suppress("DEPRECATION")
    fun forgetNetwork(ssid: String): Boolean {
        return try {
            val configuredNetworks = wifiManager.configuredNetworks ?: return false
            val network = configuredNetworks.find {
                it.SSID == "\"$ssid\"" || it.SSID == ssid
            } ?: return false
            
            val success = wifiManager.removeNetwork(network.networkId)
            if (success) {
                wifiManager.saveConfiguration()
            }
            success
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "忘记网络失败: ${e.message}", e)
            false
        }
    }

    /**
     * 获取当前连接的WiFi信息
     */
    fun getConnectedWifi(): WifiNetwork? {
        return try {
            val wifiInfo: WifiInfo? = wifiManager.connectionInfo
            if (wifiInfo != null && wifiInfo.ssid != null && wifiInfo.ssid != "<unknown ssid>") {
                val ssid = wifiInfo.ssid.removeSurrounding("\"")
                WifiNetwork(
                    ssid = ssid,
                    bssid = wifiInfo.bssid ?: "",
                    capabilities = "",
                    level = wifiInfo.rssi,
                    frequency = wifiInfo.frequency,
                    isSecured = false,
                    isConnected = true
                )
            } else {
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "获取当前WiFi信息失败: ${e.message}", e)
            null
        }
    }

    /**
     * 扫描WiFi网络
     */
    suspend fun scanWifiNetworks(): List<WifiNetwork> = withContext(Dispatchers.IO) {
        try {
            if (!wifiManager.isWifiEnabled) {
                android.util.Log.w("WifiManagerHelper", "WiFi未启用")
                return@withContext emptyList()
            }

            // 开始扫描
            val success = wifiManager.startScan()
            if (!success) {
                android.util.Log.w("WifiManagerHelper", "WiFi扫描启动失败")
                return@withContext emptyList()
            }

            // 等待扫描结果（实际应用中可能需要更长的等待时间）
            kotlinx.coroutines.delay(2000)

            // 获取扫描结果
            val scanResults: List<ScanResult> = wifiManager.scanResults ?: emptyList()

            // 获取当前连接的WiFi SSID
            val connectedSsid = getConnectedWifi()?.ssid

            // 转换为WifiNetwork列表
            scanResults.mapNotNull { result ->
                try {
                    val ssid = result.SSID ?: return@mapNotNull null
                    if (ssid.isEmpty()) return@mapNotNull null

                    val capabilities = result.capabilities ?: ""
                    val isSecured = capabilities.contains("WPA") ||
                            capabilities.contains("WEP") ||
                            capabilities.contains("WPS")

                    WifiNetwork(
                        ssid = ssid,
                        bssid = result.BSSID ?: "",
                        capabilities = capabilities,
                        level = result.level,
                        frequency = result.frequency,
                        isSecured = isSecured,
                        isConnected = ssid == connectedSsid
                    )
                } catch (e: Exception) {
                    android.util.Log.e("WifiManagerHelper", "解析WiFi信息失败: ${e.message}", e)
                    null
                }
            }.distinctBy { it.ssid } // 去重（相同SSID只保留一个）
                .sortedByDescending { it.level } // 按信号强度排序
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "扫描WiFi失败: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * 连接WiFi网络
     */
    @Suppress("DEPRECATION")
    fun connectWifi(ssid: String, password: String?): Boolean {
        return try {
            // 移除已存在的相同SSID配置
            val existingConfig = wifiManager.configuredNetworks?.find {
                it.SSID == "\"$ssid\"" || it.SSID == ssid
            }
            if (existingConfig != null) {
                wifiManager.removeNetwork(existingConfig.networkId)
                wifiManager.saveConfiguration()
            }

            // 创建新的WiFi配置
            val wifiConfig = WifiConfiguration()
            wifiConfig.SSID = "\"$ssid\""

            if (password.isNullOrEmpty()) {
                // 开放网络（无密码）
                wifiConfig.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
            } else {
                // 有密码的网络（WPA/WPA2）
                wifiConfig.preSharedKey = "\"$password\""
                wifiConfig.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK)
            }

            // 添加网络配置
            val networkId = wifiManager.addNetwork(wifiConfig)
            if (networkId == -1) {
                android.util.Log.e("WifiManagerHelper", "添加WiFi配置失败")
                return false
            }

            // 启用并连接网络
            wifiManager.enableNetwork(networkId, true)
            wifiManager.reconnect()

            true
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "连接WiFi失败: ${e.message}", e)
            false
        }
    }

    /**
     * 断开当前WiFi连接
     * 禁用该网络的自动连接，防止系统自动重连
     */
    @Suppress("DEPRECATION")
    fun disconnectWifi(): Boolean {
        return try {
            // 获取当前连接的WiFi信息
            val wifiInfo: WifiInfo? = wifiManager.connectionInfo
            if (wifiInfo != null && wifiInfo.networkId != -1) {
                // 禁用该网络，防止自动重连
                wifiManager.disableNetwork(wifiInfo.networkId)
            }
            
            // 断开连接
            wifiManager.disconnect()
            true
        } catch (e: Exception) {
            android.util.Log.e("WifiManagerHelper", "断开WiFi失败: ${e.message}", e)
            false
        }
    }
}

