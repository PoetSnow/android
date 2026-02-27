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
 * 面诊页面英文UI
 */
@Composable
fun FaceDiagnosisScreenEnglish(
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
        
        // 左侧：摄像头预览区域（604*540），位置 top: 60px; left: 0px
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = 60.dp)
                .width(604.dp)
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
                        .width(604.dp)
                        .height(540.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.setting_bg),
                        contentDescription = "Camera loading",
                        modifier = Modifier
                            .width(604.dp)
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
                                    text = "Loading camera...",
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
                    
                    // 遮罩图片：根据拍照阶段显示不同的遮罩（英文版本）
                    val maskResId = when (photoStage) {
                        0 -> R.drawable.face_front_en  // 正面
                        1 -> R.drawable.face_left_en   // 左侧
                        2 -> R.drawable.face_right_en // 右侧
                        else -> R.drawable.face_front_en
                    }
                    val maskPainter = painterResource(id = maskResId)
                    Image(
                        painter = maskPainter,
                        contentDescription = when (photoStage) {
                            0 -> "Front mask"
                            1 -> "Left mask"
                            2 -> "Right mask"
                            else -> "Mask"
                        },
                        modifier = Modifier
                            .width(604.dp)
                            .height(540.dp),
                        contentScale = ContentScale.None
                    )
                }
            }
        }
        
        // 标题文字：根据拍照阶段显示不同的标题
        val titleText = when (photoStage) {
            0 -> "Please look directly at the camera"
            1 -> "Please shoot the left side of the face"
            2 -> "Please shoot the right side of the face"
            else -> "Please look directly at the camera"
        }
        val titleLeft = when (photoStage) {
            0 -> 624.dp
            1 -> 624.dp
            2 -> 624.dp
            else -> 624.dp
        }
        Text(
            text = titleText,
            style = TextStyle(
                fontFamily = customFontFamily,
                color = Color(0xFF4D2D1B),
                fontWeight = FontWeight(500),
                fontSize = 22.sp,
                fontStyle = FontStyle.Normal,
                textDecoration = TextDecoration.None,
                textAlign = TextAlign.Left
            ),
            modifier = Modifier
                .offset(x = titleLeft, y = 80.dp)
                .width(350.dp)
                .height(60.dp)
        )
        
        // 说明文字：根据拍照阶段显示不同的说明
        val instructionText = when (photoStage) {
            0 -> "Take a front-facing photo in natural light, bare face, glasses off, face unobstructed."
            1 -> "Please align with the camera and shift right by no more than 45 degrees."
            2 -> "Please align with the camera and shift left by no more than 45 degrees."
            else -> "Take a front-facing photo in natural light, bare face, glasses off, face unobstructed."
        }
        val instructionLeft = when (photoStage) {
            0 -> 624.dp
            1 -> 624.dp
            2 -> 624.dp
            else -> 624.dp
        }
        Text(
            text = instructionText,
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
                .offset(x = instructionLeft, y = 150.dp)
                .width(350.dp)
                .height(60.dp)
        )
        
        // 最右边一列：功能按钮（始终显示）
        val guidePainter = painterResource(id = R.drawable.setting_homebg)
        Box(
            modifier = Modifier
                .offset(x = 884.dp, y = 480.dp)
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
                contentDescription = "Photo Guide",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )
        }
        
        // take_help 图片：top: 124px; left: 934px;
        val takeHelpPainter = painterResource(id = R.drawable.take_help)
        Image(
            painter = takeHelpPainter,
            contentDescription = "Photo Help",
            modifier = Modifier
                .offset(x = 914.dp, y = 510.dp)
                .width(takeHelpPainter.intrinsicSize.width.dp)
                .height(takeHelpPainter.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )
        
        // 拍摄按钮：使用 take_photo_en.png，不需要文字
        val capturePainter = painterResource(id = R.drawable.take_photo_en_2)
        
        Box(
            modifier = Modifier
                .offset(x = 712.dp, y = 510.dp)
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
                contentDescription = "Capture",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )
        }
         Text(
            text = "shoot",
            style = TextStyle(
                fontFamily = customFontFamily,
                color = Color(0xFF4D2D1B),
                fontWeight = FontWeight(400),
                fontSize = 26.sp,
                fontStyle = FontStyle.Normal,
                textDecoration = TextDecoration.None,
                textAlign = TextAlign.Left
            ),
            modifier = Modifier
                .offset(x = 762.dp, y = 523.dp)
                .width(65.dp)
                .height(35.dp)
        )
        
        
        // 跳过按钮：只在第2、3阶段显示（左侧和右侧）
        if (photoStage == 1 || photoStage == 2) {
            // 跳过提示文字：width: 310px; height: 40px; top: 500px; left: 680px
            Text(
                text = "If you are unwilling to capture the pathological symptoms on the lateral side of the face",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .offset(x = 624.dp, y = 390.dp)
                    .width(330.dp)
                    .height(40.dp)
            )
            
            // 跳过按钮：width: 44px; height: 30px; top: 550px; left: 813px
            Text(
                text = "Skip",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFFDC8A00),
                    fontWeight = FontWeight(400),
                    fontSize = 22.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Left
                ),
                modifier = Modifier
                    .offset(x = 782.dp, y = 440.dp)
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
                    0 -> "Front photo captured successfully!\nPlease prepare to capture the left photo"
                    1 -> "Left photo captured successfully!\nPlease prepare to capture the right photo"
                    else -> "Photo captured successfully!"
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
