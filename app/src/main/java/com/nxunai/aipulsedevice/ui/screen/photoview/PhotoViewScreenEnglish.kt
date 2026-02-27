package com.nxunai.aipulsedevice.ui.screen.photoview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.size.Size
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.CachePolicy
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton

/**
 * 照片展示页面英文UI
 */
@Composable
fun PhotoViewScreenEnglish(
    customFontFamily: FontFamily,
    allPhotoPaths: List<String>,
    currentIndex: Int,
    showFullScreen: Boolean,
    fullScreenIndex: Int,
    isUploading: Boolean,
    uploadStage: String,
    showErrorDialog: Boolean,
    errorMessage: String,
    imageLoader: ImageLoader,
    context: android.content.Context,
    isTongueDiagnosis: Boolean,
    isFaceDiagnosis: Boolean,
    isAcupointRecognition: Boolean,
    allPhotoPathsNotEmpty: Boolean,
    canConfirm: Boolean,
    onPreviousPhoto: () -> Unit,
    onNextPhoto: () -> Unit,
    onPhotoTap: () -> Unit,
    onConfirmClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onFullScreenPrevious: () -> Unit,
    onFullScreenNext: () -> Unit,
    onCloseFullScreen: () -> Unit,
    onErrorDialogDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：参考首页背景图设置
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 内容区域（确保在最上层）
        Box(modifier = Modifier.fillMaxSize()) {
            // 左边：图片显示区域（760x490，top: 90px, left: 29px）
            Box(
                modifier = Modifier
                    .offset(x = 29.dp, y = 90.dp)
                    .width(760.dp)
                    .height(490.dp)
            ) {
                if (allPhotoPaths.isEmpty()) {
                    // 没有图片时显示占位图
                    Image(
                        painter = painterResource(id = R.drawable.setting_bg),
                        contentDescription = "No Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.None
                    )
                } else {
                    // 固定位置显示图片，根据 currentIndex 切换内容
                    Box(modifier = Modifier.fillMaxSize()) {
                        // 获取当前要显示的图片路径
                        val currentPhotoPath = allPhotoPaths.getOrNull(currentIndex) ?: ""

                        // 固定位置显示当前图片（无动画，直接切换）
                        if (currentPhotoPath.isEmpty()) {
                            // 兜底图
                            Image(
                                painter = painterResource(id = R.drawable.setting_bg),
                                contentDescription = "Image Load Failed",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            SubcomposeAsyncImage(
                                model = remember(currentPhotoPath) {
                                    ImageRequest.Builder(context)
                                        .data(currentPhotoPath)
                                        .size(Size.ORIGINAL)
                                        .crossfade(200)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = "Captured Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                                loading = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black)
                                    )
                                },
                                error = {
                                    Image(
                                        painter = painterResource(id = R.drawable.setting_bg),
                                        contentDescription = "Image Load Failed",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                },
                                success = {
                                    AsyncImage(
                                        model = remember(currentPhotoPath) {
                                            ImageRequest.Builder(context)
                                                .data(currentPhotoPath)
                                                .size(Size.ORIGINAL)
                                                .memoryCachePolicy(CachePolicy.ENABLED)
                                                .diskCachePolicy(CachePolicy.ENABLED)
                                                .build()
                                        },
                                        imageLoader = imageLoader,
                                        contentDescription = "Captured Photo",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(Unit) {
                                                detectTapGestures {
                                                    onPhotoTap()
                                                }
                                            },
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            )
                        }

                        // 如果有多张图片，显示切换指示器
                        if (allPhotoPaths.size > 1) {
                            // 左侧切换按钮
                            IconButton(
                                onClick = onPreviousPhoto,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .offset(x = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Previous",
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                            }

                            // 右侧切换按钮
                            IconButton(
                                onClick = onNextPhoto,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .offset(x = (-8).dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Next",
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                            }

                            // ===== 底部指示器 =====
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = (-16).dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                allPhotoPaths.forEachIndexed { index, _ ->
                                    Canvas(
                                        modifier = Modifier.size(8.dp)
                                    ) {
                                        drawCircle(
                                            color = if (index == currentIndex)
                                                Color.White
                                            else
                                                Color.White.copy(alpha = 0.5f),
                                            radius = size.minDimension / 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 右边：按钮区域
            val confirmPainter = painterResource(id = R.drawable.pulse_select)
            Box(
                modifier = Modifier
                    .offset(x = 844.dp, y = 250.dp)
                    .width(150.dp)
                    .height(50.dp)
                    .pointerInput(canConfirm) {
                        if (canConfirm) {
                            detectTapGestures {
                                onConfirmClick()
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = confirmPainter,
                    contentDescription = "Confirm",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.None // 原图显示
                )
                Text(
                    text = "Confirm",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (canConfirm) Color(0xFF4D2D1B) else Color(0xFF999999),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }

            // 重拍按钮
            val retakePainter = painterResource(id = R.drawable.pulse_select)
            Box(
                modifier = Modifier
                    .offset(x = 844.dp, y = 330.dp)
                    .width(150.dp)
                    .height(50.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            onRetakeClick()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = retakePainter,
                    contentDescription = "Retake",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.None // 原图显示
                )
                Text(
                    text = "Retake",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // ========== 【Upload/Analysis Full Screen Overlay】 ==========
        // Prevents duplicate clicks and accidental clicks, shows loading spinner
        if (isUploading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)) // Semi-transparent black overlay
                    .pointerInput(Unit) {
                        // Block all click events
                    },
                contentAlignment = Alignment.Center
            ) {
                // ========== 【Spinner + Text Prompt】 ==========
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)  // Spacing between spinner and text
                ) {
                    // ========== 【Spinner Component - CircularProgressIndicator】 ==========
                    // Material3 circular progress indicator, auto-rotating
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),      // Size: 48dp × 48dp
                        color = Color.White,                  // Color: White (more visible on black overlay)
                        strokeWidth = 4.dp                   // Stroke width: 4dp
                    )
                    // ========== 【Text Prompt - Different content based on stage】 ==========
                    Text(
                        text = when (uploadStage) {
                            "uploading" -> "Upload Photo"     // 【Stage 1: Uploading】 Show "Upload Photo"
                            "analyzing" -> "Analyzing..."     // 【Stage 2: API Analysis】 Show "Analyzing..."
                            else -> "Processing..."
                        },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color.White,              // Text color: White
                            fontWeight = FontWeight(400),     // Font weight: Normal
                            fontSize = 16.sp,                 // Font size: 16sp
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center      // Text centered
                        )
                    )
                }
            }
        }
    }

    // 错误弹窗（用于舌诊、面诊和穴位识别模式）
    if (isTongueDiagnosis || isFaceDiagnosis || isAcupointRecognition) {
        CommonDialog(
            showDialog = showErrorDialog,
            message = errorMessage.ifEmpty { "Recognition failed, please retake" },
            buttons = listOf(
                DialogButton(
                    text = "OK",
                    onClick = onErrorDialogDismiss
                )
            ),
            onDismiss = onErrorDialogDismiss
        )
    }

    // 全屏显示图片对话框
    if (showFullScreen && allPhotoPaths.isNotEmpty()) {
        Dialog(
            onDismissRequest = onCloseFullScreen,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // 全屏图片显示区域
                val fullScreenPhotoPath = allPhotoPaths.getOrNull(fullScreenIndex) ?: ""

                if (fullScreenPhotoPath.isNotEmpty()) {
                    SubcomposeAsyncImage(
                        model = remember(fullScreenPhotoPath) {
                            ImageRequest.Builder(context)
                                .data(fullScreenPhotoPath)
                                .size(Size.ORIGINAL)
                                .crossfade(200)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = "Full Screen Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black)
                            )
                        },
                        error = {
                            Image(
                                painter = painterResource(id = R.drawable.setting_bg),
                                contentDescription = "Image Load Failed",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        },
                        success = {
                            AsyncImage(
                                model = remember(fullScreenPhotoPath) {
                                    ImageRequest.Builder(context)
                                        .data(fullScreenPhotoPath)
                                        .size(Size.ORIGINAL)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = "Full Screen Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                    )
                }

                // 关闭按钮（右上角）
                IconButton(
                    onClick = onCloseFullScreen,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // 如果有多张图片，显示左右切换按钮和指示器
                if (allPhotoPaths.size > 1) {
                    // 左侧切换按钮
                    IconButton(
                        onClick = onFullScreenPrevious,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    // 右侧切换按钮
                    IconButton(
                        onClick = onFullScreenNext,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    // 底部指示器
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allPhotoPaths.forEachIndexed { index, _ ->
                            Canvas(
                                modifier = Modifier.size(8.dp)
                            ) {
                                drawCircle(
                                    color = if (index == fullScreenIndex)
                                        Color.White
                                    else
                                        Color.White.copy(alpha = 0.5f),
                                    radius = size.minDimension / 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
