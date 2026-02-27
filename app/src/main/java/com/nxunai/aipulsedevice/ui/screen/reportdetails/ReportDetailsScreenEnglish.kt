package com.nxunai.aipulsedevice.ui.screen.reportdetails

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import android.text.Html
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.ImageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.viewmodel.ChartDataPoint
import com.nxunai.aipulsedevice.ui.screen.ReportDetailsScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.TabType

/**
 * 报告详情页面（英文版本）
 */
@Composable
fun ReportDetailsScreenEnglish(
    repId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.ReportDetailsViewModel = viewModel(
        factory = AppViewModelFactory.createReportDetailsViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val customFontFamily = AppFontFamily
    
    // 当前显示的Tab：0=舌诊, 1=面诊, 2=脉诊, 3=调理建议
    var selectedTab by remember { mutableStateOf(0) }
    
    // 页面进入时获取数据
    LaunchedEffect(repId) {
        if (repId.isNotEmpty()) {
            // ViewModel 方法内部会设置 isLoading = true
            viewModel.fetchReportDetail(repId)
        }
    }
    
    // 判断是否应该显示加载状态：正在加载 或 没有数据且没有错误（初始状态）
    val shouldShowLoading = uiState.isLoading || (uiState.result == null && uiState.error == null)
    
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
                .offset(x = 12.dp, y = 140.dp)
                .width(1000.dp)
                .height(440.dp),
            contentScale = ContentScale.None
        )
        
        // 根据内容类型显示不同的布局（只在非loading且无错误且有数据时显示）
        if (!shouldShowLoading && uiState.error == null && uiState.result != null) {
            // 数据计算：只在数据加载完成后执行
            val reportData = uiState.result!!.reportDataPdf
            val tongueData = reportData?.tongue
            val faceData = reportData?.face
            val pulseData = reportData?.pulse
            
            // 舌形数据（data_type = 2）
            val tongueShapeData = remember(tongueData) {
                tongueData?.tongueShape?.filter { shape ->
                    shape.dataType != null && shape.dataType == 2
                } ?: emptyList()
            }
            
            // 苔质数据（data_type = 1）
            val tongueQualityData = remember(tongueData) {
                tongueData?.tongueShape?.filter { shape ->
                    shape.dataType != null && shape.dataType == 1
                } ?: emptyList()
            }
            
            // 调理建议内容（从脉诊的diagnosis字段获取，HTML格式）
            val suggestionContent = remember(pulseData?.diagnosis) {
                pulseData?.diagnosis?.let { html ->
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                            Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString()
                        } else {
                            @Suppress("DEPRECATION")
                            Html.fromHtml(html).toString()
                        }
                    } catch (e: Exception) {
                        html
                    }
                } ?: ""
            }
            
            // 动态生成Tab列表：根据数据是否有值来决定显示哪些Tab
            val availableTabs = remember(tongueData, faceData) {
                mutableListOf<TabType>().apply {
                    if (tongueData != null) add(TabType.TONGUE)
                    if (faceData != null) add(TabType.FACE)
                    // 脉诊和调理建议始终显示
                    add(TabType.PULSE)
                    add(TabType.SUGGESTION)
                }
            }
            
            // 初始化选中的Tab：选择第一个可用的Tab
            // 当可用Tab列表变化时，确保选中的Tab索引有效
            LaunchedEffect(availableTabs.size) {
                if (availableTabs.isNotEmpty()) {
                    if (selectedTab >= availableTabs.size) {
                        selectedTab = 0
                    }
                } else {
                    selectedTab = 0
                }
            }
            
            // Tab 按钮区域：动态显示并居中
            // 前3个Tab使用较小宽度，第4个Tab使用较大宽度，以优化布局
            val tabSpacing = 8.dp  // Tab间距
            val density = LocalDensity.current
            
            // 根据Tab类型定义不同的宽度
            val getTabWidth: (TabType) -> androidx.compose.ui.unit.Dp = { tabType ->
                when (tabType) {
                    TabType.TONGUE -> 120.dp  // 前3个Tab使用较小宽度
                    TabType.FACE -> 120.dp
                    TabType.PULSE -> 120.dp
                    TabType.SUGGESTION -> 220.dp  // 第4个Tab使用较大宽度以容纳长文字
                }
            }
            
            // 计算所有Tab的总宽度（累加每个Tab的实际宽度）
            var totalTabsWidth = 0.dp
            availableTabs.forEach { tabType ->
                totalTabsWidth = totalTabsWidth + getTabWidth(tabType)
            }
            totalTabsWidth = totalTabsWidth + tabSpacing * (availableTabs.size - 1)
            
            // 背景图：left: 12dp, width: 1000dp，计算居中位置
            val backgroundLeft = 12.dp
            val backgroundWidth = 1000.dp
            val backgroundRight = backgroundLeft + backgroundWidth
            
            // 为二维码预留空间：二维码宽度50dp + 间距10dp + 文字宽度120dp + 右边距10dp = 190dp
            val qrCodeReservedSpace = 190.dp  // 增加预留空间以包含二维码下方的文字
            
            // 计算Tab可用宽度：背景图宽度 - 左边距10dp - 二维码预留空间
            val availableWidthForTabs = backgroundWidth - 10.dp - qrCodeReservedSpace
            
            // 计算Tab起始位置：确保所有Tab都在可用宽度内，并为二维码留出空间
            val tabStartX = if (totalTabsWidth <= availableWidthForTabs) {
                // Tab总宽度在可用范围内，居中显示
                val backgroundCenter = backgroundLeft + backgroundWidth / 2
                val calculatedTabStartX = backgroundCenter - totalTabsWidth / 2
                calculatedTabStartX.coerceAtLeast(backgroundLeft + 10.dp)
            } else {
                // Tab总宽度超过可用宽度，靠左对齐，为二维码留出空间
                backgroundLeft + 10.dp
            }
            
            // 计算每个Tab的X位置（基于前一个Tab的结束位置）
            var currentX = tabStartX
            availableTabs.forEachIndexed { index, tabType ->
                val tabWidth = getTabWidth(tabType)
                val tabX = currentX
                val isSelected = selectedTab == index
                
                // 确保Tab不会超出背景图右边界，为二维码留出足够的空间
                val tabRight = tabX + tabWidth
                val maxTabRight = backgroundRight - qrCodeReservedSpace  // Tab右边界不能超过这里
                val isTabInBounds = tabRight <= maxTabRight
                
                // 更新下一个Tab的起始位置
                if (index < availableTabs.size - 1) {
                    currentX = tabRight + tabSpacing
                } else {
                    // 保存最后一个Tab的位置用于二维码计算
                    currentX = tabRight
                }
                
                if (isTabInBounds) {
                    // Tab按钮背景
                    Box(
                        modifier = Modifier
                            .offset(x = tabX, y = 80.dp)
                            .width(tabWidth)
                            .height(50.dp)
                            .pointerInput(tabType) {
                                detectTapGestures {
                                    selectedTab = index
                                }
                            }
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (isSelected) R.drawable.btn_select else R.drawable.btn_noselect
                            ),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                    
                    // Tab文字
                    val tabText = when (tabType) {
                        TabType.TONGUE -> "Tongue"
                        TabType.FACE -> "Face"
                        TabType.PULSE -> "Pulse"
                        TabType.SUGGESTION -> "Regulation Suggestion"
                    }
                    
                    // 根据文字长度计算textWidth，确保文字能完全显示（18sp字体，每个字符约10-11dp）
                    val textWidth = when (tabType) {
                        TabType.TONGUE -> 70.dp
                        TabType.FACE -> 60.dp
                        TabType.PULSE -> 70.dp
                        TabType.SUGGESTION -> 210.dp
                    }
                    
                    // 计算文字居中位置：Tab中心 - 文字宽度的一半
                    val textOffsetX = with(density) { 
                        ((tabWidth.value - textWidth.value) / 2f).toDp()
                    }
                    
                    Text(
                        text = tabText,
                        modifier = Modifier
                            .offset(x = tabX + textOffsetX, y = 94.dp)  // 调整y位置以适应50dp高度的Tab
                            .width(textWidth)
                            .height(26.dp)  // 增加文字高度以确保完全显示
                            .pointerInput(tabType) {
                                detectTapGestures {
                                    selectedTab = index
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B).copy(alpha = if (isSelected) 1f else 0.5f),
                            fontWeight = FontWeight(400),
                            fontSize = ReportDetailsScreenFontSizes.fontSize16,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Visible
                    )
                }
            }
            
            // 在调理建议Tab后面添加图片（不属于tab项）
            val downloadUrl = uiState.result?.downloadUrl
            var showDownloadImageFullScreen by remember { mutableStateOf(false) }
            val context = LocalContext.current
            val imageLoader = remember {
                ImageLoader(context)
            }
            
            if (downloadUrl != null && downloadUrl.isNotEmpty()) {
                // 计算图片位置：在最后一个Tab（调理建议）的右侧
                // 需要重新计算最后一个Tab的位置（因为Tab宽度不同）
                var lastTabX = tabStartX
                availableTabs.forEachIndexed { index, tabType ->
                    if (index < availableTabs.size - 1) {
                        lastTabX = lastTabX + getTabWidth(tabType) + tabSpacing
                    }
                }
                val lastTabWidth = getTabWidth(availableTabs.last())
                val lastTabRight = lastTabX + lastTabWidth
                
                // 计算二维码位置：最后一个Tab右侧10dp间距，但确保在背景图内
                val calculatedImageX = lastTabRight + 10.dp
                val imageX = calculatedImageX.coerceAtMost(backgroundRight - 50.dp - 10.dp) // 确保二维码+右边距在背景图内
                val imageY = 80.dp + (50.dp - 50.dp) / 2 // 垂直居中：Tab高度50dp，图片高度50dp
                
                // 图片显示区域
                Box(
                    modifier = Modifier
                        .offset(x = imageX, y = imageY)
                        .width(50.dp)
                        .height(50.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                showDownloadImageFullScreen = true
                            }
                        }
                ) {
                    SubcomposeAsyncImage(
                        model = remember(downloadUrl) {
                            ImageRequest.Builder(context)
                                .data(downloadUrl)
                                .size(Size.ORIGINAL)
                                .crossfade(200)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF0E9D5))
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Color(0xFF4D2D1B),
                                    strokeWidth = 2.dp
                                )
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF0E9D5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Image Load Failed",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontSize = ReportDetailsScreenFontSizes.fontSize10
                                    )
                                )
                            }
                        },
                        success = {
                            AsyncImage(
                                model = remember(downloadUrl) {
                                    ImageRequest.Builder(context)
                                        .data(downloadUrl)
                                        .size(Size.ORIGINAL)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                    )
                }
                
                // 在图片下方添加"扫码下载报告"文字
                // 文字居中在二维码下方：确保文字在背景图内
                val qrTextWidth = 120.dp  // 文字宽度，确保"Scan to Download Report"能完整显示
                val qrTextX = imageX + (50.dp - qrTextWidth) / 2  // 文字以二维码中心为基准居中
                val qrTextY = imageY + 50.dp + 5.dp // 图片下方5dp间距
                
                // 确保文字在背景图内
                val finalQrTextX = qrTextX.coerceIn(
                    backgroundLeft + 10.dp,
                    backgroundRight - qrTextWidth - 10.dp
                )
                
                Text(
                    text = "Scan to Download Report",
                    modifier = Modifier
                        .offset(x = finalQrTextX, y = qrTextY)
                        .width(qrTextWidth)
                        .height(22.dp),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = ReportDetailsScreenFontSizes.fontSize10,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center  // 居中显示
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Visible
                )
                
                // 全屏显示图片对话框
                if (showDownloadImageFullScreen) {
                    Dialog(
                        onDismissRequest = {
                            showDownloadImageFullScreen = false
                        },
                        properties = DialogProperties(
                            usePlatformDefaultWidth = false,
                            decorFitsSystemWindows = false
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.7f))
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        showDownloadImageFullScreen = false
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            SubcomposeAsyncImage(
                                model = remember(downloadUrl) {
                                    ImageRequest.Builder(context)
                                        .data(downloadUrl)
                                        .size(Size.ORIGINAL)
                                        .crossfade(200)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = "QR Code",
                                modifier = Modifier
                                    .width(200.dp)
                                    .height(200.dp),
                                contentScale = ContentScale.Fit,
                                loading = {
                                    Box(
                                        modifier = Modifier
                                            .width(200.dp)
                                            .height(200.dp)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color(0xFF4D2D1B),
                                            strokeWidth = 2.dp
                                        )
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .width(200.dp)
                                            .height(200.dp)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Image Load Failed",
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = Color(0xFF4D2D1B),
                                                fontSize = ReportDetailsScreenFontSizes.fontSize16
                                            )
                                        )
                                    }
                                },
                                success = {
                                    AsyncImage(
                                        model = remember(downloadUrl) {
                                            ImageRequest.Builder(context)
                                                .data(downloadUrl)
                                                .size(Size.ORIGINAL)
                                                .memoryCachePolicy(CachePolicy.ENABLED)
                                                .diskCachePolicy(CachePolicy.ENABLED)
                                                .build()
                                        },
                                        imageLoader = imageLoader,
                                        contentDescription = "QR Code",
                                        modifier = Modifier
                                            .width(200.dp)
                                            .height(200.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            )
                        }
                    }
                }
            }
            
            // 内容显示区域：在背景图内部
            // 背景图：top: 130dp, left: 12dp, width: 1000dp, height: 440dp
            // 内容区域：留出边距，在背景图内部显示
            val contentLeft = 42.dp // 背景图left(12dp) + 30dp边距
            val contentTop = 160.dp // 背景图top(130dp) + 30dp边距
            val contentWidth = 940.dp // 背景图width(1000dp) - 左右边距(60dp)
            val contentHeight = 400.dp // 背景图height(440dp) - 上下边距(40dp)
            
            // 内容显示区域：根据选中的Tab显示不同内容
            val selectedTabType = availableTabs.getOrNull(selectedTab)
            when (selectedTabType) {
                TabType.TONGUE -> {
                    // 舌诊内容
                    TongueTabContentEnglish(
                        tongueData = tongueData,
                        tongueShapeData = tongueShapeData,
                        tongueQualityData = tongueQualityData,
                        contentLeft = contentLeft,
                        contentTop = contentTop,
                        contentWidth = contentWidth,
                        contentHeight = contentHeight,
                        customFontFamily = customFontFamily
                    )
                }
                TabType.FACE -> {
                    // 面诊内容
                    FaceTabContentEnglish(
                        faceData = faceData,
                        contentLeft = contentLeft,
                        contentTop = contentTop,
                        contentWidth = contentWidth,
                        contentHeight = contentHeight,
                        customFontFamily = customFontFamily
                    )
                }
                TabType.PULSE -> {
                    // 脉诊内容
                    PulseTabContentEnglish(
                        pulseData = pulseData,
                        contentLeft = contentLeft,
                        contentTop = contentTop,
                        contentWidth = contentWidth,
                        contentHeight = contentHeight,
                        customFontFamily = customFontFamily
                    )
                }
                TabType.SUGGESTION -> {
                    // 调理建议内容
                    SuggestionTabContentEnglish(
                        suggestionContent = suggestionContent,
                        contentLeft = contentLeft,
                        contentTop = contentTop,
                        contentWidth = contentWidth,
                        contentHeight = contentHeight,
                        customFontFamily = customFontFamily
                    )
                }
                null -> {
                    // 没有选中的Tab，不显示内容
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
                            fontSize = ReportDetailsScreenFontSizes.fontSize18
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
                            fontSize = ReportDetailsScreenFontSizes.fontSize18
                        )
                    )
                    Text(
                        text = errorMsg,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = ReportDetailsScreenFontSizes.fontSize16
                        ),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }
    }
}

