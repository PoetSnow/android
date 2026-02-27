package com.nxunai.aipulsedevice.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone
import com.google.gson.Gson

/**
 * 时区检测工具类
 * 通过网络API自动检测设备所在时区
 */
object TimezoneDetector {

    /**
     * 时区API响应数据模型
     */
    private data class TimezoneResponse(
        val timezone: String? = null,
        val abbreviation: String? = null,
        val datetime: String? = null
    )

    /**
     * 通过网络API检测时区
     * 使用 WorldTimeAPI (免费，无需API key)
     * @return 检测到的时区ID（如 "Asia/Shanghai"），失败返回null
     */
    suspend fun detectTimezoneFromNetwork(): String? {
        return withContext(Dispatchers.IO) {
            try {
                // 使用 WorldTimeAPI 根据IP自动检测时区
                val url = URL("http://worldtimeapi.org/api/ip")
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 5000 // 5秒超时
                connection.readTimeout = 5000
                connection.setRequestProperty("Accept", "application/json")

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val timezoneResponse = Gson().fromJson(response, TimezoneResponse::class.java)

                    timezoneResponse.timezone?.let { timezoneId ->
                        // 验证时区ID是否有效
                        try {
                            TimeZone.getTimeZone(timezoneId)
                            return@withContext timezoneId
                        } catch (e: Exception) {
                            android.util.Log.e("TimezoneDetector", "无效的时区ID: $timezoneId", e)
                            return@withContext null
                        }
                    } ?: return@withContext null
                } else {
                    android.util.Log.e("TimezoneDetector", "时区API请求失败，响应码: $responseCode")
                    return@withContext null
                }
            } catch (e: Exception) {
                android.util.Log.e("TimezoneDetector", "检测时区失败: ${e.message}", e)
                return@withContext null
            }
        }
    }

    /**
     * 获取系统默认时区ID
     * @return 系统时区ID（如 "Asia/Shanghai"）
     */
    fun getSystemTimezoneId(): String {
        return TimeZone.getDefault().id
    }
}
