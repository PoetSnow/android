package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.viewmodel.ShootExampleViewModel
import com.nxunai.aipulsedevice.utils.LocaleHelper
import kotlinx.coroutines.launch

/**
 * 拍摄示例页面
 * 显示拍摄示例图片列表，支持左右滑动浏览
 */
@Composable
fun ShootExampleScreen(
    exampleType: Int,
    onBackClick: () -> Unit,
    viewModel: ShootExampleViewModel = viewModel(
        factory = AppViewModelFactory.createShootExampleViewModel(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // 全局字体（HYXuanSong75J）
    val customFontFamily = AppFontFamily

    // 获取当前语言类型
    var languageType by remember { mutableStateOf("zh") }
    val coroutineScope = rememberCoroutineScope()

    // 获取当前语言
    LaunchedEffect(Unit) {
        languageType = LocaleHelper.getLanguage(context).code
        // 调用API获取数据
        viewModel.fetchSampleImages(type = exampleType, languageType = languageType)
    }

    // 判断是否应该显示加载状态：正在加载 或 没有数据且没有错误（初始状态）
    val shouldShowLoading = uiState.isLoading || (uiState.images.isEmpty() && uiState.error == null)

    // 使用绝对定位布局，类似其他页面
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：home_bg.png，填充整个屏幕
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 内容区域：图片列表
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = 80.dp)
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            if (shouldShowLoading) {
                // 加载中显示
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
                            text = "加载中...",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp
                            )
                        )
                    }
                }
            } else {
                val errorMessage = uiState.error
                if (errorMessage != null) {
                    // 错误显示
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = errorMessage,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFFFF0000),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                            TextButton(
                                onClick = {
                                    viewModel.clearError()
                                    coroutineScope.launch {
                                        languageType = LocaleHelper.getLanguage(context).code
                                        viewModel.fetchSampleImages(
                                            type = exampleType,
                                            languageType = languageType
                                        )
                                    }
                                }
                            ) {
                                Text(
                                    text = "重试",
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
                } else if (uiState.images.isEmpty()) {
                    // 空数据提示
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无拍摄示例",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF999999),
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp
                            )
                        )
                    }
                } else {
                    // 使用 HorizontalPager 实现左右滑动
                    val pageCount = uiState.images.size
                    val pagerState = rememberPagerState(pageCount = { pageCount })

                    Box(modifier = Modifier.fillMaxSize()) {
                        // 左右滑动的图片列表
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val imageUrl = uiState.images.getOrNull(page)
                            if (imageUrl != null) {
                                // 使用居中的 Box 包裹图片容器
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(1000.dp)
                                            .height(500.dp)
                                            .offset(y = (-50).dp)
                                            .clipToBounds(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(imageUrl)
                                                .size(Size(1000, 500))
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "拍摄示例",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(),
                                            contentScale = ContentScale.Fit
                                        )
                                    }
                                }
                            }
                        }

                        // 页面指示器：显示在底部中间
                        if (pageCount > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = (-20).dp)
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                repeat(pageCount) { index ->
                                    val isSelected = pagerState.currentPage == index
                                    Canvas(
                                        modifier = Modifier.size(8.dp)
                                    ) {
                                        drawCircle(
                                            color = if (isSelected)
                                                Color(0xFF4D2D1B)
                                            else
                                                Color(0xFF4D2D1B).copy(alpha = 0.3f),
                                            radius = size.minDimension / 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

