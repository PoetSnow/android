package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.CachePolicy
import coil.size.Size
import com.google.gson.Gson
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionViewModel
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.photoview.PhotoViewScreenChinese
import com.nxunai.aipulsedevice.ui.screen.photoview.PhotoViewScreenEnglish
import com.nxunai.aipulsedevice.AppViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * 诊断模式枚举
 */
enum class DiagnosisMode {
    ACUPOINT,  // 穴位识别
    TONGUE,    // 舌诊
    FACE       // 面诊
}

/**
 * 照片展示页面
 * 支持多张图片切换和点击放大
 */
@Composable
fun PhotoViewScreen(
    photoPath: String,
    diagnosisMode: DiagnosisMode = DiagnosisMode.TONGUE, // 诊断模式
    acupointId: String? = null, // 穴位ID（字符串），仅穴位识别模式需要
    photoPaths: List<String> = emptyList(), // 多张图片路径列表
    onBackClick: () -> Unit,
    onConfirm: (String) -> Unit = {},  // 确认使用照片，参数为 appointNo
    onRetake: () -> Unit = {},  // 重拍
    onNavigateToResult: (String) -> Unit = {}  // 跳转到结果页面，参数为 appointNo（仅用于舌诊模式）
) {
    val context = LocalContext.current

    val viewModel: AcupointRecognitionViewModel = viewModel(
        factory = AppViewModelFactory.createAcupointRecognitionViewModel(context)
    )

    val uiState by viewModel.uiState.collectAsState()

    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()

    // 全局字体（HYXuanSong75J）
    val customFontFamily = AppFontFamily

    // 根据诊断模式判断
    val isTongueDiagnosis = diagnosisMode == DiagnosisMode.TONGUE
    val isFaceDiagnosis = diagnosisMode == DiagnosisMode.FACE
    val isAcupointRecognition = diagnosisMode == DiagnosisMode.ACUPOINT

    // 合并单张图片和多张图片列表
    val allPhotoPaths = remember(photoPath, photoPaths) {
        if (photoPaths.isNotEmpty()) {
            photoPaths
        } else {
            // 处理逗号分隔的路径（用于舌诊）
            if (photoPath.contains(",")) {
                photoPath.split(",").filter { it.isNotBlank() }
            } else {
                listOf(photoPath)
            }
        }
    }

    // 预加载所有图片，避免首次切换时闪屏
    val imageLoader = remember {
        ImageLoader(context)
    }
    
    LaunchedEffect(allPhotoPaths) {
        allPhotoPaths.forEach { path ->
            if (path.isNotEmpty()) {
                try {
                    imageLoader.enqueue(
                        ImageRequest.Builder(context)
                            .data(path)
                            .size(Size.ORIGINAL)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                    )
                } catch (e: Exception) {
                    // 预加载失败，忽略
                }
            }
        }
    }

    // 当前选中的图片索引
    var currentIndex by remember { mutableStateOf(0) }

    // 全屏显示状态
    var showFullScreen by remember { mutableStateOf(false) }
    // 全屏模式下的图片索引（独立于预览模式的索引）
    var fullScreenIndex by remember { mutableStateOf(0) }

    // 当图片列表变化时，重置索引（确保索引不超出范围）
    LaunchedEffect(allPhotoPaths.size) {
        if (currentIndex >= allPhotoPaths.size && allPhotoPaths.isNotEmpty()) {
            currentIndex = 0
        }
    }

    // 当进入全屏时，同步当前索引
    LaunchedEffect(showFullScreen) {
        if (showFullScreen) {
            fullScreenIndex = currentIndex
        }
    }

    // 上传状态（在外层作用域定义，供遮罩层使用）
    val isUploading = uiState.isUploading
    val uploadStage = uiState.uploadStage ?: "" // "uploading"=上传中，"analyzing"=正在分析中

    // 错误弹窗状态（仅用于舌诊模式）
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // UI状态计算
    val allPhotoPathsNotEmpty = allPhotoPaths.isNotEmpty()
    val canConfirm = allPhotoPathsNotEmpty && 
        (isTongueDiagnosis || isFaceDiagnosis || acupointId != null) && 
        !isUploading

    // 图片切换回调
    val onPreviousPhoto: () -> Unit = {
        currentIndex = if (currentIndex > 0) {
            currentIndex - 1
        } else {
            allPhotoPaths.size - 1
        }
    }

    val onNextPhoto: () -> Unit = {
        currentIndex = if (currentIndex < allPhotoPaths.size - 1) {
            currentIndex + 1
        } else {
            0
        }
    }

    val onPhotoTap: () -> Unit = {
        showFullScreen = true
    }

    val onFullScreenPrevious: () -> Unit = {
        fullScreenIndex = if (fullScreenIndex > 0) {
            fullScreenIndex - 1
        } else {
            allPhotoPaths.size - 1
        }
    }

    val onFullScreenNext: () -> Unit = {
        fullScreenIndex = if (fullScreenIndex < allPhotoPaths.size - 1) {
            fullScreenIndex + 1
        } else {
            0
        }
    }

    val onCloseFullScreen: () -> Unit = {
        showFullScreen = false
        currentIndex = fullScreenIndex
    }

    val onErrorDialogDismiss: () -> Unit = {
        showErrorDialog = false
        onRetake()
    }

    // 确认按钮点击处理（包含错误消息国际化）
    val onConfirmClick: () -> Unit = {
        when {
            isTongueDiagnosis -> {
                // 舌诊模式：上传2张照片并提交舌诊数据
                if (allPhotoPaths.size != 2) {
                    val errorMsg = when (currentLanguage) {
                        LocaleHelper.Language.ENGLISH -> "Tongue diagnosis requires 2 photos (tongue surface and tongue bottom)"
                        else -> "舌诊需要2张照片（舌面和舌底）"
                    }
                    viewModel.setError(errorMsg)
                } else {
                    viewModel.uploadAndSubmitTongueDiagnosis(
                        photoPaths = allPhotoPaths,
                        onSuccess = { appointNo ->
                            // 上传成功，直接跳转到结果页面
                            if (!appointNo.isNullOrEmpty()) {
                                onConfirm(appointNo)
                                onNavigateToResult(appointNo)
                            }
                        },
                        onError = { error ->
                            errorMessage = error
                            showErrorDialog = true
                        }
                    )
                }
            }
            isFaceDiagnosis -> {
                // 面诊模式：上传最多3张照片（正面、左侧、右侧）并提交面诊数据
                if (allPhotoPaths.isEmpty()) {
                    val errorMsg = when (currentLanguage) {
                        LocaleHelper.Language.ENGLISH -> "Face diagnosis requires at least 1 photo (front)"
                        else -> "面诊需要至少1张照片（正面）"
                    }
                    viewModel.setError(errorMsg)
                } else {
                    // 面诊模式：需要根据 photoPath 的格式来解析照片顺序
                    // 如果 photoPath 包含 |，说明是面诊格式（front:path|left:path|right:path）
                    val facePhotoPaths = if (photoPath.contains("|") && photoPath.contains("front:")) {
                        // 面诊格式：解析 front:path|left:path|right:path，提取实际路径
                        photoPath.split("|").mapNotNull { part ->
                            when {
                                part.startsWith("front:") -> part.substringAfter("front:").takeIf { it.isNotBlank() }
                                part.startsWith("left:") -> part.substringAfter("left:").takeIf { it.isNotBlank() }
                                part.startsWith("right:") -> part.substringAfter("right:").takeIf { it.isNotBlank() }
                                else -> null
                            }
                        }.filter { it.isNotBlank() }
                    } else if (photoPath.contains("|")) {
                        // 兼容旧格式（不带类型标识）：按 | 分隔
                        photoPath.split("|").filter { it.isNotBlank() }
                    } else {
                        // 兼容旧格式：使用逗号分隔，取前3张
                        allPhotoPaths.take(3)
                    }

                    if (facePhotoPaths.isEmpty()) {
                        val errorMsg = when (currentLanguage) {
                            LocaleHelper.Language.ENGLISH -> "Face diagnosis requires at least 1 photo (front)"
                            else -> "面诊需要至少1张照片（正面）"
                        }
                        viewModel.setError(errorMsg)
                    } else {
                        // 使用面诊的上传方法
                        viewModel.uploadAndSubmitFaceDiagnosis(
                            photoPaths = facePhotoPaths,
                            onSuccess = { result ->
                                // 上传成功，result 包含 faceId 和 subject（问题列表）
                                val faceId = result.faceId
                                val subjects = result.subject

                                if (!faceId.isNullOrEmpty()) {
                                    // 如果有问题列表，跳转到问题列表页面
                                    if (!subjects.isNullOrEmpty()) {
                                        // 将问题列表序列化为 JSON 字符串，通过路由传递
                                        val gson = Gson()
                                        val subjectsJson = gson.toJson(subjects)
                                        // 使用 onNavigateToResult 传递 faceId 和 subjectsJson（用特殊分隔符分隔）
                                        onNavigateToResult("$faceId|$subjectsJson")
                                    } else {
                                        // 如果没有问题列表，直接跳转到结果页面
                                        onConfirm(faceId)
                                    }
                                } else {
                                    val errorMsg = when (currentLanguage) {
                                        LocaleHelper.Language.ENGLISH -> "Failed to get face diagnosis number"
                                        else -> "未获取到面诊单号"
                                    }
                                    viewModel.setError(errorMsg)
                                    errorMessage = errorMsg
                                    showErrorDialog = true
                                }
                            },
                            onError = { error ->
                                errorMessage = error
                                showErrorDialog = true
                            },
                            orderedPhotoPath = if (photoPath.contains("|") && photoPath.contains("front:")) photoPath else null // 传递原始格式（带类型标识）以便 ViewModel 知道照片类型和顺序
                        )
                    }
                }
            }
            else -> {
                // 穴位识别模式：检查 acupointId 是否存在
                if (acupointId != null) {
                    // 上传所有图片（支持多张和单张）
                    viewModel.uploadAndSubmitAcupoint(
                        photoPaths = allPhotoPaths, // 传递所有图片路径
                        acupointId = acupointId, // 使用部位列表的 id（字符串）
                        onSuccess = { appointNo ->
                            // 上传成功，跳转到结果界面
                            onConfirm(appointNo) // 传递 appointNo
                        },
                        onError = { error ->
                            viewModel.clearError()
                            errorMessage = error
                            showErrorDialog = true
                        },
                        onStatusPolling = { status, appointNo ->
                            // 状态轮询中，UI 会通过 uploadStage 显示遮罩
                        }
                    )
                }
            }
        }
    }

    // 根据语言选择显示对应的UI
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            PhotoViewScreenEnglish(
                customFontFamily = customFontFamily,
                allPhotoPaths = allPhotoPaths,
                currentIndex = currentIndex,
                showFullScreen = showFullScreen,
                fullScreenIndex = fullScreenIndex,
                isUploading = isUploading,
                uploadStage = uploadStage,
                showErrorDialog = showErrorDialog,
                errorMessage = errorMessage,
                imageLoader = imageLoader,
                context = context,
                isTongueDiagnosis = isTongueDiagnosis,
                isFaceDiagnosis = isFaceDiagnosis,
                isAcupointRecognition = isAcupointRecognition,
                allPhotoPathsNotEmpty = allPhotoPathsNotEmpty,
                canConfirm = canConfirm,
                onPreviousPhoto = onPreviousPhoto,
                onNextPhoto = onNextPhoto,
                onPhotoTap = onPhotoTap,
                onConfirmClick = onConfirmClick,
                onRetakeClick = onRetake,
                onFullScreenPrevious = onFullScreenPrevious,
                onFullScreenNext = onFullScreenNext,
                onCloseFullScreen = onCloseFullScreen,
                onErrorDialogDismiss = onErrorDialogDismiss
            )
        }
        else -> {
            PhotoViewScreenChinese(
                customFontFamily = customFontFamily,
                allPhotoPaths = allPhotoPaths,
                currentIndex = currentIndex,
                showFullScreen = showFullScreen,
                fullScreenIndex = fullScreenIndex,
                isUploading = isUploading,
                uploadStage = uploadStage,
                showErrorDialog = showErrorDialog,
                errorMessage = errorMessage,
                imageLoader = imageLoader,
                context = context,
                isTongueDiagnosis = isTongueDiagnosis,
                isFaceDiagnosis = isFaceDiagnosis,
                isAcupointRecognition = isAcupointRecognition,
                allPhotoPathsNotEmpty = allPhotoPathsNotEmpty,
                canConfirm = canConfirm,
                onPreviousPhoto = onPreviousPhoto,
                onNextPhoto = onNextPhoto,
                onPhotoTap = onPhotoTap,
                onConfirmClick = onConfirmClick,
                onRetakeClick = onRetake,
                onFullScreenPrevious = onFullScreenPrevious,
                onFullScreenNext = onFullScreenNext,
                onCloseFullScreen = onCloseFullScreen,
                onErrorDialogDismiss = onErrorDialogDismiss
            )
        }
    }
}
