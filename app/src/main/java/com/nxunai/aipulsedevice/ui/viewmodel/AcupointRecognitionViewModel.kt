package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import com.nxunai.aipulsedevice.data.api.ApiService
import com.nxunai.aipulsedevice.data.api.RetrofitClient
import com.nxunai.aipulsedevice.data.model.AcupointBodyItem
import com.nxunai.aipulsedevice.data.model.UploadImageResponse
import com.nxunai.aipulsedevice.data.model.SubmitAcupointRequest
import com.nxunai.aipulsedevice.data.model.AcupointStatusResponse
import com.nxunai.aipulsedevice.data.model.SubmitTongueDiagnosisRequest
import com.nxunai.aipulsedevice.data.model.SubmitTongueDiagnosisResponse
import com.nxunai.aipulsedevice.data.model.SubmitFaceDiagnosisRequest
import com.nxunai.aipulsedevice.data.model.SubmitFaceDiagnosisResponse
import kotlinx.coroutines.delay
import com.nxunai.aipulsedevice.AipulseApplication
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

/**
 * 穴位识别页面ViewModel
 * 只负责管理 UI 状态，不直接操作 UVCManager
 * UVCManager 由 Activity 管理
 */
class AcupointRecognitionViewModel(
    context: Context
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AcupointRecognitionUiState())
    val uiState: StateFlow<AcupointRecognitionUiState> = _uiState.asStateFlow()
    
    private val context = context
    
    // 拍照分辨率配置（可以自定义）
    var captureWidth: Int = 1920  // 默认拍照宽度
    var captureHeight: Int = 1080 // 默认拍照高度
    
    // API 服务（使用设备配置中的 API 地址）
    private suspend fun getApiService(): ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }
    
    /**
     * 更新摄像头状态
     */
    fun updateCameraState(
        hasCamera: Boolean,
        isLoading: Boolean = false,
        error: String? = null
    ) {
        _uiState.value = _uiState.value.copy(
            hasCamera = hasCamera,
            imageCaptureReady = hasCamera,
            isLoading = isLoading,
            error = error
        )
    }
    
    /**
     * 设置加载状态
     */
    fun setLoading(isLoading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = isLoading)
    }
    
    /**
     * 设置错误信息
     */
    fun setError(error: String?) {
        _uiState.value = _uiState.value.copy(error = error)
    }
    
    /**
     * 拍照并保存到缓存
     * @param imageBytes 图片字节数组（由 Activity 提供）
     * @return 保存的图片文件路径，如果保存失败返回 null
     */
    fun takePhoto(imageBytes: ByteArray): String? {
        if (imageBytes.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                isCapturing = false,
                error = "拍照失败：未获取到图片数据"
            )
            return null
        }
        
        try {
            // 保存图片到缓存目录
            val cacheFile = File(context.cacheDir, "acupoint_photo_${System.currentTimeMillis()}.jpg")
            cacheFile.writeBytes(imageBytes)
            
            val filePath = cacheFile.absolutePath
            
            _uiState.value = _uiState.value.copy(
                isCapturing = false,
                previewImageBytes = imageBytes,
                previewImagePath = filePath,
                showPreview = true
            )
            
            return filePath
        } catch (e: Exception) {
            android.util.Log.e("AcupointRecognitionViewModel", "保存图片失败: ${e.message}", e)
            _uiState.value = _uiState.value.copy(
                isCapturing = false,
                error = "保存图片失败: ${e.message}"
            )
            return null
        }
    }
    
    /**
     * 关闭预览界面
     */
    fun closePreview() {
        _uiState.value = _uiState.value.copy(
            showPreview = false,
            previewImageBytes = null,
            previewImagePath = null
        )
    }
    
    /**
     * 上传图片（在预览界面点击上传时调用）
     * @param onUploadSuccess 上传成功回调
     * @param onUploadError 上传失败回调
     */
    fun uploadPhoto(
        onUploadSuccess: () -> Unit,
        onUploadError: (String) -> Unit
    ) {
        val imageBytes = _uiState.value.previewImageBytes
        if (imageBytes == null || imageBytes.isEmpty()) {
            onUploadError("没有可上传的图片")
            return
        }
        
        // 上传图片
        viewModelScope.launch(Dispatchers.IO) {
            uploadImage(imageBytes, onUploadSuccess, onUploadError)
        }
    }
    
    /**
     * 设置拍照状态
     */
    fun setCapturing(isCapturing: Boolean) {
        _uiState.value = _uiState.value.copy(isCapturing = isCapturing)
    }
    
    /**
     * 获取穴位部位列表
     */
    fun fetchAcupointBodyList() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = _uiState.value.copy(isLoadingBodyList = true)
                val apiService = getApiService() ?: run {
                    android.util.Log.e("AcupointRecognitionViewModel", "api_address 为空，无法获取穴位部位列表")
                    _uiState.value = _uiState.value.copy(isLoadingBodyList = false)
                    return@launch
                }
                val response = apiService.getAcupointBodyList()
                
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success && body.code == 200 && body.result != null) {
                        // 确保在主线程更新 UI 状态
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _uiState.value = _uiState.value.copy(
                                bodyList = body.result,
                                isLoadingBodyList = false,
                                error = null
                            )
                        }
                    } else {
                        val errorMsg = "获取部位列表失败: ${body.message}"
                        android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _uiState.value = _uiState.value.copy(
                                isLoadingBodyList = false,
                                error = errorMsg
                            )
                        }
                    }
                } else {
                    val errorMsg = "获取部位列表失败: ${response.code()} ${response.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isLoadingBodyList = false,
                            error = errorMsg
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AcupointRecognitionViewModel", "获取部位列表异常: ${e.message}", e)
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isLoadingBodyList = false,
                        error = "获取部位列表异常: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * 设置选中的部位
     */
    fun setSelectedBody(bodyId: Int) {
        _uiState.value = _uiState.value.copy(selectedBodyId = bodyId)
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * 上传图片并提交穴位数据，然后查询状态并轮询
     * @param photoPaths 照片文件路径列表（支持多张和单张）
     * @param acupointId 部位列表的 id（字符串）
     * @param onSuccess 成功回调，返回 appointNo
     * @param onError 失败回调
     * @param onStatusPolling 状态轮询回调，返回 (status, appointNo)
     */
    fun uploadAndSubmitAcupoint(
        photoPaths: List<String>,
        acupointId: String,
        onSuccess: (String) -> Unit, // 修改为返回 appointNo
        onError: (String) -> Unit,
        onStatusPolling: (String, String) -> Unit = { _, _ -> } // 状态轮询回调：status, appointNo
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 阶段1：上传图片
                _uiState.value = _uiState.value.copy(
                    isUploading = true,
                    uploadStage = "uploading" // 上传中
                )
                
                // 1. 先上传图片（支持多张和单张）
                val apiService = getApiService() ?: run {
                    android.util.Log.e("AcupointRecognitionViewModel", "api_address 为空，无法上传图片")
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = "配置未加载，无法上传"
                        )
                    }
                    return@launch
                }
                
                // 验证所有文件是否存在
                val photoFiles = photoPaths.mapNotNull { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file
                    } else {
                        android.util.Log.w("AcupointRecognitionViewModel", "照片文件不存在: $path")
                        null
                    }
                }
                
                if (photoFiles.isEmpty()) {
                    val errorMsg = "所有照片文件都不存在"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        error = errorMsg
                    )
                    onError(errorMsg)
                    return@launch
                }
                
                // 创建多个 MultipartBody.Part，参数名为 "files"
                val files = photoFiles.mapIndexed { index, file ->
                    val requestFile = file.asRequestBody("image/jpeg".toMediaType())
                    // 参数名为 "files"，支持多文件上传
                    MultipartBody.Part.createFormData("files", file.name, requestFile)
                }
                
                // 上传图片（使用可变参数展开）
                val uploadResponse = apiService.uploadImageV1(*files.toTypedArray())
                
                if (!uploadResponse.isSuccessful || uploadResponse.body() == null) {
                    val errorMsg = "上传图片失败: ${uploadResponse.code()} ${uploadResponse.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        error = errorMsg
                    )
                    onError(errorMsg)
                    return@launch
                }
                
                val uploadBody = uploadResponse.body()!!
                if (!uploadBody.success || uploadBody.code != 200) {
                    val errorMsg = "上传图片失败: ${uploadBody.message}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        error = errorMsg
                    )
                    onError(errorMsg)
                    return@launch
                }
                
                // 检查返回结果是否有数据
                if (uploadBody.result == null || uploadBody.result.isEmpty()) {
                    val errorMsg = "上传图片失败: 服务器未返回图片数据，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        error = errorMsg
                    )
                    onError(errorMsg)
                    return@launch
                }
                
                // 穴位识别只使用第一张图片的 URL（面诊与舌诊的多张图片功能暂不考虑）
                val uploadedFiles = uploadBody.result!!
                val firstFile = uploadedFiles.firstOrNull()
                if (firstFile == null || firstFile.path.isNullOrEmpty()) {
                    val errorMsg = "上传图片失败: 未获取到图片URL，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        error = errorMsg
                    )
                    onError(errorMsg)
                    return@launch
                }
                
                val picUrl = firstFile.path
                
                // 阶段2：提交穴位数据（创建接口）
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        uploadStage = "analyzing" // 正在分析中
                    )
                }
                val submitRequest = SubmitAcupointRequest(
                    acupointId = acupointId,
                    picUrl = picUrl
                )
                val submitResponse = apiService.submitAcupoint(submitRequest)
                
                if (!submitResponse.isSuccessful || submitResponse.body() == null) {
                    val errorMsg = "提交穴位数据失败: ${submitResponse.code()} ${submitResponse.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                    }
                    onError(errorMsg)
                    return@launch
                }
                
                val submitBody = submitResponse.body()!!
                if (!submitBody.success || submitBody.code != 200) {
                    val errorMsg = "提交穴位数据失败: ${submitBody.message}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                    }
                    onError(errorMsg)
                    return@launch
                }
                
                // 检查返回结果
                val result = submitBody.result
                if (result == null || result.appointNo.isNullOrEmpty()) {
                    val errorMsg = "提交穴位数据失败: 未获取到单据号"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                    }
                    onError(errorMsg)
                    return@launch
                }
                
                val appointNo = result.appointNo
                val status = result.status
                
                // 阶段3：根据状态处理
                when (status) {
                    "000" -> {
                        // 成功，直接跳转
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _uiState.value = _uiState.value.copy(
                                isUploading = false,
                                uploadStage = null
                            )
                        }
                        onSuccess(appointNo)
                    }
                    "201" -> {
                        // 等待生成，需要轮询（保持遮罩显示）
                        // 确保遮罩继续显示（轮询过程中保持"正在分析中..."）
                        pollAcupointStatus(appointNo, onSuccess, onError, onStatusPolling)
                    }
                    else -> {
                        // 其他状态都是错误
                        val errorMsg = result.errMsg ?: "提交失败，状态码: $status"
                        android.util.Log.e("AcupointRecognitionViewModel", "状态错误: $status, $errorMsg")
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _uiState.value = _uiState.value.copy(
                                isUploading = false,
                                uploadStage = null,
                                error = errorMsg
                            )
                        }
                        onError(errorMsg)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AcupointRecognitionViewModel", "上传或提交异常: ${e.message}", e)
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadStage = null,
                        error = "上传或提交异常: ${e.message}"
                    )
                }
                onError("上传或提交异常: ${e.message}")
            }
        }
    }
    
    /**
     * 轮询穴位单据状态
     * @param appointNo 单据号
     * @param onSuccess 成功回调，返回 appointNo（必须在主线程执行）
     * @param onError 失败回调（必须在主线程执行）
     * @param onStatusPolling 状态轮询回调
     */
    private suspend fun pollAcupointStatus(
        appointNo: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        onStatusPolling: (String, String) -> Unit
    ) {
        val maxRetries = 5
        val pollInterval = 5000L // 5秒
        
        // 确保轮询过程中遮罩保持显示（正在分析中...）
        // 遮罩状态已经在调用此方法前设置为 "analyzing"，这里不需要修改
        
        for (attempt in 1..maxRetries) {
            try {
                
                // 等待轮询间隔（第一次立即查询，后续等待5秒）
                if (attempt > 1) {
                    delay(pollInterval)
                }
                
                val apiService = getApiService()
                if (apiService == null) {
                    android.util.Log.e("AcupointRecognitionViewModel", "api_address 为空，无法查询状态")
                    continue
                }
                val statusResponse = apiService.getAcupointStatus(appointNo)
                
                if (!statusResponse.isSuccessful || statusResponse.body() == null) {
                    android.util.Log.w("AcupointRecognitionViewModel", "查询状态失败: ${statusResponse.code()} ${statusResponse.message()}")
                    // 继续下一次轮询
                    continue
                }
                
                val statusBody = statusResponse.body()!!
                if (!statusBody.success || statusBody.code != 200 || statusBody.result == null) {
                    android.util.Log.w("AcupointRecognitionViewModel", "查询状态失败: ${statusBody.message}")
                    // 继续下一次轮询
                    continue
                }
                
                val status = statusBody.result!!.status
                
                // 通知状态轮询回调（在主线程执行）
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onStatusPolling(status, appointNo)
                }
                
                when (status) {
                    "000" -> {
                        // 成功，立即结束轮询（不再继续）
                        // 清除遮罩状态
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _uiState.value = _uiState.value.copy(
                                isUploading = false,
                                uploadStage = null
                            )
                            // 在主线程执行成功回调（导航操作必须在主线程）
                            onSuccess(appointNo)
                        }
                        // 立即返回，不再继续轮询
                        return
                    }
                    "201" -> {
                        // 继续等待，继续轮询（保持遮罩显示）
                        // 继续下一次循环
                    }
                    else -> {
                        // 其他状态都是错误
                        val errorMsg = statusBody.result!!.msg ?: "状态错误，状态码: $status"
                        android.util.Log.e("AcupointRecognitionViewModel", "状态错误: $status, $errorMsg")
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _uiState.value = _uiState.value.copy(
                                isUploading = false,
                                uploadStage = null,
                                error = errorMsg
                            )
                            onError(errorMsg)
                        }
                        // 立即返回，不再继续轮询
                        return
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AcupointRecognitionViewModel", "轮询状态异常: ${e.message}", e)
                // 继续下一次轮询，除非是最后一次
                if (attempt == maxRetries) {
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = "轮询状态异常: ${e.message}"
                        )
                        onError("轮询状态异常: ${e.message}")
                    }
                    return
                }
            }
        }
        
        // 5次轮询后仍未成功
        android.util.Log.w("AcupointRecognitionViewModel", "轮询5次后仍未成功，提示用户稍后查看")
        kotlinx.coroutines.withContext(Dispatchers.Main) {
            _uiState.value = _uiState.value.copy(
                isUploading = false,
                uploadStage = null,
                error = "分析中，请稍后到结果列表查看"
            )
            onError("分析中，请稍后到结果列表查看")
        }
    }
    
    /**
     * 上传图片到服务器
     */
    private suspend fun uploadImage(
        imageBytes: ByteArray,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            _uiState.value = _uiState.value.copy(isUploading = true)
            
            // 创建临时文件用于上传
            val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
            tempFile.writeBytes(imageBytes)
            
            // 创建 RequestBody
            val requestFile = tempFile.asRequestBody("image/jpeg".toMediaType())
            
            // 创建 MultipartBody.Part
            val body = MultipartBody.Part.createFormData("file", tempFile.name, requestFile)
            
            // 上传（使用从配置中获取的api_address）
            val apiService = getApiService()
            if (apiService == null) {
                android.util.Log.e("AcupointRecognitionViewModel", "api_address 为空，无法上传图片")
                _uiState.value = _uiState.value.copy(isUploading = false)
                onError("配置未加载，无法上传")
                return
            }
            val response = apiService.uploadImage(body)
            
            // 删除临时文件
            tempFile.delete()
            
            if (response.isSuccessful) {
                _uiState.value = _uiState.value.copy(isUploading = false)
                onSuccess()
            } else {
                val errorMsg = "上传失败: ${response.code()} ${response.message()}"
                android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    error = errorMsg
                )
                onError(errorMsg)
            }
        } catch (e: Exception) {
            android.util.Log.e("AcupointRecognitionViewModel", "上传异常: ${e.message}", e)
            _uiState.value = _uiState.value.copy(
                isUploading = false,
                error = "上传异常: ${e.message}"
            )
            onError("上传异常: ${e.message}")
        }
    }
    
    /**
     * 上传舌诊图片并提交舌诊数据
     * @param photoPaths 照片文件路径列表（必须为2张：第一张为舌面，第二张为舌底）
     * @param onSuccess 成功回调，返回 appointNo（如果有）
     * @param onError 失败回调
     */
    fun uploadAndSubmitTongueDiagnosis(
        photoPaths: List<String>,
        onSuccess: (String?) -> Unit, // 返回 appointNo（可能为空）
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 阶段1：上传图片
                _uiState.value = _uiState.value.copy(
                    isUploading = true,
                    uploadStage = "uploading" // 上传中
                )
                
                // 验证照片数量
                if (photoPaths.size != 2) {
                    val errorMsg = "舌诊需要2张照片（舌面和舌底）"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val apiService = getApiService()
                if (apiService == null) {
                    android.util.Log.e("AcupointRecognitionViewModel", "api_address 为空，无法上传舌诊图片")
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = "配置未加载，无法上传"
                        )
                        // 在主线程中调用 onError 回调
                        onError("配置未加载，无法上传")
                    }
                    return@launch
                }
                
                // 验证所有文件是否存在
                val photoFiles = photoPaths.mapNotNull { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file
                    } else {
                        android.util.Log.w("AcupointRecognitionViewModel", "照片文件不存在: $path")
                        null
                    }
                }
                
                if (photoFiles.size != 2) {
                    val errorMsg = "照片文件不存在或数量不正确"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 创建多个 MultipartBody.Part，参数名为 "files"
                val files = photoFiles.mapIndexed { index, file ->
                    val requestFile = file.asRequestBody("image/jpeg".toMediaType())
                    // 参数名为 "files"，支持多文件上传
                    MultipartBody.Part.createFormData("files", file.name, requestFile)
                }
                
                // 上传图片（使用可变参数展开）
                val uploadResponse = apiService.uploadImageV1(*files.toTypedArray())
                
                if (!uploadResponse.isSuccessful || uploadResponse.body() == null) {
                    val errorMsg = "上传图片失败: ${uploadResponse.code()} ${uploadResponse.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val uploadBody = uploadResponse.body()!!
                if (!uploadBody.success || uploadBody.code != 200) {
                    val errorMsg = "上传图片失败: ${uploadBody.message}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 检查返回结果是否有数据
                if (uploadBody.result == null || uploadBody.result.isEmpty()) {
                    val errorMsg = "上传图片失败: 服务器未返回图片数据，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 按照顺序获取远程图片路径：第一张为舌面，第二张为舌底
                val uploadedFiles = uploadBody.result!!
                if (uploadedFiles.size < 2) {
                    val errorMsg = "上传图片失败: 未获取到足够的图片URL，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val tongueFrontImg = uploadedFiles[0].path // 第一张为舌面
                val tongueBottomImg = uploadedFiles[1].path // 第二张为舌底
                
                if (tongueFrontImg.isNullOrEmpty() || tongueBottomImg.isNullOrEmpty()) {
                    val errorMsg = "上传图片失败: 未获取到图片URL，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 阶段2：提交舌诊数据
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        uploadStage = "analyzing" // 正在分析中
                    )
                }
                
                val submitRequest = SubmitTongueDiagnosisRequest(
                    tongueFrontImg = tongueFrontImg,
                    tongueBottomImg = tongueBottomImg
                )
                val submitResponse = apiService.submitTongueDiagnosis(submitRequest)
                
                if (!submitResponse.isSuccessful || submitResponse.body() == null) {
                    val errorMsg = "提交舌诊数据失败: ${submitResponse.code()} ${submitResponse.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val submitBody = submitResponse.body()!!
                if (!submitBody.success || submitBody.code != 200) {
                    val errorMsg = "提交舌诊数据失败: ${submitBody.message}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 提交成功，检查状态
                val result = submitBody.result
                val status = result?.status
                val appointNo = result?.appointNo
                
                if (appointNo.isNullOrEmpty()) {
                    val errorMsg = "提交舌诊数据失败: 未获取到单据号"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 如果状态是 201，需要轮询
                if (status == "201") {
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            uploadStage = "analyzing" // 正在分析中
                        )
                    }
                    
                    // 开始轮询
                    var pollCount = 0
                    val maxPollCount = 10 // 最多轮询10次（约50秒）
                    val pollInterval = 5000L // 每5秒轮询一次
                    
                    while (pollCount < maxPollCount) {
                        kotlinx.coroutines.delay(pollInterval)
                        pollCount++
                        
                        try {
                            val statusResponse = apiService.getTongueStatus(appointNo)
                            
                            if (!statusResponse.isSuccessful || statusResponse.body() == null) {
                                android.util.Log.w("AcupointRecognitionViewModel", "查询状态失败: ${statusResponse.code()}")
                                continue
                            }
                            
                            val statusBody = statusResponse.body()!!
                            if (!statusBody.success || statusBody.code != 200) {
                                android.util.Log.w("AcupointRecognitionViewModel", "查询状态失败: ${statusBody.message}")
                                continue
                            }
                            
                            val currentStatus = statusBody.result?.status
                            
                            // 如果状态是 000，表示成功
                            if (currentStatus == "000") {
                                kotlinx.coroutines.withContext(Dispatchers.Main) {
                                    _uiState.value = _uiState.value.copy(
                                        isUploading = false,
                                        uploadStage = null
                                    )
                                    // 在主线程中调用 onSuccess 回调，确保导航操作在主线程执行
                                    onSuccess(appointNo)
                                }
                                return@launch
                            }
                            
                            // 如果状态不是 201 或 000，表示失败
                            if (currentStatus != "201" && currentStatus != "000") {
                                val errorMsg = statusBody.result?.msg ?: "识别失败，请重新拍摄检测"
                                android.util.Log.e("AcupointRecognitionViewModel", "舌诊识别失败: $errorMsg")
                                kotlinx.coroutines.withContext(Dispatchers.Main) {
                                    _uiState.value = _uiState.value.copy(
                                        isUploading = false,
                                        uploadStage = null,
                                        error = errorMsg
                                    )
                                    // 在主线程中调用 onError 回调
                                    onError(errorMsg)
                                }
                                return@launch
                            }
                            
                            // 继续轮询
                        } catch (e: Exception) {
                            android.util.Log.w("AcupointRecognitionViewModel", "轮询状态异常: ${e.message}")
                            // 继续轮询，不中断
                        }
                    }
                    
                    // 轮询超时
                    val errorMsg = "识别超时，请重新拍摄检测"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                } else if (status == "000") {
                    // 直接成功
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null
                        )
                        // 在主线程中调用 onSuccess 回调，确保导航操作在主线程执行
                        onSuccess(appointNo)
                    }
                } else {
                    // 其他状态，表示失败
                    val errorMsg = result?.errMsg ?: "识别失败，请重新拍摄检测"
                    android.util.Log.e("AcupointRecognitionViewModel", "舌诊识别失败: $errorMsg")
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("AcupointRecognitionViewModel", "上传或提交舌诊数据异常: ${e.message}", e)
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadStage = null,
                        error = "上传或提交异常: ${e.message}"
                    )
                    // 在主线程中调用 onError 回调
                    onError("上传或提交异常: ${e.message}")
                }
            }
        }
    }
    
    /**
     * 上传并提交面诊数据
     * @param photoPaths 照片路径列表（最多3张：正面、左侧、右侧）
     * @param onSuccess 成功回调，返回 SubmitFaceDiagnosisResult（包含 faceId 和 subject 列表）
     * @param onError 失败回调
     */
    fun uploadAndSubmitFaceDiagnosis(
        photoPaths: List<String>,
        onSuccess: (com.nxunai.aipulsedevice.data.model.SubmitFaceDiagnosisResult) -> Unit,
        onError: (String) -> Unit,
        orderedPhotoPath: String? = null // 可选：面诊格式的照片路径字符串（正面|左侧|右侧），用于确定照片顺序
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 阶段1：上传图片
                _uiState.value = _uiState.value.copy(
                    isUploading = true,
                    uploadStage = "uploading" // 上传中
                )
                
                // 验证照片数量（至少1张，最多3张）
                if (photoPaths.isEmpty() || photoPaths.size > 3) {
                    val errorMsg = "面诊需要1-3张照片（正面、左侧、右侧）"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val apiService = getApiService()
                if (apiService == null) {
                    android.util.Log.e("AcupointRecognitionViewModel", "api_address 为空，无法上传舌诊图片")
                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = "配置未加载，无法上传"
                        )
                    }
                    return@launch
                }
                
                // 验证所有文件是否存在
                val photoFiles = photoPaths.mapNotNull { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file
                    } else {
                        android.util.Log.w("AcupointRecognitionViewModel", "照片文件不存在: $path")
                        null
                    }
                }
                
                if (photoFiles.isEmpty()) {
                    val errorMsg = "照片文件不存在"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 创建多个 MultipartBody.Part，参数名为 "files"
                val files = photoFiles.mapIndexed { index, file ->
                    val requestFile = file.asRequestBody("image/jpeg".toMediaType())
                    // 参数名为 "files"，支持多文件上传
                    MultipartBody.Part.createFormData("files", file.name, requestFile)
                }
                
                // 上传图片（使用可变参数展开）
                val uploadResponse = apiService.uploadImageV1(*files.toTypedArray())
                
                if (!uploadResponse.isSuccessful || uploadResponse.body() == null) {
                    val errorMsg = "上传图片失败: ${uploadResponse.code()} ${uploadResponse.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val uploadBody = uploadResponse.body()!!
                if (!uploadBody.success || uploadBody.code != 200) {
                    val errorMsg = "上传图片失败: ${uploadBody.message}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 检查返回结果是否有数据
                if (uploadBody.result == null || uploadBody.result.isEmpty()) {
                    val errorMsg = "上传图片失败: 服务器未返回图片数据，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 按照顺序获取远程图片路径：第一张为正面，第二张为左侧，第三张为右侧
                val uploadedFiles = uploadBody.result!!
                if (uploadedFiles.isEmpty()) {
                    val errorMsg = "上传图片失败: 未获取到图片URL，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 如果有 orderedPhotoPath，说明是面诊格式（front:path|left:path|right:path），需要根据类型标识映射
                val faceImg: String
                val faceLeftImg: String?
                val faceRightImg: String?
                
                if (orderedPhotoPath != null && orderedPhotoPath.contains("|") && orderedPhotoPath.contains("front:")) {
                    // 新格式：front:path|left:path|right:path（带明确的类型标识）
                    // 解析类型标识，构建路径到类型的映射
                    val pathToTypeMap = mutableMapOf<String, String>()
                    orderedPhotoPath.split("|").forEach { part ->
                        when {
                            part.startsWith("front:") -> {
                                val path = part.substringAfter("front:")
                                if (path.isNotBlank()) {
                                    pathToTypeMap[path] = "front"
                                }
                            }
                            part.startsWith("left:") -> {
                                val path = part.substringAfter("left:")
                                if (path.isNotBlank()) {
                                    pathToTypeMap[path] = "left"
                                }
                            }
                            part.startsWith("right:") -> {
                                val path = part.substringAfter("right:")
                                if (path.isNotBlank()) {
                                    pathToTypeMap[path] = "right"
                                }
                            }
                        }
                    }
                    
                    // 根据类型标识映射URL
                    var frontUrl: String? = null
                    var leftUrl: String? = null
                    var rightUrl: String? = null
                    
                    photoPaths.forEachIndexed { uploadIndex, path ->
                        if (uploadIndex < uploadedFiles.size) {
                            val photoType = pathToTypeMap[path]
                            val url = uploadedFiles[uploadIndex].path
                            when (photoType) {
                                "front" -> frontUrl = url
                                "left" -> leftUrl = url
                                "right" -> rightUrl = url
                            }
                        }
                    }
                    
                    // 正面照片必须存在
                    faceImg = frontUrl ?: uploadedFiles[0].path
                    faceLeftImg = leftUrl
                    faceRightImg = rightUrl
                    
                    android.util.Log.d("AcupointRecognitionViewModel", "面诊照片映射: front=$frontUrl, left=$leftUrl, right=$rightUrl")
                } else if (orderedPhotoPath != null && orderedPhotoPath.contains("|")) {
                    // 兼容旧格式（不带类型标识）：根据原始顺序映射照片
                    val orderedPaths = orderedPhotoPath.split("|")
                    val pathToIndexMap = mutableMapOf<String, Int>()
                    orderedPaths.forEachIndexed { index, path ->
                        if (path.isNotBlank()) {
                            pathToIndexMap[path] = index
                        }
                    }
                    
                    // 构建索引到URL的映射
                    val indexToUrlMap = mutableMapOf<Int, String>()
                    photoPaths.forEachIndexed { uploadIndex, path ->
                        val originalIndex = pathToIndexMap[path]
                        if (originalIndex != null && uploadIndex < uploadedFiles.size) {
                            indexToUrlMap[originalIndex] = uploadedFiles[uploadIndex].path
                        }
                    }
                    
                    // 根据原始索引获取URL：0=正面，1=左侧，2=右侧
                    faceImg = indexToUrlMap[0] ?: uploadedFiles[0].path // 正面（必须）
                    faceLeftImg = indexToUrlMap[1] // 左侧（可选）
                    faceRightImg = indexToUrlMap[2] // 右侧（可选）
                } else {
                    // 兼容旧格式：按照上传顺序映射（第一张为正面，第二张为左侧，第三张为右侧）
                    faceImg = uploadedFiles[0].path // 第一张为正面（必须）
                    faceLeftImg = if (uploadedFiles.size > 1) uploadedFiles[1].path else null // 第二张为左侧（可选）
                    faceRightImg = if (uploadedFiles.size > 2) uploadedFiles[2].path else null // 第三张为右侧（可选）
                }
                
                if (faceImg.isNullOrEmpty()) {
                    val errorMsg = "上传图片失败: 未获取到正面图片URL，请重试"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            error = errorMsg
                        )
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                // 阶段2：提交面诊数据
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        uploadStage = "analyzing" // 正在分析中
                    )
                }
                
                val submitRequest = SubmitFaceDiagnosisRequest(
                    faceImg = faceImg,
                    faceLeftImg = faceLeftImg,
                    faceRightImg = faceRightImg
                )
                val submitResponse = apiService.submitFaceDiagnosis(submitRequest)
                
                if (!submitResponse.isSuccessful || submitResponse.body() == null) {
                    val errorMsg = "提交面诊数据失败: ${submitResponse.code()} ${submitResponse.message()}"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                        // 在主线程中调用 onError 回调
                        onError(errorMsg)
                    }
                    return@launch
                }
                
                val submitBody = submitResponse.body()!!
                
                // 检查返回的 code，如果不是 200，直接弹窗提示错误
                if (submitBody.code != 200) {
                    val errorMsg = submitBody.message.ifEmpty { "提交面诊数据失败" }
                    android.util.Log.e("AcupointRecognitionViewModel", "提交面诊数据失败: code=${submitBody.code}, message=$errorMsg")
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                    }
                    onError(errorMsg)
                    return@launch
                }
                
                // code = 200，获取结果
                val result = submitBody.result
                if (result == null) {
                    val errorMsg = "提交面诊数据失败: 未获取到结果数据"
                    android.util.Log.e("AcupointRecognitionViewModel", errorMsg)
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            isUploading = false,
                            uploadStage = null,
                            error = errorMsg
                        )
                    }
                    onError(errorMsg)
                    return@launch
                }
                
                // 提交成功
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadStage = null
                    )
                    // 在主线程中调用 onSuccess 回调，确保导航操作在主线程执行
                    onSuccess(result)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("AcupointRecognitionViewModel", "上传并提交面诊数据异常: ${e.message}", e)
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadStage = null,
                        error = "上传并提交面诊数据异常: ${e.message}"
                    )
                    // 在主线程中调用 onError 回调
                    onError("上传并提交面诊数据异常: ${e.message}")
                }
            }
        }
    }
}

