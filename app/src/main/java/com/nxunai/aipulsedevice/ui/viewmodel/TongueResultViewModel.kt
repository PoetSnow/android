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

/**
 * 舌诊结果页面ViewModel
 */
class TongueResultViewModel(
    context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(TongueResultUiState())
    val uiState: StateFlow<TongueResultUiState> = _uiState.asStateFlow()

    private val context = context

    // API 服务（使用设备配置中的 API 地址）
    private suspend fun getApiService(): ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            android.util.Log.e("TongueResultViewModel", "获取 API 地址失败: ${e.message}", e)
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }

    /**
     * 获取舌诊详情信息
     */
    fun fetchTongueDiagnosisResult(appointNo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }

                val apiService = getApiService() ?: run {
                    android.util.Log.e("TongueResultViewModel", "api_address 为空，无法获取舌诊结果")
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "配置未加载，无法获取结果"
                        )
                    }
                    return@launch
                }
                val response = apiService.getTongueDiagnosisResult(appointNo)

                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = "获取舌诊详情失败: ${response.code()} ${response.message()}"
                    android.util.Log.e("TongueResultViewModel", errorMsg)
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
                    val errorMsg = "获取舌诊详情失败: ${resultBody.message}"
                    android.util.Log.e("TongueResultViewModel", errorMsg)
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
                    val errorMsg = "获取舌诊详情失败: 未获取到数据"
                    android.util.Log.e("TongueResultViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }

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
                    else -> "获取舌诊详情异常: ${e.message}"
                }
                android.util.Log.e("TongueResultViewModel", "获取舌诊详情异常: ${e.message}", e)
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
 * 舌诊结果页面UI状态
 */
data class TongueResultUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val result: com.nxunai.aipulsedevice.data.model.TongueDetailInfo? = null
)
