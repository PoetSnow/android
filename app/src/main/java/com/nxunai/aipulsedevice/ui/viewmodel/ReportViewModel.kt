package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import android.util.Log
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
import com.nxunai.aipulsedevice.data.model.TongueItem
import com.nxunai.aipulsedevice.data.model.AcupointResultInfo
import com.nxunai.aipulsedevice.data.model.AcupointListResponse
import com.nxunai.aipulsedevice.data.model.FaceItem
import com.nxunai.aipulsedevice.data.model.PulseItem
import com.nxunai.aipulsedevice.data.model.ReportItem
import com.nxunai.aipulsedevice.data.model.ReportListResponse
import com.nxunai.aipulsedevice.AipulseApplication
import com.nxunai.aipulsedevice.utils.LocaleHelper
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * 检测记录ViewModel
 */
class ReportViewModel(
    context: Context
) : ViewModel() {
    
    private val _tongueUiState = MutableStateFlow(TongueListUiState())
    val tongueUiState: StateFlow<TongueListUiState> = _tongueUiState.asStateFlow()
    
    private val _acupointUiState = MutableStateFlow(AcupointListUiState())
    val acupointUiState: StateFlow<AcupointListUiState> = _acupointUiState.asStateFlow()
    
    private val _faceUiState = MutableStateFlow(FaceListUiState())
    val faceUiState: StateFlow<FaceListUiState> = _faceUiState.asStateFlow()
    
    private val _pulseUiState = MutableStateFlow(PulseListUiState())
    val pulseUiState: StateFlow<PulseListUiState> = _pulseUiState.asStateFlow()
    
    private val _reportUiState = MutableStateFlow(ReportListUiState())
    val reportUiState: StateFlow<ReportListUiState> = _reportUiState.asStateFlow()
    
    private val context = context
    
    /**
     * 获取当前语言
     */
    private fun getCurrentLanguage(): LocaleHelper.Language {
        return try {
            LocaleHelper.getLanguageCached() ?: LocaleHelper.getLanguageSync(context)
        } catch (e: Exception) {
            LocaleHelper.Language.CHINESE
        }
    }
    
    /**
     * 根据语言获取错误消息
     */
    private fun getErrorMessage(exception: Exception, operation: String): String {
        val language = getCurrentLanguage()
        return when (exception) {
            is SocketException -> {
                when (language) {
                    LocaleHelper.Language.ENGLISH -> "Network connection error, please check network settings or try again later."
                    else -> "网络连接异常，请检查网络设置或稍后重试。"
                }
            }
            is UnknownHostException -> {
                when (language) {
                    LocaleHelper.Language.ENGLISH -> "Unable to connect to server, please check network settings."
                    else -> "无法连接到服务器，请检查网络设置。"
                }
            }
            is SocketTimeoutException -> {
                when (language) {
                    LocaleHelper.Language.ENGLISH -> "Network request timeout, please check network or try again later."
                    else -> "网络请求超时，请检查网络或稍后重试。"
                }
            }
            else -> {
                when (language) {
                    LocaleHelper.Language.ENGLISH -> "$operation exception: ${exception.message}"
                    else -> "$operation 异常: ${exception.message}"
                }
            }
        }
    }
    
    /**
     * 根据语言获取配置错误消息
     */
    private fun getConfigErrorMessage(): String {
        val language = getCurrentLanguage()
        return when (language) {
            LocaleHelper.Language.ENGLISH -> "Configuration not loaded, unable to fetch records"
            else -> "配置未加载，无法获取记录"
        }
    }
    
    /**
     * 根据语言获取API错误消息
     */
    private fun getApiErrorMessage(code: Int, message: String, operation: String): String {
        val language = getCurrentLanguage()
        return when (language) {
            LocaleHelper.Language.ENGLISH -> "$operation failed: $code $message"
            else -> "$operation 失败: $code $message"
        }
    }
    
    /**
     * 根据语言获取业务错误消息
     */
    private fun getBusinessErrorMessage(message: String, operation: String): String {
        val language = getCurrentLanguage()
        return when (language) {
            LocaleHelper.Language.ENGLISH -> "$operation failed: $message"
            else -> "$operation 失败: $message"
        }
    }
    
    // API 服务（使用设备配置中的 API 地址）
    private suspend fun getApiService(): ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            Log.e("ReportViewModel", "获取 API 地址失败: ${e.message}", e)
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }
    
    /**
     * 获取舌诊记录列表
     * @param curPage 当前页码
     * @param pageSize 每页数量
     */
    fun fetchTongueList(curPage: Int = 1, pageSize: Int = 9) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _tongueUiState.value = _tongueUiState.value.copy(isLoading = true, error = null)
                }
                
                val apiService = getApiService() ?: run {
                    Log.e("ReportViewModel", "api_address 为空，无法获取舌诊记录")
                    withContext(Dispatchers.Main) {
                        _tongueUiState.value = _tongueUiState.value.copy(
                            isLoading = false,
                            error = getConfigErrorMessage()
                        )
                    }
                    return@launch
                }
                val response = apiService.getTongueDiagnosisRecord(
                    curPage = curPage.toString(),
                    pageSize = pageSize.toString()
                )
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = getApiErrorMessage(
                        response.code(),
                        response.message(),
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get tongue diagnosis record" else "获取舌诊记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _tongueUiState.value = _tongueUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = getBusinessErrorMessage(
                        resultBody.message,
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get tongue diagnosis record" else "获取舌诊记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _tongueUiState.value = _tongueUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val result = resultBody.result
                val items = result?.items ?: emptyList()
                
                Log.d("ReportViewModel", "获取舌诊记录成功: ${items.size} 条记录，总数: ${result?.total ?: 0}")

                withContext(Dispatchers.Main) {
                    _tongueUiState.value = _tongueUiState.value.copy(
                        isLoading = false,
                        tongueList = items,
                        total = result?.total ?: 0,
                        currentPage = curPage,
                        pageSize = pageSize
                    )
                }
            } catch (e: Exception) {
                val operation = if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get tongue diagnosis record" else "获取舌诊记录"
                val userFriendlyError = getErrorMessage(e, operation)
                Log.e("ReportViewModel", "获取舌诊记录异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _tongueUiState.value = _tongueUiState.value.copy(
                        isLoading = false,
                        error = userFriendlyError
                    )
                }
            }
        }
    }
    
    /**
     * 获取穴位识别记录列表
     * @param curPage 当前页码
     * @param pageSize 每页数量
     */
    fun fetchAcupointList(curPage: Int = 1, pageSize: Int = 9) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _acupointUiState.value =
                        _acupointUiState.value.copy(isLoading = true, error = null)
                }
                
                val apiService = getApiService() ?: run {
                    Log.e("ReportViewModel", "api_address 为空，无法获取穴位记录")
                    withContext(Dispatchers.Main) {
                        _acupointUiState.value = _acupointUiState.value.copy(
                            isLoading = false,
                            error = getConfigErrorMessage()
                        )
                    }
                    return@launch
                }
                val response = apiService.getAcupointRecord(
                    curPage = curPage.toString(),
                    pageSize = pageSize.toString()
                )
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = getApiErrorMessage(
                        response.code(),
                        response.message(),
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get acupoint recognition record" else "获取穴位识别记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _acupointUiState.value = _acupointUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = getBusinessErrorMessage(
                        resultBody.message,
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get acupoint recognition record" else "获取穴位识别记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _acupointUiState.value = _acupointUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val result = resultBody.result
                val items = result?.items ?: emptyList()
                
                Log.d("ReportViewModel", "获取穴位识别记录成功: ${items.size} 条记录，总数: ${result?.total ?: 0}")

                withContext(Dispatchers.Main) {
                    _acupointUiState.value = _acupointUiState.value.copy(
                        isLoading = false,
                        acupointList = items,
                        total = result?.total ?: 0,
                        currentPage = curPage,
                        pageSize = pageSize
                    )
                }
            } catch (e: Exception) {
                val operation = if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get acupoint recognition record" else "获取穴位识别记录"
                val userFriendlyError = getErrorMessage(e, operation)
                Log.e("ReportViewModel", "获取穴位识别记录异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _acupointUiState.value = _acupointUiState.value.copy(
                        isLoading = false,
                        error = userFriendlyError
                    )
                }
            }
        }
    }
    
    /**
     * 获取面诊记录列表
     * @param curPage 当前页码
     * @param pageSize 每页数量
     */
    fun fetchFaceList(curPage: Int = 1, pageSize: Int = 9) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _faceUiState.value = _faceUiState.value.copy(isLoading = true, error = null)
                }
                
                val apiService = getApiService() ?: run {
                    Log.e("ReportViewModel", "api_address 为空，无法获取面诊记录")
                    withContext(Dispatchers.Main) {
                        _faceUiState.value = _faceUiState.value.copy(
                            isLoading = false,
                            error = getConfigErrorMessage()
                        )
                    }
                    return@launch
                }
                val response = apiService.getFaceRecord(
                    curPage = curPage.toString(),
                    pageSize = pageSize.toString()
                )
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = getApiErrorMessage(
                        response.code(),
                        response.message(),
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get face diagnosis record" else "获取面诊记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _faceUiState.value = _faceUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = getBusinessErrorMessage(
                        resultBody.message,
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get face diagnosis record" else "获取面诊记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _faceUiState.value = _faceUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val result = resultBody.result
                val items = result?.items ?: emptyList()
                
                Log.d("ReportViewModel", "获取面诊记录成功: ${items.size} 条记录，总数: ${result?.total ?: 0}")

                withContext(Dispatchers.Main) {
                    _faceUiState.value = _faceUiState.value.copy(
                        isLoading = false,
                        faceList = items,
                        total = result?.total ?: 0,
                        currentPage = curPage,
                        pageSize = pageSize
                    )
                }
            } catch (e: Exception) {
                val operation = if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get face diagnosis record" else "获取面诊记录"
                val userFriendlyError = getErrorMessage(e, operation)
                Log.e("ReportViewModel", "获取面诊记录异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _faceUiState.value = _faceUiState.value.copy(
                        isLoading = false,
                        error = userFriendlyError
                    )
                }
            }
        }
    }
    
    /**
     * 获取脉诊记录列表
     * @param curPage 当前页码
     * @param pageSize 每页数量
     */
    fun fetchPulseList(curPage: Int = 1, pageSize: Int = 9) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _pulseUiState.value = _pulseUiState.value.copy(isLoading = true, error = null)
                }
                
                val apiService = getApiService() ?: run {
                    Log.e("ReportViewModel", "api_address 为空，无法获取脉诊记录")
                    withContext(Dispatchers.Main) {
                        _pulseUiState.value = _pulseUiState.value.copy(
                            isLoading = false,
                            error = getConfigErrorMessage()
                        )
                    }
                    return@launch
                }
                val response = apiService.getPulseRecord(
                    curPage = curPage.toString(),
                    pageSize = pageSize.toString()
                )
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = getApiErrorMessage(
                        response.code(),
                        response.message(),
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get pulse diagnosis record" else "获取脉诊记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _pulseUiState.value = _pulseUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = getBusinessErrorMessage(
                        resultBody.message,
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get pulse diagnosis record" else "获取脉诊记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _pulseUiState.value = _pulseUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val result = resultBody.result
                val items = result?.items ?: emptyList()
                
                Log.d("ReportViewModel", "获取脉诊记录成功: ${items.size} 条记录，总数: ${result?.total ?: 0}")

                withContext(Dispatchers.Main) {
                    _pulseUiState.value = _pulseUiState.value.copy(
                        isLoading = false,
                        pulseList = items,
                        total = result?.total ?: 0,
                        currentPage = curPage,
                        pageSize = pageSize
                    )
                }
            } catch (e: Exception) {
                val operation = if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get pulse diagnosis record" else "获取脉诊记录"
                val userFriendlyError = getErrorMessage(e, operation)
                Log.e("ReportViewModel", "获取脉诊记录异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _pulseUiState.value = _pulseUiState.value.copy(
                        isLoading = false,
                        error = userFriendlyError
                    )
                }
            }
        }
    }
    
    /**
     * 获取三合一报告记录列表
     * @param curPage 当前页码
     * @param pageSize 每页数量
     * @param date 日期参数（可选，格式：yyyy-MM-dd）
     */
    fun fetchReportList(curPage: Int = 1, pageSize: Int = 6, date: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _reportUiState.value = _reportUiState.value.copy(isLoading = true, error = null)
                }
                
                val apiService = getApiService() ?: run {
                    Log.e("ReportViewModel", "api_address 为空，无法获取报告记录")
                    withContext(Dispatchers.Main) {
                        _reportUiState.value = _reportUiState.value.copy(
                            isLoading = false,
                            error = getConfigErrorMessage()
                        )
                    }
                    return@launch
                }
                val response = apiService.getReportRecord(
                    curPage = curPage.toString(),
                    pageSize = pageSize.toString(),
                    date = date
                )
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = getApiErrorMessage(
                        response.code(),
                        response.message(),
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get three-in-one report record" else "获取三合一报告记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _reportUiState.value = _reportUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = getBusinessErrorMessage(
                        resultBody.message,
                        if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get three-in-one report record" else "获取三合一报告记录"
                    )
                    Log.e("ReportViewModel", errorMsg)
                    withContext(Dispatchers.Main) {
                        _reportUiState.value = _reportUiState.value.copy(
                            isLoading = false,
                            error = errorMsg
                        )
                    }
                    return@launch
                }
                
                val result = resultBody.result
                val items = result?.items ?: emptyList()
                
                Log.d("ReportViewModel", "获取三合一报告记录成功: ${items.size} 条记录，总数: ${result?.total ?: 0}")

                withContext(Dispatchers.Main) {
                    _reportUiState.value = _reportUiState.value.copy(
                        isLoading = false,
                        reportList = items,
                        total = result?.total ?: 0,
                        currentPage = curPage,
                        pageSize = pageSize
                    )
                }
            } catch (e: Exception) {
                val operation = if (getCurrentLanguage() == LocaleHelper.Language.ENGLISH) "Get three-in-one report record" else "获取三合一报告记录"
                val userFriendlyError = getErrorMessage(e, operation)
                Log.e("ReportViewModel", "获取三合一报告记录异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _reportUiState.value = _reportUiState.value.copy(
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
        _tongueUiState.value = _tongueUiState.value.copy(error = null)
        _acupointUiState.value = _acupointUiState.value.copy(error = null)
        _faceUiState.value = _faceUiState.value.copy(error = null)
        _pulseUiState.value = _pulseUiState.value.copy(error = null)
        _reportUiState.value = _reportUiState.value.copy(error = null)
    }
}

/**
 * 舌诊列表UI状态
 */
data class TongueListUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val tongueList: List<TongueItem> = emptyList(),
    val total: Int = 0,
    val currentPage: Int = 1,
    val pageSize: Int = 9
)

/**
 * 穴位识别列表UI状态
 */
data class AcupointListUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val acupointList: List<AcupointResultInfo> = emptyList(),
    val total: Int = 0,
    val currentPage: Int = 1,
    val pageSize: Int = 9
)

/**
 * 面诊列表UI状态
 */
data class FaceListUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val faceList: List<FaceItem> = emptyList(),
    val total: Int = 0,
    val currentPage: Int = 1,
    val pageSize: Int = 9
)

/**
 * 脉诊列表UI状态
 */
data class PulseListUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val pulseList: List<PulseItem> = emptyList(),
    val total: Int = 0,
    val currentPage: Int = 1,
    val pageSize: Int = 9
)

/**
 * 三合一报告列表UI状态
 */
data class ReportListUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val reportList: List<ReportItem> = emptyList(),
    val total: Int = 0,
    val currentPage: Int = 1,
    val pageSize: Int = 6
)