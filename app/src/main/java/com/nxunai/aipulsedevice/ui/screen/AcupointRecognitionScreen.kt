package com.nxunai.aipulsedevice.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionViewModel
import com.nxunai.aipulsedevice.MainActivity
import com.nxunai.aipulsedevice.AipulseApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.Size
import coil.size.Scale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.toSize
import kotlin.math.min
import coil.ImageLoader
import coil.request.SuccessResult
import androidx.compose.ui.platform.LocalDensity
import com.nxunai.aipulsedevice.data.model.AcupointBodyItem
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.acupointrecognition.AcupointRecognitionScreenChinese
import com.nxunai.aipulsedevice.ui.screen.acupointrecognition.AcupointRecognitionScreenEnglish
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import java.io.File

/**
 * 穴位识别页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcupointRecognitionScreen(
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {},
    onPhotoTaken: (String, String?) -> Unit, // 照片路径和 acupointId（字符串，可能为空）
    onShootExampleClick: (Int) -> Unit = {}, // 点击拍摄指南回调，参数为 exampleType
    viewModel: AcupointRecognitionViewModel = viewModel(
        factory = AppViewModelFactory.createAcupointRecognitionViewModel(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // 获取协程作用域（用于在非 Composable 上下文中启动协程）
    val coroutineScope = rememberCoroutineScope()

    // 全局字体（HYXuanSong75J）
    val customFontFamily = AppFontFamily

    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()

    // 获取部位列表
    LaunchedEffect(Unit) {
        viewModel.fetchAcupointBodyList()
    }

    // 当前选中的部位（使用接口数据）
    val selectedBodyItem = remember(uiState.bodyList, uiState.selectedBodyId) {
        uiState.bodyList.firstOrNull { it.bodyId == uiState.selectedBodyId }
            ?: uiState.bodyList.firstOrNull()
    }

    // 初始化选中第一个部位
    LaunchedEffect(uiState.bodyList) {
        if (uiState.bodyList.isNotEmpty() && uiState.selectedBodyId == null) {
            viewModel.setSelectedBody(uiState.bodyList.first().bodyId)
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
    // MainActivity 负责创建和管理 DirectUvcCameraManager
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
                android.util.Log.e("AcupointRecognitionScreen", "停止预览失败: ${e.message}", e)
            }
            surfaceRef = null
        }
    }


    // 当摄像头打开且 Surface 准备好时，开始预览
    // 当摄像头关闭时，停止预览
    // MainActivity 负责创建和管理 DirectUvcCameraManager，页面正常使用预览功能
    LaunchedEffect(cameraState.hasCamera, cameraState.isPreviewing, surfaceRef) {
        if (cameraState.hasCamera && surfaceRef != null && cameraManager != null) {
            if (!cameraState.isPreviewing) {
                try {
                    cameraManager.startPreview(surfaceRef!!)
                    cameraManagerViewModel?.updateState(isPreviewing = true)
                } catch (e: Exception) {
                    android.util.Log.e("AcupointRecognitionScreen", "开始预览失败: ${e.message}", e)
                }
            }
        } else if (!cameraState.hasCamera && surfaceRef != null) {
            // 摄像头已断开，停止预览
            try {
                cameraManager?.stopPreview()
                cameraManagerViewModel?.updateState(isPreviewing = false)
            } catch (e: Exception) {
                android.util.Log.w("AcupointRecognitionScreen", "停止预览失败（可能正在释放）: ${e.message}")
            }
            // 清除 Surface 引用，确保预览界面立即切换到占位图
            surfaceRef = null
        }
    }

    // 检查是否有摄像头错误（用于显示弹窗）
    // 简化逻辑：CameraHelper 不存在 或 cameraState.hasCamera = false 且不在加载中，就显示弹窗
    // 直接计算，不使用 remember，确保实时响应状态变化
    // 注意：系统应用不需要检查权限
    val hasCameraError = !cameraState.isLoading &&
            (cameraManager == null || !cameraState.hasCamera) &&
            cameraState.error != null

    // 实时响应热插拔：根据 DirectUvcCameraManager 和 cameraState 判断是否显示摄像头预览
    val showCamera = cameraManager != null &&
            cameraState.hasCamera &&
            uiState.hasCamera
    // 只有在加载中且没有错误时，才显示加载动画
    val showLoading = (cameraState.isLoading || uiState.isLoading) &&
            !hasCameraError &&
            cameraState.error == null

    // 计算是否可以拍照（综合所有状态）
    val canCapture = cameraState.hasCamera &&
            uiState.hasCamera &&
            cameraState.isPreviewing &&
            !cameraState.isLoading &&
            cameraState.error == null &&
            !uiState.isCapturing &&
            !uiState.isUploading &&
            cameraManager != null

    // 拍照回调函数
    val onCaptureClick: () -> Unit = {
        // 再次检查摄像头状态（防止在点击和实际拍照之间摄像头被拔出）
        if (!cameraState.hasCamera || !uiState.hasCamera || !cameraState.isPreviewing || cameraManager == null) {
            val errorMessage = when (currentLanguage) {
                LocaleHelper.Language.ENGLISH -> "Camera status abnormal, please reconnect the camera and try again"
                else -> "摄像头状态异常，请重新连接摄像头后重试"
            }
            viewModel.setError(errorMessage)
        } else {
            viewModel.setCapturing(true)
        try {
            val manager = activity?.getCameraManager()
            if (manager != null && manager.isCameraOpened()) {
                // 使用 DirectUvcCameraManager 进行拍照
                coroutineScope.launch(Dispatchers.IO) {
                    try {
                        // 使用 ByteArrayOutputStream 来接收图片数据
                        val outputStream = java.io.ByteArrayOutputStream()

                        // 进行图片抓拍
                        manager.takePicture(outputStream, object : com.herohan.uvcapp.IImageCapture.OnImageCaptureCallback {
                            // 图片抓拍成功
                            override fun onImageSaved(outputFileResults: com.herohan.uvcapp.IImageCapture.OutputFileResults) {
                                coroutineScope.launch(Dispatchers.Main) {
                                    val imageBytes = outputStream.toByteArray()
                                    if (imageBytes.isNotEmpty()) {
                                        // 保存图片到缓存并跳转到预览界面
                                        val photoPath = viewModel.takePhoto(imageBytes)
                                        if (photoPath != null) {
                                            // 导航到照片预览界面，传递照片路径和选中的 acupointId（字符串）
                                            val acupointId = selectedBodyItem?.id
                                            if (acupointId != null) {
                                                onPhotoTaken(photoPath, acupointId)
                                            } else {
                                                val errorMessage = when (currentLanguage) {
                                                    LocaleHelper.Language.ENGLISH -> "Please select a body part first"
                                                    else -> "请先选择部位"
                                                }
                                                viewModel.setError(errorMessage)
                                            }
                                        } else {
                                            val errorMessage = when (currentLanguage) {
                                                LocaleHelper.Language.ENGLISH -> "Failed to save photo"
                                                else -> "保存照片失败"
                                            }
                                            viewModel.setError(errorMessage)
                                        }
                                        viewModel.setCapturing(false)
                                    } else {
                                        android.util.Log.e("AcupointRecognitionScreen", "拍照失败：未获取到图片数据")
                                        viewModel.setCapturing(false)
                                        val errorMessage = when (currentLanguage) {
                                            LocaleHelper.Language.ENGLISH -> "Failed to capture photo: No image data received"
                                            else -> "拍照失败：未获取到图片数据"
                                        }
                                        viewModel.setError(errorMessage)
                                        // 清除之前的预览图片，防止显示旧图片
                                        viewModel.closePreview()
                                    }
                                }
                            }

                            // 图片抓拍出现错误
                            override fun onError(imageCaptureError: Int, message: String, cause: Throwable?) {
                                coroutineScope.launch(Dispatchers.Main) {
                                    android.util.Log.e("AcupointRecognitionScreen", "拍照失败: $message (错误码: $imageCaptureError)", cause)
                                    viewModel.setCapturing(false)
                                    val errorMessage = when (currentLanguage) {
                                        LocaleHelper.Language.ENGLISH -> "Failed to capture photo: $message"
                                        else -> "拍照失败: $message"
                                    }
                                    viewModel.setError(errorMessage)
                                    // 清除之前的预览图片，防止显示旧图片
                                    viewModel.closePreview()
                                }
                            }
                        })
                    } catch (e: Exception) {
                        coroutineScope.launch(Dispatchers.Main) {
                            android.util.Log.e("AcupointRecognitionScreen", "拍照异常: ${e.message}", e)
                            viewModel.setCapturing(false)
                            val errorMessage = when (currentLanguage) {
                                LocaleHelper.Language.ENGLISH -> "Photo capture exception: ${e.message}"
                                else -> "拍照异常: ${e.message}"
                            }
                            viewModel.setError(errorMessage)
                            // 清除之前的预览图片
                            viewModel.closePreview()
                        }
                    }
                }
            } else {
                viewModel.setCapturing(false)
                val errorMessage = when (currentLanguage) {
                    LocaleHelper.Language.ENGLISH -> "Camera not initialized"
                    else -> "摄像头未初始化"
                }
                viewModel.setError(errorMessage)
            }
        } catch (e: Exception) {
            android.util.Log.e("AcupointRecognitionScreen", "拍照异常: ${e.message}", e)
            viewModel.setCapturing(false)
            val errorMessage = when (currentLanguage) {
                LocaleHelper.Language.ENGLISH -> "Photo capture exception: ${e.message}"
                else -> "拍照异常: ${e.message}"
            }
            viewModel.setError(errorMessage)
            // 清除之前的预览图片
            viewModel.closePreview()
        }
        }
    }

    // Surface 创建回调
    val onSurfaceCreated: (android.view.Surface) -> Unit = { surface ->
        surfaceRef = surface
    }

    // 根据语言选择UI
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            AcupointRecognitionScreenEnglish(
                customFontFamily = customFontFamily,
                context = context,
                cameraManager = cameraManager,
                cameraState = cameraState,
                uiState = uiState,
                hasCameraError = hasCameraError,
                showCamera = showCamera,
                showLoading = showLoading,
                selectedBodyItem = selectedBodyItem,
                canCapture = canCapture,
                surfaceRef = surfaceRef,
                onSurfaceCreated = onSurfaceCreated,
                onShootExampleClick = onShootExampleClick,
                onCaptureClick = onCaptureClick,
                onBackHomeClick = onBackHomeClick,
                viewModel = viewModel,
                coroutineScope = coroutineScope,
                activity = activity
            )
        }
        else -> {
            AcupointRecognitionScreenChinese(
                customFontFamily = customFontFamily,
                context = context,
                cameraManager = cameraManager,
                cameraState = cameraState,
                uiState = uiState,
                hasCameraError = hasCameraError,
                showCamera = showCamera,
                showLoading = showLoading,
                selectedBodyItem = selectedBodyItem,
                canCapture = canCapture,
                surfaceRef = surfaceRef,
                onSurfaceCreated = onSurfaceCreated,
                onShootExampleClick = onShootExampleClick,
                onCaptureClick = onCaptureClick,
                onBackHomeClick = onBackHomeClick,
                viewModel = viewModel,
                coroutineScope = coroutineScope,
                activity = activity
            )
        }
    }
}

/**
 * USB 摄像头预览组件
 * 使用 SurfaceView 显示 USB 摄像头预览
 * MainActivity 负责创建和管理 DirectUvcCameraManager，页面正常使用预览功能
 */
