package com.nxunai.aipulsedevice.ui.screen.report.content

import android.app.DatePickerDialog
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.data.model.ReportItem
import com.nxunai.aipulsedevice.ui.screen.ReportScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenStrings
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemStyleConfig
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.viewmodel.ReportViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * 三合一报告内容（中文版）
 */
@Composable
fun ThreeInOneReportContentChinese(
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val reportViewModel: ReportViewModel = viewModel(
        factory = AppViewModelFactory.createReportViewModel(context)
    )
    val uiState by reportViewModel.reportUiState.collectAsState()
    val customFontFamily = AppFontFamily

    val calendar = Calendar.getInstance()
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val searchText = remember(selectedDate) {
        selectedDate?.let { dateFormat.format(it) } ?: ""
    }

    val currentQueryDate = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        reportViewModel.fetchReportList(curPage = 1, pageSize = 6, date = null)
    }

    val reportDataList = remember { mutableStateListOf<ReportItem>() }
    LaunchedEffect(uiState.reportList) {
        reportDataList.clear()
        reportDataList.addAll(uiState.reportList)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 搜索输入框
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = 15.dp)
                .width(220.dp)
                .padding(top = 3.dp)
                .height(40.dp)  // 增大高度：从30.dp增加到40.dp
                .border(1.dp, Color(0xFFC48C8C), RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFFFFF), RoundedCornerShape(5.dp))
            )

            Box(
                modifier = Modifier
                    .offset(x = 10.dp, y = 0.dp)
                    .width(200.dp)
                    .height(40.dp)  // 增大高度：从30.dp增加到40.dp
                    .pointerInput(Unit) {
                        detectTapGestures {
                            showDatePicker = true
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchText.isEmpty()) {
                    Text(
                        text = strings.selectDate,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFFB2998A),
                            fontWeight = FontWeight(400),
                            fontSize = ReportScreenFontSizes.fontSize14,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Left
                        )
                    )
                } else {
                    Text(
                        text = searchText,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = ReportScreenFontSizes.fontSize14,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Left
                        )
                    )
                }
            }

            LaunchedEffect(showDatePicker) {
                if (showDatePicker) {
                    val datePickerDialog = DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            val newCalendar = Calendar.getInstance()
                            newCalendar.set(year, month, dayOfMonth)
                            selectedDate = newCalendar.time
                            showDatePicker = false
                            val selectedDateStr = dateFormat.format(newCalendar.time)
                            currentQueryDate.value = selectedDateStr
                            Log.d("ThreeInOneReportContent", "选择日期: $selectedDateStr")
                            reportViewModel.fetchReportList(
                                curPage = 1,
                                pageSize = 6,
                                date = selectedDateStr
                            )
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    datePickerDialog.setOnCancelListener {
                        showDatePicker = false
                    }
                    datePickerDialog.setOnDismissListener {
                        showDatePicker = false
                    }
                    datePickerDialog.show()
                }
            }
        }

        // 查询按钮
        Box(
            modifier = Modifier
                .offset(x = 250.dp, y = 15.dp)
                .padding(top = 3.dp)
                .width(80.dp)
                .height(40.dp)  // 增大高度：从30.dp增加到40.dp
                .pointerInput(searchText) {
                    detectTapGestures {
                        val queryDate = if (searchText.isNotEmpty()) searchText else null
                        currentQueryDate.value = queryDate
                        Log.d("ThreeInOneReportContent", "点击查询按钮，日期: $queryDate")
                        reportViewModel.fetchReportList(
                            curPage = 1,
                            pageSize = 6,
                            date = queryDate
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.btn_ok),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            // 按钮文字：在按钮图片内居中显示
            Text(
                text = strings.query,
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize16,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 重置按钮
        Box(
            modifier = Modifier
                .offset(x = 340.dp, y = 15.dp)
                .padding(top = 3.dp)
                .width(80.dp)
                .height(40.dp)  // 增大高度：从30.dp增加到40.dp
                .pointerInput(Unit) {
                    detectTapGestures {
                        selectedDate = null
                        currentQueryDate.value = null
                        Log.d("ThreeInOneReportContent", "点击重置按钮，清除日期参数")
                        reportViewModel.fetchReportList(
                            curPage = 1,
                            pageSize = 6,
                            date = null
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.btn_ok),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            // 按钮文字：在按钮图片内居中显示
            Text(
                text = strings.reset,
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize16,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 渲染列表项（使用网格布局：3列，每页最多6个）
        Column(
            modifier = Modifier
                .offset(x = 0.dp, y = 60.dp)  // 为日期选择区域留出空间
                .fillMaxWidth()
                .padding(top = 20.dp, start = 20.dp, end = 25.dp)
        ) {
            // 加载状态：显示加载中提示
            if (uiState.isLoading && reportDataList.isEmpty()) {
                // 保留卡片区域空间，显示加载中提示
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),  // 预留2行卡片的高度空间
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = Color(0xFF4D2D1B),
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "加载中...",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportScreenFontSizes.fontSize16
                            )
                        )
                    }
                }
            } else {
                // 卡片网格：只占据实际内容空间（2行，每行3个）
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),  // 卡片间距8.dp
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.wrapContentHeight()  // 只占据实际内容高度，不填充剩余空间
                ) {
                    if (reportDataList.isEmpty()) {
                        // 空数据占位符：占据整个网格区域
                        item(span = { GridItemSpan(3) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "暂无数据",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF999999),
                                        fontWeight = FontWeight(400),
                                        fontSize = ReportScreenFontSizes.fontSize16
                                    )
                                )
                            }
                        }
                    } else {
                        items(reportDataList) { reportItem ->
                            ThreeInOneReportItemChinese(
                                reportPrefix = strings.reportPrefix,
                                viewReportText = strings.viewReport,
                                styleConfig = styleConfig,
                                data = reportItem,
                                onViewReportDetailClick = onViewReportDetailClick
                            )
                        }
                    }
                }
            }
            
            // 分页控件：紧跟在卡片后面，使用相对定位
            // 只在有数据时显示分页控件（避免加载时位置跳动）
            if (!uiState.isLoading && reportDataList.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)  // 卡片和分页控件之间的间距
                        .height(50.dp),  // 给分页控件足够的空间
                    contentAlignment = Alignment.Center
                ) {
                    // 使用相对定位的分页组件（不使用绝对 offset）
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 上一页按钮
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(30.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        if (uiState.currentPage > 1) {
                                            reportViewModel.fetchReportList(
                                                curPage = uiState.currentPage - 1,
                                                pageSize = 6,
                                                date = currentQueryDate.value
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.report_previous_bu),
                                contentDescription = strings.previousPage,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(43.dp))  // 上一页和数字之间的间距
                        
                        // 页面数字
                        Text(
                            text = "${uiState.currentPage}",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportScreenFontSizes.fontSize22
                            )
                        )
                        
                        Spacer(modifier = Modifier.width(43.dp))  // 数字和下一页之间的间距
                        
                        // 下一页按钮
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(30.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        val totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1
                                        if (uiState.currentPage < totalPages) {
                                            reportViewModel.fetchReportList(
                                                curPage = uiState.currentPage + 1,
                                                pageSize = 6,
                                                date = currentQueryDate.value
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.report_next_bu),
                                contentDescription = strings.nextPage,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 三合一报告项组件（中文版）
 * 使用相对布局 - 所有元素相对于卡片容器定位，参考舌诊卡片样式
 */
@Composable
private fun ThreeInOneReportItemChinese(
    reportPrefix: String,
    viewReportText: String,
    styleConfig: ReportItemStyleConfig,
    data: ReportItem? = null,
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val customFontFamily = AppFontFamily

    data?.let { reportItem ->
        val displayText = reportPrefix + reportItem.id
        if (displayText.isNotEmpty() || reportItem.createTime?.isNotEmpty() == true) {
            // 卡片容器：使用 Column 布局，所有元素自然排列
            Column(
                modifier = Modifier.fillMaxWidth(),  // 自动填充网格列宽度
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 卡片背景区域
                Box(modifier = Modifier.height(130.dp)) {
                    // 背景图片
                    Image(
                        painter = painterResource(id = R.drawable.report_bg_xiao),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    // 卡片内容区域：使用 Column 垂直排列
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 5.dp)
                    ) {
                        // 标题文字
                        Box(
                            modifier = Modifier
                                .width(styleConfig.titleWidth)
                                .height(styleConfig.titleHeight),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = displayText,
                                modifier = Modifier.fillMaxWidth(),
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = ReportScreenFontSizes.fontSize16,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left
                                ),
                                maxLines = styleConfig.titleMaxLines,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = ReportScreenFontSizes.fontSize16 * 1.2f
                            )
                        }

                        // 标题和时间之间的间距：5dp
                        Spacer(modifier = Modifier.height(5.dp))

                        // 时间文字
                        Text(
                            text = reportItem.createTime ?: "",
                            modifier = Modifier
                                .width(200.dp)
                                .height(styleConfig.timeHeight),
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFFB2998A),
                                fontWeight = FontWeight(400),
                                fontSize = ReportScreenFontSizes.fontSize14,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Left
                            ),
                            maxLines = styleConfig.timeMaxLines,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = ReportScreenFontSizes.fontSize14 * 1.2f
                        )

                        // 剩余空间给按钮（使用weight自动填充）
                        Spacer(modifier = Modifier.weight(1f))

                        // 按钮：图片和文字都在按钮容器内
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(170.dp)
                                .height(50.dp)
                                .pointerInput(reportItem.id) {
                                    detectTapGestures {
                                        Log.d("ThreeInOneReportItemChinese", "点击查看报告: ${reportItem.id}")
                                        onViewReportDetailClick(reportItem.id)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // 按钮背景图片
                            Image(
                                painter = painterResource(id = R.drawable.btn_ok),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            // 按钮文字：在按钮图片内居中显示
                            Text(
                                text = viewReportText,
                                modifier = Modifier.width(91.dp),
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
