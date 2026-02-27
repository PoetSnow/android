package com.nxunai.aipulsedevice.ui.screen.tonguediagnosisresult

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/**
 * 舌诊结果页面（中文）
 */
@Composable
fun TongueDiagnosisResultScreenChinese(
    appointNo: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.TongueResultViewModel = viewModel(
        factory = AppViewModelFactory.createTongueResultViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val customFontFamily = AppFontFamily

    // 当前显示的内容类型：0=诊断结果，1=调理建议
    var currentContentType by remember { mutableStateOf(0) }

    // 诊断结果Tab选择：1=舌形, 2=苔色, 3=苔质, 4=舌下络脉
    var selectedDiagnosisTab by remember { mutableStateOf(1) } // 默认选中"舌形"

    // 舌形/苔质的子Tab选择（选中哪个shape.type）
    var selectedSubTabIndex by remember { mutableStateOf(0) } // 默认选中第一个

    // 调理建议Tab选择：0=中医, 1=食疗
    var selectedSuggestionTab by remember { mutableStateOf(0) } // 默认选中"中医"

    // 页面进入时获取数据
    LaunchedEffect(appointNo) {
        if (appointNo.isNotEmpty()) {
            // ViewModel 方法内部会设置 isLoading = true
            viewModel.fetchTongueDiagnosisResult(appointNo)
        }
    }

    // 判断是否应该显示加载状态：只在真正加载中时显示
    val shouldShowLoading = uiState.isLoading

    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：与首页一致
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "背景图",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 内容背景图：tongue_result_bg，位置 top: 140px, left: 12px, width: 1000px, height: 440px
        val resultBgPainter = painterResource(id = R.drawable.tongue_result_bg)
        Image(
            painter = resultBgPainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 12.dp, y = 130.dp)
                .width(1000.dp)
                .height(440.dp),
            contentScale = ContentScale.None
        )

        // 根据内容类型显示不同的布局（只在非loading且无错误且有数据时显示）
        if (!shouldShowLoading && uiState.error == null && uiState.result != null) {
            // 数据计算：只在数据加载完成后执行
            val result = uiState.result!!

            // 根据选中的Tab获取对应的内容
            // 舌形：data_type = 2
            val tongueShapeData = remember(result) {
                result.tongueShape?.filter { shape ->
                    shape.dataType != null && shape.dataType == 2
                } ?: emptyList()
            }

            // 苔质：data_type = 1
            val tongueQualityData = remember(result) {
                result.tongueShape?.filter { shape ->
                    shape.dataType != null && shape.dataType == 1
                } ?: emptyList()
            }

            // 苔色文本内容
            val tongueFurColorText = remember(result) {
                val type = result.tonguefurcolourType ?: ""
                val explain = result.tonguefurcolourExplain ?: ""
                if (type.isNotEmpty() || explain.isNotEmpty()) {
                    "$type：$explain"
                } else {
                    "暂无数据"
                }
            }

            // 舌下络脉文本内容
            val sublingualVeinText = remember(result) {
                val type = result.subDiagProject ?: ""
                val detail = result.subDiagProjectDetail ?: ""
                if (type.isNotEmpty() || detail.isNotEmpty()) {
                    "$type：$detail"
                } else {
                    "暂无数据"
                }
            }

            // 调理建议内容：根据选中的Tab显示对应内容
            val medicineContent = remember(result) {
                result.medicine ?: "暂无数据"
            }

            // 食疗内容数据（用于渲染带样式的组件）
            val foodContentData = remember(result) {
                Triple(
                    result.food,
                    result.foodBetter,
                    result.foodWorse
                )
            }

            // Tab 按钮区域
            // 诊断结果 tab 按钮
            val isDiagnosisSelected = currentContentType == 0
            // 图片：width: 220px, height: 40px, top: 80px, left: 342px
            Box(
                modifier = Modifier
                    .offset(x = 342.dp, y = 80.dp)
                    .width(220.dp)
                    .height(40.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 0
                        }
                    }
            ) {
                Image(
                    painter = painterResource(
                        id = if (isDiagnosisSelected) R.drawable.btn_select else R.drawable.btn_noselect
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
            }
            // 文字：width: 80px, height: 22px, top: 89px, left: 452px (按钮中心)
            Text(
                text = "诊断结果",
                modifier = Modifier
                    .offset(x = 452.dp - 40.dp, y = 89.dp)
                    .width(80.dp)
                    .height(22.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 0
                        }
                    },
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = TongueDiagnosisResultScreenFontSizes.fontSize16,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )

            // 调理建议 tab 按钮
            val isSuggestionSelected = currentContentType == 1
            // 图片：width: 220px, height: 40px, top: 80px, left: 562px
            Box(
                modifier = Modifier
                    .offset(x = 562.dp, y = 80.dp)
                    .width(220.dp)
                    .height(40.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 1
                        }
                    }
            ) {
                Image(
                    painter = painterResource(
                        id = if (isSuggestionSelected) R.drawable.btn_select else R.drawable.btn_noselect
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
            }
            // 文字：width: 80px, height: 22px, top: 89px, left: 672px (按钮中心), opacity: 0.5（未选中时）
            Text(
                text = "调理建议",
                modifier = Modifier
                    .offset(x = 672.dp - 40.dp, y = 89.dp)
                    .width(80.dp)
                    .height(22.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 1
                        }
                    },
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B).copy(alpha = if (isSuggestionSelected) 1f else 0.5f),
                    fontWeight = FontWeight(400),
                    fontSize = TongueDiagnosisResultScreenFontSizes.fontSize16,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )

            // 内容显示区域：在背景图内部
            // 背景图：top: 140dp, left: 12dp, width: 1000dp, height: 440dp
            // 内容区域：留出边距，在背景图内部显示
            val contentLeft = 42.dp // 背景图left(12dp) + 30dp边距
            val contentTop = 160.dp // 背景图top(140dp) + 20dp边距
            val contentWidth = 940.dp // 背景图width(1000dp) - 左右边距(60dp)
            val contentHeight = 400.dp // 背景图height(440dp) - 上下边距(40dp)

            if (currentContentType == 0) {
                // 诊断结果：显示诊断结果内容
                // 1. 诊断结果标题：width: 110px, height: 30px, top: 160px, left: 457px
                result.result?.let { resultText ->
                    Text(
                        text = resultText,
                        modifier = Modifier
                            .offset(x = 0.dp, y = 160.dp)
                            .width(1000.dp)
                            .height(30.dp),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                // 2. 详细解释：根据文本长度自适应，支持多行显示（一般100字左右）
                // 文本整体居中显示，且不能低于分隔线（top: 260dp）
                result.explanation?.let { explanationText ->
                    Box(
                        modifier = Modifier
                            .offset(x = 42.dp, y = 200.dp) // 与分隔线左对齐
                            .width(940.dp) // 与分隔线同宽
                            .height(50.dp), // 高度限制：210dp到260dp之间
                        contentAlignment = Alignment.Center // 文本居中显示
                    ) {
                        Text(
                            text = explanationText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Center, // 文本内容居中
                                lineHeight = 20.sp // 设置行高，使多行文本更美观
                            ),
                            maxLines = Int.MAX_VALUE // 允许无限换行
                        )
                    }
                }

                // 3. 分隔线：width: 940px, height: 2px, top: 260px, left: 42px
                Box(
                    modifier = Modifier
                        .offset(x = 42.dp, y = 260.dp)
                        .width(940.dp)
                        .height(2.dp)
                        .background(Color(0xFFF0E9D5))
                )

                // 4. Tab区域：top: 280px
                // 概括：left: 52px（固定文本，不可点击）
                Text(
                    text = "概括",
                    modifier = Modifier
                        .offset(x = 52.dp, y = 280.dp)
                        .width(52.dp)
                        .height(30.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 舌形：left: 470px, color: #DC8A00（选中）
                Text(
                    text = "舌形",
                    modifier = Modifier
                        .offset(x = 470.dp, y = 280.dp)
                        .width(52.dp)
                        .height(30.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                selectedDiagnosisTab = 1
                            }
                        },
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (selectedDiagnosisTab == 1) Color(0xFFDC8A00) else Color(
                            0xFF4D2D1B
                        ),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 苔色：left: 610px
                Text(
                    text = "苔色",
                    modifier = Modifier
                        .offset(x = 610.dp, y = 280.dp)
                        .width(52.dp)
                        .height(30.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                selectedDiagnosisTab = 2
                            }
                        },
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (selectedDiagnosisTab == 2) Color(0xFFDC8A00) else Color(
                            0xFF4D2D1B
                        ),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 苔质：left: 750px
                Text(
                    text = "苔质",
                    modifier = Modifier
                        .offset(x = 750.dp, y = 280.dp)
                        .width(52.dp)
                        .height(30.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                selectedDiagnosisTab = 3
                            }
                        },
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (selectedDiagnosisTab == 3) Color(0xFFDC8A00) else Color(
                            0xFF4D2D1B
                        ),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 舌下络脉：left: 868px, color: #DC8A00（选中）
                Text(
                    text = "舌下络脉",
                    modifier = Modifier
                        .offset(x = 868.dp, y = 280.dp)
                        .width(105.dp)
                        .height(30.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                selectedDiagnosisTab = 4
                            }
                        },
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = if (selectedDiagnosisTab == 4) Color(0xFFDC8A00) else Color(
                            0xFF4D2D1B
                        ),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // Tab选中指示器：在任何Tab选中时，在文字底部显示矩形
                // 指示器位置：width: 30dp, height: 6dp, top: 314dp
                // 根据选中的Tab计算left位置，使指示器居中在Tab文字下方
                val indicatorLeft = remember(selectedDiagnosisTab) {
                    when (selectedDiagnosisTab) {
                        1 -> 470.dp + 52.dp / 2 - 30.dp / 2 // 舌形：left: 470dp, width: 52dp
                        2 -> 610.dp + 52.dp / 2 - 30.dp / 2 // 苔色：left: 610dp, width: 52dp
                        3 -> 750.dp + 52.dp / 2 - 30.dp / 2 // 苔质：left: 750dp, width: 52dp
                        4 -> 868.dp + 105.dp / 2 - 30.dp / 2 // 舌下络脉：left: 868dp, width: 105dp
                        else -> 470.dp + 52.dp / 2 - 30.dp / 2 // 默认舌形位置
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(x = indicatorLeft, y = 314.dp)
                        .width(30.dp)
                        .height(6.dp)
                        .background(Color(0xFFDC8A00))
                )

                // 4.5. 矩形分隔线：width: 560px, height: 2px, top: 318px, left: 422px
                Box(
                    modifier = Modifier
                        .offset(x = 422.dp, y = 318.dp)
                        .width(560.dp)
                        .height(2.dp)
                        .background(Color(0xFFF0E9D5))
                )

                // 5. 固定显示内容
                // 图片tongue_shape.png：width: 160px, height: 150px, top: 343px, left: 112px
                Image(
                    painter = painterResource(id = R.drawable.tongue_shape),
                    contentDescription = "舌形图片",
                    modifier = Modifier
                        .offset(x = 112.dp, y = 343.dp)
                        .width(160.dp)
                        .height(150.dp),
                    contentScale = ContentScale.Fit
                )

                // 标签
                // 舌色：top: 380px, left: 64px
                Text(
                    text = "舌色",
                    modifier = Modifier
                        .offset(x = 64.dp, y = 380.dp)
                        .width(34.dp)
                        .height(19.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 苔色：top: 380px, left: 292px
                Text(
                    text = "苔色",
                    modifier = Modifier
                        .offset(x = 292.dp, y = 380.dp)
                        .width(34.dp)
                        .height(19.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 舌形：top: 460px, left: 64px
                Text(
                    text = "舌形",
                    modifier = Modifier
                        .offset(x = 64.dp, y = 460.dp)
                        .width(34.dp)
                        .height(19.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 苔质：top: 460px, left: 292px
                Text(
                    text = "苔质",
                    modifier = Modifier
                        .offset(x = 292.dp, y = 460.dp)
                        .width(34.dp)
                        .height(19.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )

                // 6. Tab内容显示区域（靠左侧显示，不越过分割线left: 422dp）
                // 分割线（矩形分隔线）：left: 422dp
                // 内容区域：从分割线右侧开始（left: 422dp），显示标签和描述
                when (selectedDiagnosisTab) {
                    1, 3 -> { // 舌形或苔质：以Tab方式切换显示
                        val dataList =
                            if (selectedDiagnosisTab == 1) tongueShapeData else tongueQualityData

                        // 当切换主Tab时，重置子Tab选择
                        LaunchedEffect(selectedDiagnosisTab) {
                            selectedSubTabIndex = 0
                        }

                        // 确保选中的子Tab索引有效
                        val validSubTabIndex = if (dataList.isNotEmpty()) {
                            selectedSubTabIndex.coerceIn(0, dataList.size - 1)
                        } else {
                            0
                        }

                        // 当前选中的shape
                        val selectedShape = dataList.getOrNull(validSubTabIndex)

                        Column(
                            modifier = Modifier
                                .offset(x = 422.dp, y = 340.dp)
                                .width(560.dp)
                                .height(220.dp) // 限制高度，确保不超出背景图
                        ) {
                            // Tab按钮区域：水平滚动显示所有shape.type
                            if (dataList.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    dataList.forEachIndexed { index, shape ->
                                        val isSelected = index == validSubTabIndex
                                        // Tab按钮：width: 95px, height: 30px, border-radius: 15px
                                        Box(
                                            modifier = Modifier
                                                .width(95.dp)
                                                .height(30.dp)
                                                .background(
                                                    color = if (isSelected) Color(0xFFDC8A00) else Color(
                                                        0xFFF0E9D5
                                                    ),
                                                    shape = RoundedCornerShape(15.dp)
                                                )
                                                .pointerInput(index) {
                                                    detectTapGestures {
                                                        selectedSubTabIndex = index
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = shape.type ?: "",
                                                style = TextStyle(
                                                    fontFamily = customFontFamily,
                                                    color = if (isSelected) Color.White else Color(
                                                        0xFF4D2D1B
                                                    ),
                                                    fontWeight = FontWeight(400),
                                                    fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                                    fontStyle = FontStyle.Normal,
                                                    textDecoration = TextDecoration.None,
                                                    textAlign = TextAlign.Center
                                                )
                                            )
                                        }
                                    }
                                }

                                // 内容显示区域：显示选中Tab的详细内容（可滚动）
                                Spacer(modifier = Modifier.height(20.dp))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    selectedShape?.let { shape ->
                                        Text(
                                            text = "${shape.type ?: ""}：${shape.explain ?: ""}",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .wrapContentHeight(),
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = Color(0xFF4D2D1B),
                                                fontWeight = FontWeight(400),
                                                fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                                fontStyle = FontStyle.Normal,
                                                textDecoration = TextDecoration.None,
                                                textAlign = TextAlign.Left,
                                                lineHeight = 19.sp
                                            )
                                        )
                                    }
                                }
                            } else {
                                // 暂无数据
                                Text(
                                    text = "暂无数据",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(),
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left
                                    )
                                )
                            }
                        }
                    }

                    2 -> { // 苔色：显示格式为 type：explain，并显示形状效果
                        // 形状效果：矩形渐变背景 + 三个椭圆
                        // 矩形：width: 500px, height: 10px, top: 365px, left: 452px
                        Canvas(
                            modifier = Modifier
                                .offset(x = 452.dp, y = 365.dp)
                                .width(500.dp)
                                .height(10.dp)
                        ) {
                            // 绘制渐变矩形：linear-gradient(90deg, rgba(255, 252, 242, 1) 0.1%, rgba(255, 240, 194, 1) 48.97%, rgba(202, 193, 167, 1) 100%)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.001f to Color(0xFFFFFCF2), // rgba(255, 252, 242, 1) 0.1%
                                        0.4897f to Color(0xFFFFF0C2), // rgba(255, 240, 194, 1) 48.97%
                                        1.0f to Color(0xFFCAC1A7)    // rgba(202, 193, 167, 1) 100%
                                    ),
                                    startX = 0f,
                                    endX = size.width
                                )
                            )
                        }

                        // 椭圆形1：width: 20px, height: 20px, top: 360px, left: 442px
                        // background-color: #FFF0C2, border: 2px solid #DC8A00
                        Box(
                            modifier = Modifier
                                .offset(x = 442.dp, y = 360.dp)
                                .width(20.dp)
                                .height(20.dp)
                                .background(
                                    color = Color(0xFFFFF0C2),
                                    shape = CircleShape
                                )
                                .border(
                                    width = 2.dp,
                                    color = Color(0xFFDC8A00),
                                    shape = CircleShape
                                )
                        )

                        // 椭圆形2：width: 20px, height: 20px, top: 360px, left: 692px
                        // background-color: #FFFFFF, border: 1px solid #D0D0D0
                        Box(
                            modifier = Modifier
                                .offset(x = 692.dp, y = 360.dp)
                                .width(20.dp)
                                .height(20.dp)
                                .background(
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFFD0D0D0),
                                    shape = CircleShape
                                )
                        )

                        // 椭圆形3：width: 20px, height: 20px, top: 360px, left: 942px
                        // background-color: #FFFFFF, border: 1px solid #D0D0D0
                        Box(
                            modifier = Modifier
                                .offset(x = 942.dp, y = 360.dp)
                                .width(20.dp)
                                .height(20.dp)
                                .background(
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFFD0D0D0),
                                    shape = CircleShape
                                )
                        )

                        // 文本内容：type：explain（可滚动）
                        Box(
                            modifier = Modifier
                                .offset(x = 422.dp, y = 410.dp)
                                .width(560.dp)
                                .height(130.dp) // 限制高度，确保不超出背景图（背景图底部570dp，文本从410dp开始，可用高度160dp，设置为130dp留出安全边距）
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = tongueFurColorText,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(),
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left,
                                        lineHeight = 19.sp
                                    ),
                                    maxLines = Int.MAX_VALUE
                                )
                            }
                        }
                    }

                    4 -> { // 舌下络脉：只显示文本，自适应换行（可滚动）
                        // 文字内容：width: 560px, top: 340px, left: 422px，可滚动
                        Box(
                            modifier = Modifier
                                .offset(x = 422.dp, y = 340.dp)
                                .width(560.dp)
                                .height(220.dp) // 限制高度，确保不超出背景图
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = sublingualVeinText,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(),
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left,
                                        lineHeight = 19.sp
                                    ),
                                    maxLines = Int.MAX_VALUE // 允许无限换行
                                )
                            }
                        }
                    }

                    else -> {
                        // 其他情况
                        Box(
                            modifier = Modifier
                                .offset(x = 422.dp, y = 343.dp)
                                .width(560.dp)
                                .height(150.dp)
                        ) {
                            Text(
                                text = "暂无数据",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14
                                )
                            )
                        }
                    }
                }
            } else {
                // 调理建议：使用Tab切换显示中医和食疗
                Box(
                    modifier = Modifier
                        .offset(x = contentLeft, y = contentTop)
                        .width(contentWidth)
                        .height(contentHeight)
                ) {
                    // 中医Tab按钮：width: 52px, height: 30px, top: 170px, left: 420px
                    val isMedicineSelected = selectedSuggestionTab == 0
                    Text(
                        text = "中医",
                        modifier = Modifier
                            .offset(x = 420.dp - contentLeft, y = 170.dp - contentTop)
                            .width(52.dp)
                            .height(30.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedSuggestionTab = 0
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isMedicineSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )

                    // 食疗Tab按钮：width: 52px, height: 30px, top: 170px, left: 560px
                    val isFoodSelected = selectedSuggestionTab == 1
                    Text(
                        text = "食疗",
                        modifier = Modifier
                            .offset(x = 560.dp - contentLeft, y = 170.dp - contentTop)
                            .width(52.dp)
                            .height(30.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedSuggestionTab = 1
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isFoodSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize22,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )

                    // Tab选中指示器：在文字底部显示矩形
                    // width: 30px, height: 6px, top: 204px
                    // 根据选中的Tab计算left位置，使指示器居中在Tab文字下方
                    val indicatorLeft = remember(selectedSuggestionTab) {
                        when (selectedSuggestionTab) {
                            0 -> 420.dp + 52.dp / 2 - 30.dp / 2 // 中医：left: 420dp, width: 52dp
                            1 -> 560.dp + 52.dp / 2 - 30.dp / 2 // 食疗：left: 560dp, width: 52dp
                            else -> 420.dp + 52.dp / 2 - 30.dp / 2
                        }
                    }

                    Box(
                        modifier = Modifier
                            .offset(x = indicatorLeft - contentLeft, y = 204.dp - contentTop)
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )

                    // 分割线：width: 260px, height: 2px, top: 208px, left: 382px
                    Box(
                        modifier = Modifier
                            .offset(x = 382.dp - contentLeft, y = 208.dp - contentTop)
                            .width(260.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )

                    // 内容显示区域（可滚动）：在分割线下方
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 220.dp - contentTop) // 分割线下方开始
                            .fillMaxWidth()
                            .height(contentHeight - (220.dp - contentTop))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (selectedSuggestionTab == 0) {
                                // 中医：显示纯文本
                                Text(
                                    text = medicineContent,
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize16,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left,
                                        lineHeight = 24.sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()
                                )
                            } else {
                                // 食疗：显示带样式的组件
                                foodContentData?.let { (food, foodBetter, foodWorse) ->
                                    val textStyle = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize16,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left,
                                        lineHeight = 24.sp
                                    )

                                    // 食疗调理建议
                                    food?.let {
                                        Text(
                                            text = "食疗调理建议：\n$it",
                                            style = textStyle,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .wrapContentHeight()
                                                .padding(bottom = 16.dp)
                                        )
                                    }

                                    // 宜食：蓝色圆圈，白色字体（垂直布局）
                                    foodBetter?.let {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .wrapContentHeight()
                                                .padding(bottom = 8.dp)
                                        ) {
                                            // 蓝色圆圈包裹"宜"字
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp) // 稍微比一个字大一点
                                                    .background(
                                                        color = Color(0xFF2196F3), // 蓝色
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "宜",
                                                    style = TextStyle(
                                                        fontFamily = customFontFamily,
                                                        color = Color.White,
                                                        fontWeight = FontWeight(400),
                                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                                        fontStyle = FontStyle.Normal,
                                                        textDecoration = TextDecoration.None,
                                                        textAlign = TextAlign.Center
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = it,
                                                style = textStyle,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .wrapContentHeight()
                                            )
                                        }
                                    }

                                    // 忌食：红色圆圈，白色字体（垂直布局）
                                    foodWorse?.let {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .wrapContentHeight()
                                                .padding(bottom = 16.dp)
                                        ) {
                                            // 红色圆圈包裹"忌"字
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp) // 稍微比一个字大一点
                                                    .background(
                                                        color = Color(0xFFF44336), // 红色
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "忌",
                                                    style = TextStyle(
                                                        fontFamily = customFontFamily,
                                                        color = Color.White,
                                                        fontWeight = FontWeight(400),
                                                        fontSize = TongueDiagnosisResultScreenFontSizes.fontSize14,
                                                        fontStyle = FontStyle.Normal,
                                                        textDecoration = TextDecoration.None,
                                                        textAlign = TextAlign.Center
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = it,
                                                style = textStyle,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .wrapContentHeight()
                                            )
                                        }
                                    }

                                    // 如果都没有数据，显示"暂无数据"
                                    if (food == null && foodBetter == null && foodWorse == null) {
                                        Text(
                                            text = "暂无数据",
                                            style = textStyle,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .wrapContentHeight()
                                        )
                                    }
                                } ?: run {
                                    // 如果没有数据
                                    Text(
                                        text = "暂无数据",
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(400),
                                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize16,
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
            }
        }

        // 显示加载中或错误信息（放在最后，自然显示在最上层）
        if (shouldShowLoading) {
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
                        modifier = Modifier.size(48.dp),
                        color = Color(0xFF4D2D1B),
                        strokeWidth = 4.dp
                    )
                    Text(
                        text = "加载中...",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize18
                        )
                    )
                }
            }
        } else if (uiState.error != null) {
            val errorMsg = uiState.error ?: "未知错误"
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
                        text = "加载失败",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color.Red,
                            fontWeight = FontWeight(600),
                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize18
                        )
                    )
                    Text(
                        text = errorMsg,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = TongueDiagnosisResultScreenFontSizes.fontSize16
                        ),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }
    }
}
