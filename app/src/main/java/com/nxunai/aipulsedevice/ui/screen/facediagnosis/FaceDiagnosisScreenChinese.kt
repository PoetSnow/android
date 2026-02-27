package com.nxunai.aipulsedevice.ui.screen.facediagnosis

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionUiState
import com.nxunai.aipulsedevice.data.usb.DirectUvcCameraManager
import com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel
import com.nxunai.aipulsedevice.ui.screen.UVCCameraPreview

/**
 * 面诊页面中文UI
 */
@Composable
fun FaceDiagnosisScreenChinese(
    customFontFamily: FontFamily,
    cameraManager: DirectUvcCameraManager?,
    cameraState: CameraManagerViewModel.CameraState,
    uiState: AcupointRecognitionUiState,
    hasCameraError: Boolean,
    showCamera: Boolean,
    showLoading: Boolean,
    photoStage: Int,
    canCapture: Boolean,
    showPhotoTip: Boolean,
    surfaceRef: android.view.Surface?,
    onSurfaceCreated: (android.view.Surface) -> Unit,
    onShootExampleClick: (Int) -> Unit,
    onCaptureClick: () -> Unit,
    onSkipClick: () -> Unit,
    onBackHomeClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )
        
        // 左侧：摄像头预览区域（704*540），位置 top: 60px; left: 0px
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = 60.dp)
                .width(704.dp)
                .height(540.dp)
        ) {
            // 首先显示占位图
            AnimatedVisibility(
                visible = !showCamera,
                enter = fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300)),
                label = "placeholder"
            ) {
                Box(
                    modifier = Modifier
                        .width(704.dp)
                        .height(540.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.setting_bg),
                        contentDescription = "摄像头加载中",
                        modifier = Modifier
                            .width(704.dp)
                            .height(540.dp),
                        contentScale = ContentScale.None
                    )
                    
                    // 如果正在加载，在占位图片上显示加载动画
                    AnimatedVisibility(
                        visible = showLoading,
                        enter = fadeIn(animationSpec = tween(300)),
                        exit = fadeOut(animationSpec = tween(300)),
                        label = "loading_indicator"
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(48.dp),
                                    color = Color(0xFF4D2D1B),
                                    strokeWidth = 4.dp
                                )
                                Text(
                                    text = "正在加载摄像头...",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
            
            // 只有在摄像头已连接时才渲染预览组件
            AnimatedVisibility(
                visible = showCamera,
                enter = fadeIn(animationSpec = tween(500)),
                exit = fadeOut(animationSpec = tween(300)),
                label = "camera_preview"
            ) {
                // USB 摄像头预览
                Box(modifier = Modifier.fillMaxSize()) {
                    UVCCameraPreview(
                        cameraManager = cameraManager,
                        onSurfaceCreated = onSurfaceCreated
                    )
                    
                    // 遮罩图片：根据拍照阶段显示不同的遮罩
                    val maskResId = when (photoStage) {
                        0 -> R.drawable.face_front  // 正面
                        1 -> R.drawable.face_left   // 左侧
                        2 -> R.drawable.face_right  // 右侧
                        else -> R.drawable.face_front
                    }
                    val maskPainter = painterResource(id = maskResId)
                    Image(
                        painter = maskPainter,
                        contentDescription = when (photoStage) {
                            0 -> "正面遮罩"
                            1 -> "左侧遮罩"
                            2 -> "右侧遮罩"
                            else -> "遮罩"
                        },
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    
                    // 标题：根据阶段显示不同的标题
                    val titleText = when (photoStage) {
                        0 -> "拍摄正面照片"
                        1 -> "拍摄左侧照片"
                        2 -> "拍摄右侧照片"
                        else -> "拍摄面部照片"
                    }
                    // top: 70px (相对于整个屏幕) - 60px (预览区域已偏移) = 10px; left: 10px
                    Text(
                        text = titleText,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFFFFFFFF),
                            fontWeight = FontWeight(500),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Left
                        ),
                        modifier = Modifier
                            .offset(x = 10.dp, y = 10.dp)
                            .width(132.dp)
                            .height(30.dp)
                    )
                    
                    // 说明文字：根据阶段显示不同的说明
                    val instructionText = when (photoStage) {
                        0 -> "请在自然光线下，面部正对摄像头，保持面部清晰可见，确保五官完整"
                        1 -> "请将头部转向左侧，保持面部清晰可见，确保侧脸完整"
                        2 -> "请将头部转向右侧，保持面部清晰可见，确保侧脸完整"
                        else -> "请在自然光线下，面部正对摄像头，保持面部清晰可见，确保五官完整"
                    }
                    // top: 110px (相对于整个屏幕) - 60px (预览区域已偏移) = 50px; left: 10px
                    Text(
                        text = instructionText,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFFFFFFFF),
                            fontWeight = FontWeight(400),
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Left
                        ),
                        modifier = Modifier
                            .offset(x = 10.dp, y = 50.dp)
                            .width(160.dp)
                            .height(80.dp),
                        maxLines = 5 // 允许最多5行，自动换行
                    )
                }
            }
        }
        
        // 最右边一列：功能按钮（始终显示）
        val guidePainter = painterResource(id = R.drawable.setting_homebg)
        Box(
            modifier = Modifier
                .offset(x = 904.dp, y = 90.dp)
                .width(guidePainter.intrinsicSize.width.dp)
                .height(guidePainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        // 点击拍摄指南，跳转到拍摄示例页面，传递 exampleType=3
                        onShootExampleClick(3)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = guidePainter,
                contentDescription = "拍照指南",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )
        }
        
        // take_help 图片：top: 124px; left: 934px;
        val takeHelpPainter = painterResource(id = R.drawable.take_help)
        Image(
            painter = takeHelpPainter,
            contentDescription = "拍照帮助",
            modifier = Modifier
                .offset(x = 934.dp, y = 124.dp)
                .width(takeHelpPainter.intrinsicSize.width.dp)
                .height(takeHelpPainter.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )
        
        // 拍摄按钮：top: 240px; left: 924px; 背景图使用take_acupoint
        val capturePainter = painterResource(id = R.drawable.take_acupoint)
        
        Box(
            modifier = Modifier
                .offset(x = 924.dp, y = 240.dp)
                .width(capturePainter.intrinsicSize.width.dp)
                .height(capturePainter.intrinsicSize.height.dp)
                .pointerInput(canCapture) {
                    if (canCapture) {
                        detectTapGestures {
                            onCaptureClick()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = capturePainter,
                contentDescription = "拍摄",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )
            // 拍摄两个字上下排版
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "拍",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (canCapture && !uiState.isCapturing) Color(0xFF4D2D1B) else Color(0xFF999999),
                        fontWeight = FontWeight(400),
                        fontSize = 26.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = "摄",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (canCapture && !uiState.isCapturing) Color(0xFF4D2D1B) else Color(0xFF999999),
                        fontWeight = FontWeight(400),
                        fontSize = 26.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
        
        // 跳过按钮：只在第2、3阶段显示（左侧和右侧）
        if (photoStage == 1 || photoStage == 2) {
            // 跳过文字：width: 140px; height: 20px; top: 510px; left: 720px
            Text(
                text = "如果不想拍摄侧脸病症",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Left
                ),
                modifier = Modifier
                    .offset(x = 720.dp, y = 510.dp)
                    .width(140.dp)
                    .height(20.dp)
            )
            
            // 跳过按钮：width: 44px; height: 30px; top: 540px; left: 768px
            Text(
                text = "跳过",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFFDC8A00),
                    fontWeight = FontWeight(500),
                    fontSize = 22.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Left
                ),
                modifier = Modifier
                    .offset(x = 768.dp, y = 540.dp)
                    .width(44.dp)
                    .height(30.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            onSkipClick()
                        }
                    }
            )
        }
        
        // 摄像头未连接弹窗（不可关闭，只能点击确定返回首页）
        if (hasCameraError) {
            CommonDialog(
                showDialog = true,
                message = stringResource(R.string.camera_not_connected_message),
                buttons = listOf(
                    DialogButton(stringResource(R.string.confirm)) {
                        onBackHomeClick()
                    }
                ),
                dismissible = false,
                cancelable = false
            )
        }
        
        // 照片拍摄完成后的渐隐提示（在整个屏幕居中显示）
        AnimatedVisibility(
            visible = showPhotoTip,
            enter = fadeIn(animationSpec = tween(300)) + slideInVertically(
                initialOffsetY = { -20 },
                animationSpec = tween(300)
            ),
            exit = fadeOut(animationSpec = tween(500)) + slideOutVertically(
                targetOffsetY = { -20 },
                animationSpec = tween(500)
            ),
            modifier = Modifier
                .fillMaxSize()
                .wrapContentSize(Alignment.Center) // 在整个屏幕居中
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                val tipText = when (photoStage) {
                    0 -> "正面照片拍摄成功！\n请准备拍摄左侧照片"
                    1 -> "左侧照片拍摄成功！\n请准备拍摄右侧照片"
                    else -> "照片拍摄成功！"
                }
                Text(
                    text = tipText,
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color.White,
                        fontWeight = FontWeight(400),
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 2
                )
            }
        }
    }
}
