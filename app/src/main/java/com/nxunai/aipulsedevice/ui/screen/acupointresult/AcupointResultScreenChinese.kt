package com.nxunai.aipulsedevice.ui.screen.acupointresult

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import coil.compose.AsyncImage
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size as CoilSize
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointResultViewModel
import kotlin.math.sqrt

/**
 * 穴位结果界面（中文版）
 * 布局：左边图片，中间身体部位按钮，右边文字说明
 */
@Composable
fun AcupointResultScreenChinese(
    appointNo: String,
    onBackClick: () -> Unit,
    viewModel: AcupointResultViewModel,
    uiState: com.nxunai.aipulsedevice.ui.viewmodel.AcupointResultUiState,
    customFontFamily: FontFamily
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    
    // 图片显示区域的尺寸和位置（参考 WEB 版本的逻辑）
    var containerWidth by remember { mutableStateOf(0f) }
    var containerHeight by remember { mutableStateOf(0f) }
    var imageNaturalWidth by remember { mutableStateOf(0) }
    var imageNaturalHeight by remember { mutableStateOf(0) }
    var isImageLoaded by remember { mutableStateOf(false) }
    // 图片实际渲染尺寸（等比例缩放后）
    var renderedImageWidth by remember { mutableStateOf(0f) }
    var renderedImageHeight by remember { mutableStateOf(0f) }
    
    // 预先获取图片原始尺寸（使用 Size.ORIGINAL 确保获取真实尺寸）
    val picUrl = uiState.result?.picUrl
    LaunchedEffect(picUrl) {
        if (picUrl != null && imageNaturalWidth == 0) {
            try {
                val imageLoader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(picUrl)
                    .size(CoilSize.ORIGINAL) // 使用原始尺寸
                    .build()
                val result = imageLoader.execute(request)
                if (result is SuccessResult) {
                    val drawable = result.drawable
                    val width = drawable.intrinsicWidth
                    val height = drawable.intrinsicHeight
                    if (width > 0 && height > 0) {
                        imageNaturalWidth = width
                        imageNaturalHeight = height
                        // 图片尺寸获取后，设置 isImageLoaded 为 true
                        isImageLoaded = true
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AcupointResultScreen", "获取图片尺寸失败: ${e.message}", e)
            }
        }
    }

    // 辅助数据类：存储图片实际渲染尺寸和偏移量
    data class RenderedSizeAndOffset(
        val width: Float,
        val height: Float,
        val offsetX: Float,
        val offsetY: Float
    )
    
    // 等比例缩放：根据图片原始尺寸和容器尺寸计算实际渲染尺寸和偏移量
    // 使用 ContentScale.Fit 时，图片会等比例缩放到容器内，可能不会完全填充容器
    val renderedSizeAndOffset = remember(
        containerWidth, 
        containerHeight, 
        imageNaturalWidth, 
        imageNaturalHeight
    ) {
        if (containerWidth > 0f && containerHeight > 0f && 
            imageNaturalWidth > 0 && imageNaturalHeight > 0) {
            val containerAspectRatio = containerWidth / containerHeight
            val imageAspectRatio = imageNaturalWidth.toFloat() / imageNaturalHeight.toFloat()
            
            val renderedWidth: Float
            val renderedHeight: Float
            
            if (imageAspectRatio > containerAspectRatio) {
                // 图片更宽，以宽度为准（图片宽度 = 容器宽度）
                renderedWidth = containerWidth
                renderedHeight = (containerWidth / imageNaturalWidth.toFloat()) * imageNaturalHeight.toFloat()
            } else {
                // 图片更高或等比例，以高度为准（图片高度 = 容器高度）
                renderedHeight = containerHeight
                renderedWidth = (containerHeight / imageNaturalHeight.toFloat()) * imageNaturalWidth.toFloat()
            }
            
            // 计算图片在容器中的偏移量（居中显示）
            val offsetX = (containerWidth - renderedWidth) / 2f
            val offsetY = (containerHeight - renderedHeight) / 2f
            
            RenderedSizeAndOffset(renderedWidth, renderedHeight, offsetX, offsetY)
        } else {
            RenderedSizeAndOffset(0f, 0f, 0f, 0f)
        }
    }
    
    fun getScaledPosition(value: Float, axis: String): Float {
        if (imageNaturalWidth <= 0 || imageNaturalHeight <= 0 || 
            renderedSizeAndOffset.width <= 0f || renderedSizeAndOffset.height <= 0f) {
            return 0f
        }
        
        // 计算缩放比例（等比例缩放，scaleX 和 scaleY 应该相等）
        val scale = renderedSizeAndOffset.width / imageNaturalWidth
        
        // 计算缩放后的坐标，并加上图片在容器中的偏移量
        val scaledValue = value * scale
        return if (axis == "x") {
            scaledValue + renderedSizeAndOffset.offsetX
        } else {
            scaledValue + renderedSizeAndOffset.offsetY
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )
        
        // 整体布局：使用绝对定位
        // 图片：704*450，left 20dp，top 62dp
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = 62.dp)
                .width(704.dp)
                .height(450.dp)
        ) {
            // 图片容器（内部容器，用于坐标计算）
            // 图片固定高度 450dp
            Box(
                modifier = Modifier
                    .width(704.dp)
                    .height(450.dp)
                    .onGloballyPositioned { coordinates ->
                        containerWidth = coordinates.size.width.toFloat()
                        containerHeight = coordinates.size.height.toFloat()
                        // 容器尺寸获取后，如果图片尺寸也已获取，设置 isImageLoaded
                        if (imageNaturalWidth > 0 && imageNaturalHeight > 0 && containerWidth > 0f && containerHeight > 0f) {
                            isImageLoaded = true
                        }
                    }
            ) {
                if (uiState.isLoading) {
                    // 加载中（显示加载动画和提示文字）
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
                                text = "正在加载结果...",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp
                                )
                            )
                        }
                    }
                } else if (uiState.error != null) {
                    // 错误提示
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.error ?: "加载失败",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                } else {
                    val result = uiState.result
                    if (result?.picUrl != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // 图片（宽度100%，高度等比例缩放）
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(result.picUrl)
                                    .size(CoilSize.ORIGINAL) // 使用原始尺寸
                                    .build(),
                                contentDescription = "穴位识别结果图片",
                                modifier = Modifier
                                    .width(704.dp) // 固定宽度 704dp
                                    .height(450.dp) // 固定高度 450dp
                                    .onGloballyPositioned { coordinates ->
                                        // 获取图片实际渲染尺寸（AsyncImage 组件的尺寸）
                                        renderedImageWidth = coordinates.size.width.toFloat()
                                        renderedImageHeight = coordinates.size.height.toFloat()
                                    },
                                contentScale = ContentScale.Fit // 等比例缩放
                            )

                            // 检查是否有选中的部位和穴位数据
                            val selectedBodyPartName = uiState.selectedBodyPartName
                            val selectedAcupoints = remember(selectedBodyPartName, uiState.groupedAcupoints) {
                                if (selectedBodyPartName != null) {
                                    uiState.groupedAcupoints[selectedBodyPartName] ?: emptyList()
                                } else {
                                    emptyList()
                                }
                            }
                            
                            if (selectedBodyPartName != null && selectedAcupoints.isNotEmpty() && isImageLoaded &&
                                containerWidth > 0f && containerHeight > 0f) {
                                
                                // 计算穴位点坐标（使用 getScaledPosition）
                                // 容器大小 = 图片实际渲染尺寸，所以坐标直接基于容器计算
                                val acupointPositions = remember(
                                    selectedAcupoints, 
                                    containerWidth, 
                                    containerHeight, 
                                    imageNaturalWidth, 
                                    imageNaturalHeight
                                ) {
                                    val positions = selectedAcupoints.map { acupoint ->
                                        val originalX = acupoint.xAxis.toFloatOrNull() ?: 0f
                                        val originalY = acupoint.yAxis.toFloatOrNull() ?: 0f
                                        val scaledX = getScaledPosition(originalX, "x")
                                        val scaledY = getScaledPosition(originalY, "y")
                                        Offset(scaledX, scaledY)
                                    }
                                    
                                    positions
                                }
                                
                                // 标签左右分组（参考 WEB 版本）
                                val leftLabels = remember(selectedAcupoints) {
                                    val mid = kotlin.math.ceil(selectedAcupoints.size / 2.0).toInt()
                                    selectedAcupoints.slice(0 until mid)
                                }
                                val rightLabels = remember(selectedAcupoints) {
                                    val mid = kotlin.math.ceil(selectedAcupoints.size / 2.0).toInt()
                                    selectedAcupoints.slice(mid until selectedAcupoints.size)
                                }
                                
                                // 计算标签固定位置
                                val labelHeight = with(density) { 30.dp.toPx() } // 标签高度
                                val labelWidth = with(density) { 70.dp.toPx() } // 标签宽度
                                
                                // 标签固定起始位置
                                val leftLabelStartX = with(density) { 50.dp.toPx() } // 左侧标签第一个 left 50dp
                                val leftLabelStartY = with(density) { 80.dp.toPx() } // 左侧标签第一个 top 80dp
                                val rightLabelStartX = with(density) { 600.dp.toPx() } // 右侧标签 left 600dp
                                val rightLabelStartY = with(density) { 80.dp.toPx() } // 右侧标签 top 80dp
                                
                                // 标签垂直间距
                                val leftLabelVerticalSpacing = with(density) { 10.dp.toPx() } // 左侧标签垂直间距10dp
                                val rightLabelVerticalSpacing = with(density) { 10.dp.toPx() } // 右侧标签垂直间距10dp
                                
                                // 为左侧标签计算固定的 Y 坐标（从固定位置开始，按间距排列）
                                val leftLabelPositions = remember(leftLabels.size) {
                                    val positions = mutableListOf<Float>()
                                    leftLabels.forEachIndexed { index, _ ->
                                        val labelY = leftLabelStartY + index * (labelHeight + leftLabelVerticalSpacing)
                                        positions.add(labelY)
                                    }
                                    positions
                                }
                                
                                // 为右侧标签计算固定的 Y 坐标（从固定位置开始，按间距排列）
                                val rightLabelPositions = remember(rightLabels.size) {
                                    val positions = mutableListOf<Float>()
                                    rightLabels.forEachIndexed { index, _ ->
                                        val labelY = rightLabelStartY + index * (labelHeight + rightLabelVerticalSpacing)
                                        positions.add(labelY)
                                    }
                                    positions
                                }
                                
                                // 穴位点和标签的映射关系
                                val acupointMap = remember(selectedAcupoints, acupointPositions) {
                                    selectedAcupoints.zip(acupointPositions).associate { (acupoint, position) ->
                                        acupoint.id to Pair(acupoint, position)
                                    }
                                }
                                
                                // 绘制线条、穴位点和标签（Canvas 绘制，使用固定坐标定位）
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // 绘制穴位点
                                    selectedAcupoints.forEachIndexed { index, acupoint ->
                                        val position = acupointPositions[index]
                                        val isSelected = acupoint == uiState.selectedAcupoint
                                        
                                        // 绘制穴位点（图片中）
                                        drawCircle(
                                            color = Color.White,
                                            radius = with(density) { 3.dp.toPx() },
                                            center = position
                                        )
                                        drawCircle(
                                            color = if (isSelected) Color(0xFFFF3E3E) else Color(0xFF9177FF),
                                            radius = if (isSelected) with(density) { 5.dp.toPx() } else with(density) { 3.dp.toPx() },
                                            center = position
                                        )
                                    }
                                    
                                    // 绘制连线（从标签位置延伸到穴位点）
                                    leftLabels.forEachIndexed { index, acupoint ->
                                        val pointPosition = acupointPositions[selectedAcupoints.indexOf(acupoint)]
                                        val isSelected = acupoint == uiState.selectedAcupoint
                                        
                                        // 标签位置：固定位置 left 50dp, top 从80dp开始
                                        val labelY = leftLabelPositions[index]
                                        val labelX = leftLabelStartX + labelWidth // 标签右边缘
                                        
                                        // 绘制连线（从标签右边缘到穴位点）
                                        drawLine(
                                            start = Offset(labelX, labelY),
                                            end = pointPosition,
                                            color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                else Color(0xFF9177FF).copy(alpha = 0.8f),
                                            strokeWidth = if (isSelected) with(density) { 2.dp.toPx() } else with(density) { 1.dp.toPx() }
                                        )
                                    }
                                    
                                    rightLabels.forEachIndexed { index, acupoint ->
                                        val pointPosition = acupointPositions[selectedAcupoints.indexOf(acupoint)]
                                        val isSelected = acupoint == uiState.selectedAcupoint
                                        
                                        // 标签位置：固定位置 left 600dp, top 从80dp开始
                                        val labelY = rightLabelPositions[index]
                                        val labelX = rightLabelStartX // 标签左边缘
                                        
                                        // 绘制连线（从标签左边缘到穴位点）
                                        drawLine(
                                            start = Offset(labelX, labelY),
                                            end = pointPosition,
                                            color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                else Color(0xFF9177FF).copy(alpha = 0.8f),
                                            strokeWidth = if (isSelected) with(density) { 2.dp.toPx() } else with(density) { 1.dp.toPx() }
                                        )
                                    }
                                }
                                
                                // 点击图片中的穴位点（使用单独的 Box，确保在标签下方，不拦截标签点击）
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(selectedAcupoints, leftLabels, rightLabels, leftLabelPositions, rightLabelPositions) {
                                            detectTapGestures { tapOffset ->
                                                // 检查点击是否在穴位点附近（排除标签区域）
                                                val labelWidthPx = labelWidth
                                                val labelHeightPx = labelHeight
                                                
                                                // 标签固定起始位置
                                                val leftLabelStartXPx = with(density) { 50.dp.toPx() }
                                                val rightLabelStartXPx = with(density) { 600.dp.toPx() }
                                                
                                                // 检查是否点击在左侧标签区域
                                                var isInLeftLabel = false
                                                leftLabels.forEachIndexed { idx, _ ->
                                                    if (!isInLeftLabel && idx < leftLabelPositions.size) {
                                                        val labelY = leftLabelPositions[idx]
                                                        val labelLeft = leftLabelStartXPx
                                                        val labelRight = leftLabelStartXPx + labelWidthPx
                                                        val labelTop = labelY - labelHeightPx / 2f
                                                        val labelBottom = labelY + labelHeightPx / 2f
                                                        if (tapOffset.x in labelLeft..labelRight && tapOffset.y in labelTop..labelBottom) {
                                                            isInLeftLabel = true
                                                        }
                                                    }
                                                }
                                                
                                                // 检查是否点击在右侧标签区域
                                                var isInRightLabel = false
                                                rightLabels.forEachIndexed { idx, _ ->
                                                    if (!isInRightLabel && idx < rightLabelPositions.size) {
                                                        val labelY = rightLabelPositions[idx]
                                                        val labelLeft = rightLabelStartXPx
                                                        val labelRight = rightLabelStartXPx + labelWidthPx
                                                        val labelTop = labelY - labelHeightPx / 2f
                                                        val labelBottom = labelY + labelHeightPx / 2f
                                                        if (tapOffset.x in labelLeft..labelRight && tapOffset.y in labelTop..labelBottom) {
                                                            isInRightLabel = true
                                                        }
                                                    }
                                                }
                                                
                                                // 如果不在标签区域，检查是否点击在穴位点附近
                                                if (!isInLeftLabel && !isInRightLabel) {
                                                    selectedAcupoints.forEachIndexed { index, acupoint ->
                                                        val position = acupointPositions[index]
                                                        val distance = sqrt(
                                                            (tapOffset.x - position.x) * (tapOffset.x - position.x) +
                                                            (tapOffset.y - position.y) * (tapOffset.y - position.y)
                                                        )
                                                        if (distance < with(density) { 30.dp.toPx() }) {
                                                            viewModel.setSelectedAcupoint(acupoint)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                )
                                
                                // 左侧标签文字（使用 Text 组件，固定在图片内部左侧，支持点击）
                                // 注意：标签需要在最后渲染，确保在最上层，可以接收点击事件
                                leftLabels.forEachIndexed { index, acupoint ->
                                    val isSelected = acupoint == uiState.selectedAcupoint
                                    val labelY = leftLabelPositions[index]
                                    
                                    Box(
                                        modifier = Modifier
                                            .offset(
                                                x = 50.dp, // 第一个 left 50dp
                                                y = with(density) { (labelY - labelHeight / 2f).toDp() }
                                            )
                                            .width(70.dp)
                                            .height(30.dp)
                                            .background(
                                                color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                    else Color(0xFF9177FF).copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .pointerInput(acupoint) {
                                                detectTapGestures {
                                                    viewModel.setSelectedAcupoint(acupoint)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = acupoint.acupointName,
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            ),
                                            maxLines = 2
                                        )
                                    }
                                }
                                
                                // 右侧标签文字（使用 Text 组件，固定在图片内部右侧，支持点击）
                                // 注意：标签需要在最后渲染，确保在最上层，可以接收点击事件
                                rightLabels.forEachIndexed { index, acupoint ->
                                    val isSelected = acupoint == uiState.selectedAcupoint
                                    val labelY = rightLabelPositions[index]
                                    
                                    Box(
                                        modifier = Modifier
                                            .offset(
                                                x = 600.dp, // left 600dp
                                                y = with(density) { (labelY - labelHeight / 2f).toDp() }
                                            )
                                            .width(70.dp)
                                            .height(30.dp)
                                            .background(
                                                color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                    else Color(0xFF9177FF).copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .pointerInput(acupoint) {
                                                detectTapGestures {
                                                    viewModel.setSelectedAcupoint(acupoint)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = acupoint.acupointName,
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            ),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // 右侧：穴位描述（原来按钮的位置）
        // 位置：top 80dp，left 800dp，宽度需要调整（屏幕1024dp，800+宽度不能超过1024）
        // 只渲染 description 字段
        val selectedAcupoint = uiState.selectedAcupoint
        if (selectedAcupoint != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(start = 780.dp, end = 20.dp) // 左侧留780dp，右侧留20dp边距
                        .fillMaxWidth()
                ) {
                    Text(
                        text = selectedAcupoint.description,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 19.sp, // 从14.sp增加到19.sp（+5dp）
                            textAlign = TextAlign.Left,
                            lineHeight = 32.sp, // 增加行高，增大换行后的上下间距
                            letterSpacing = 0.5.sp // 增加字符间距
                        ),
                        maxLines = Int.MAX_VALUE // 允许无限换行
                    )
                }
            }
        }
        
        // 下方：部位列表（
        // 位置：left 20dp，top 510dp
        val bodyBgPainter = painterResource(id = R.drawable.body)
        val bodyButtonHeight = 60.dp
        val bodyButtonWidth = 120.dp
        
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = 510.dp)
                .width((1024 - 20).dp) // 屏幕宽度1024，减去20
                .height(bodyButtonHeight) // 设置高度为按钮高度
        ) {
            if (uiState.bodyPartNames.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(20.dp), // 按钮间距20dp
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp), // 左右和上下 padding
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.bodyPartNames) { bodyPartName ->
                        val isSelected = bodyPartName == uiState.selectedBodyPartName
                        
                        Box(
                            modifier = Modifier
                                .width(bodyButtonWidth)
                                .height(bodyButtonHeight)
                                .pointerInput(bodyPartName) {
                                    detectTapGestures {
                                        // 不支持取消选中，只能选择其他部位
                                        if (!isSelected) {
                                            viewModel.setSelectedBodyPart(bodyPartName)
                                            // setSelectedBodyPart 会自动选择第一个穴位，无需手动设置
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = bodyBgPainter,
                                contentDescription = bodyPartName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds // 填充整个容器，保持宽高比
                            )
                            Text(
                                text = bodyPartName,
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
        
        // 错误弹窗（参考穴位拍照界面的弹窗样式）
        uiState.error?.let { errorMsg ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(390.dp)
                        .height(260.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.input_wifi),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 40.dp, vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "提示",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = errorMsg,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left
                                )
                            )
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val btnOkPainter = painterResource(id = R.drawable.btn_ok)
                            Box(
                                modifier = Modifier
                                    .width(btnOkPainter.intrinsicSize.width.dp)
                                    .height(btnOkPainter.intrinsicSize.height.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            viewModel.clearError()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = btnOkPainter,
                                    contentDescription = "确定",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                                Text(
                                    text = "确定",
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
                    }
                }
            }
        }
    }
}
