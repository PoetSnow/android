package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import com.nxunai.aipulsedevice.data.api.ApiService
import com.nxunai.aipulsedevice.data.api.RetrofitClient
import com.nxunai.aipulsedevice.data.model.AcupointResultResponse
import com.nxunai.aipulsedevice.data.model.AcupointInfo
import com.nxunai.aipulsedevice.AipulseApplication

/**
 * 穴位结果页面ViewModel
 */
class AcupointResultViewModel(
    context: Context
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AcupointResultUiState())
    val uiState: StateFlow<AcupointResultUiState> = _uiState.asStateFlow()
    
    private val context = context
    
    // API 服务（使用设备配置中的 API 地址）
    private suspend fun getApiService(): ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            android.util.Log.e("AcupointResultViewModel", "获取 API 地址失败: ${e.message}", e)
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }
    
    /**
     * 获取穴位结果信息
     */
    fun fetchAcupointResult(appointNo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                
                val apiService = getApiService() ?: run {
                    android.util.Log.e("AcupointResultViewModel", "api_address 为空，无法获取穴位结果")
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "配置未加载，无法获取结果"
                        )
                    }
                    return@launch
                }
                val response = apiService.getAcupointResult(appointNo)
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = "获取穴位结果失败: ${response.code()} ${response.message()}"
                    android.util.Log.e("AcupointResultViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = "获取穴位结果失败: ${resultBody.message}"
                    android.util.Log.e("AcupointResultViewModel", errorMsg)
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
                    val errorMsg = "获取穴位结果失败: 未获取到数据"
                    android.util.Log.e("AcupointResultViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                // 按 body_part_name 分组
                val groupedAcupoints = result.acupointList?.groupBy { it.bodyPartName } ?: emptyMap()
                
                withContext(Dispatchers.Main) {
                    val bodyPartNames = groupedAcupoints.keys.toList()
                    val firstBodyPartName = bodyPartNames.firstOrNull()
                    val firstAcupoint = firstBodyPartName?.let { groupedAcupoints[it]?.firstOrNull() }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = result,
                        groupedAcupoints = groupedAcupoints,
                        bodyPartNames = bodyPartNames,
                        selectedBodyPartName = firstBodyPartName, // 默认选择第一个部位
                        selectedAcupoint = firstAcupoint // 默认选择第一个穴位的第一个
                    )
                }
            } catch (e: Exception) {
                val userFriendlyError = when (e) {
                    is java.net.SocketException -> "网络连接异常，请检查网络设置或稍后重试。"
                    is java.net.UnknownHostException -> "无法连接到服务器，请检查网络设置。"
                    is java.net.SocketTimeoutException -> "网络请求超时，请检查网络或稍后重试。"
                    else -> "获取穴位结果异常: ${e.message}"
                }
                android.util.Log.e("AcupointResultViewModel", "获取穴位结果异常: ${e.message}", e)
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
     * 设置选中的身体部位（用于显示对应的穴位标注）
     * 自动选择该部位的第一个穴位
     */
    fun setSelectedBodyPart(bodyPartName: String?) {
        val firstAcupoint = if (bodyPartName != null) {
            _uiState.value.groupedAcupoints[bodyPartName]?.firstOrNull()
        } else {
            null
        }
        
        _uiState.value = _uiState.value.copy(
            selectedBodyPartName = bodyPartName,
            selectedAcupoint = firstAcupoint // 自动选择第一个穴位
        )
    }
    
    /**
     * 设置选中的穴位（用于显示文字说明）
     */
    fun setSelectedAcupoint(acupoint: AcupointInfo?) {
        _uiState.value = _uiState.value.copy(selectedAcupoint = acupoint)
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

/**
 * 穴位结果页面UI状态
 */
data class AcupointResultUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val result: com.nxunai.aipulsedevice.data.model.AcupointResultInfo? = null,
    val groupedAcupoints: Map<String, List<AcupointInfo>> = emptyMap(),
    val bodyPartNames: List<String> = emptyList(),
    val selectedBodyPartName: String? = null, // 当前选中的身体部位，用于显示对应的穴位标注
    val selectedAcupoint: AcupointInfo? = null // 当前选中的穴位，用于显示文字说明
)
