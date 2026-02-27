package com.nxunai.aipulsedevice.data.api

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONArray
import org.json.JSONObject
import com.google.gson.Gson
import com.nxunai.aipulsedevice.data.model.PulseDiagnosisInfoResponse
import com.nxunai.aipulsedevice.data.model.PulseDiagnosisSubmitResponse
import java.util.concurrent.TimeUnit

/**
 * 脉诊API接口
 */
class PulseDiagnosisApi(
    private val context: Context,
    private val baseUrl: String? = null,  // 从配置中获取，如果为null则使用默认值
    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(LanguageInterceptor(context))
        .addInterceptor(DeviceConfigInterceptor(context))  // 添加设备配置拦截器，自动添加 Authorization 请求头
        .connectTimeout(30, TimeUnit.SECONDS)  // 连接超时30秒
        .readTimeout(120, TimeUnit.SECONDS)    // 读取超时120秒（大数据传输需要更长时间）
        .writeTimeout(120, TimeUnit.SECONDS)   // 写入超时120秒
        .build()
) {
    // 获取实际使用的baseUrl（优先使用传入的，否则从配置读取）
    // 如果配置中没有域名，返回null并提示错误
    private suspend fun getBaseUrl(): String? {
        if (baseUrl != null) {
            return baseUrl
        }
        
        // 从配置中读取域名
        val application = context.applicationContext as? com.nxunai.aipulsedevice.AipulseApplication
        val config = application?.deviceRepository?.getDeviceConfig()?.first()
        val apiAddress = config?.apiAddress
        
        return if (!apiAddress.isNullOrEmpty()) {
            // 确保URL格式正确（去除末尾的斜杠）
            apiAddress.trimEnd('/')
        } else {
            // 配置中没有域名，返回null
            null
        }
    }
    
    private suspend fun getApiUrl(): String? {
        val url = getBaseUrl()
        return url?.let { "$it/api/v1/device/member-pulse-diagnosis" }
    }
    
    private suspend fun getTestApiUrl(): String? {
        val url = getBaseUrl()
        return url?.let { "$it/api/v1/mini/settings" }
    }
    
    /**
     * 获取脉诊诊断信息
     */
    suspend fun getPulseDiagnosisInfo(appointNo: String): ApiResult<PulseDiagnosisInfoResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val baseUrl = getBaseUrl()
                if (baseUrl == null) {
                    val errorMsg = "未配置API域名，请先在设置中读取设备配置"
                    return@withContext ApiResult.Error(errorMsg)
                }
                
                val apiUrl = "$baseUrl/api/v1/device/member-pulse-diagnosis/info?appointNo=$appointNo"
                
                val request = Request.Builder()
                    .url(apiUrl)
                    .get()
                    .addHeader("Content-Type", "application/json")
                    .build()
                
                val response = client.newCall(request).execute()
                val responseBody = response.body?.string() ?: ""
                
                if (response.isSuccessful) {
                    val gson = Gson()
                    val infoResponse = gson.fromJson(responseBody, PulseDiagnosisInfoResponse::class.java)
                    ApiResult.Success(infoResponse)
                } else {
                    val errorMsg = "HTTP ${response.code}: $responseBody"
                    ApiResult.Error(errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message != null -> e.message!!
                    e is java.net.UnknownHostException -> "无法解析主机，请检查网络连接"
                    e is java.net.ConnectException -> "连接被拒绝，请检查服务器地址和端口"
                    e is java.net.SocketTimeoutException -> "连接超时，请检查网络"
                    e is javax.net.ssl.SSLException -> "SSL错误，请检查服务器证书"
                    else -> "网络错误: ${e.javaClass.simpleName}"
                }
                ApiResult.Error(errorMsg)
            }
        }
    }
    
    /**
     * 将采集数据列表转为 JSONArray
     */
    private fun toJsonArray(data: List<IntArray>): JSONArray {
        val dataArray = JSONArray()
        for (dataRow in data) {
            val rowArray = JSONArray()
            for (value in dataRow) {
                rowArray.put(value)
            }
            dataArray.put(rowArray)
        }
        return dataArray
    }

    /**
     * 提交脉诊数据（区分左手、右手两次采集）
     * @param leftHandData 左手（第一段）采集数据
     * @param rightHandData 右手（第二段）采集数据
     */
    suspend fun submitPulseData(
        leftHandData: List<IntArray>,
        rightHandData: List<IntArray>
    ): ApiResult<PulseDiagnosisSubmitResponse> {
        return withContext(Dispatchers.IO) {
            try {
            val jsonObject = JSONObject()
            jsonObject.put("left_data", toJsonArray(leftHandData))
            jsonObject.put("right_data", toJsonArray(rightHandData))
            val jsonBody = jsonObject.toString()
            
            // 获取接口地址
            val apiUrl = getApiUrl()
            if (apiUrl == null) {
                val errorMsg = "未配置API域名，请先在设置中读取设备配置"
                return@withContext ApiResult.Error(errorMsg)
            }
            
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toRequestBody(mediaType)
            
            val request = Request.Builder()
                .url(apiUrl)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            
            if (response.isSuccessful) {
                // 解析完整响应
                try {
                    val gson = Gson()
                    val submitResponse = gson.fromJson(responseBody, PulseDiagnosisSubmitResponse::class.java)
                    ApiResult.Success(submitResponse)
                } catch (e: Exception) {
                    val errorMsg = "解析响应失败: ${e.message}"
                    ApiResult.Error(errorMsg)
                }
            } else {
                val errorMsg = "HTTP ${response.code}: $responseBody"
                ApiResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            val totalSize = leftHandData.size + rightHandData.size
            val errorMsg = when {
                e.message != null -> {
                    when {
                        e.message!!.contains("timeout", ignoreCase = true) ->
                            "请求超时（数据量：${totalSize}条，数据量较大），请重试或检查网络"
                        else -> e.message!!
                    }
                }
                e is java.net.UnknownHostException -> "无法解析主机，请检查网络连接"
                e is java.net.ConnectException -> "连接被拒绝，请检查服务器地址和端口"
                e is java.net.SocketTimeoutException -> "连接超时（数据量：${totalSize}条），请检查网络或稍后重试"
                e is javax.net.ssl.SSLException -> "SSL错误，请检查服务器证书"
                else -> "网络错误: ${e.javaClass.simpleName}"
            }
            ApiResult.Error(errorMsg)
        }
        }
    }
    

}

/**
 * API结果封装
 */
sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

