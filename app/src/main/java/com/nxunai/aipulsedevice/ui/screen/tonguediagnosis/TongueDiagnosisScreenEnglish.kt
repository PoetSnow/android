package com.nxunai.aipulsedevice.ui.screen.tonguediagnosis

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
 * 舌诊页面英文UI
 */
@Composable
fun TongueDiagnosisScreenEnglish(
    customFontFamily: FontFamily,
    cameraManager: DirectUvcCameraManager?,
    cameraState: CameraManagerViewModel.CameraState,
    uiState: AcupointRecognitionUiState,
    hasCameraError: Boolean,
    showCamera: Boolean,
    showLoading: Boolean,
    isSecondPhoto: Boolean,
    canCapture: Boolean,
    showFirstPhotoTip: Boolean,
    surfaceRef: android.view.Surface?,
    onSurfaceCreated: (android.view.Surface) -> Unit,
    onShootExampleClick: (Int) -> Unit,
    onCaptureClick: () -> Unit,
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
                    
                    // 遮罩图片：根据拍照阶段显示不同的遮罩（英文版本，604*540）
                    val maskResId = if (isSecondPhoto) R.drawable.tongue_bottom_en else R.drawable.tongue_up_en
                    val maskPainter = painterResource(id = maskResId)
                    Image(
                        painter = maskPainter,
                        contentDescription = if (isSecondPhoto) "Tongue bottom mask" else "Tongue surface mask",
                        modifier = Modifier
                            .width(604.dp)
                            .height(540.dp),
                        contentScale = ContentScale.None
                    )
                }
            }
        }
        
        // 静态提示文字：标题和说明（在预览区域外）
        // 标题：根据拍照阶段显示不同的标题
        Text(
            text = if (isSecondPhoto) "Tongue bottom photo" else "Capture a photograph of the lingual surface",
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
                .offset(x = 624.dp, y = 80.dp)
                .width(350.dp)
                .height(60.dp)
        )
        
        // 说明文字：根据拍照阶段显示不同的说明（铺满右边剩余宽度，自动换行）
        Text(
            text = if (isSecondPhoto) 
                "Lift the tongue tip upward against the inner side of the teeth to fully expose the tongue bottom, take the photo from below upward, ensuring clear capture of the tongue bottom meridians"
            else 
                "In natural light, relax the tongue and maintain it within the framing (with close adherence), keep the lingual surface flat, allow the tongue tip to incline slightly downward, and open the mouth without excessive force.",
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
                .offset(x = 624.dp, y = 150.dp)
                .width(350.dp)
        )
        
        // 拍照指南按钮（始终显示）
        val guidePainter = painterResource(id = R.drawable.setting_homebg)
        Box(
            modifier = Modifier
                .offset(x = 864.dp, y = 480.dp)
                .width(guidePainter.intrinsicSize.width.dp)
                .height(guidePainter.intrinsicSize.height.dp)
                .pointerInput(isSecondPhoto) {
                    detectTapGestures {
                        // 点击拍摄指南，根据当前拍照阶段跳转到对应的拍摄示例页面
                        // isSecondPhoto = false 时，是第一张图片（舌面），传递 exampleType=1
                        // isSecondPhoto = true 时，是第二张图片（舌底），传递 exampleType=2
                        val exampleType = if (isSecondPhoto) 2 else 1
                        onShootExampleClick(exampleType)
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
                .offset(x = 894.dp, y = 510.dp)
                .width(takeHelpPainter.intrinsicSize.width.dp)
                .height(takeHelpPainter.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )
        
        // 拍摄按钮：使用 take_photo_en_2.png，不旋转
        val capturePainter = painterResource(id = R.drawable.take_photo_en_2)
        
        Box(
            modifier = Modifier
                .offset(x = 694.dp, y = 510.dp)
                .width(160.dp)
                .height(60.dp)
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
                contentScale = ContentScale.FillBounds
            )
        }
        
        // 拍摄按钮文字：shoot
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
                .offset(x = 742.dp, y = 523.dp)
                .width(65.dp)
                .height(35.dp)
        )
        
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
        
        // 第一张照片拍摄完成后的渐隐提示（在整个屏幕居中显示）
        AnimatedVisibility(
            visible = showFirstPhotoTip,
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
                Text(
                    text = "First photo captured successfully!\nPlease prepare to capture the second photo (tongue bottom photo)",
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
