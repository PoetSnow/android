package com.nxunai.aipulsedevice.ui.component.navigationbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Wifi1Bar
import androidx.compose.material.icons.filled.Wifi2Bar
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.utils.TimezoneDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 顶部导航栏组件 - 英文版本
 * 包含主区域（60px高）和两条装饰线条
 * 显示标题、信号状态和电池电量
 */
@Composable
fun TopNavigationBarEnglish(
    title: String,
    viewModel: StatusBarViewModel,
    modifier: Modifier = Modifier,
    showBackButtons: Boolean = false,
    onBackClick: () -> Unit = {},
    onBackHomeClick: () -> Unit = {}
) {
    // 使用默认字体
    val fontFamily = AppFontFamily
    
    // 颜色定义
    val primaryColor = Color(0x66B78D75) // rgba(183, 141, 117, 0.4)
    val lineColor1 = Color(0xFFB78D75) // #B78D75
    val lineColor2 = Color(0x99B78D75) // rgba(183, 141, 117, 0.6)
    val titleColor = Color(0xFF4D2D1B) // #4D2D1B
    
    // 使用 collectAsState 直接收集状态，避免 LaunchedEffect 重新执行导致的闪烁
    val networkStatus by viewModel.networkStatus.collectAsState()
    val signalStrength by viewModel.signalStrength.collectAsState()
    
    // 缓存计算值，避免每次重组时重新计算
    val signalColor = remember { Color(0xFF4A1D06) } // #4A1D06
    val isNetworkActive = remember(networkStatus) {
        networkStatus != StatusBarViewModel.NetworkStatus.Disconnected && 
        networkStatus != StatusBarViewModel.NetworkStatus.Unknown
    }
    
    val wifiIcon = remember(networkStatus, signalStrength) {
        when {
            !isNetworkActive -> Icons.Default.WifiOff
            signalStrength == 1 -> Icons.Default.Wifi1Bar
            signalStrength == 2 -> Icons.Default.Wifi2Bar
            signalStrength >= 3 -> Icons.Default.Wifi
            else -> Icons.Default.WifiOff
        }
    }
    
    val wifiIconColor = remember(isNetworkActive) {
        if (isNetworkActive) {
            signalColor
        } else {
            signalColor.copy(alpha = 0.5f)
        }
    }
    
    // 日期时间状态和更新
    var currentDateTime by remember { mutableStateOf("") }
    var detectedTimezoneId by remember { mutableStateOf<String?>(null) }
    var isDetectingTimezone by remember { mutableStateOf(false) }
    var hasTriedInitialDetection by remember { mutableStateOf(false) }
    
    val isNetworkAvailable by viewModel.isNetworkAvailable.collectAsState()
    
    LaunchedEffect(isNetworkAvailable) {
        if (isNetworkAvailable && !isDetectingTimezone) {
            isDetectingTimezone = true
            try {
                withContext(Dispatchers.IO) {
                    val timezoneId = TimezoneDetector.detectTimezoneFromNetwork()
                    if (timezoneId != null) {
                        detectedTimezoneId = timezoneId
                    } else {
                        detectedTimezoneId = null
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("TopNavigationBar", "Timezone detection error: ${e.message}", e)
                detectedTimezoneId = null
            } finally {
                isDetectingTimezone = false
                hasTriedInitialDetection = true
            }
        } else if (!isNetworkAvailable) {
            detectedTimezoneId = null
            hasTriedInitialDetection = true
        }
    }
    
    LaunchedEffect(Unit) {
        if (!hasTriedInitialDetection && !isNetworkAvailable) {
            hasTriedInitialDetection = true
        }
    }
    
    val dateTimeFormat = remember(detectedTimezoneId) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).apply {
            timeZone = if (detectedTimezoneId != null) {
                TimeZone.getTimeZone(detectedTimezoneId)
            } else {
                TimeZone.getDefault()
            }
        }
    }
    
    LaunchedEffect(dateTimeFormat) {
        currentDateTime = dateTimeFormat.format(Date())
        while (true) {
            delay(1000)
            currentDateTime = dateTimeFormat.format(Date())
        }
    }
    
    // 电量功能状态（当前被注释，设为false）
    val isBatteryEnabled = false
    
    // 网络图标位置和尺寸
    val wifiIconLeft = 20.dp
    val wifiIconWidth = 20.dp
    
    // 电量位置和尺寸
    val batteryLeft = 70.dp
    val batteryWidth = 36.dp
    val spacing = 10.dp // 每一项之间的间距为5dp
    
    // 流式布局：根据电量是否启用动态计算时间位置
    val dateTimeLeft = if (isBatteryEnabled) {
        // 电量启用：时间在电量右边
        batteryLeft + batteryWidth + spacing
    } else {
        // 电量禁用：时间在网络图标右边
        wifiIconLeft + wifiIconWidth + spacing
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        // 主区域背景
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(primaryColor)
        )
        
        // 网络信号图标
        Icon(
            imageVector = wifiIcon,
            contentDescription = "Network Signal",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 20.dp, y = 15.dp)
                .size(20.dp),
            tint = wifiIconColor
        )
        
        // 日期时间文本
        val dateTimeTextStyle = remember {
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 17.sp,
                color = signalColor,
                textAlign = TextAlign.Left
            )
        }
        
        Text(
            text = currentDateTime,
            style = dateTimeTextStyle,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = dateTimeLeft, y = 15.dp)
        )
        
        // 标题文本（英文版本）- 在整个顶部导航栏宽度上居中显示，以屏幕中心（512dp）为基准
        val titleTextStyle = remember {
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 26.sp, // 英文使用稍小的字体以适应更长的文本
                color = titleColor,
                textAlign = TextAlign.Center
            )
        }
        
        // 使用整个宽度，以屏幕中心为基准居中显示
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .offset(y = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = titleTextStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        // 返回按钮
        val backPainter = painterResource(id = R.drawable.back)
        Image(
            painter = backPainter,
            contentDescription = "Back",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 909.dp, y = 14.dp)
                .width(backPainter.intrinsicSize.width.dp)
                .height(backPainter.intrinsicSize.height.dp)
                .alpha(if (showBackButtons) 1f else 0f)
                .pointerInput(showBackButtons) {
                    if (showBackButtons) {
                        detectTapGestures {
                            onBackClick()
                        }
                    }
                },
            contentScale = ContentScale.None
        )
        
        // 首页按钮
        val homePainter = painterResource(id = R.drawable.home)
        Image(
            painter = homePainter,
            contentDescription = "Home",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 964.dp, y = 12.dp)
                .width(homePainter.intrinsicSize.width.dp)
                .height(homePainter.intrinsicSize.height.dp)
                .alpha(if (showBackButtons) 1f else 0f)
                .pointerInput(showBackButtons) {
                    if (showBackButtons) {
                        detectTapGestures {
                            onBackHomeClick()
                        }
                    }
                },
            contentScale = ContentScale.None
        )
        
        // 第一条线条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .align(Alignment.TopStart)
                .offset(y = 50.dp)
                .background(lineColor1)
        )
        
        // 第二条线条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.TopStart)
                .offset(y = 58.dp)
                .background(lineColor2)
        )
    }
}