@Composable
fun UVCCameraPreview(
    cameraManager: com.nxunai.aipulsedevice.data.usb.DirectUvcCameraManager?,
    onSurfaceCreated: (android.view.Surface) -> Unit
) {
    AndroidView(
        factory = { ctx ->
            // 使用 SurfaceView
            android.view.SurfaceView(ctx).also { surfaceView ->
                // 设置 SurfaceView 的 Surface 监听回调
                surfaceView.holder.addCallback(object : android.view.SurfaceHolder.Callback {
                    // 创建了新的 Surface
                    override fun surfaceCreated(holder: android.view.SurfaceHolder) {
                        val surface = holder.surface
                        onSurfaceCreated(surface)

                        // 如果摄像头已打开，立即开始预览
                        if (cameraManager != null && cameraManager.isCameraOpened()) {
                            try {
                                cameraManager.startPreview(surface)
                            } catch (e: Exception) {
                                // 可能摄像头尚未打开，等待摄像头打开时再开始预览
                            }
                        }
                    }

                    // Surface 发生了改变
                    override fun surfaceChanged(holder: android.view.SurfaceHolder, format: Int, width: Int, height: Int) {
                    }

                    // 销毁了原来的 Surface
                    override fun surfaceDestroyed(holder: android.view.SurfaceHolder) {
                        // 停止预览
                        if (cameraManager != null) {
                            try {
                                cameraManager.stopPreview()
                            } catch (e: Exception) {
                                android.util.Log.e("UVCCameraPreview", "停止预览失败: ${e.message}", e)
                            }
                        }
                    }
                })
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds() // 确保预览内容不会超出容器边界
    )
}
