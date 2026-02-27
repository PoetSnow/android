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
import android.util.Log

/**
 * 用户指南页面ViewModel
 */
class UserGuideViewModel(
    context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserGuideUiState())
    val uiState: StateFlow<UserGuideUiState> = _uiState.asStateFlow()

    private val context = context

    // API 服务（使用设备配置中的 API 地址）
    private suspend fun getApiService(): ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            Log.e("UserGuideViewModel", "获取 API 地址失败: ${e.message}", e)
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }

    /**
     * 获取用户指南信息
     */
    fun fetchUserGuide() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }

                val apiService = getApiService()
                if (apiService == null) {
                    val errorMsg = "获取用户指南失败: API 服务未初始化"
                    Log.e("UserGuideViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val response = apiService.getUserGuide()

                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = "获取用户指南失败: ${response.code()} ${response.message()}"
                    Log.e("UserGuideViewModel", errorMsg)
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
                    val errorMsg = "获取用户指南失败: ${resultBody.message ?: "未知错误"}"
                    Log.e("UserGuideViewModel", errorMsg)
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
                    val errorMsg = "获取用户指南失败: 未获取到数据"
                    Log.e("UserGuideViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }

                Log.d("UserGuideViewModel", "获取用户指南成功")

                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = result
                    )
                }
            } catch (e: Exception) {
                val userFriendlyError = when (e) {
                    is java.net.SocketException -> "网络连接异常，请检查网络设置或稍后重试。"
                    is java.net.UnknownHostException -> "无法连接到服务器，请检查网络设置。"
                    is java.net.SocketTimeoutException -> "网络请求超时，请检查网络或稍后重试。"
                    else -> "获取用户指南异常: ${e.message}"
                }
                Log.e("UserGuideViewModel", "获取用户指南异常: ${e.message}", e)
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
 * 用户指南页面UI状态
 */
data class UserGuideUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val result: com.nxunai.aipulsedevice.data.model.UserGuideResult? = null
)
