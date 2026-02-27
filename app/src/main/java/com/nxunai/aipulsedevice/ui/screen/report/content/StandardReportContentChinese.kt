package com.nxunai.aipulsedevice.ui.screen.report.content

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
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
import com.nxunai.aipulsedevice.data.model.*
import com.nxunai.aipulsedevice.ui.screen.ReportScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.report.common.PaginationControls
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenStrings
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemStyleConfig
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemType
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.viewmodel.ReportViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * 标准报告内容组件（中文版）
 * 用于舌诊、面诊、脉诊、穴位识别这4种类型
 * 中英文完全分离，可直接修改图片、布局等，无需复杂配置
 */
@Composable
fun StandardReportContentChinese(
    reportType: ReportItemType,
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    onViewTongueResultClick: ((appointNo: String) -> Unit)? = null,
    onViewFaceResultClick: ((faceId: String) -> Unit)? = null,
    onViewPulseResultClick: ((appointNo: String) -> Unit)? = null,
    onViewAcupointResultClick: ((appointNo: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val reportViewModel: ReportViewModel = viewModel(
        factory = AppViewModelFactory.createReportViewModel(context)
    )

    when (reportType) {
        ReportItemType.TongueDiagnosis -> {
            TongueReportContentChinese(
                strings = strings,
                styleConfig = styleConfig,
                reportViewModel = reportViewModel,
                onViewTongueResultClick = onViewTongueResultClick
            )
        }
        ReportItemType.FaceDiagnosis -> {
            FaceReportContentChinese(
                strings = strings,
                styleConfig = styleConfig,
                reportViewModel = reportViewModel,
                onViewFaceResultClick = onViewFaceResultClick
            )
        }
        ReportItemType.PulseDiagnosis -> {
            PulseReportContentChinese(
                strings = strings,
                styleConfig = styleConfig,
                reportViewModel = reportViewModel,
                onViewPulseResultClick = onViewPulseResultClick
            )
        }
        ReportItemType.AcupointRecognition -> {
            AcupointReportContentChinese(
                strings = strings,
                styleConfig = styleConfig,
                reportViewModel = reportViewModel,
                onViewAcupointResultClick = onViewAcupointResultClick
            )
        }
        else -> {}
    }
}

@Composable
private fun TongueReportContentChinese(
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    reportViewModel: ReportViewModel,
    onViewTongueResultClick: ((appointNo: String) -> Unit)? = null
) {
    // ========== 【步骤1：获取加载状态】 ==========
    // 通过 collectAsState() 监听 ViewModel 中的 StateFlow，当 isLoading 状态变化时自动触发重组
    // uiState 包含：isLoading、tongueList、error、total、currentPage 等状态
    val uiState by reportViewModel.tongueUiState.collectAsState()
    val customFontFamily = AppFontFamily
    
    // ========== 【步骤2：触发数据加载】 ==========
    // LaunchedEffect(Unit) 在组件首次组合时执行一次
    // 调用 ViewModel 的 fetchTongueList() 方法，该方法会：
    //   1. 设置 isLoading = true（在 ViewModel 中）
    //   2. 发起网络请求
    //   3. 请求完成后设置 isLoading = false，并更新 tongueList
    LaunchedEffect(Unit) {
        reportViewModel.fetchTongueList(curPage = 1, pageSize = 9)
    }
    
    // ========== 【步骤3：同步数据到本地列表】 ==========
    // 当 ViewModel 中的 tongueList 更新时，同步到本地的 reportDataList
    val reportDataList = remember { mutableStateListOf<TongueItem>() }
    LaunchedEffect(uiState.tongueList) {
        reportDataList.clear()
        reportDataList.addAll(uiState.tongueList)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp, start = 20.dp, end = 25.dp)
    ) {
        // ========== 【步骤4：判断是否显示加载动画】 ==========
        // 条件：isLoading = true 且 reportDataList 为空
        // 这个条件确保：
        //   - 只在首次加载或刷新时显示（有数据时不显示，避免覆盖已有内容）
        //   - 当 isLoading 变为 false 时，自动切换到显示数据列表
        if (uiState.isLoading && reportDataList.isEmpty()) {
            // ========== 【步骤5：外层容器 - 居中布局】 ==========
            // Box 填充整个可用空间，contentAlignment = Center 使内容居中
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center  // 内容居中对齐
            ) {
                // ========== 【步骤6：垂直布局容器】 ==========
                // Column 垂直排列转圈圈和文字
                // horizontalAlignment = CenterHorizontally：水平居中
                // verticalArrangement = spacedBy(16.dp)：垂直方向间距16dp
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)  // 转圈圈和文字之间的间距
                ) {
                    // ========== 【步骤7：转圈圈组件 - CircularProgressIndicator】 ==========
                    // 这是 Material3 提供的圆形进度指示器组件
                    // 它会自动旋转，无需手动控制动画
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),      // 尺寸：40dp × 40dp
                        color = Color(0xFF4D2D1B),             // 颜色：深棕色（与主题色一致）
                        strokeWidth = 3.dp                    // 线条粗细：3dp
                    )
                    // ========== 【步骤8：加载文字提示】 ==========
                    Text(
                        text = "加载中...",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),         // 文字颜色：深棕色
                            fontWeight = FontWeight(400),      // 字体粗细：正常
                            fontSize = ReportScreenFontSizes.fontSize16  // 字体大小：16sp
                        )
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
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
                    items(reportDataList) { tongueItem ->
                        StandardReportItemChinese(
                            reportType = ReportItemType.TongueDiagnosis,
                            viewReportText = strings.viewReport,
                            styleConfig = styleConfig,
                            tongueItem = tongueItem,
                            onViewDetailClick = { appointNo ->
                                onViewTongueResultClick?.invoke(appointNo)
                            }
                        )
                    }
                }
            }
        }
        // 只在有数据时显示分页控件（避免空数据时显示）
        if (!uiState.isLoading && reportDataList.isNotEmpty()) {
            PaginationControls(
                strings = strings,
                currentPage = uiState.currentPage,
                totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1,
                onPreviousPage = {
                    if (uiState.currentPage > 1) {
                        reportViewModel.fetchTongueList(curPage = uiState.currentPage - 1, pageSize = 9)
                    }
                },
                onNextPage = {
                    val totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1
                    if (uiState.currentPage < totalPages) {
                        reportViewModel.fetchTongueList(curPage = uiState.currentPage + 1, pageSize = 9)
                    }
                }
            )
        }
    }
}

