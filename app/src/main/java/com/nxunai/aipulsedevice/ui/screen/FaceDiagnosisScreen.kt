package com.nxunai.aipulsedevice.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.MainActivity
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionViewModel
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.facediagnosis.FaceDiagnosisScreenChinese
import com.nxunai.aipulsedevice.ui.screen.facediagnosis.FaceDiagnosisScreenEnglish
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 面诊页面
 * 参考舌诊页面，但只需要拍摄一张照片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceDiagnosisScreen(
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {},
    onPhotoTaken: (String) -> Unit, // 照片路径
    onShootExampleClick: (Int) -> Unit = {}, // 点击拍摄指南回调，参数为 exampleType
    viewModel: AcupointRecognitionViewModel = viewModel(
        factory = AppViewModelFactory.createAcupointRecognitionViewModel(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    
    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 获取协程作用域（用于在非 Composable 上下文中启动协程）
    val coroutineScope = rememberCoroutineScope()
    
    // 全局字体（HYXuanSong75J）
    val customFontFamily = AppFontFamily
    
    // 跟踪当前拍照阶段：0 = 正面（必须），1 = 左侧（可选），2 = 右侧（可选）
    var photoStage by remember { mutableStateOf(0) }
    
    // 保存三张照片路径
    var frontPhotoPath by remember { mutableStateOf<String?>(null) }
    var leftPhotoPath by remember { mutableStateOf<String?>(null) }
    var rightPhotoPath by remember { mutableStateOf<String?>(null) }
    
    // 第一张照片拍摄完成后的渐隐提示
    var showPhotoTip by remember { mutableStateOf(false) }
    
    // 自动关闭提示并切换到下一阶段
    LaunchedEffect(showPhotoTip) {
        if (showPhotoTip) {
            // 显示提示1秒后自动关闭并切换状态
            kotlinx.coroutines.delay(1000)
            showPhotoTip = false
            if (photoStage == 0) {
                photoStage = 1 // 切换到左侧拍摄
            } else if (photoStage == 1) {
                photoStage = 2 // 切换到右侧拍摄
            }
        }
    }
    
    var hasPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    
    // 权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }
    
    // 请求权限并初始化摄像头
    LaunchedEffect(Unit) {
        val currentPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        hasPermission = currentPermission
        
        if (!currentPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    
    // 从 Activity 获取 DirectUvcCameraManager 和 CameraManagerViewModel
    val activity = LocalContext.current as? MainActivity
    val cameraManagerViewModel = remember(activity) {
        activity?.getCameraManagerViewModel()
    }
    
    // 监听摄像头状态（实时响应热插拔）
    val cameraState by remember(cameraManagerViewModel) {
        cameraManagerViewModel?.cameraState 
            ?: kotlinx.coroutines.flow.MutableStateFlow(
                com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel.CameraState()
            )
    }.collectAsState(initial = com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel.CameraState())
    
    // 实时获取 DirectUvcCameraManager（依赖 cameraState 确保能响应热插拔）
    val cameraManager = remember(cameraState.hasCamera, cameraState.currentDevice) {
        activity?.getCameraManager()
    }
    
    // 同步摄像头状态到 ViewModel
    LaunchedEffect(cameraState.hasCamera, cameraState.isLoading, cameraState.error) {
        viewModel.updateCameraState(
            hasCamera = cameraState.hasCamera,
            isLoading = cameraState.isLoading,
            error = cameraState.error
        )
    }
    
    // 保存 Surface 引用，用于预览
    var surfaceRef by remember { mutableStateOf<android.view.Surface?>(null) }
    
    // 页面生命周期管理 - 停止预览
    DisposableEffect(Unit) {
        onDispose {
            // 停止预览
            try {
                cameraManager?.stopPreview()
            } catch (e: Exception) {
                android.util.Log.e("FaceDiagnosisScreen", "停止预览失败: ${e.message}", e)
            }
            surfaceRef = null
        }
    }
    
    // 当摄像头打开且 Surface 准备好时，开始预览
    LaunchedEffect(cameraState.hasCamera, cameraState.isPreviewing, surfaceRef) {
        if (cameraState.hasCamera && surfaceRef != null && cameraManager != null) {
            if (!cameraState.isPreviewing) {
                try {
                    cameraManager.startPreview(surfaceRef!!)
                    cameraManagerViewModel?.updateState(isPreviewing = true)
                } catch (e: Exception) {
                    android.util.Log.e("FaceDiagnosisScreen", "开始预览失败: ${e.message}", e)
                }
            }
        } else if (!cameraState.hasCamera && surfaceRef != null) {
            // 摄像头已断开，停止预览
            try {
                cameraManager?.stopPreview()
                cameraManagerViewModel?.updateState(isPreviewing = false)
            } catch (e: Exception) {
                android.util.Log.w("FaceDiagnosisScreen", "停止预览失败（可能正在释放）: ${e.message}")
            }
            surfaceRef = null
        }
    }
    
    // 检查是否有摄像头错误（用于显示弹窗）
    val hasCameraError = !cameraState.isLoading && 
        (cameraManager == null || !cameraState.hasCamera) &&
        cameraState.error != null
    
    // 计算UI状态
    val showCamera = cameraManager != null && 
        cameraState.hasCamera && 
        uiState.hasCamera
    val showLoading = (cameraState.isLoading || uiState.isLoading) && 
        !hasCameraError && 
        cameraState.error == null
    
    // 计算是否可以拍照
    val canCapture = cameraState.hasCamera && 
        uiState.hasCamera && 
        cameraState.isPreviewing && 
        !cameraState.isLoading && 
        cameraState.error == null &&
        !uiState.isCapturing && 
        !uiState.isUploading && 
        cameraManager != null
    
    // 拍摄按钮点击处理（包含错误消息国际化）
    val onCaptureClick: () -> Unit = {
        // 再次检查摄像头状态
        if (!cameraState.hasCamera || !uiState.hasCamera || !cameraState.isPreviewing || cameraManager == null) {
            val errorMsg = when (currentLanguage) {
                LocaleHelper.Language.ENGLISH -> "Camera status abnormal, please reconnect the camera and try again"
                else -> "摄像头状态异常，请重新连接摄像头后重试"
            }
            viewModel.setError(errorMsg)
        } else {
            viewModel.setCapturing(true)
        try {
            val manager = activity?.getCameraManager()
            if (manager != null && manager.isCameraOpened()) {
                coroutineScope.launch(Dispatchers.IO) {
                    try {
                        val outputStream = java.io.ByteArrayOutputStream()
                        
                        manager.takePicture(outputStream, object : com.herohan.uvcapp.IImageCapture.OnImageCaptureCallback {
                            override fun onImageSaved(outputFileResults: com.herohan.uvcapp.IImageCapture.OutputFileResults) {
                                coroutineScope.launch(Dispatchers.Main) {
                                    val imageBytes = outputStream.toByteArray()
                                    if (imageBytes.isNotEmpty()) {
                                        val photoPath = viewModel.takePhoto(imageBytes)
                                        if (photoPath != null) {
                                            when (photoStage) {
                                                0 -> {
                                                    // 第一张照片（正面）：保存路径，显示渐隐提示
                                                    frontPhotoPath = photoPath
                                                    showPhotoTip = true
                                                }
                                                1 -> {
                                                    // 第二张照片（左侧）：保存路径，显示渐隐提示
                                                    leftPhotoPath = photoPath
                                                    showPhotoTip = true
                                                }
                                                2 -> {
                                                    // 第三张照片（右侧）：保存路径，跳转到预览页面
                                                    rightPhotoPath = photoPath
                                                    // 所有照片都拍摄完成，跳转到预览页面
                                                    // 使用明确的标识格式：front:path|left:path|right:path
                                                    // 如果某张照片被跳过，对应位置为 left: 或 right:（没有路径）
                                                    val photoPathString = buildString {
                                                        append("front:")
                                                        append(frontPhotoPath ?: "")
                                                        append("|left:")
                                                        append(leftPhotoPath ?: "")
                                                        append("|right:")
                                                        append(rightPhotoPath ?: "")
                                                    }
                                                    onPhotoTaken(photoPathString) // 使用明确的标识格式传递照片路径
                                                    // 跳转到预览页面后，重置状态以便从预览页面返回时可以重新拍摄
                                                    photoStage = 0
                                                    frontPhotoPath = null
                                                    leftPhotoPath = null
                                                    rightPhotoPath = null
                                                }
                                            }
                                        } else {
                                            val errorMsg = when (currentLanguage) {
                                                LocaleHelper.Language.ENGLISH -> "Failed to save photo"
                                                else -> "保存照片失败"
                                            }
                                            viewModel.setError(errorMsg)
                                        }
                                        viewModel.setCapturing(false)
                                    } else {
                                        android.util.Log.e("FaceDiagnosisScreen", "拍照失败：未获取到图片数据")
                                        val errorMsg = when (currentLanguage) {
                                            LocaleHelper.Language.ENGLISH -> "Failed to capture photo: No image data received"
                                            else -> "拍照失败：未获取到图片数据"
                                        }
                                        viewModel.setCapturing(false)
                                        viewModel.setError(errorMsg)
                                        viewModel.closePreview()
                                    }
                                }
                            }
                            
                            override fun onError(imageCaptureError: Int, message: String, cause: Throwable?) {
                                coroutineScope.launch(Dispatchers.Main) {
                                    android.util.Log.e("FaceDiagnosisScreen", "拍照失败: $message (错误码: $imageCaptureError)", cause)
                                    val errorMsg = when (currentLanguage) {
                                        LocaleHelper.Language.ENGLISH -> "Failed to capture photo: $message"
                                        else -> "拍照失败: $message"
                                    }
                                    viewModel.setCapturing(false)
                                    viewModel.setError(errorMsg)
                                    viewModel.closePreview()
                                }
                            }
                        })
                    } catch (e: Exception) {
                        coroutineScope.launch(Dispatchers.Main) {
                            android.util.Log.e("FaceDiagnosisScreen", "拍照异常: ${e.message}", e)
                            val errorMsg = when (currentLanguage) {
                                LocaleHelper.Language.ENGLISH -> "Photo capture exception: ${e.message}"
                                else -> "拍照异常: ${e.message}"
                            }
                            viewModel.setCapturing(false)
                            viewModel.setError(errorMsg)
                            viewModel.closePreview()
                        }
                    }
                }
            } else {
                viewModel.setCapturing(false)
                val errorMsg = when (currentLanguage) {
                    LocaleHelper.Language.ENGLISH -> "Camera not initialized"
                    else -> "摄像头未初始化"
                }
                viewModel.setError(errorMsg)
            }
        } catch (e: Exception) {
            android.util.Log.e("FaceDiagnosisScreen", "拍照异常: ${e.message}", e)
            val errorMsg = when (currentLanguage) {
                LocaleHelper.Language.ENGLISH -> "Photo capture exception: ${e.message}"
                else -> "拍照异常: ${e.message}"
            }
            viewModel.setCapturing(false)
            viewModel.setError(errorMsg)
            viewModel.closePreview()
        }
        }
    }
    
    // 跳过按钮点击处理
    val onSkipClick: () -> Unit = {
        // 跳过当前阶段
        if (photoStage == 1) {
            // 跳过左侧，直接到右侧
            photoStage = 2
        } else if (photoStage == 2) {
            // 跳过右侧，直接跳转到预览页面
            // 使用明确的标识格式：front:path|left:path|right:path
            // 如果某张照片被跳过，对应位置为 left: 或 right:（没有路径）
            val photoPathString = buildString {
                append("front:")
                append(frontPhotoPath ?: "")
                append("|left:")
                append(leftPhotoPath ?: "")
                append("|right:")
                append(rightPhotoPath ?: "")
            }
            if (frontPhotoPath != null) {
                onPhotoTaken(photoPathString) // 使用明确的标识格式传递照片路径
                // 重置状态
                photoStage = 0
                frontPhotoPath = null
                leftPhotoPath = null
                rightPhotoPath = null
            }
        }
    }
    
    // Surface创建回调
    val onSurfaceCreated: (android.view.Surface) -> Unit = { surface ->
        surfaceRef = surface
    }
    
    // 根据语言选择显示对应的UI
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            FaceDiagnosisScreenEnglish(
                customFontFamily = customFontFamily,
                cameraManager = cameraManager,
                cameraState = cameraState,
                uiState = uiState,
                hasCameraError = hasCameraError,
                showCamera = showCamera,
                showLoading = showLoading,
                photoStage = photoStage,
                canCapture = canCapture,
                showPhotoTip = showPhotoTip,
                surfaceRef = surfaceRef,
                onSurfaceCreated = onSurfaceCreated,
                onShootExampleClick = onShootExampleClick,
                onCaptureClick = onCaptureClick,
                onSkipClick = onSkipClick,
                onBackHomeClick = onBackHomeClick
            )
        }
        else -> {
            FaceDiagnosisScreenChinese(
                customFontFamily = customFontFamily,
                cameraManager = cameraManager,
                cameraState = cameraState,
                uiState = uiState,
                hasCameraError = hasCameraError,
                showCamera = showCamera,
                showLoading = showLoading,
                photoStage = photoStage,
                canCapture = canCapture,
                showPhotoTip = showPhotoTip,
                surfaceRef = surfaceRef,
                onSurfaceCreated = onSurfaceCreated,
                onShootExampleClick = onShootExampleClick,
                onCaptureClick = onCaptureClick,
                onSkipClick = onSkipClick,
                onBackHomeClick = onBackHomeClick
            )
        }
    }
}