/**
 * 穴位识别页面UI状态
 */
data class AcupointRecognitionUiState(
    val isLoading: Boolean = false,
    val hasCamera: Boolean = false,
    val isCapturing: Boolean = false,
    val isUploading: Boolean = false,
    val imageCaptureReady: Boolean = false,
    val error: String? = null,
    val previewImageBytes: ByteArray? = null,
    val previewImagePath: String? = null,
    val showPreview: Boolean = false,
    val bodyList: List<AcupointBodyItem> = emptyList(),
    val isLoadingBodyList: Boolean = false,
    val selectedBodyId: Int? = null,
    val uploadStage: String? = null // 上传阶段："uploading"=上传中，"analyzing"=正在分析中
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        
        other as AcupointRecognitionUiState
        
        if (isLoading != other.isLoading) return false
        if (hasCamera != other.hasCamera) return false
        if (isCapturing != other.isCapturing) return false
        if (isUploading != other.isUploading) return false
        if (imageCaptureReady != other.imageCaptureReady) return false
        if (error != other.error) return false
        if (previewImagePath != other.previewImagePath) return false
        if (showPreview != other.showPreview) return false
        if (isLoadingBodyList != other.isLoadingBodyList) return false
        if (selectedBodyId != other.selectedBodyId) return false
        if (bodyList != other.bodyList) return false
        if (uploadStage != other.uploadStage) return false
        if (previewImageBytes != null) {
            if (other.previewImageBytes == null) return false
            if (!previewImageBytes.contentEquals(other.previewImageBytes)) return false
        } else if (other.previewImageBytes != null) return false
        
        return true
    }
    
    override fun hashCode(): Int {
        var result = isLoading.hashCode()
        result = 31 * result + hasCamera.hashCode()
        result = 31 * result + isCapturing.hashCode()
        result = 31 * result + isUploading.hashCode()
        result = 31 * result + imageCaptureReady.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + (previewImagePath?.hashCode() ?: 0)
        result = 31 * result + showPreview.hashCode()
        result = 31 * result + isLoadingBodyList.hashCode()
        result = 31 * result + (selectedBodyId?.hashCode() ?: 0)
        result = 31 * result + bodyList.hashCode()
        result = 31 * result + (uploadStage?.hashCode() ?: 0)
        result = 31 * result + (previewImageBytes?.contentHashCode() ?: 0)
        return result
    }
}
