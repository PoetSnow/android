package com.nxunai.aipulsedevice.ui.screen.pulsediagnosisresult

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.viewmodel.ChartDataPoint

/**
 * 脉诊结果页面英文UI
 */
@Composable
fun PulseDiagnosisResultScreenEnglish(
    customFontFamily: FontFamily,
    currentContentType: Int,
    hasData: Boolean,
    displayPulseTypes: List<String>,
    selectedPulseType: Int,
    resultDataText: String,
    suggestionData: String,
    chartData: List<ChartDataPoint>,
    chartDataLeft: List<ChartDataPoint>,
    chartDataRight: List<ChartDataPoint>,
    selectedHand: Int,
    onHandSelected: (Int) -> Unit,
    tabScrollState: androidx.compose.foundation.ScrollState,
    isLoading: Boolean,
    errorMessage: String?,
    onContentTypeChange: (Int) -> Unit,
    onPulseTypeSelected: (Int) -> Unit
) {
    val resultBgPainter = painterResource(id = R.drawable.pulse_result_bg)
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：与首页一致
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )
        
        // 内容背景图：pulse_result_bg，位置 top: 80px, left: 12px
        Image(
            painter = resultBgPainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 12.dp, y = 80.dp)
                .width(resultBgPainter.intrinsicSize.width.dp)
                .height(resultBgPainter.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )
        
        // 根据内容类型显示不同的布局（只在非loading且无错误时显示）
        if (!isLoading && errorMessage == null) {
            // 如果没有数据，显示占位图
            if (!hasData) {
                // 占位图：居中显示提示信息
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = 12.dp, y = 80.dp)
                        .width(with(LocalDensity.current) { resultBgPainter.intrinsicSize.width.toDp() })
                        .height(with(LocalDensity.current) { resultBgPainter.intrinsicSize.height.toDp() }),
                    contentAlignment = Alignment.Center
                ) {
                    // 显示背景图
                    Image(
                        painter = resultBgPainter,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.None
                    )
                    // 显示占位提示
                    Text(
                        text = "No data",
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
            } else {
                // 有数据时，显示标题和切换按钮，以及内容
                // 标题区域：包含标题和左右切换按钮，居中显示
                val density = LocalDensity.current
                val bgImageWidth = with(density) { resultBgPainter.intrinsicSize.width.toDp() }
                val bgImageLeft = 12.dp
                // 计算标题区域的总宽度：左箭头(24) + 间距(8) + 文本(240) + 间距(8) + 右箭头(24) = 304dp
                val titleRowWidth = 24.dp + 8.dp + 240.dp + 8.dp + 24.dp
                // 居中计算：背景图左偏移 + (背景图宽度 - 标题区域宽度) / 2
                val titleRowLeft = bgImageLeft + (bgImageWidth - titleRowWidth) / 2
                
                Row(
                    modifier = Modifier
                        .offset(x = titleRowLeft, y = 100.dp)
                        .height(30.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 左箭头按钮
                    IconButton(
                        onClick = {
                            if (currentContentType > 0) {
                                onContentTypeChange(currentContentType - 1)
                            }
                        },
                        modifier = Modifier.size(24.dp),
                        enabled = currentContentType > 0
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIos,
                            contentDescription = "Previous",
                            tint = if (currentContentType > 0) Color(0xFF4D2D1B) else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    // 标题文本 - 增加宽度确保 "Recommendation" 能完全显示
                    Text(
                        text = if (currentContentType == 0) "Pulse Type" else "Recommendation",
                        modifier = Modifier
                            .width(240.dp)
                            .wrapContentHeight(),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1
                    )
                    
                    // 右箭头按钮
                    IconButton(
                        onClick = {
                            if (currentContentType < 1) {
                                onContentTypeChange(currentContentType + 1)
                            }
                        },
                        modifier = Modifier.size(24.dp),
                        enabled = currentContentType < 1
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Next",
                            tint = if (currentContentType < 1) Color(0xFF4D2D1B) else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                
                if (currentContentType == 0) {
                    // 查看结果：显示图表和脉象（有数据时）
                    Box(
                        modifier = Modifier
                            .offset(x = 42.dp, y = 140.dp)
                            .width(940.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                
                    // 布局计算
                    val chartLeft = 20.dp
                    val chartWidth = 550.dp
                    val chartHeight = 380.dp
                    val separatorBottom = 140.dp + 2.dp
                    val chartAreaTop = separatorBottom + 30.dp
                    
                    // density 和 bgImageWidth 已在上面定义，这里直接使用
                    val chartRight = chartLeft + chartWidth
                    val tabAreaLeft = chartRight + 10.dp
                    
                    val tabSeparatorWidth = bgImageWidth - (tabAreaLeft - bgImageLeft) - 30.dp
                    
                    val textAreaLeft = tabAreaLeft
                    val textAreaWidth = bgImageWidth - (textAreaLeft - bgImageLeft) - 24.dp
                    
                    // 右侧 Tab 选项
                    val tabStartX = tabAreaLeft
                    val tabY = 160.dp
                    val tabHeight = 30.dp
                    val tabSpacing = 20.dp
                    val minTabWidth = 44.dp
                    
                    Box(
                        modifier = Modifier
                            .offset(x = tabStartX, y = tabY)
                            .width(tabSeparatorWidth)
                            // Tab区高度：文字(30) + 指示器区(10)
                            .height(tabHeight + 10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tabHeight + 10.dp)
                        ) {
                            // Tab 文字和指示器作为一个整体，一起滚动
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(tabHeight + 10.dp)
                                    .horizontalScroll(tabScrollState),
                                horizontalArrangement = Arrangement.spacedBy(tabSpacing),
                                // 避免垂直居中导致分割线遮挡文字
                                verticalAlignment = Alignment.Top
                            ) {
                                displayPulseTypes.forEachIndexed { index, text ->
                                    val isSelected = selectedPulseType == index
                                    val textColor = if (isSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B)
                                    val dynamicTabWidth = maxOf(minTabWidth, (text.length * 11).dp)
                                    
                                    // 将文字和指示器放在同一个 Column 中，作为一个整体
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(dynamicTabWidth)
                                    ) {
                                        // 文字
                                        Text(
                                            text = text,
                                            modifier = Modifier
                                                .width(dynamicTabWidth)
                                                .height(tabHeight)
                                                .pointerInput(index) {
                                                    detectTapGestures {
                                                        onPulseTypeSelected(index)
                                                    }
                                                },
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = textColor,
                                                fontWeight = FontWeight(400),
                                                fontSize = 22.sp,
                                                fontStyle = FontStyle.Normal,
                                                textDecoration = TextDecoration.None,
                                                textAlign = TextAlign.Center
                                            )
                                        )
                                        
                                        // 指示器（只在选中的 Tab 下方显示）
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .width(30.dp)
                                                    .height(6.dp)
                                                    .background(Color(0xFFDC8A00))
                                            )
                                        } else {
                                            // 未选中的 Tab 也需要占位，保持高度一致
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Tab 下方分隔线
                    Box(
                        modifier = Modifier
                            // 放到Tab整体（文字+指示器）下方，避免遮挡
                            .offset(x = tabAreaLeft, y = tabY + tabHeight + 10.dp)
                            .width(tabSeparatorWidth)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // 左侧图表区域：左右手切换 + 图表（带左手/右手标识）
                    if (hasData) {
                        Column(
                            modifier = Modifier
                                .offset(x = chartLeft, y = chartAreaTop)
                                .width(chartWidth)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                listOf(0 to "Left hand", 1 to "Right hand").forEach { (handIndex, label) ->
                                    val isSelected = selectedHand == handIndex
                                    Text(
                                        text = label,
                                        modifier = Modifier
                                            .pointerInput(handIndex) {
                                                detectTapGestures { onHandSelected(handIndex) }
                                            }
                                            .padding(vertical = 4.dp, horizontal = 12.dp)
                                            .then(
                                                if (isSelected) Modifier.background(
                                                    Color(0xFFDC8A00).copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) else Modifier
                                            ),
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = if (isSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                            fontSize = 18.sp,
                                            fontStyle = FontStyle.Normal,
                                            textDecoration = TextDecoration.None
                                        )
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(chartWidth)
                                    .height(chartHeight + 35.dp - 42.dp)
                            ) {
                                if (chartData.isNotEmpty()) {
                                    PulseResultChartEnglish(
                                        data = chartData,
                                        handLabel = if (selectedHand == 0) "Left hand" else "Right hand",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = if (selectedHand == 0) "No left hand data" else "No right hand data",
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontSize = 16.sp
                                        ),
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }
                        }
                    }

                    // 右侧文字内容区域
                    Box(
                        modifier = Modifier
                            .offset(x = textAreaLeft, y = 210.dp)
                            .width(textAreaWidth.coerceAtLeast(200.dp))
                            .height(300.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 16.dp)
                        ) {
                            Text(
                                text = resultDataText.ifEmpty { "No data" },
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left,
                                    lineHeight = 24.sp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight()
                            )
                        }
                    }
                } else {
                    // 调理建议：全屏显示富文本
                    Box(
                        modifier = Modifier
                            .offset(x = 42.dp, y = 140.dp)
                            .width(940.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // 调理建议内容区域
                    Box(
                        modifier = Modifier
                            .offset(x = 42.dp, y = 142.dp)
                            .width(940.dp)
                            .height(450.dp)
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = suggestionData.ifEmpty { "No data" },
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left,
                                    lineHeight = 24.sp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight()
                            )
                        }
                    }
                }
            }
        }
        
        // 显示加载中或错误信息
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Loading...",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 18.sp
                        )
                    )
                }
            }
        } else if (errorMessage != null) {
            val errorMsg = errorMessage ?: "Unknown error"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Load failed",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color.Red,
                            fontWeight = FontWeight(600),
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = errorMsg,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }
    }
}

/**
 * 脉诊结果图表组件（英文）
 */
@Composable
fun PulseResultChartEnglish(
    data: List<ChartDataPoint>,
    handLabel: String = "",
    modifier: Modifier = Modifier
) {
    // 计算数据范围
    val yMin = remember(data) {
        if (data.isEmpty()) {
            200f
        } else {
            var min = Float.MAX_VALUE
            data.forEach { point ->
                if (point.column1 > 0) min = minOf(min, point.column1.toFloat())
                if (point.column4 > 0) min = minOf(min, point.column4.toFloat())
                if (point.column7 > 0) min = minOf(min, point.column7.toFloat())
            }
            
            if (min == Float.MAX_VALUE) {
                200f
            } else {
                val calculatedMin = ((min * 0.9f).toInt() / 100) * 100f
                calculatedMin
            }
        }
    }
    
    val yMax = remember(data) {
        if (data.isEmpty()) {
            5000f
        } else {
            var max = Float.MIN_VALUE
            data.forEach { point ->
                if (point.column1 > 0) max = maxOf(max, point.column1.toFloat())
                if (point.column4 > 0) max = maxOf(max, point.column4.toFloat())
                if (point.column7 > 0) max = maxOf(max, point.column7.toFloat())
            }
            
            if (max == Float.MIN_VALUE) {
                5000f
            } else {
                val calculatedMax = ((max * 1.1f).toInt() / 100 + 1) * 100f
                calculatedMax
            }
        }
    }
    
    // 生成Y轴刻度标签
    val yTicks = remember(yMin, yMax) {
        val range = yMax - yMin
        val step = when {
            range <= 500 -> 50f
            range <= 1000 -> 100f
            range <= 2000 -> 200f
            range <= 5000 -> 500f
            else -> (range / 10).toInt() / 100 * 100f.coerceAtLeast(100f)
        }
        val ticks = mutableListOf<Float>()
        var current = yMin
        while (current <= yMax) {
            ticks.add(current)
            current += step
        }
        ticks
    }
    
    val yRange = yMax - yMin
    
    Box(modifier = modifier) {
        // 图表Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 25.dp)
        ) {
            val width = size.width
            val height = size.height
            
            val paddingLeft = 50.dp.toPx()
            val paddingRight = 20.dp.toPx()
            val paddingTop = 30.dp.toPx()
            val paddingBottom = 30.dp.toPx()
            
            val chartWidth = width - paddingLeft - paddingRight
            val chartHeight = height - paddingTop - paddingBottom
            val chartStartX = paddingLeft
            val chartStartY = paddingTop
            val chartEndX = width - paddingRight
            val chartEndY = height - paddingBottom
            
            // 绘制Y轴刻度线
            yTicks.forEach { tick ->
                val y = chartEndY - (tick - yMin) / yRange * chartHeight
                
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(chartStartX, y),
                    end = Offset(chartEndX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            
            // 绘制X轴
            drawLine(
                color = Color.Gray,
                start = Offset(chartStartX, chartEndY),
                end = Offset(chartEndX, chartEndY),
                strokeWidth = 2.dp.toPx()
            )
            
            if (data.isNotEmpty()) {
                val pointCount = data.size
                val xStep = chartWidth / (pointCount - 1).coerceAtLeast(1)
                
                val colorCun = Color(0xFF2196F3)
                val colorGuan = Color(0xFF4CAF50)
                val colorChi = Color(0xFFFF9800)
                
                // 绘制寸（第1列）曲线
                val pathCun = Path()
                data.forEachIndexed { index, point ->
                    val x = chartStartX + index * xStep
                    val y = chartEndY - ((point.column1 - yMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                    
                    if (index == 0) {
                        pathCun.moveTo(x, y)
                    } else {
                        pathCun.lineTo(x, y)
                    }
                }
                drawPath(
                    path = pathCun,
                    color = colorCun,
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // 绘制关（第4列）曲线
                val pathGuan = Path()
                data.forEachIndexed { index, point ->
                    val x = chartStartX + index * xStep
                    val y = chartEndY - ((point.column4 - yMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                    
                    if (index == 0) {
                        pathGuan.moveTo(x, y)
                    } else {
                        pathGuan.lineTo(x, y)
                    }
                }
                drawPath(
                    path = pathGuan,
                    color = colorGuan,
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // 绘制尺（第7列）曲线
                val pathChi = Path()
                data.forEachIndexed { index, point ->
                    val x = chartStartX + index * xStep
                    val y = chartEndY - ((point.column7 - yMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                    
                    if (index == 0) {
                        pathChi.moveTo(x, y)
                    } else {
                        pathChi.lineTo(x, y)
                    }
                }
                drawPath(
                    path = pathChi,
                    color = colorChi,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        
        // Y轴标签
        YAxisLabelsForResult(
            yTicks = yTicks.map { it.toInt() },
            yMin = yMin,
            yMax = yMax,
            modifier = Modifier.fillMaxSize()
        )
        
        // 图例：左手/右手标识 + Cun、Guan、Chi（英文）
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
//            if (handLabel.isNotEmpty()) {
//                Text(
//                    text = handLabel,
//                    style = TextStyle(
//                        fontFamily = com.nxunai.aipulsedevice.ui.theme.AppFontFamily,
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.Medium,
//                        color = Color(0xFF4D2D1B)
//                    )
//                )
//                Spacer(modifier = Modifier.width(12.dp))
//            }
            LegendItemForResult("Cun", Color(0xFF2196F3))
            LegendItemForResult("Guan", Color(0xFF4CAF50))
            LegendItemForResult("Chi", Color(0xFFFF9800))
        }
    }
}