@Composable
private fun FaceReportContentChinese(
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    reportViewModel: ReportViewModel,
    onViewFaceResultClick: ((faceId: String) -> Unit)? = null
) {
    val uiState by reportViewModel.faceUiState.collectAsState()
    val customFontFamily = AppFontFamily
    LaunchedEffect(Unit) {
        reportViewModel.fetchFaceList(curPage = 1, pageSize = 9)
    }
    val reportDataList = remember { mutableStateListOf<FaceItem>() }
    LaunchedEffect(uiState.faceList) {
        reportDataList.clear()
        reportDataList.addAll(uiState.faceList)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp, start = 20.dp, end = 25.dp)  // Box padding: top 20.dp, left 20.dp, right 25.dp
    ) {
        // 加载状态：显示加载中提示
        if (uiState.isLoading && reportDataList.isEmpty()) {
            // 保留卡片区域空间，显示加载中提示
            Box(
                modifier = Modifier.fillMaxSize(),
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
            // 使用网格布局：3列，每页最多9个
            // 剩余宽度：800 - 20 - 25 = 755.dp，卡片自动平分，间距8.dp
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),  // 卡片间距8.dp
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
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
                    items(reportDataList) { faceItem ->
                        StandardReportItemChinese(
                            reportType = ReportItemType.FaceDiagnosis,
                            viewReportText = strings.viewReport,
                            styleConfig = styleConfig,
                            faceItem = faceItem,
                            onViewReportClick = { faceId ->
                                onViewFaceResultClick?.invoke(faceId)
                            }
                        )
                    }
                }
            }
        }
        // 只在有数据时显示分页控件（避免空数据时显示）
        if (!uiState.isLoading && reportDataList.isNotEmpty()) {
            PaginationControls(
                strings = strings,
                currentPage = uiState.currentPage,
                totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1,
                onPreviousPage = {
                    if (uiState.currentPage > 1) {
                        reportViewModel.fetchFaceList(curPage = uiState.currentPage - 1, pageSize = 9)
                    }
                },
                onNextPage = {
                    val totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1
                    if (uiState.currentPage < totalPages) {
                        reportViewModel.fetchFaceList(curPage = uiState.currentPage + 1, pageSize = 9)
                    }
                }
            )
        }
    }
}

