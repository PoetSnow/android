package com.nxunai.aipulsedevice.ui.screen.acupointrecognition

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.toSize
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
import coil.ImageLoader
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Scale
import coil.size.Size
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.data.model.AcupointBodyItem
import com.nxunai.aipulsedevice.data.usb.DirectUvcCameraManager
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.screen.UVCCameraPreview
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionUiState
import com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 穴位识别页面中文UI
 */
@Composable
fun AcupointRecognitionScreenChinese(
    customFontFamily: FontFamily,
    context: android.content.Context,
    cameraManager: DirectUvcCameraManager?,
    cameraState: CameraManagerViewModel.CameraState,
    uiState: AcupointRecognitionUiState,
    hasCameraError: Boolean,
    showCamera: Boolean,
    showLoading: Boolean,
    selectedBodyItem: AcupointBodyItem?,
    canCapture: Boolean,
    surfaceRef: android.view.Surface?,
    onSurfaceCreated: (android.view.Surface) -> Unit,
    onShootExampleClick: (Int) -> Unit,
    onCaptureClick: () -> Unit,
    onBackHomeClick: () -> Unit,
    viewModel: AcupointRecognitionViewModel,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    activity: com.nxunai.aipulsedevice.MainActivity?
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图（按照首页那样）
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 页面始终渲染，不显示加载状态
        // 左侧：摄像头预览区域（704*540），位置 top: 60px; left: 0px
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = 60.dp)
                .width(704.dp)
                .height(540.dp)
        ) {
            // 首先显示占位图（与预览区域一样大小 704x540）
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
                        contentScale = ContentScale.None // 原图大小显示
                    )

                    // 如果正在加载，在占位图片上显示加载动画
                    // 注意：如果部位列表也在加载，则不显示摄像头加载文字，避免重复显示
                    AnimatedVisibility(
                        visible = showLoading && !uiState.isLoadingBodyList,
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

            // 只有在摄像头已连接时才渲染预览组件，避免在摄像头拔出后还创建 Surface
            // 添加平滑的淡入动画
            AnimatedVisibility(
                visible = showCamera,
                enter = fadeIn(animationSpec = tween(500)), // 500ms 淡入动画
                exit = fadeOut(animationSpec = tween(300)),
                label = "camera_preview"
            ) {
                // USB 摄像头预览
                Box(modifier = Modifier.fillMaxSize()) {
                    UVCCameraPreview(
                        cameraManager = cameraManager,
                        onSurfaceCreated = { surface: android.view.Surface ->
                            onSurfaceCreated(surface)
                        }
                    )

                    // 遮罩层（如果选中了部位且有遮罩图片URL）
                    // 参考 Web 版本的坐标缩放逻辑
                    selectedBodyItem?.imgUrl?.let { imgUrl ->
                        // 容器尺寸（固定值）
                        val containerWidth = 704.dp
                        val containerHeight = 540.dp

                        // 图片原始尺寸（已知：1920x1080）
                        var imageNaturalWidth by remember { mutableStateOf(1920) }
                        var imageNaturalHeight by remember { mutableStateOf(1080) }
                        var containerSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }

                        // 使用 ImageLoader 预加载图片以获取真实尺寸
                        val imageLoader = remember { ImageLoader(context) }
                        LaunchedEffect(imgUrl) {
                            try {
                                val request = ImageRequest.Builder(context)
                                    .data(imgUrl)
                                    .size(Size.ORIGINAL)
                                    .build()
                                val result = imageLoader.execute(request)
                                if (result is SuccessResult) {
                                    val drawable = result.drawable
                                    imageNaturalWidth = drawable.intrinsicWidth
                                    imageNaturalHeight = drawable.intrinsicHeight
                                }
                            } catch (e: Exception) {
                                // 获取图片尺寸失败，使用默认值
                            }
                        }

                        // 计算图片实际渲染尺寸
                        // 图片实际渲染的宽度始终是容器宽度（width: 100%）
                        // 图片实际渲染的高度是根据宽度和原始比例计算的
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val containerWidthPx = with(density) { containerWidth.toPx() }
                        val containerHeightPx = with(density) { containerHeight.toPx() }

                        // 图片实际渲染宽度 = 容器宽度
                        val renderedWidth = containerWidthPx
                        // 图片实际渲染高度 = (容器宽度 / 图片原始宽度) * 图片原始高度
                        val renderedHeight = if (imageNaturalWidth > 0) {
                            (renderedWidth / imageNaturalWidth) * imageNaturalHeight
                        } else {
                            containerHeightPx
                        }

                        // 水平偏移（图片撑满容器宽度，所以没有水平偏移）
                        val offsetX = 0f

                        // 垂直偏移（如果容器高度 > 图片渲染高度，则居中显示）
                        val offsetY = if (containerHeightPx > renderedHeight) {
                            (containerHeightPx - renderedHeight) / 2f
                        } else {
                            0f
                        }

                        // 计算缩放比例
                        val scaleX = if (imageNaturalWidth > 0) {
                            renderedWidth / imageNaturalWidth
                        } else {
                            1f
                        }
                        val scaleY = if (imageNaturalHeight > 0) {
                            renderedHeight / imageNaturalHeight
                        } else {
                            1f
                        }
                        // scaleX 和 scaleY 应该相等（等比例缩放）

                        // 坐标转换函数（可用于后续坐标计算）
                        val getScaledPosition: (Float, String) -> Float = { value, axis ->
                            when (axis) {
                                "x" -> value * scaleX + offsetX
                                "y" -> value * scaleY + offsetY
                                else -> value
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(containerWidth)
                                .height(containerHeight)
                                .onGloballyPositioned { coordinates ->
                                    containerSize = coordinates.size.toSize()
                                },
                            contentAlignment = Alignment.Center // 垂直居中
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(
                                    model = ImageRequest.Builder(context)
                                        .data(imgUrl)
                                        .size(Size.ORIGINAL)
                                        .scale(Scale.FIT)
                                        .allowHardware(false)
                                        .build()
                                ),
                                contentDescription = "遮罩层",
                                modifier = Modifier
                                    .width(containerWidth), // 宽度撑满容器
                                contentScale = ContentScale.Fit, // 等比例缩放，保持宽高比
                                alpha = 0.3f // 半透明遮罩
                            )
                        }
                    }
                }
            }
        }

        // 显示选中部位的备注信息（remark）
        selectedBodyItem?.remark?.takeIf { it.isNotEmpty() }?.let { remark ->
            Text(
                text = remark, // Text 组件会自动处理 \n 换行符
                style = TextStyle(
                    fontFamily = customFontFamily, // 使用默认字体（用户要求所有字体都用默认字体）
                    color = Color(0xFFFFFFFF), // #FFFFFF
                    fontWeight = FontWeight(400),
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Left,
                    lineHeight = 20.sp // 设置行高，确保换行时行间距合适
                ),
                modifier = Modifier
                    .offset(x = 10.dp, y = 110.dp)
                    .width(700.dp) // 设置最大宽度，避免超出屏幕
            )
        }

        // 第二列：部位选择按钮（始终显示，使用接口数据，支持滚动）
        val bodyBgPainter = painterResource(id = R.drawable.body)
        val bodyButtonHeight = bodyBgPainter.intrinsicSize.height.dp
        val bodyButtonWidth = bodyBgPainter.intrinsicSize.width.dp

        // 使用接口返回的部位列表
        // 可滚动的部位按钮列表容器（添加 padding 留出安全空间）
        Box(
            modifier = Modifier
                .offset(x = 750.dp, y = 70.dp) // 部位整体位置 top 90dp
                .width(bodyButtonWidth)
                .height(600.dp) // 设置一个固定高度，允许滚动
                .padding(top = 10.dp, bottom = 50.dp) // 顶部 10dp，底部 50dp，留出安全空间
        ) {
            // 判断是否应该显示加载中：正在加载 或者 列表为空且还没加载过
            val shouldShowLoading = uiState.isLoadingBodyList || uiState.bodyList.isEmpty()

            if (shouldShowLoading) {
                // 加载中显示横向文字"加载中..."
                Box(
                    modifier = Modifier
                        .width(bodyButtonWidth)
                        .height(bodyButtonHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "加载中...",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF999999),
                            fontWeight = FontWeight(400),
                            fontSize = 18.sp
                        )
                    )
                }
            } else {
                // 使用 LazyColumn 实现滚动，按钮间距改为 20dp，增加底部 padding 确保最后一个按钮完全显示
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(20.dp), // 按钮间距改为20dp
                    contentPadding = PaddingValues(bottom = 100.dp), // 增加底部 padding，确保最后一个按钮完全显示
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(uiState.bodyList) { index, bodyItem ->
                        val isSelected = bodyItem.bodyId == uiState.selectedBodyId
                        Box(
                            modifier = Modifier
                                .width(bodyButtonWidth)
                                .height(bodyButtonHeight)
                                .pointerInput(bodyItem.bodyId) {
                                    detectTapGestures {
                                        viewModel.setSelectedBody(bodyItem.bodyId)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = bodyBgPainter,
                                contentDescription = bodyItem.bodyName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.None // 原图显示
                            )
                            Text(
                                text = bodyItem.bodyName,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = if (isSelected) Color(0xFF4D2D1B) else Color(0xFF999999),
                                    fontWeight = FontWeight(400),
                                    fontSize = 18.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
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
                        // 点击拍摄指南，跳转到拍摄示例页面，传递 exampleType=4
                        onShootExampleClick(4)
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
            // 拍摄两个字上下排版（拍照时也显示文字）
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
    }
}
