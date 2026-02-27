package com.nxunai.aipulsedevice.ui.screen.userguide

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.ui.screen.userguide.content.UsageInstructionsContent
import com.nxunai.aipulsedevice.ui.screen.userguide.content.VideoContent

/**
 * 用户指南页面（中文）
 * 左右布局：左边是功能列表，右边是对应的功能操作区域
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGuideScreenChinese(
    statusBarViewModel: StatusBarViewModel,
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.UserGuideViewModel = viewModel(
        factory = AppViewModelFactory.createUserGuideViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()

    // 页面进入时获取数据
    LaunchedEffect(Unit) {
        viewModel.fetchUserGuide()
    }

    // 判断是否应该显示加载状态：只在真正加载中时显示
    val shouldShowLoading = uiState.isLoading

    // 当前选中的指南项，默认选中第一个（使用说明）
    var selectedItem by remember {
        mutableStateOf<UserGuideItem?>(UserGuideItem.UsageInstructions)
    }

    // 使用绝对定位布局，类似设置页面的方式
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：home_bg.png，填充整个屏幕
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "用户指南背景",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 按钮配置
        val buttonHeight = 50.dp
        val buttonSpacing = 30.dp // 按钮之间的间距
        val firstButtonTop = 100.dp // 第一个按钮的top位置

        // 按钮配置：文本、对应的UserGuideItem
        val buttons = listOf(
            Pair("使用说明", UserGuideItem.UsageInstructions),
            Pair("视频", UserGuideItem.Video)
        )

        // 创建按钮
        buttons.forEachIndexed { index, (text, item) ->
            val yOffset = firstButtonTop + ((index * (buttonHeight + buttonSpacing).value).dp)
            val isSelected = selectedItem == item

            Box(
                modifier = Modifier
                    .offset(x = 30.dp, y = yOffset)
                    .width(150.dp)
                    .height(buttonHeight)
                    .pointerInput(item) {
                        detectTapGestures {
                            selectedItem = item
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // 按钮背景图
                val buttonResId = if (isSelected)
                    R.drawable.btn_select
                else
                    R.drawable.btn_noselect
                Image(
                    painter = painterResource(id = buttonResId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.None
                )

                // 按钮文字
                Text(
                    text = text,
                    modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(
                        color = Color(0xFF4D2D1B),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // 右侧内容区域：width: 760px, height: 490px, top: 90px, left: 220px
        Box(
            modifier = Modifier
                .offset(x = 220.dp, y = 90.dp)
                .width(760.dp)
                .height(490.dp)
        ) {
            // 右侧内容区域的背景图
            Image(
                painter = painterResource(id = R.drawable.setting_bg),
                contentDescription = "用户指南内容背景",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )

            // 根据选中的按钮显示对应的内容（只在数据加载完成后显示）
            if (!shouldShowLoading && uiState.error == null && uiState.result != null) {
                when (selectedItem) {
                    UserGuideItem.UsageInstructions -> {
                        UsageInstructionsContent(uiState.result)
                    }

                    UserGuideItem.Video -> {
                        VideoContent(uiState.result)
                    }

                    null -> {
                        // 未选中任何项时，只显示背景图
                    }
                }
            }

            // 显示加载中或错误信息（只在右侧内容区域内显示）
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
                                color = Color.Red,
                                fontWeight = FontWeight(600),
                                fontSize = 18.sp
                            )
                        )
                        Text(
                            text = errorMsg,
                            style = TextStyle(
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
}
