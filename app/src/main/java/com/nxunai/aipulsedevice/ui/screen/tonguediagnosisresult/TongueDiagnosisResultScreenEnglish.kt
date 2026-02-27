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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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
import com.nxunai.aipulsedevice.ui.screen.ReportDetailsScreenFontSizes

/**
 * Tongue Diagnosis Result Screen (English)
 */
@Composable
fun TongueDiagnosisResultScreenEnglish(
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
                    contentDescription = "Background Image",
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
                    "No Data"
                }
            }

            // 舌下络脉文本内容
            val sublingualVeinText = remember(result) {
                val type = result.subDiagProject ?: ""
                val detail = result.subDiagProjectDetail ?: ""
                if (type.isNotEmpty() || detail.isNotEmpty()) {
                    "$type：$detail"
                } else {
                    "No Data"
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

            // Tab buttons area (English version specific styling - exact design spec)
            // Diagnostic Result tab button
            val isDiagnosisSelected = currentContentType == 0
            // Background image: width: 220px, height: 40px, top: 80px, left: 272px
            Box(
                modifier = Modifier
                    .offset(x = 272.dp, y = 80.dp)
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
            // Text: width: 142px, height: 25px, top: 87px, left: 311px (absolute position)
            Text(
                text = "Diagnostic Result",
                modifier = Modifier
                    .offset(x = 311.dp, y = 87.dp)
                    .width(142.dp)
                    .height(25.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 0
                        }
                    },
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Visible
            )

            // Regulation Suggestion tab button
            val isSuggestionSelected = currentContentType == 1
            // Background image: width: 220px, height: 40px, top: 80px, left: 532px
            Box(
                modifier = Modifier
                    .offset(x = 532.dp, y = 80.dp)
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
            // Text: width: 188px, height: 25px, top: 87px, left: 548px, opacity: 0.5 (absolute position)
            Text(
                text = "Regulation Suggestion",
                modifier = Modifier
                    .offset(x = 548.dp, y = 87.dp)
                    .width(188.dp)
                    .height(25.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 1
                        }
                    },
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B).copy(alpha = if (isSuggestionSelected) 1f else 0.5f),
                    fontWeight = FontWeight(400),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Visible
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

                // 2. Detailed explanation: adaptive height with scroll support
                result.explanation?.let { explanationText ->
                    Box(
                        modifier = Modifier
                            .offset(x = 42.dp, y = 200.dp)
                            .width(940.dp)
                            .height(58.dp),
                        contentAlignment = Alignment.Center // Center text display
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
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
                                    textAlign = TextAlign.Center, // Center text content
                                    lineHeight = 20.sp // Set line height for better multi-line text
                                ),
                                maxLines = Int.MAX_VALUE // Allow unlimited line breaks
                            )
                        }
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

                // Summary: separate container
                Text(
                    text = "Summary",
                    modifier = Modifier
                        .offset(x = 52.dp, y = 280.dp)
                        .width(100.dp)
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

                // Tab area with arrows: positioned according to design specs
                val density = LocalDensity.current
                val tabScrollState = rememberScrollState()
                val coroutineScope = rememberCoroutineScope()
                val tabSpacing = 20.dp  // Tab间距，参考ReportDetailsScreenEnglish.kt
                val tabHeight = 30.dp  // Tab高度30dp，参考ReportDetailsScreenEnglish.kt
                
                // Tab texts
                val tabTexts = listOf(
                    "Tongue Shape",
                    "Fur Color",
                    "Fur Quality",
                    "Sublingual Vein"
                )
                
                // Check if can scroll left or right
                var canScrollLeft by remember { mutableStateOf(false) }
                var canScrollRight by remember { mutableStateOf(false) }
                
                LaunchedEffect(tabScrollState.value, tabScrollState.maxValue) {
                    canScrollLeft = tabScrollState.value > 0
                    canScrollRight = tabScrollState.value < tabScrollState.maxValue
                }
                
                val scrollAmount = 200.dp // Scroll distance per click
                val scrollAmountPx = with(density) { scrollAmount.toPx() }
                
                // Tab area height: 100dp (to align indicator with separator line)
                // All elements (arrows and tabs) start at y: 260dp and have height: 100dp
                val tabAreaHeight = 100.dp
                val tabAreaTop = 260.dp
                // Text area: from top (y: 260dp) to separator line (y: 319dp) = 59dp
                // Arrows should align with text, so they should be in the same 59dp area
                val textAreaHeight = 59.dp
                val separatorTop = tabAreaTop + textAreaHeight // y: 319dp
                
                // Left arrow button: left: 402dp (same as separator line start)
                if (canScrollLeft) {
                    Box(
                        modifier = Modifier
                            .offset(x = 402.dp, y = tabAreaTop)
                            .width(20.dp)
                            .height(textAreaHeight) // Same height as text area for alignment
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    coroutineScope.launch {
                                        val currentScroll = tabScrollState.value
                                        val targetScroll = ((currentScroll - scrollAmountPx).coerceAtLeast(0f)).toInt()
                                        tabScrollState.animateScrollTo(targetScroll)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center // Arrow vertically centered in text area
                    ) {
                        Text(
                            text = "‹",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
                
                // Scrollable tabs area: starts after left arrow, width: 560dp (same as separator line)
                Row(
                    modifier = Modifier
                        .offset(x = (if (canScrollLeft) 432.dp else 412.dp), y = tabAreaTop)
                        .width(if (canScrollLeft && canScrollRight) 520.dp else if (canScrollLeft || canScrollRight) 540.dp else 560.dp)
                        .height(tabAreaHeight)
                        .horizontalScroll(tabScrollState),
                    horizontalArrangement = Arrangement.spacedBy(tabSpacing),
                    verticalAlignment = Alignment.CenterVertically // Center all tab texts vertically
                ) {
                    tabTexts.forEachIndexed { index, text ->
                        val tabIndex = index + 1 // Tab index: 1, 2, 3, 4
                        val isSelected = selectedDiagnosisTab == tabIndex
                        val textColor = if (isSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B)
                        
                        // Column: text above separator, indicator aligned with separator bottom
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .wrapContentWidth()
                                .padding(horizontal = 8.dp)
                                .height(tabAreaHeight)
                        ) {
                            // Text area: from top (y: 260dp) to separator line (y: 319dp) = 59dp
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(textAreaHeight), // Space above separator line
                                contentAlignment = Alignment.Center // Center text vertically in this area
                            ) {
                                Text(
                                    text = text,
                                    modifier = Modifier
                                        .wrapContentWidth()
                                        .height(tabHeight)
                                        .pointerInput(tabIndex) {
                                            detectTapGestures {
                                                selectedDiagnosisTab = tabIndex
                                            }
                                        },
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = textColor,
                                        fontWeight = FontWeight(400),
                                        fontSize = ReportDetailsScreenFontSizes.fontSize22,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Center
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Visible
                                )
                            }
                            
                            // Indicator area: from separator line (y: 319dp) to bottom (y: 380dp) = 61dp
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(4.dp)) // From separator top (319dp) to indicator top (315dp) = 4dp
                                Box(
                                    modifier = Modifier
                                        .width(30.dp)
                                        .height(6.dp)
                                        .background(Color(0xFFDC8A00))
                                )
                                Spacer(modifier = Modifier.height(51.dp)) // From indicator bottom (321dp) to Tab area bottom (380dp) = 59dp, but we used 4dp+6dp=10dp, so 61dp-10dp=51dp
                            } else {
                                Spacer(modifier = Modifier.height(61.dp)) // Maintain height for unselected tabs
                            }
                        }
                    }
                }
                
                // Right arrow button: right edge of separator line area
                if (canScrollRight) {
                    Box(
                        modifier = Modifier
                            .offset(x = 972.dp, y = tabAreaTop) // 412 + 560 = 972dp
                            .width(20.dp)
                            .height(textAreaHeight) // Same height as text area for alignment
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    coroutineScope.launch {
                                        val currentScroll = tabScrollState.value
                                        val targetScroll = ((currentScroll + scrollAmountPx).coerceAtMost(tabScrollState.maxValue.toFloat())).toInt()
                                        tabScrollState.animateScrollTo(targetScroll)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center // Arrow vertically centered in text area
                    ) {
                        Text(
                            text = "›",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }

                // 4.5. 矩形分隔线：调整位置以匹配新的Tab高度（y: 319dp = 260dp + 59dp，再向上移动8dp）
                Box(
                    modifier = Modifier
                        .offset(x = 422.dp, y = separatorTop) // y: 319dp (separator top，再向上移动8dp)
                        .width(560.dp)
                        .height(2.dp)
                        .background(Color(0xFFF0E9D5))
                )

                // 5. 固定显示内容
                // 图片tongue_shape.png：width: 160px, height: 150px, top: 343px, left: 112px
                Image(
                    painter = painterResource(id = R.drawable.tongue_shape),
                    contentDescription = "Tongue Shape Image",
                    modifier = Modifier
                        .offset(x = 112.dp, y = 343.dp)
                        .width(160.dp)
                        .height(150.dp),
                    contentScale = ContentScale.Fit
                )

                // 标签
                // 舌色：top: 380px, left: 64px
                Text(
                    text = "Tongue Color",
                    modifier = Modifier
                        .offset(x = 43.dp, y = 330.dp)
                        .width(100.dp)
                        .height(21.dp),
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
                    text = "Fur Color",
                    modifier = Modifier
                        .offset(x = 252.dp, y = 330.dp)
                        .width(100.dp)
                        .height(21.dp),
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
                    text = "Tongue Shape",
                    modifier = Modifier
                        .offset(x = 43.dp, y = 460.dp)
                        .width(100.dp)
                        .height(21.dp),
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
                    text = "Fur Quality",
                    modifier = Modifier
                        .offset(x = 252.dp, y = 460.dp)
                        .width(100.dp)
                        .height(21.dp),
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
                                        // Tab按钮：增加宽度和高度以确保文字完全显示
                                        // width: 从95dp增加到120dp, height: 从30dp增加到40dp, border-radius: 20dp
                                        Box(
                                            modifier = Modifier
                                                .width(120.dp)
                                                .height(40.dp)
                                                .background(
                                                    color = if (isSelected) Color(0xFFDC8A00) else Color(
                                                        0xFFF0E9D5
                                                    ),
                                                    shape = RoundedCornerShape(20.dp)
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
                                                modifier = Modifier
                                                    .wrapContentWidth()
                                                    .padding(horizontal = 8.dp),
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
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Visible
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

                        // Text content area: scrollable with adaptive height
                        // Content area: starts at y: 410dp, width: 560dp, height: 130dp (scrollable)
                        Box(
                            modifier = Modifier
                                .offset(x = 422.dp, y = 410.dp)
                                .width(560.dp)
                                .height(130.dp) // Fixed height for scrollable area (background bottom: 570dp, text starts at 410dp, available height: 160dp, set to 130dp for safety margin)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                // Text content: type：explain - use wrapContentHeight for adaptive height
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
                                        lineHeight = 20.sp
                                    )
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
                    // Traditional Medicine Tab button: centered in container
                    // Container width: 940dp, Tab widths: 300dp + 200dp = 500dp
                    // First Tab left: (940 - 500) / 2 = 220dp (relative to Box)
                    val isMedicineSelected = selectedSuggestionTab == 0
                    Text(
                        text = "Traditional Medicine",
                        modifier = Modifier
                            .offset(x = 220.dp, y = 10.dp) // Centered: (940 - 500) / 2 = 220dp, top: 170px - 160px = 10px
                            .width(300.dp)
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

                    // Dietary Therapy Tab button: centered in container, next to Traditional Medicine
                    val isFoodSelected = selectedSuggestionTab == 1
                    Text(
                        text = "Dietary Therapy",
                        modifier = Modifier
                            .offset(x = 520.dp, y = 10.dp) // Next to first tab: 220 + 300 = 520dp, top: 170px - 160px = 10px
                            .width(200.dp)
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
                            0 -> 220.dp + 300.dp / 2 - 30.dp / 2 // Traditional Medicine: left: 220dp, width: 300dp
                            1 -> 520.dp + 200.dp / 2 - 30.dp / 2 // Dietary Therapy: left: 520dp, width: 200dp
                            else -> 220.dp + 300.dp / 2 - 30.dp / 2
                        }
                    }

                    Box(
                        modifier = Modifier
                            .offset(x = indicatorLeft, y = 44.dp) // Below tab buttons: top: 204px - 160px = 44px (relative to Box)
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )

                    // 分割线：宽度与Tab范围一致，width: 500px (覆盖两个Tab), height: 2px, top: 208px
                    Box(
                        modifier = Modifier
                            .offset(x = 220.dp, y = 48.dp) // Start from first Tab left: 220dp, top: 208px - 160px = 48px (relative to Box)
                            .width(500.dp) // Width matches Tab range: 300dp + 200dp = 500dp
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
                                            text = "Dietary Therapy Suggestion:\n$it",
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
                                                    text = "Good",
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
                                                    text = "Avoid",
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
                        text = "Loading...",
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
            val errorMsg = uiState.error ?: "Unknown Error"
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
                        text = "Load Failed",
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
