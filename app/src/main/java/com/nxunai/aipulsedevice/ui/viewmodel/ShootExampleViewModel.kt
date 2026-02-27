package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.nxunai.aipulsedevice.data.api.ApiService
import com.nxunai.aipulsedevice.data.api.RetrofitClient
import com.nxunai.aipulsedevice.AipulseApplication
import com.nxunai.aipulsedevice.utils.LocaleHelper
import android.util.Log

/**
 * 拍摄示例页面ViewModel
 */
class ShootExampleViewModel(
    context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShootExampleUiState())
    val uiState: StateFlow<ShootExampleUiState> = _uiState.asStateFlow()

    private val context = context

    // API 服务（使用设备配置中的 API 地址）
    private suspend fun getApiService(): ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            Log.e("ShootExampleViewModel", "获取 API 地址失败: ${e.message}", e)
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }

    /**
     * 获取拍摄示例图片列表
     * @param type 类型
     * @param languageType 语言类型
     */
    fun fetchSampleImages(type: Int, languageType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }

                val apiService = getApiService()
                if (apiService == null) {
                    val errorMsg = "获取拍摄示例失败: API 服务未初始化"
                    Log.e("ShootExampleViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val response = apiService.getSampleImage(type = type, languageType = languageType)

                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = "获取拍摄示例失败: ${response.code()} ${response.message()}"
                    Log.e("ShootExampleViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }

                val resultBody = response.body()!!
                if (resultBody.success != true || resultBody.code != 200) {
                    val errorMsg = "获取拍摄示例失败: ${resultBody.message ?: "未知错误"}"
                    Log.e("ShootExampleViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }

                val result = resultBody.result
                if (result == null) {
                    val errorMsg = "获取拍摄示例失败: 未获取到数据"
                    Log.e("ShootExampleViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }

                Log.d("ShootExampleViewModel", "获取拍摄示例成功，共 ${result.items.size} 张图片")

                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        images = result.items
                            .filter { !it.img.isNullOrEmpty() }
                            .sortedBy { it.sort }
                            .mapNotNull { it.img }
                    )
                }
            } catch (e: Exception) {
                val userFriendlyError = when (e) {
                    is java.net.SocketException -> "网络连接异常，请检查网络设置或稍后重试。"
                    is java.net.UnknownHostException -> "无法连接到服务器，请检查网络设置。"
                    is java.net.SocketTimeoutException -> "网络请求超时，请检查网络或稍后重试。"
                    else -> "获取拍摄示例异常: ${e.message}"
                }
                Log.e("ShootExampleViewModel", "获取拍摄示例异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = userFriendlyError
                    )
                }
            }
        }
    }

    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

/**
 * 拍摄示例页面UI状态
 */
data class ShootExampleUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val images: List<String> = emptyList()
)