@Composable
private fun PulseReportContentChinese(
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    reportViewModel: ReportViewModel,
    onViewPulseResultClick: ((appointNo: String) -> Unit)? = null
) {
    val uiState by reportViewModel.pulseUiState.collectAsState()
    val customFontFamily = AppFontFamily
    LaunchedEffect(Unit) {
        reportViewModel.fetchPulseList(curPage = 1, pageSize = 9)
    }
    val reportDataList = remember { mutableStateListOf<PulseItem>() }
    LaunchedEffect(uiState.pulseList) {
        reportDataList.clear()
        reportDataList.addAll(uiState.pulseList)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp, start = 20.dp, end = 25.dp)  // Box padding: top 20.dp, left 20.dp, right 25.dp
    ) {
        // 加载状态：显示加载中提示
        if (uiState.isLoading && reportDataList.isEmpty()) {
            // 保留卡片区域空间，显示加载中提示
            Box(
                modifier = Modifier.fillMaxSize(),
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
            // 使用网格布局：3列，每页最多9个
            // 剩余宽度：800 - 20 - 25 = 755.dp，卡片自动平分，间距8.dp
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),  // 卡片间距8.dp
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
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
                    items(reportDataList) { pulseItem ->
                        StandardReportItemChinese(
                            reportType = ReportItemType.PulseDiagnosis,
                            viewReportText = strings.viewReport,
                            styleConfig = styleConfig,
                            pulseItem = pulseItem,
                            onViewDetailClick = { appointNo ->
                                onViewPulseResultClick?.invoke(appointNo)
                            }
                        )
                    }
                }
            }
        }
        // 只在有数据时显示分页控件（避免空数据时显示）
        if (!uiState.isLoading && reportDataList.isNotEmpty()) {
            PaginationControls(
                strings = strings,
                currentPage = uiState.currentPage,
                totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1,
                onPreviousPage = {
                    if (uiState.currentPage > 1) {
                        reportViewModel.fetchPulseList(curPage = uiState.currentPage - 1, pageSize = 9)
                    }
                },
                onNextPage = {
                    val totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1
                    if (uiState.currentPage < totalPages) {
                        reportViewModel.fetchPulseList(curPage = uiState.currentPage + 1, pageSize = 9)
                    }
                }
            )
        }
    }
}

@Composable
private fun AcupointReportContentChinese(
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    reportViewModel: ReportViewModel,
    onViewAcupointResultClick: ((appointNo: String) -> Unit)? = null
) {
    val uiState by reportViewModel.acupointUiState.collectAsState()
    val customFontFamily = AppFontFamily
    LaunchedEffect(Unit) {
        reportViewModel.fetchAcupointList(curPage = 1, pageSize = 9)
    }
    val reportDataList = remember { mutableStateListOf<AcupointResultInfo>() }
    LaunchedEffect(uiState.acupointList) {
        reportDataList.clear()
        reportDataList.addAll(uiState.acupointList)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp, start = 20.dp, end = 25.dp)  // Box padding: top 20.dp, left 20.dp, right 25.dp
    ) {
        // 加载状态：显示加载中提示
        if (uiState.isLoading && reportDataList.isEmpty()) {
            // 保留卡片区域空间，显示加载中提示
            Box(
                modifier = Modifier.fillMaxSize(),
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
            // 使用网格布局：3列，每页最多9个
            // 剩余宽度：800 - 20 - 25 = 755.dp，卡片自动平分，间距8.dp
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),  // 卡片间距8.dp
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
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
                    items(reportDataList) { acupointItem ->
                        StandardReportItemChinese(
                            reportType = ReportItemType.AcupointRecognition,
                            viewReportText = strings.viewReport,
                            styleConfig = styleConfig,
                            acupointItem = acupointItem,
                            onViewDetailClick = { appointNo ->
                                onViewAcupointResultClick?.invoke(appointNo)
                            }
                        )
                    }
                }
            }
        }
        // 只在有数据时显示分页控件（避免空数据时显示）
        if (!uiState.isLoading && reportDataList.isNotEmpty()) {
            PaginationControls(
                strings = strings,
                currentPage = uiState.currentPage,
                totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1,
                onPreviousPage = {
                    if (uiState.currentPage > 1) {
                        reportViewModel.fetchAcupointList(curPage = uiState.currentPage - 1, pageSize = 9)
                    }
                },
                onNextPage = {
                    val totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1
                    if (uiState.currentPage < totalPages) {
                        reportViewModel.fetchAcupointList(curPage = uiState.currentPage + 1, pageSize = 9)
                    }
                }
            )
        }
    }
}