// 舌诊Tab内容组件
@Composable
internal fun TongueTabContentEnglish(
    tongueData: com.nxunai.aipulsedevice.data.model.ReportTongueData?,
    tongueShapeData: List<com.nxunai.aipulsedevice.data.model.ReportTongueShapeData>,
    tongueQualityData: List<com.nxunai.aipulsedevice.data.model.ReportTongueShapeData>,
    contentLeft: androidx.compose.ui.unit.Dp,
    contentTop: androidx.compose.ui.unit.Dp,
    contentWidth: androidx.compose.ui.unit.Dp,
    contentHeight: androidx.compose.ui.unit.Dp,
    customFontFamily: FontFamily
) {
    // 舌诊子Tab选择：1=舌形, 2=苔色, 3=苔质, 4=舌下络脉
    var selectedTongueTab by remember { mutableStateOf(1) }
    var selectedTongueSubTabIndex by remember { mutableStateOf(0) }
    
    val context = LocalContext.current
    
    // 创建图片列表（frontImg 和 bottomImg）
    val imageUrls = remember(tongueData?.frontImg, tongueData?.bottomImg) {
        mutableListOf<String>().apply {
            tongueData?.frontImg?.takeIf { it.isNotEmpty() }?.let { add(it) }
            tongueData?.bottomImg?.takeIf { it.isNotEmpty() }?.let { add(it) }
        }
    }
    
    // 当前显示的图片索引
    var currentImageIndex by remember { mutableStateOf(0) }
    
    // 全屏显示状态
    var showFullScreen by remember { mutableStateOf(false) }
    // 全屏模式下的图片索引（独立于预览模式的索引）
    var fullScreenIndex by remember { mutableStateOf(0) }
    
    // 当图片列表变化时，重置索引
    LaunchedEffect(imageUrls.size) {
        if (currentImageIndex >= imageUrls.size && imageUrls.isNotEmpty()) {
            currentImageIndex = 0
        }
    }
    
    // 当进入全屏时，同步当前索引
    LaunchedEffect(showFullScreen) {
        if (showFullScreen) {
            fullScreenIndex = currentImageIndex
        }
    }
    
    // ImageLoader
    val imageLoader = remember {
        ImageLoader(context)
    }
    
    Box(
        modifier = Modifier
            .offset(x = contentLeft, y = contentTop)
            .width(contentWidth)
            .height(contentHeight)
    ) {
        // Tab选择区域：使用绝对定位
        // 舌诊图片：width: 105px, height: 30px, top: 190px, left: 50px（相对于整个页面）
        // 由于Box已经偏移了contentLeft(42dp)和contentTop(160dp)，需要减去这些偏移量
        Box(
            modifier = Modifier
                .offset(x = 50.dp - contentLeft, y = 190.dp - contentTop)
                .width(280.dp)
                .height(40.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Tongue Diagnosis Image",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportDetailsScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Left
                )
            )
        }
        
        // 舌诊图片显示区域：支持切换 frontImg 和 bottomImg，固定宽高 270*270
        if (imageUrls.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .offset(x = 30.dp - contentLeft, y = 160.dp - contentTop + 100.dp)
                    .width(360.dp)
                    .height(270.dp)
            ) {
                val currentImageUrl = imageUrls.getOrNull(currentImageIndex) ?: ""
                
                if (currentImageUrl.isNotEmpty()) {
                    SubcomposeAsyncImage(
                        model = remember(currentImageUrl) {
                            ImageRequest.Builder(context)
                                .data(currentImageUrl)
                                .size(Size.ORIGINAL)
                                .crossfade(200)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = "Tongue Diagnosis Image",
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    // 点击打开全屏预览
                                    showFullScreen = true
                                }
                            },
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF0E9D5))
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Color(0xFF4D2D1B),
                                    strokeWidth = 2.dp
                                )
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF0E9D5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Image Load Failed",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontSize = ReportDetailsScreenFontSizes.fontSize12
                                    )
                                )
                            }
                        },
                        success = {
                            AsyncImage(
                                model = remember(currentImageUrl) {
                                    ImageRequest.Builder(context)
                                        .data(currentImageUrl)
                                        .size(Size.ORIGINAL)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = "Tongue Diagnosis Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    )
                }
                
                // 如果有多张图片，显示切换按钮和指示器
                if (imageUrls.size > 1) {
                    // 左侧切换按钮
                    IconButton(
                        onClick = {
                            currentImageIndex = if (currentImageIndex > 0) {
                                currentImageIndex - 1
                            } else {
                                imageUrls.size - 1
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // 右侧切换按钮
                    IconButton(
                        onClick = {
                            currentImageIndex = if (currentImageIndex < imageUrls.size - 1) {
                                currentImageIndex + 1
                            } else {
                                0
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // 底部指示器
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = (-8).dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        imageUrls.forEachIndexed { index, _ ->
                            Canvas(
                                modifier = Modifier.size(6.dp)
                            ) {
                                drawCircle(
                                    color = if (index == currentImageIndex)
                                        Color.White
                                    else
                                        Color.White.copy(alpha = 0.5f),
                                    radius = size.minDimension / 2
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // 全屏显示图片对话框
        if (showFullScreen && imageUrls.isNotEmpty()) {
            Dialog(
                onDismissRequest = {
                    showFullScreen = false
                    // 退出全屏时，同步索引到预览模式
                    currentImageIndex = fullScreenIndex
                },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    // 全屏图片显示区域
                    val fullScreenImageUrl = imageUrls.getOrNull(fullScreenIndex) ?: ""
                    
                    if (fullScreenImageUrl.isNotEmpty()) {
                        SubcomposeAsyncImage(
                            model = remember(fullScreenImageUrl) {
                                ImageRequest.Builder(context)
                                    .data(fullScreenImageUrl)
                                    .size(Size.ORIGINAL)
                                    .crossfade(200)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .build()
                            },
                            imageLoader = imageLoader,
                            contentDescription = "Fullscreen Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black)
                                )
                            },
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Image Load Failed",
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color.White,
                                            fontSize = ReportDetailsScreenFontSizes.fontSize16
                                        )
                                    )
                                }
                            },
                            success = {
                                AsyncImage(
                                    model = remember(fullScreenImageUrl) {
                                        ImageRequest.Builder(context)
                                            .data(fullScreenImageUrl)
                                            .size(Size.ORIGINAL)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    },
                                    imageLoader = imageLoader,
                                    contentDescription = "Fullscreen Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        )
                    }
                    
                    // 关闭按钮（右上角）
                    IconButton(
                        onClick = {
                            showFullScreen = false
                            currentImageIndex = fullScreenIndex
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    // 如果有多张图片，显示左右切换按钮和指示器
                    if (imageUrls.size > 1) {
                        // 左侧切换按钮
                        IconButton(
                            onClick = {
                                fullScreenIndex = if (fullScreenIndex > 0) {
                                    fullScreenIndex - 1
                                } else {
                                    imageUrls.size - 1
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        
                        // 右侧切换按钮
                        IconButton(
                            onClick = {
                                fullScreenIndex = if (fullScreenIndex < imageUrls.size - 1) {
                                    fullScreenIndex + 1
                                } else {
                                    0
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        
                        // 底部指示器
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 32.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            imageUrls.forEachIndexed { index, _ ->
                                Canvas(
                                    modifier = Modifier.size(8.dp)
                                ) {
                                    drawCircle(
                                        color = if (index == fullScreenIndex)
                                            Color.White
                                        else
                                            Color.White.copy(alpha = 0.5f),
                                        radius = size.minDimension / 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Tab area with arrows: positioned according to design specs
        val density = LocalDensity.current
        val tabScrollState = rememberScrollState()
        val coroutineScope = rememberCoroutineScope()
        val tabSpacing = 20.dp
        val tabHeight = 30.dp
        
        // Tab texts
        val tabTexts = listOf(
            "Tongue Shape",
            "Fur Color",
            "Fur Quality",
            "Tongue Diagnosis Result"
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
        
        // Tab area height: 100dp (to align indicator with separator line at y: 228dp)
        // All elements (arrows and tabs) start at y: 190dp and have height: 100dp
        val tabAreaHeight = 100.dp
        val tabAreaTop = 190.dp - contentTop
        // Text area: from top (y: 190dp) to separator line (y: 228dp) = 38dp
        // Arrows should align with text, so they should be in the same 38dp area
        val textAreaHeight = 38.dp
        
        // Left arrow button: left: 412dp (same as separator line start)
        if (canScrollLeft) {
            Box(
                modifier = Modifier
                    .offset(x = 412.dp - contentLeft, y = tabAreaTop)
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
                .offset(x = (if (canScrollLeft) 432.dp else 412.dp) - contentLeft, y = tabAreaTop)
                .width(if (canScrollLeft && canScrollRight) 520.dp else if (canScrollLeft || canScrollRight) 540.dp else 560.dp)
                .height(tabAreaHeight)
                .horizontalScroll(tabScrollState),
            horizontalArrangement = Arrangement.spacedBy(tabSpacing),
            verticalAlignment = Alignment.CenterVertically // Center all tab texts vertically
        ) {
            tabTexts.forEachIndexed { index, text ->
                val tabIndex = index + 1 // Tab index: 1, 2, 3, 4
                val isSelected = selectedTongueTab == tabIndex
                val textColor = if (isSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B)
                
                // Column: text above separator, indicator aligned with separator bottom
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(horizontal = 8.dp)
                        .height(tabAreaHeight)
                ) {
                    // Text area: from top (y: 190dp) to separator line (y: 228dp) = 38dp

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp), // Space above separator line
                        contentAlignment = Alignment.Center // Center text vertically in this area
                    ) {
                        Text(
                            text = text,
                            modifier = Modifier
                                .wrapContentWidth()
                                .height(tabHeight)
                                .pointerInput(tabIndex) {
                                    detectTapGestures {
                                        selectedTongueTab = tabIndex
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
                    
                    // Indicator area: from separator line (y: 228dp) to bottom (y: 290dp) = 62dp
           
                    if (isSelected) {
                        Spacer(modifier = Modifier.height(4.dp)) // From separator top (228dp) to indicator top (222dp) = 6dp, but we start from 4dp
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(6.dp)
                                .background(Color(0xFFDC8A00))
                        )
                        Spacer(modifier = Modifier.height(52.dp)) // From indicator bottom (228dp) to Tab area bottom (290dp) = 62dp, but we used 4dp+6dp=10dp, so 62dp-10dp=52dp
                    } else {
                        Spacer(modifier = Modifier.height(62.dp)) // Maintain height for unselected tabs
                    }
                }
            }
        }
        
        // Right arrow button: right edge of separator line area
        if (canScrollRight) {
            Box(
                modifier = Modifier
                    .offset(x = 972.dp - contentLeft, y = tabAreaTop) // 412 + 560 = 972dp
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
        
        // 矩形分割线：width: 560px, height: 2px, top: 228px, left: 412px, background-color: #F0E9D5（相对于整个页面）
        Box(
            modifier = Modifier
                .offset(x = 412.dp - contentLeft, y = 228.dp - contentTop)
                .width(560.dp)
                .height(2.dp)
                .background(Color(0xFFF0E9D5))
        )
        
        // Tab内容显示区域：在分割线下方开始显示
        // 分割线位置：top: 228px（相对于整个页面），在Box内部为 (228.dp - contentTop)
        // 分割线高度：2.dp，所以内容区域应该从 (228.dp - contentTop) + 2.dp 开始
        val contentStartY = (228.dp - contentTop) + 20.dp
        Column(
            modifier = Modifier
                .offset(x = 412.dp - contentLeft, y = contentStartY) // 从分割线下方开始显示内容
                .width(560.dp) // 内容显示区宽度：560px
                .height(contentHeight - contentStartY)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            when (selectedTongueTab) {
                1 -> {
                    // 舌形：显示tongueShapeData列表
                    if (tongueShapeData.isNotEmpty()) {
                        val validIndex = selectedTongueSubTabIndex.coerceIn(0, tongueShapeData.size - 1)
                        val selectedShape = tongueShapeData[validIndex]
                        
                        // 子Tab按钮
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tongueShapeData.forEachIndexed { index, shape ->
                                val isSelected = index == validIndex
                                Box(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .height(40.dp)
                                        .background(
                                            color = if (isSelected) Color(0xFFDC8A00) else Color(0xFFF0E9D5),
                                            shape = RoundedCornerShape(15.dp)
                                        )
                                        .pointerInput(index) {
                                            detectTapGestures {
                                                selectedTongueSubTabIndex = index
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = shape.type ?: "",
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = if (isSelected) Color.White else Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(400),
                                            fontSize = ReportDetailsScreenFontSizes.fontSize14
                                        )
                                    )
                                }
                            }
                        }
                        
                        // 显示选中项的内容
                        Text(
                            text = "${selectedShape.type ?: ""}：${selectedShape.explain ?: ""}",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                lineHeight = 19.sp
                            )
                        )
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
                2 -> {
                    // 苔色：显示tonguefurco数据
                    val furcoData = tongueData?.tonguefurco
                    if (furcoData != null) {
                        val content = "${furcoData.type ?: ""}：${furcoData.explain ?: ""}"
                        if (content.isNotEmpty() && content != "：") {
                            Text(
                                text = content,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                    lineHeight = 19.sp
                                )
                            )
                        } else {
                            Text(
                                text = "No Data",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = ReportDetailsScreenFontSizes.fontSize14
                                )
                            )
                        }
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
                3 -> {
                    // 苔质：显示tongueQualityData列表
                    if (tongueQualityData.isNotEmpty()) {
                        val validIndex = selectedTongueSubTabIndex.coerceIn(0, tongueQualityData.size - 1)
                        val selectedQuality = tongueQualityData[validIndex]
                        
                        // 子Tab按钮
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tongueQualityData.forEachIndexed { index, quality ->
                                val isSelected = index == validIndex
                                Box(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .height(40.dp)
                                        .background(
                                            color = if (isSelected) Color(0xFFDC8A00) else Color(0xFFF0E9D5),
                                            shape = RoundedCornerShape(15.dp)
                                        )
                                        .pointerInput(index) {
                                            detectTapGestures {
                                                selectedTongueSubTabIndex = index
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = quality.type ?: "",
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = if (isSelected) Color.White else Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(400),
                                            fontSize = ReportDetailsScreenFontSizes.fontSize14
                                        )
                                    )
                                }
                            }
                        }
                        
                        // 显示选中项的内容
                        Text(
                            text = "${selectedQuality.type ?: ""}：${selectedQuality.explain ?: ""}",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                lineHeight = 19.sp
                            )
                        )
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
                4 -> {
                    // 舌诊结果：显示result和explanation
                    val result = tongueData?.result ?: ""
                    val explanation = tongueData?.explanation ?: ""
                    if (result.isNotEmpty() || explanation.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // result作为标题样式
                            if (result.isNotEmpty()) {
                                Text(
                                    text = result,
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(600),
                                        fontSize = ReportDetailsScreenFontSizes.fontSize18,
                                        lineHeight = 24.sp
                                    )
                                )
                            }
                            // explanation作为描述内容样式
                            if (explanation.isNotEmpty()) {
                                Text(
                                    text = explanation,
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                        lineHeight = 19.sp
                                    )
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
            }
        }
    }
}

// 面诊Tab内容组件
@Composable
internal fun FaceTabContentEnglish(
    faceData: com.nxunai.aipulsedevice.data.model.ReportFaceData?,
    contentLeft: androidx.compose.ui.unit.Dp,
    contentTop: androidx.compose.ui.unit.Dp,
    contentWidth: androidx.compose.ui.unit.Dp,
    contentHeight: androidx.compose.ui.unit.Dp,
    customFontFamily: FontFamily
) {
    // 面诊子Tab选择：1=眼睛, 2=面色, 3=面诊结果
    var selectedFaceTab by remember { mutableStateOf(1) }
    
    val context = LocalContext.current
    
    // 创建图片列表（faceData.img 数组）
    val imageUrls = remember(faceData?.img?.size, faceData?.img) {
        faceData?.img?.filterNotNull()?.filter { it.isNotEmpty() }?.toList() ?: emptyList()
    }
    
    // 当前显示的图片索引
    var currentImageIndex by remember { mutableStateOf(0) }
    
    // 全屏显示状态
    var showFullScreen by remember { mutableStateOf(false) }
    // 全屏模式下的图片索引（独立于预览模式的索引）
    var fullScreenIndex by remember { mutableStateOf(0) }
    
    // 当图片列表变化时，重置索引
    LaunchedEffect(imageUrls.size) {
        if (imageUrls.isEmpty()) {
            currentImageIndex = 0
        } else if (currentImageIndex >= imageUrls.size) {
            currentImageIndex = 0
        }
    }
    
    // 当进入全屏时，同步当前索引
    LaunchedEffect(showFullScreen) {
        if (showFullScreen && imageUrls.isNotEmpty()) {
            fullScreenIndex = currentImageIndex.coerceIn(0, imageUrls.size - 1)
        }
    }
    
    // ImageLoader
    val imageLoader = remember {
        ImageLoader(context)
    }
    
    Box(
        modifier = Modifier
            .offset(x = contentLeft, y = contentTop)
            .width(contentWidth)
            .height(contentHeight)
    ) {
        // Tab选择区域：使用绝对定位
        // 面诊图片：width: 105px, height: 30px, top: 190px, left: 50px（相对于整个页面）
        Box(
            modifier = Modifier
                .offset(x = 50.dp - contentLeft, y = 190.dp - contentTop)
                .width(280.dp)
                .height(40.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Face Diagnosis Image",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportDetailsScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }
        
        // 面诊图片显示区域：支持切换 img 数组中的图片，固定宽高 250*150
        if (imageUrls.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .offset(x = 30.dp - contentLeft, y = 160.dp - contentTop + 100.dp)
                    .width(360.dp)
                    .height(270.dp)
            ) {
                val safeIndex = if (imageUrls.isNotEmpty()) {
                    currentImageIndex.coerceIn(0, imageUrls.size - 1)
                } else {
                    0
                }
                val currentImageUrl = if (imageUrls.isNotEmpty() && safeIndex < imageUrls.size) {
                    imageUrls[safeIndex]
                } else {
                    ""
                }
                
                if (currentImageUrl.isNotEmpty()) {
                    SubcomposeAsyncImage(
                        model = remember(safeIndex, currentImageUrl) {
                            ImageRequest.Builder(context)
                                .data(currentImageUrl)
                                .size(Size.ORIGINAL)
                                .crossfade(200)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = "Face",
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    // 点击打开全屏预览
                                    if (imageUrls.isNotEmpty()) {
                                        showFullScreen = true
                                    }
                                }
                            },
                        contentScale = ContentScale.FillBounds,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF0E9D5))
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Color(0xFF4D2D1B),
                                    strokeWidth = 2.dp
                                )
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF0E9D5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Image Load Failed",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontSize = ReportDetailsScreenFontSizes.fontSize12
                                    )
                                )
                            }
                        },
                        success = {
                            AsyncImage(
                                model = remember(safeIndex, currentImageUrl) {
                                    ImageRequest.Builder(context)
                                        .data(currentImageUrl)
                                        .size(Size.ORIGINAL)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = "Face",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                    )
                }
                
                // 如果有多张图片，显示切换按钮和指示器
                if (imageUrls.size > 1) {
                    // 左侧切换按钮
                    IconButton(
                        onClick = {
                            if (imageUrls.isNotEmpty()) {
                                currentImageIndex = if (currentImageIndex > 0) {
                                    currentImageIndex - 1
                                } else {
                                    imageUrls.size - 1
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // 右侧切换按钮
                    IconButton(
                        onClick = {
                            if (imageUrls.isNotEmpty()) {
                                currentImageIndex = if (currentImageIndex < imageUrls.size - 1) {
                                    currentImageIndex + 1
                                } else {
                                    0
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // 底部指示器
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = (-8).dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        imageUrls.forEachIndexed { index, _ ->
                            Canvas(
                                modifier = Modifier.size(6.dp)
                            ) {
                                drawCircle(
                                    color = if (index == safeIndex)
                                        Color.White
                                    else
                                        Color.White.copy(alpha = 0.5f),
                                    radius = size.minDimension / 2
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // 全屏显示图片对话框
        if (showFullScreen && imageUrls.isNotEmpty()) {
            Dialog(
                onDismissRequest = {
                    showFullScreen = false
                    // 退出全屏时，同步索引到预览模式
                    if (imageUrls.isNotEmpty()) {
                        currentImageIndex = fullScreenIndex.coerceIn(0, imageUrls.size - 1)
                    }
                },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    // 全屏图片显示区域
                    val safeFullScreenIndex = fullScreenIndex.coerceIn(0, imageUrls.size - 1)
                    val fullScreenImageUrl = imageUrls.getOrNull(safeFullScreenIndex) ?: ""
                    
                    if (fullScreenImageUrl.isNotEmpty()) {
                        SubcomposeAsyncImage(
                            model = remember(fullScreenImageUrl) {
                                ImageRequest.Builder(context)
                                    .data(fullScreenImageUrl)
                                    .size(Size.ORIGINAL)
                                    .crossfade(200)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .build()
                            },
                            imageLoader = imageLoader,
                            contentDescription = "Fullscreen Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black)
                                )
                            },
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Image Load Failed",
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color.White,
                                            fontSize = ReportDetailsScreenFontSizes.fontSize16
                                        )
                                    )
                                }
                            },
                            success = {
                                AsyncImage(
                                    model = remember(fullScreenImageUrl) {
                                        ImageRequest.Builder(context)
                                            .data(fullScreenImageUrl)
                                            .size(Size.ORIGINAL)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    },
                                    imageLoader = imageLoader,
                                    contentDescription = "Fullscreen Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        )
                    }
                    
                    // 关闭按钮（右上角）
                    IconButton(
                        onClick = {
                            showFullScreen = false
                            if (imageUrls.isNotEmpty()) {
                                currentImageIndex = safeFullScreenIndex
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    // 如果有多张图片，显示左右切换按钮和指示器
                    if (imageUrls.size > 1) {
                        // 左侧切换按钮
                        IconButton(
                            onClick = {
                                if (imageUrls.isNotEmpty()) {
                                    fullScreenIndex = if (fullScreenIndex > 0) {
                                        fullScreenIndex - 1
                                    } else {
                                        imageUrls.size - 1
                                    }
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        
                        // 右侧切换按钮
                        IconButton(
                            onClick = {
                                if (imageUrls.isNotEmpty()) {
                                    fullScreenIndex = if (fullScreenIndex < imageUrls.size - 1) {
                                        fullScreenIndex + 1
                                    } else {
                                        0
                                    }
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        
                        // 底部指示器
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 32.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            imageUrls.forEachIndexed { index, _ ->
                                Canvas(
                                    modifier = Modifier.size(8.dp)
                                ) {
                                    drawCircle(
                                        color = if (index == safeFullScreenIndex)
                                            Color.White
                                        else
                                            Color.White.copy(alpha = 0.5f),
                                        radius = size.minDimension / 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Tab area with arrows: positioned according to design specs
        val density = LocalDensity.current
        val tabScrollState = rememberScrollState()
        val coroutineScope = rememberCoroutineScope()
        val tabSpacing = 20.dp
        val tabHeight = 30.dp
        
        // Tab texts
        val tabTexts = listOf(
            "Eye",
            "Complexion",
            "Face Diagnosis Result"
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
        
        // Tab area height: 100dp (to align indicator with separator line at y: 228dp)
        // All elements (arrows and tabs) start at y: 190dp and have height: 100dp
        val tabAreaHeight = 100.dp
        val tabAreaTop = 190.dp - contentTop
        // Text area: from top (y: 190dp) to separator line (y: 228dp) = 38dp
        // Arrows should align with text, so they should be in the same 38dp area
        val textAreaHeight = 38.dp
        
        // Left arrow button: left: 412dp (same as separator line start)
        if (canScrollLeft) {
            Box(
                modifier = Modifier
                    .offset(x = 412.dp - contentLeft, y = tabAreaTop)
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
        // Separator line: y: 228dp
        // Tab area: y: 190dp to y: 290dp (height 100dp)
        // Text should be above separator line (y: 190dp to y: 228dp = 38dp)
        // Indicator bottom should align with separator bottom (y: 228dp)
        // Indicator: height 6dp, so top at y: 222dp
        Row(
            modifier = Modifier
                .offset(x = (if (canScrollLeft) 432.dp else 412.dp) - contentLeft, y = tabAreaTop)
                .width(if (canScrollLeft && canScrollRight) 520.dp else if (canScrollLeft || canScrollRight) 540.dp else 560.dp)
                .height(tabAreaHeight)
                .horizontalScroll(tabScrollState),
            horizontalArrangement = Arrangement.spacedBy(tabSpacing),
            verticalAlignment = Alignment.CenterVertically // Center all tab texts vertically
        ) {
            tabTexts.forEachIndexed { index, text ->
                val tabIndex = index + 1 // Tab index: 1, 2, 3
                val isSelected = selectedFaceTab == tabIndex
                val textColor = if (isSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B)
                
                // Column: text above separator, indicator aligned with separator bottom
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(horizontal = 8.dp)
                        .height(tabAreaHeight)
                ) {
                    // Text area: from top (y: 190dp) to separator line (y: 228dp) = 38dp
                    // Center text vertically in this 38dp area
                    // Text height: 30dp, so center at: (38 - 30) / 2 = 4dp from top
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp), // Space above separator line
                        contentAlignment = Alignment.Center // Center text vertically in this area
                    ) {
                        Text(
                            text = text,
                            modifier = Modifier
                                .wrapContentWidth()
                                .height(tabHeight)
                                .pointerInput(tabIndex) {
                                    detectTapGestures {
                                        selectedFaceTab = tabIndex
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
                    
                    // Indicator area: from separator line (y: 228dp) to bottom (y: 290dp) = 62dp
                    // Indicator: height 6dp, bottom at y: 228dp (separator bottom), top at y: 222dp
                    // So: 4dp spacer + 6dp indicator + 52dp spacer = 62dp
                    if (isSelected) {
                        Spacer(modifier = Modifier.height(4.dp)) // From separator top (228dp) to indicator top (222dp) = 6dp, but we start from 4dp
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(6.dp)
                                .background(Color(0xFFDC8A00))
                        )
                        Spacer(modifier = Modifier.height(52.dp)) // From indicator bottom (228dp) to Tab area bottom (290dp) = 62dp, but we used 4dp+6dp=10dp, so 62dp-10dp=52dp
                    } else {
                        Spacer(modifier = Modifier.height(62.dp)) // Maintain height for unselected tabs
                    }
                }
            }
        }
        
        // Right arrow button: right edge of separator line area
        if (canScrollRight) {
            Box(
                modifier = Modifier
                    .offset(x = 972.dp - contentLeft, y = tabAreaTop) // 412 + 560 = 972dp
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
        
        // 矩形分割线：width: 560px, height: 2px, top: 228px, left: 412px, background-color: #F0E9D5（相对于整个页面）
        Box(
            modifier = Modifier
                .offset(x = 412.dp - contentLeft, y = 228.dp - contentTop)
                .width(560.dp)
                .height(2.dp)
                .background(Color(0xFFF0E9D5))
        )
        
        // Tab内容显示区域：在分割线下方开始显示
        // 分割线位置：top: 228px（相对于整个页面），在Box内部为 (228.dp - contentTop)
        // 分割线高度：2.dp，所以内容区域应该从 (228.dp - contentTop) + 2.dp 开始
        val contentStartY = (228.dp - contentTop) + 20.dp
        Column(
            modifier = Modifier
                .offset(x = 412.dp - contentLeft, y = contentStartY) // 从分割线下方开始显示内容
                .width(560.dp) // 内容显示区宽度：560px
                .height(contentHeight - contentStartY)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            when (selectedFaceTab) {
                1 -> {
                    // 眼睛：显示 faceData.eye.result 和 faceData.eye.diagnosticAnalysis
                    val eyeData = faceData?.eye
                    if (eyeData != null) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 标题：faceData.eye.result
                            eyeData.result?.let { result ->
                                if (result.isNotEmpty()) {
                                    Text(
                                        text = result,
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(600),
                                            fontSize = ReportDetailsScreenFontSizes.fontSize18,
                                            lineHeight = 24.sp
                                        )
                                    )
                                }
                            }
                            // 内容：faceData.eye.diagnosticAnalysis
                            eyeData.diagnosticAnalysis?.let { analysis ->
                                if (analysis.isNotEmpty()) {
                                    Text(
                                        text = analysis,
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(400),
                                            fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                            lineHeight = 19.sp
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
                2 -> {
                    // 面色：显示 faceData.complexion.result 和 faceData.complexion.diagnosticAnalysis
                    val complexionData = faceData?.complexion
                    if (complexionData != null) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 标题：faceData.complexion.result
                            complexionData.result?.let { result ->
                                if (result.isNotEmpty()) {
                                    Text(
                                        text = result,
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(600),
                                            fontSize = ReportDetailsScreenFontSizes.fontSize18,
                                            lineHeight = 24.sp
                                        )
                                    )
                                }
                            }
                            // 内容：faceData.complexion.diagnosticAnalysis
                            complexionData.diagnosticAnalysis?.let { analysis ->
                                if (analysis.isNotEmpty()) {
                                    Text(
                                        text = analysis,
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontWeight = FontWeight(400),
                                            fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                            lineHeight = 19.sp
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
                3 -> {
                    // 面诊结果：显示 faceData?.result（内容样式）
                    val result = faceData?.result
                    if (result != null && result.isNotEmpty()) {
                        Text(
                            text = result,
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                lineHeight = 19.sp
                            )
                        )
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                }
            }
        }
    }
}

// 脉诊Tab内容组件
@Composable
internal fun PulseTabContentEnglish(
    pulseData: com.nxunai.aipulsedevice.data.model.ReportPulseData?,
    contentLeft: androidx.compose.ui.unit.Dp,
    contentTop: androidx.compose.ui.unit.Dp,
    contentWidth: androidx.compose.ui.unit.Dp,
    contentHeight: androidx.compose.ui.unit.Dp,
    customFontFamily: FontFamily
) {
    val resultList = pulseData?.maixiangResultList ?: emptyList()
    var selectedPulseType by remember { mutableStateOf(0) }
    
    // 图表数据（从 pulseData 的 cunData, guanData, chiData 转换）
    val chartData = remember(pulseData) {
        try {
            val data = pulseData
            if (data != null) {
                val cunList = data.cunData ?: emptyList()
                val guanList = data.guanData ?: emptyList()
                val chiList = data.chiData ?: emptyList()
                
                // 至少需要有一个数组有数据
                if (cunList.isNotEmpty() || guanList.isNotEmpty() || chiList.isNotEmpty()) {
                    // 使用最小长度，确保三条线的数据长度一致（数据都是100条，使用最小长度）
                    val minSize = minOf(
                        cunList.size,
                        guanList.size,
                        chiList.size
                    )
                    
                    // 使用最小长度，确保数据对齐
                    val allPoints = (0 until minSize).mapNotNull { index ->
                        try {
                            val cun = cunList.getOrNull(index)?.toInt() ?: 0
                            val guan = guanList.getOrNull(index)?.toInt() ?: 0
                            val chi = chiList.getOrNull(index)?.toInt() ?: 0
                            
                            ChartDataPoint(
                                column1 = cun,
                                column4 = guan,
                                column7 = chi
                            )
                        } catch (e: Exception) {
                            null // 如果转换失败，跳过这个点
                        }
                    }
                    
                    // 数据已经是干净的，不需要过滤，直接返回
                    allPoints
                } else {
                    emptyList()
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            // 如果出现任何异常，返回空列表
            emptyList()
        }
    }
    
    // 当列表变化时，重置索引
    LaunchedEffect(resultList.size) {
        if (resultList.isEmpty()) {
            selectedPulseType = 0
        } else if (selectedPulseType >= resultList.size) {
            selectedPulseType = 0
        }
    }
    
    Box(
        modifier = Modifier
            .offset(x = contentLeft, y = contentTop)
            .width(contentWidth)
            .height(contentHeight)
    ) {
        // 图表区域：尽量铺满左侧区域
        // 左侧区域：从contentLeft开始，到Tab区域（412.dp）之前
        // Tab区域从412.dp开始，留出一些间距，图表可以到400.dp
        val chartLeft = 0.dp // 从Box左边缘开始
        val chartWidth = (412.dp - contentLeft - 20.dp).coerceAtLeast(300.dp) // 图表宽度，留出20dp间距给Tab区域
        val chartTop = 10.dp // 从Box顶部开始
        val chartHeight = contentHeight // 使用整个内容高度，尽量铺满
        
        // 只有当图表数据不为空且有效时才显示图表
        // 使用更严格的数据验证
        val hasValidChartData = chartData.isNotEmpty() && 
            chartData.size > 0 && 
            chartData.any { 
                (it.column1 > 0 || it.column4 > 0 || it.column7 > 0) &&
                it.column1 >= 0 && it.column4 >= 0 && it.column7 >= 0
            }
        
        if (hasValidChartData && chartWidth > 0.dp && chartHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .offset(x = chartLeft, y = chartTop)
                    .width(chartWidth)
                    .height(chartHeight)
            ) {
                // 使用安全的图表组件版本
                SafePulseResultChartEnglish(
                    data = chartData,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        
        // Tab选择区域：根据 maixiangResultList 动态生成Tab，支持滚动
        if (resultList.isNotEmpty()) {
            // Tab area with arrows: positioned according to design specs
            val density = LocalDensity.current
            val tabScrollState = rememberScrollState()
            val coroutineScope = rememberCoroutineScope()
            val tabSpacing = 20.dp
            val tabHeight = 30.dp
            
            // Tab texts from resultList
            val tabTexts = resultList.map { it?.score ?: "" }
            
            // Check if can scroll left or right
            var canScrollLeft by remember { mutableStateOf(false) }
            var canScrollRight by remember { mutableStateOf(false) }
            
            LaunchedEffect(tabScrollState.value, tabScrollState.maxValue) {
                canScrollLeft = tabScrollState.value > 0
                canScrollRight = tabScrollState.value < tabScrollState.maxValue
            }
            
            val scrollAmount = 200.dp // Scroll distance per click
            val scrollAmountPx = with(density) { scrollAmount.toPx() }
            
            // Tab area height: 100dp (to align indicator with separator line at y: 228dp)
            // All elements (arrows and tabs) start at y: 190dp and have height: 100dp
            val tabAreaHeight = 100.dp
            val tabAreaTop = 190.dp - contentTop
            // Text area: from top (y: 190dp) to separator line (y: 228dp) = 38dp
            // Arrows should align with text, so they should be in the same 38dp area
            val textAreaHeight = 38.dp
            
            // Left arrow button: left: 412dp (same as separator line start)
            if (canScrollLeft) {
                Box(
                    modifier = Modifier
                        .offset(x = 412.dp - contentLeft, y = tabAreaTop)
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
            // Separator line: y: 228dp
            // Tab area: y: 190dp to y: 290dp (height 100dp)
            // Text should be above separator line (y: 190dp to y: 228dp = 38dp)
            // Indicator bottom should align with separator bottom (y: 228dp)
            // Indicator: height 6dp, so top at y: 222dp
            Row(
                modifier = Modifier
                    .offset(x = (if (canScrollLeft) 432.dp else 412.dp) - contentLeft, y = tabAreaTop)
                    .width(if (canScrollLeft && canScrollRight) 520.dp else if (canScrollLeft || canScrollRight) 540.dp else 560.dp)
                    .height(tabAreaHeight)
                    .horizontalScroll(tabScrollState),
                horizontalArrangement = Arrangement.spacedBy(tabSpacing),
                verticalAlignment = Alignment.CenterVertically // Center all tab texts vertically
            ) {
                tabTexts.forEachIndexed { index, text ->
                    val isSelected = index == selectedPulseType
                    val textColor = if (isSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B)
                    
                    // Column: text above separator, indicator aligned with separator bottom
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .wrapContentWidth()
                            .padding(horizontal = 8.dp)
                            .height(tabAreaHeight)
                    ) {
                        // Text area: from top (y: 190dp) to separator line (y: 228dp) = 38dp
                        // Center text vertically in this 38dp area
                        // Text height: 30dp, so center at: (38 - 30) / 2 = 4dp from top
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp), // Space above separator line
                            contentAlignment = Alignment.Center // Center text vertically in this area
                        ) {
                            Text(
                                text = text,
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .height(tabHeight)
                                    .pointerInput(index) {
                                        detectTapGestures {
                                            selectedPulseType = index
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
                        
                        // Indicator area: from separator line (y: 228dp) to bottom (y: 290dp) = 62dp
                        // Indicator: height 6dp, bottom at y: 228dp (separator bottom), top at y: 222dp
                        // So: 4dp spacer + 6dp indicator + 52dp spacer = 62dp
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(4.dp)) // From separator top (228dp) to indicator top (222dp) = 6dp, but we start from 4dp
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(6.dp)
                                    .background(Color(0xFFDC8A00))
                            )
                            Spacer(modifier = Modifier.height(52.dp)) // From indicator bottom (228dp) to Tab area bottom (290dp) = 62dp, but we used 4dp+6dp=10dp, so 62dp-10dp=52dp
                        } else {
                            Spacer(modifier = Modifier.height(62.dp)) // Maintain height for unselected tabs
                        }
                    }
                }
            }
            
            // Right arrow button: right edge of separator line area
            if (canScrollRight) {
                Box(
                    modifier = Modifier
                        .offset(x = 972.dp - contentLeft, y = tabAreaTop) // 412 + 560 = 972dp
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
        }
        
        // 矩形分割线：width: 560px, height: 2px, top: 228px, left: 412px, background-color: #F0E9D5（相对于整个页面）
        Box(
            modifier = Modifier
                .offset(x = 412.dp - contentLeft, y = 228.dp - contentTop)
                .width(560.dp)
                .height(2.dp)
                .background(Color(0xFFF0E9D5))
        )
        
        
        // Tab内容显示区域：在分割线下方开始显示
        // 分割线位置：top: 228px（相对于整个页面），在Box内部为 (228.dp - contentTop)
        // 分割线高度：2.dp，所以内容区域应该从 (228.dp - contentTop) + 2.dp 开始
        val contentStartY = (228.dp - contentTop) + 20.dp
        Column(
            modifier = Modifier
                .offset(x = 412.dp - contentLeft, y = contentStartY) // 从分割线下方开始显示内容
                .width(560.dp) // 内容显示区宽度：560px
                .height(contentHeight - contentStartY)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (resultList.isNotEmpty() && selectedPulseType < resultList.size) {
                val selectedResult = resultList[selectedPulseType]
                selectedResult?.name?.let { name ->
                    if (name.isNotEmpty()) {
                        Text(
                            text = name,
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14,
                                lineHeight = 19.sp
                            )
                        )
                    } else {
                        Text(
                            text = "No Data",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportDetailsScreenFontSizes.fontSize14
                            )
                        )
                    }
                } ?: run {
                    Text(
                        text = "No Data",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = ReportDetailsScreenFontSizes.fontSize14
                        )
                    )
                }
            } else {
                Text(
                    text = "No Data",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = ReportDetailsScreenFontSizes.fontSize14
                    )
                )
            }
        }
    }
}

// 调理建议Tab内容组件
@Composable
internal fun SuggestionTabContentEnglish(
    suggestionContent: String,
    contentLeft: androidx.compose.ui.unit.Dp,
    contentTop: androidx.compose.ui.unit.Dp,
    contentWidth: androidx.compose.ui.unit.Dp,
    contentHeight: androidx.compose.ui.unit.Dp,
    customFontFamily: FontFamily
) {
    Box(
        modifier = Modifier
            .offset(x = contentLeft, y = contentTop)
            .width(contentWidth)
            .height(contentHeight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (suggestionContent.isNotEmpty()) {
                Text(
                    text = suggestionContent,
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = ReportDetailsScreenFontSizes.fontSize16,
                        lineHeight = 24.sp
                    )
                )
            } else {
                Text(
                    text = "No Data",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = ReportDetailsScreenFontSizes.fontSize14
                    )
                )
            }
        }
    }
}

/**
 * 安全的脉诊结果图表组件（用于报告详情页）
 * 显示三条曲线：寸（蓝色）、关（绿色）、尺（橙色）
 * 添加了额外的安全检查以避免崩溃
 */
@Composable
internal fun SafePulseResultChartEnglish(
    data: List<ChartDataPoint>,
    modifier: Modifier = Modifier
) {
    // 数据验证：确保数据有效
    val validData = remember(data) {
        if (data.isEmpty()) {
            emptyList<ChartDataPoint>()
        } else {
            data.filter { point ->
                // 过滤无效数据点
                point.column1 >= 0 && point.column1 <= 100000 &&
                point.column4 >= 0 && point.column4 <= 100000 &&
                point.column7 >= 0 && point.column7 <= 100000
            }
        }
    }
    
    // 如果没有有效数据，不显示图表
    if (validData.isEmpty()) {
        return
    }
    
    // 计算数据范围：自适应Y轴（不包含0，使用数据的最小值作为底部）
    val yMin = remember(validData) {
        try {
            var min = Float.MAX_VALUE
            // 只计算非0的有效值
            validData.forEach { point ->
                if (point.column1 > 0) min = minOf(min, point.column1.toFloat())
                if (point.column4 > 0) min = minOf(min, point.column4.toFloat())
                if (point.column7 > 0) min = minOf(min, point.column7.toFloat())
            }
            
            if (min == Float.MAX_VALUE) {
                200f // 如果所有值都是0，使用默认值
            } else {
                // 向下取整到100的倍数，并留出10%的底部边距
                val calculatedMin = ((min * 0.9f).toInt() / 100) * 100f
                calculatedMin.coerceAtLeast(0f)
            }
        } catch (e: Exception) {
            200f // 如果计算失败，使用默认值
        }
    }
    
    val yMax = remember(validData) {
        try {
            var max = Float.MIN_VALUE
            // 只计算非0的有效值
            validData.forEach { point ->
                if (point.column1 > 0) max = maxOf(max, point.column1.toFloat())
                if (point.column4 > 0) max = maxOf(max, point.column4.toFloat())
                if (point.column7 > 0) max = maxOf(max, point.column7.toFloat())
            }
            
            if (max == Float.MIN_VALUE) {
                5000f // 如果所有值都是0，使用默认值
            } else {
                // 向上取整到100的倍数，并留出10%的顶部边距
                val calculatedMax = ((max * 1.1f).toInt() / 100 + 1) * 100f
                calculatedMax.coerceAtMost(100000f) // 限制最大值
            }
        } catch (e: Exception) {
            5000f // 如果计算失败，使用默认值
        }
    }
    
    // 确保 yMax > yMin
    val safeYMin = yMin.coerceAtLeast(0f)
    val safeYMax = if (yMax > safeYMin) yMax else safeYMin + 100f
    val yRange = (safeYMax - safeYMin).coerceAtLeast(100f) // 确保范围至少为100
    
    // 生成Y轴刻度标签（根据实际范围自动生成）
    val yTicks = remember(safeYMin, safeYMax) {
        try {
            val range = safeYMax - safeYMin
            val step = when {
                range <= 500 -> 50f
                range <= 1000 -> 100f
                range <= 2000 -> 200f
                range <= 5000 -> 500f
                else -> (range / 10).toInt() / 100 * 100f.coerceAtLeast(100f)
            }
            val ticks = mutableListOf<Float>()
            var current = safeYMin
            while (current <= safeYMax && ticks.size < 20) { // 限制刻度数量
                ticks.add(current)
                current += step
            }
            ticks
        } catch (e: Exception) {
            listOf(safeYMin, safeYMax) // 如果计算失败，使用最小和最大值
        }
    }
    
    Box(modifier = modifier) {
        // 图表Canvas（留出顶部空间给图例）
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 25.dp) // 图例高度 + 较小的间距
        ) {
            try {
                val width = size.width
                val height = size.height
                
                // 确保尺寸有效
                if (width <= 0f || height <= 0f) {
                    return@Canvas
                }
                
                // 图表边距
                val paddingLeft = 50.dp.toPx().coerceAtLeast(20f)
                val paddingRight = 20.dp.toPx().coerceAtLeast(10f)
                val paddingTop = 30.dp.toPx().coerceAtLeast(10f)
                val paddingBottom = 30.dp.toPx().coerceAtLeast(10f)
                
                val chartWidth = (width - paddingLeft - paddingRight).coerceAtLeast(10f)
                val chartHeight = (height - paddingTop - paddingBottom).coerceAtLeast(10f)
                val chartStartX = paddingLeft
                val chartStartY = paddingTop
                val chartEndX = width - paddingRight
                val chartEndY = height - paddingBottom
                
                // 绘制Y轴刻度线（横向线条）
                yTicks.forEach { tick ->
                    try {
                        val y = chartEndY - (tick - safeYMin) / yRange * chartHeight
                        
                        // 确保y在有效范围内
                        if (y >= chartStartY && y <= chartEndY) {
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.3f),
                                start = Offset(chartStartX, y),
                                end = Offset(chartEndX, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    } catch (e: Exception) {
                        // 跳过无效的刻度线
                    }
                }
                
                // 绘制X轴
                drawLine(
                    color = Color.Gray,
                    start = Offset(chartStartX, chartEndY),
                    end = Offset(chartEndX, chartEndY),
                    strokeWidth = 2.dp.toPx()
                )
                
                if (validData.isNotEmpty() && chartWidth > 0f) {
                    val pointCount = validData.size
                    val xStep = if (pointCount > 1) chartWidth / (pointCount - 1) else 0f
                    
                    // 定义三条曲线的颜色
                    val colorCun = Color(0xFF2196F3)   // 寸 - 蓝色
                    val colorGuan = Color(0xFF4CAF50)  // 关 - 绿色
                    val colorChi = Color(0xFFFF9800)   // 尺 - 橙色
                    
                    // 绘制寸（第1列）曲线
                    if (validData.any { it.column1 > 0 }) {
                        val pathCun = Path()
                        var hasValidPoint = false
                        validData.forEachIndexed { index, point ->
                            try {
                                val x = chartStartX + index * xStep
                                val y = chartEndY - ((point.column1 - safeYMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                                
                                if (index == 0) {
                                    pathCun.moveTo(x, y)
                                    hasValidPoint = true
                                } else {
                                    pathCun.lineTo(x, y)
                                }
                            } catch (e: Exception) {
                                // 跳过无效的点
                            }
                        }
                        if (hasValidPoint) {
                            drawPath(
                                path = pathCun,
                                color = colorCun,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                    
                    // 绘制关（第4列）曲线
                    if (validData.any { it.column4 > 0 }) {
                        val pathGuan = Path()
                        var hasValidPoint = false
                        validData.forEachIndexed { index, point ->
                            try {
                                val x = chartStartX + index * xStep
                                val y = chartEndY - ((point.column4 - safeYMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                                
                                if (index == 0) {
                                    pathGuan.moveTo(x, y)
                                    hasValidPoint = true
                                } else {
                                    pathGuan.lineTo(x, y)
                                }
                            } catch (e: Exception) {
                                // 跳过无效的点
                            }
                        }
                        if (hasValidPoint) {
                            drawPath(
                                path = pathGuan,
                                color = colorGuan,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                    
                    // 绘制尺（第7列）曲线
                    if (validData.any { it.column7 > 0 }) {
                        val pathChi = Path()
                        var hasValidPoint = false
                        validData.forEachIndexed { index, point ->
                            try {
                                val x = chartStartX + index * xStep
                                val y = chartEndY - ((point.column7 - safeYMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                                
                                if (index == 0) {
                                    pathChi.moveTo(x, y)
                                    hasValidPoint = true
                                } else {
                                    pathChi.lineTo(x, y)
                                }
                            } catch (e: Exception) {
                                // 跳过无效的点
                            }
                        }
                        if (hasValidPoint) {
                            drawPath(
                                path = pathChi,
                                color = colorChi,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                // 如果绘制失败，不显示任何内容
            }
        }
        
        // Y轴标签（传入实际的范围和刻度）
        SafeYAxisLabelsForResultEnglish(
            yTicks = yTicks.map { it.toInt() },
            yMin = safeYMin,
            yMax = safeYMax,
            modifier = Modifier.fillMaxSize()
        )
        
        // 图例：放在图表上方
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 寸 - 蓝色
            SafeLegendItemForResultEnglish("Cun", Color(0xFF2196F3))
            // 关 - 绿色
            SafeLegendItemForResultEnglish("Guan", Color(0xFF4CAF50))
            // 尺 - 橙色
            SafeLegendItemForResultEnglish("Chi", Color(0xFFFF9800))
        }
    }
}

/**
 * 安全的Y轴标签组件
 */
@Composable
internal fun SafeYAxisLabelsForResultEnglish(
    yTicks: List<Int>,
    yMin: Float,
    yMax: Float,
    modifier: Modifier = Modifier
) {
    val yRange = (yMax - yMin).coerceAtLeast(1f)
    
    BoxWithConstraints(modifier = modifier) {
        val paddingLeft = 50.dp
        val paddingTop = 55.dp
        val paddingBottom = 30.dp
        val chartHeight = (maxHeight - paddingTop - paddingBottom).coerceAtLeast(0.dp)
        
        // 只在有效范围内渲染标签
        if (chartHeight > 0.dp && yRange > 0f && yTicks.isNotEmpty()) {
            yTicks.forEach { tick ->
                // 安全计算位置
                val yRatio = if (yRange > 0f) {
                    ((tick - yMin) / yRange).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val yPosition = 1f - yRatio
                val textY = paddingTop + chartHeight * yPosition
                
                // 确保位置在有效范围内
                if (textY >= 0.dp && textY <= maxHeight && !tick.toString().isEmpty()) {
                    Text(
                        text = tick.toString(),
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = ReportDetailsScreenFontSizes.fontSize12,
                            color = Color.Gray
                        ),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(
                                x = 8.dp,
                                y = textY - 6.dp
                            )
                    )
                }
            }
        }
    }
}

/**
 * 安全的图例项
 */
@Composable
internal fun SafeLegendItemForResultEnglish(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(2.dp)
                .background(color)
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 14.sp,
                color = Color(0xFF4D2D1B)
            )
        )
    }
}
