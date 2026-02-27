package com.nxunai.aipulsedevice.ui.screen.facediagnosisresult

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/**
 * 面诊结果页面（中文）
 */
@Composable
fun FaceDiagnosisResultScreenChinese(
    faceId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.FaceResultViewModel = viewModel(
        factory = AppViewModelFactory.createFaceResultViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val customFontFamily = AppFontFamily

    // 当前显示的内容类型：0=诊断结果，1=调理建议
    var currentContentType by remember { mutableStateOf(0) }
    
    // 检测结果部分的 Tab 选择：0=结果分析，1=病理意义
    var selectedDetectionTab by remember { mutableStateOf(0) }
    
    // 眼色部分的 Tab 选择：0=结果解析，1=病理意义
    var selectedEyeTab by remember { mutableStateOf(0) }
    
    // 调理建议Tab选择：0=中医, 1=食疗
    var selectedSuggestionTab by remember { mutableStateOf(0) } // 默认选中"中医"

    // 页面进入时获取数据
    LaunchedEffect(faceId) {
        if (faceId.isNotEmpty()) {
            // ViewModel 方法内部会设置 isLoading = true
            viewModel.fetchFaceDiagnosisResult(faceId)
        }
    }

    // 判断是否应该显示加载状态：正在加载 或 没有数据且没有错误（初始状态）
    val shouldShowLoading = uiState.isLoading || (uiState.result == null && uiState.error == null)

    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：与首页一致
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "背景图",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 内容背景图：pulse_result_bg，位置 top: 140px, left: 12px, width: 1000px, height: 440px
        val resultBgPainter = painterResource(id = R.drawable.tongue_result_bg)
        Image(
            painter = resultBgPainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 12.dp, y = 140.dp)
                .width(1000.dp)
                .height(440.dp),
            contentScale = ContentScale.None
        )

        // 根据内容类型显示不同的布局（只在非loading且无错误且有数据时显示）
        if (!shouldShowLoading && uiState.error == null && uiState.result != null) {
            // Tab 按钮区域
            // 诊断结果 tab 按钮
            val isDiagnosisSelected = currentContentType == 0
            // 图片：width: 120px, height: 40px, top: 80px, left: 342px
            Box(
                modifier = Modifier
                    .offset(x = 342.dp, y = 80.dp)
                    .width(120.dp)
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
            // 文字：width: 64px, height: 22px, top: 89px, left: 370px
            Text(
                text = "表现症状",
                modifier = Modifier
                    .offset(x = 370.dp, y = 89.dp)
                    .width(64.dp)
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
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )

            // 调理建议 tab 按钮
            val isSuggestionSelected = currentContentType == 1
            // 图片：width: 120px, height: 40px, top: 80px, left: 562px
            Box(
                modifier = Modifier
                    .offset(x = 562.dp, y = 80.dp)
                    .width(120.dp)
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
            // 文字：width: 64px, height: 22px, top: 89px, left: 590px, opacity: 0.5（未选中时）
            Text(
                text = "调理建议",
                modifier = Modifier
                    .offset(x = 590.dp, y = 89.dp)
                    .width(64.dp)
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
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )

            // 内容显示区域：直接使用用户提供的坐标（相对于屏幕）
            // 背景图：top: 140dp, left: 12dp, width: 1000dp, height: 440dp
            val result = uiState.result
            
            if (currentContentType == 0) {
                // 表现症状内容区域：三列布局
                
                // 三个标题（坐标相对于屏幕）
                // 检测结果：top: 180px, left: 32px
                Text(
                    text = "检测结果",
                    modifier = Modifier
                        .offset(x = 32.dp, y = 180.dp)
                        .width(88.dp)
                        .height(30.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 22.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                
                // 肺脏：top: 180px, left: 382px
                Text(
                    text = "肺脏",
                    modifier = Modifier
                        .offset(x = 382.dp, y = 180.dp)
                        .width(44.dp)
                        .height(30.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 22.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Left
                    )
                )
                
                // 眼色：top: 180px, left: 732px
                Text(
                    text = "眼色",
                    modifier = Modifier
                        .offset(x = 732.dp, y = 180.dp)
                        .width(44.dp)
                        .height(30.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 22.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Left
                    )
                )
                
                // 两个分隔线（坐标相对于屏幕）
                // 矩形1：top: 200px, left: 336px
                Box(
                    modifier = Modifier
                        .offset(x = 336.dp, y = 200.dp)
                        .width(2.dp)
                        .height(340.dp)
                        .background(Color(0xFFF0E9D5))
                )
                
                // 矩形2：top: 200px, left: 686px
                Box(
                    modifier = Modifier
                        .offset(x = 686.dp, y = 200.dp)
                        .width(2.dp)
                        .height(340.dp)
                        .background(Color(0xFFF0E9D5))
                )
                
                // 面诊结果图片：face_result_01.jpg，位置相对于屏幕
                Image(
                    painter = painterResource(id = R.drawable.face_result_01),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = 104.dp, y = 230.dp) // 绝对位置相对于屏幕
                        .width(100.dp)
                        .height(100.dp),
                    contentScale = ContentScale.Crop
                )
                
                // 三部分内容区域
                // 第一部分：检测结果（left: 32px 到 336px，width: 304px）
                // 位置在图片下方：图片底部在 230 + 100 = 330px，添加10px间距
                Box(
                    modifier = Modifier
                        .offset(x = 32.dp, y = 340.dp) // 图片下方（230 + 100 = 330px，添加10px间距）
                        .width(304.dp) // 336px - 32px = 304px
                        .height(320.dp) // 340px - 20px = 320px
                    ) {
                    // 显示检测结果标题内容：result?.complexion?.result
                    val detectionResult = result?.complexion?.result ?: ""
                    Text(
                        text = detectionResult.ifEmpty { "暂无数据" },
                        modifier = Modifier
                            .offset(x = 78.dp, y = 0.dp) // left: 110px - 32px = 78px, top: 0px from Box
                            .width(88.dp)
                            .height(30.dp),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab 按钮：结果分析
                    // top: 371px (366px + 5px), left: 49px (相对于屏幕), Box offset: x=32dp, y=340dp
                    val isAnalysisSelected = selectedDetectionTab == 0
                    Text(
                        text = "结果分析",
                        modifier = Modifier
                            .offset(x = 17.dp, y = 31.dp) // left: 49px - 32px = 17px, top: 371px - 340px = 31px
                            .width(88.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedDetectionTab = 0
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isAnalysisSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab 按钮：病理意义
                    // top: 371px (366px + 5px), left: 180px (相对于屏幕), Box offset: x=32dp, y=340dp
                    val isHazardSelected = selectedDetectionTab == 1
                    Text(
                        text = "病理意义",
                        modifier = Modifier
                            .offset(x = 148.dp, y = 31.dp) // left: 180px - 32px = 148px, top: 371px - 340px = 31px
                            .width(88.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedDetectionTab = 1
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isHazardSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab 选中指示器：在文字底部显示矩形
                    // 根据选中的 Tab 计算 left 位置，使指示器居中在 Tab 文字下方
                    val indicatorLeft = remember(selectedDetectionTab) {
                        when (selectedDetectionTab) {
                            0 -> 17.dp + 88.dp / 2 - 30.dp / 2 // 结果分析：left: 17dp, width: 88dp
                            1 -> 148.dp + 88.dp / 2 - 30.dp / 2 // 病理意义：left: 148dp, width: 88dp
                            else -> 17.dp + 88.dp / 2 - 30.dp / 2
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorLeft, y = 53.dp) // top: 371px + 22px = 393px, relative to Box: 393 - 340 = 53dp
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )
                    
                    // Tab 分割线
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 59.dp) // 指示器下方（393px + 6px = 399px, relative to Box: 399 - 340 = 59dp）
                            .width(260.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // Tab 内容显示区域（在分割线下方，可滚动）
                    Column(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 61.dp) // 分割线下方开始
                            .width(304.dp)
                            .height(140.dp) // 剩余高度
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        val tabContent = remember(selectedDetectionTab, result) {
                            when (selectedDetectionTab) {
                                0 -> result?.complexion?.diagnosticAnalysis ?: ""
                                1 -> result?.complexion?.illnessHazard ?: ""
                                else -> ""
                            }
                        }
                        Text(
                            text = tabContent.ifEmpty { "暂无数据" },
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Left,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        )
                    }
                }
                
                // 第二部分：肺脏（left: 338px 到 686px，width: 348px，分隔线后2px开始）
                Box(
                    modifier = Modifier
                        .offset(x = 382.dp, y = 230.dp) // 标题下方20px开始，分隔线后2px
                        .width(280.dp)
                        .height(320.dp)
                    ) {
                    // 面诊结果图片：face_result_02.jpg，在肺脏部分居中
                    // Box width: 280px, image width: 100px, so image left = (280 - 100) / 2 = 90px relative to Box
                    Image(
                        painter = painterResource(id = R.drawable.face_result_02),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = 90.dp, y = 0.dp) // 在Box中水平居中：(280 - 100) / 2 = 90px
                            .width(100.dp)
                            .height(100.dp),
                        contentScale = ContentScale.Crop
                    )
                    
                    // 在图片下方显示肺脏相关内容（可滚动）
                    // 图片高度：100px，文字从110px开始（10px间距）
                    // 文字区域高度：Box高度(320dp) - 图片高度(100dp) - 间距(10dp) = 210dp
                    val lungContent = result?.complexionBaseExplain ?: ""
                    Column(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 110.dp) // 图片下方（100px + 10px间距）
                            .width(280.dp)
                            .height(210.dp) // 剩余高度用于文字区域
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = lungContent.ifEmpty { "暂无数据" },
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Left,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        )
                    }
                }
                
                // 第三部分：眼色（left: 688px 到右侧，分隔线后2px开始）
                Box(
                    modifier = Modifier
                        .offset(x = 702.dp, y = 230.dp) // 与英文版本保持一致：从230dp开始
                        .width(310.dp) // 背景图右边界(12px + 1000px = 1012px) - 702px = 310px
                        .height(320.dp) // 340px - 20px = 320px
                    ) {
                    // 面诊结果图片：face_result_03.jpg，在眼色部分居中
                    // Box width: 310px, image width: 100px, so image left = (310 - 100) / 2 = 105px relative to Box
                    Image(
                        painter = painterResource(id = R.drawable.face_result_03),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = 105.dp, y = 0.dp) // 在Box中水平居中：(310 - 100) / 2 = 105px
                            .width(100.dp)
                            .height(100.dp),
                        contentScale = ContentScale.Fit // 按比例缩放以适应边界
                    )
                    
                    // 显示眼色标题内容：result?.eye?.result
                    // 位于图片下方，居中
                    val eyeResult = result?.eye?.result ?: ""
                    Text(
                        text = eyeResult.ifEmpty { "暂无数据" },
                        modifier = Modifier
                            .offset(x = 111.dp, y = 100.dp) // 图片下方：(310 - 88) / 2 = 111px, top: 105px（从110px向上调整5px）
                            .width(88.dp)
                            .height(30.dp),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab 按钮：结果解析
                    // top: 366px, left: 709px (相对于屏幕), Box offset: x=702dp, y=230dp
                    val isAnalysisSelected = selectedEyeTab == 0
                    Text(
                        text = "结果解析",
                        modifier = Modifier
                            .offset(x = 7.dp, y = 136.dp) // left: 709px - 702px = 7px, top: 366px - 230px = 136px
                            .width(88.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedEyeTab = 0
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isAnalysisSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab 按钮：病理意义
                    // top: 366px, left: 840px (相对于屏幕), Box offset: x=702dp, y=230dp
                    val isHazardSelected = selectedEyeTab == 1
                    Text(
                        text = "病理意义",
                        modifier = Modifier
                            .offset(x = 138.dp, y = 136.dp) // left: 840px - 702px = 138px, top: 366px - 230px = 136px
                            .width(135.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedEyeTab = 1
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isHazardSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab 选中指示器：在文字底部显示矩形
                    // 根据选中的 Tab 计算 left 位置，使指示器居中在 Tab 文字下方
                    val eyeIndicatorLeft = remember(selectedEyeTab) {
                        when (selectedEyeTab) {
                            0 -> 7.dp + 88.dp / 2 - 30.dp / 2 // 结果解析：left: 7dp, width: 88dp
                            1 -> 138.dp + 135.dp / 2 - 30.dp / 2 // 病理意义：left: 138dp, width: 135dp
                            else -> 7.dp + 88.dp / 2 - 30.dp / 2
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .offset(x = eyeIndicatorLeft, y = 158.dp) // Tab按钮下方（136px + 22px = 158px）
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )
                    
                    // Tab 分割线
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 164.dp) // 指示器下方（158px + 6px = 164px）
                            .width(260.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // Tab 内容显示区域（可滚动）
                    Column(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 166.dp) // 分割线下方开始
                            .width(300.dp) // 减少10dp：310dp - 10dp = 300dp
                            .height(154.dp) // 剩余高度：320px - 166px = 154px
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        val eyeTabContent = remember(selectedEyeTab, result) {
                            when (selectedEyeTab) {
                                0 -> result?.eye?.eyeDiagnosticAnalysis ?: ""
                                1 -> result?.eye?.relatedHazards ?: ""
                                else -> ""
                            }
                        }
                        Text(
                            text = eyeTabContent.ifEmpty { "暂无数据" },
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Justify,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        )
                    }
                }
            } else {
                // 调理建议：使用Tab切换显示中医和食疗
                val contentLeft = 42.dp // 背景图left(12dp) + 30dp边距
                val contentTop = 160.dp // 背景图top(140dp) + 20dp边距
                val contentWidth = 940.dp // 背景图width(1000dp) - 左右边距(60dp)
                val contentHeight = 400.dp // 背景图height(440dp) - 上下边距(40dp)
                
                Box(
                    modifier = Modifier
                        .offset(x = contentLeft, y = contentTop)
                        .width(contentWidth)
                        .height(contentHeight)
                ) {
                    // 中医Tab按钮：width: 44px, height: 30px, top: 170px, left: 420px
                    val isMedicineSelected = selectedSuggestionTab == 0
                    Text(
                        text = "中医",
                        modifier = Modifier
                            .offset(x = 420.dp - contentLeft, y = 170.dp - contentTop)
                            .width(44.dp)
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
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // 食疗Tab按钮：width: 44px, height: 30px, top: 170px, left: 560px
                    val isFoodSelected = selectedSuggestionTab == 1
                    Text(
                        text = "食疗",
                        modifier = Modifier
                            .offset(x = 560.dp - contentLeft, y = 170.dp - contentTop)
                            .width(44.dp)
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
                            fontSize = 22.sp,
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
                            0 -> 420.dp + 44.dp / 2 - 30.dp / 2 // 中医：left: 420dp, width: 44dp
                            1 -> 560.dp + 44.dp / 2 - 30.dp / 2 // 食疗：left: 560dp, width: 44dp
                            else -> 420.dp + 44.dp / 2 - 30.dp / 2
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
                                val medicineContent = result?.suggest?.medicine ?: ""
                                Text(
                                    text = medicineContent.ifEmpty { "暂无数据" },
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
                            } else {
                                // 食疗：只显示 result.suggest.food
                                val foodContent = result?.suggest?.food ?: ""
                                Text(
                                    text = foodContent.ifEmpty { "暂无数据" },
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
                            fontSize = 18.sp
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