/**
 * 标准报告项组件（中文版）
 * 使用相对布局 - 所有元素相对于卡片容器定位
 */
@Composable
private fun StandardReportItemChinese(
    reportType: ReportItemType,
    viewReportText: String,
    styleConfig: ReportItemStyleConfig,
    tongueItem: TongueItem? = null,
    faceItem: FaceItem? = null,
    pulseItem: PulseItem? = null,
    acupointItem: AcupointResultInfo? = null,
    onViewDetailClick: ((appointNo: String) -> Unit)? = null,
    onViewReportClick: ((faceId: String) -> Unit)? = null
) {
    val customFontFamily = AppFontFamily

    // 根据类型获取显示文本和时间
    var displayText = ""
    var createTime = ""
    var itemId = ""
    var appointNo = ""
    var faceId = ""
    
    when (reportType) {
        ReportItemType.TongueDiagnosis -> {
            tongueItem?.let {
                displayText = it.explanation ?: ""
                createTime = it.createTime ?: ""
                itemId = it.id
                appointNo = it.appointNo
                faceId = ""
            }
        }
        ReportItemType.FaceDiagnosis -> {
            faceItem?.let {
                displayText = it.complexionBaseExplain ?: ""
                createTime = it.createTime ?: ""
                itemId = it.id
                appointNo = ""
                faceId = it.faceId
            }
        }
        ReportItemType.PulseDiagnosis -> {
            pulseItem?.let {
                displayText = it.sRes?.replace("\n", " ") ?: ""
                createTime = it.createTime ?: ""
                itemId = it.id
                appointNo = it.appointNo
                faceId = ""
            }
        }
        ReportItemType.AcupointRecognition -> {
            acupointItem?.let {
                displayText = it.bodyInfo?.bodyName ?: ""
                createTime = it.createTime ?: ""
                itemId = it.id
                appointNo = it.appointNo
                faceId = ""
            }
        }
        else -> {}
    }

    if (displayText.isNotEmpty() || createTime.isNotEmpty()) {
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
                        .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 5.dp)  // 减少底部padding，让按钮往上移动
                ) {
                    // 标题文字：在高度内居中显示，字体稍大一些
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
                            lineHeight = ReportScreenFontSizes.fontSize16 * 1.2f  // 对应调整行高
                        )
                    }

                    // 标题和时间之间的间距：5dp
                    Spacer(modifier = Modifier.height(5.dp))

                    // 时间文字：增加宽度以显示完整
                    Text(
                        text = createTime,
                        modifier = Modifier
                            .width(200.dp)  // 增加宽度，确保时间显示完整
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
                            .width(170.dp)  // 增加按钮宽度：从160.dp增加到170.dp
                            .height(50.dp)  // 增加按钮高度，利用剩余空间
                            .pointerInput(itemId) {
                                detectTapGestures {
                                    when (reportType) {
                                        ReportItemType.TongueDiagnosis -> {
                                            if (appointNo.isNotEmpty()) {
                                                Log.d("StandardReportItemChinese", "点击查看详情: $appointNo")
                                                onViewDetailClick?.invoke(appointNo)
                                            }
                                        }
                                        ReportItemType.FaceDiagnosis -> {
                                            if (faceId.isNotEmpty()) {
                                                onViewReportClick?.invoke(faceId)
                                            }
                                        }
                                        ReportItemType.PulseDiagnosis -> {
                                            if (appointNo.isNotEmpty()) {
                                                Log.d("StandardReportItemChinese", "点击查看详情: $appointNo")
                                                onViewDetailClick?.invoke(appointNo)
                                            }
                                        }
                                        ReportItemType.AcupointRecognition -> {
                                            if (appointNo.isNotEmpty()) {
                                                Log.d("StandardReportItemChinese", "点击查看报告: $appointNo")
                                                onViewDetailClick?.invoke(appointNo)
                                            }
                                        }
                                        else -> {}
                                    }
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
                                fontFamily = customFontFamily,  // 使用 hyxuansong_75j.ttf 字体
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp,  // 字体大小：16px
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Center  // 居中显示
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

