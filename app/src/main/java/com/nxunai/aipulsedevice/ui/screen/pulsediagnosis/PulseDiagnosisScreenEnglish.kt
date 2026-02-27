package com.nxunai.aipulsedevice.ui.screen.pulsediagnosis

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.components.PulseChart
import com.nxunai.aipulsedevice.ui.viewmodel.ChartDataPoint

/**
 * 脉诊页面英文UI
 */
@Composable
fun PulseDiagnosisScreenEnglish(
    chartData: List<ChartDataPoint>,
    isStartSelected: Boolean,
    isStartEnabled: Boolean,
    startButtonText: String,
    startButtonPainter: androidx.compose.ui.graphics.painter.Painter,
    onStartClick: () -> Unit,
    isStopSelected: Boolean,
    isStopEnabled: Boolean,
    stopButtonPainter: androidx.compose.ui.graphics.painter.Painter,
    onStopClick: () -> Unit,
    isViewResultSelected: Boolean,
    isViewResultEnabled: Boolean,
    viewResultButtonPainter: androidx.compose.ui.graphics.painter.Painter,
    onViewResultClick: () -> Unit,
    customFontFamily: FontFamily
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：home_bg.png
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "Home Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )
        
        // TopNavigationBar 已由 MainActivity 全局管理，此处不需要重复显示
        
        // 左侧：图表区域（背景图 setting_bg.png，尺寸 760*490）
        Box(
            modifier = Modifier
                .offset(x = 50.dp, y = 80.dp)
                .width(760.dp)
                .height(490.dp)
        ) {
            // 背景图：setting_bg.png（不压缩，原图显示）
            Image(
                painter = painterResource(id = R.drawable.setting_bg),
                contentDescription = "Chart Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )
            
            // 图表内容和标识（上下左右留一点padding）
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // 线条标识：示例线条 + 文字（Cun, Guan, Chi），使用对应的线条颜色
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp), // 增加顶部间距
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cun（第1列）- 蓝色示例线条 + 文字
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 示例线条（蓝色）
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(2.dp)
                                .background(Color(0xFF2196F3)) // 蓝色，对应第1列
                        )
                        Text(
                            text = "Cun",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF2196F3), // 蓝色，对应第1列
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                    // Guan（第4列）- 绿色示例线条 + 文字
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 示例线条（绿色）
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(2.dp)
                                .background(Color(0xFF4CAF50)) // 绿色，对应第4列
                        )
                        Text(
                            text = "Guan",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4CAF50), // 绿色，对应第4列
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                    // Chi（第7列）- 橙色示例线条 + 文字
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 示例线条（橙色）
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(2.dp)
                                .background(Color(0xFFFF9800)) // 橙色，对应第7列
                        )
                        Text(
                            text = "Chi",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFFFF9800), // 橙色，对应第7列
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
                
                // 图表区域（铺满剩余空间）
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    // 直接使用 PulseChart 组件（它会填充整个 Box）
                    PulseChart(data = chartData)
                }
            }
        }
        
        // 右侧：按钮区域（绝对定位）
        // 开始按钮（使用图片背景，实现单选，绝对定位：top: 100px, left: 844px）
        Box(
            modifier = Modifier
                .offset(x = 844.dp, y = 100.dp)
                .width(startButtonPainter.intrinsicSize.width.dp)
                .height(startButtonPainter.intrinsicSize.height.dp)
                .pointerInput(isStartEnabled) {
                    if (isStartEnabled) {
                        detectTapGestures {
                            onStartClick()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = startButtonPainter,
                contentDescription = startButtonText,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None // 原图显示
            )
            Text(
                text = startButtonText,
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = if (isStartEnabled) Color(0xFF4D2D1B) else Color(0xFF999999),
                    fontWeight = FontWeight(400),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }
        
        // 停止按钮（使用图片背景，实现单选，绝对定位：top: 180px, left: 844px）
        Box(
            modifier = Modifier
                .offset(x = 844.dp, y = 180.dp)
                .width(stopButtonPainter.intrinsicSize.width.dp)
                .height(stopButtonPainter.intrinsicSize.height.dp)
                .pointerInput(isStopEnabled) {
                    if (isStopEnabled) {
                        detectTapGestures {
                            onStopClick()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = stopButtonPainter,
                contentDescription = "Stop",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None // 原图显示
            )
            Text(
                text = "Stop",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = if (isStopEnabled) Color(0xFF4D2D1B) else Color(0xFF999999),
                    fontWeight = FontWeight(400),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }
        
        // 查看结果按钮（使用图片背景，实现单选，绝对定位：top: 260px, left: 844px）
        Box(
            modifier = Modifier
                .offset(x = 844.dp, y = 260.dp)
                .width(viewResultButtonPainter.intrinsicSize.width.dp)
                .height(viewResultButtonPainter.intrinsicSize.height.dp)
                .pointerInput(isViewResultEnabled) {
                    if (isViewResultEnabled) {
                        detectTapGestures {
                            onViewResultClick()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = viewResultButtonPainter,
                contentDescription = "View Result",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None // 原图显示
            )
            Text(
                text = "View Result",
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = if (isViewResultEnabled) Color(0xFF4D2D1B) else Color(0xFF999999),
                    fontWeight = FontWeight(400),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

/**
 * 全屏分析中loading遮罩（英文）
 * 当点击 View Result 按钮请求接口时显示转圈圈和"Analyzing..."文字
 */
@Composable
fun AnalysisLoadingOverlayEnglish(
    customFontFamily: FontFamily
) {
    // 阻止返回键关闭遮罩
    androidx.activity.compose.BackHandler(enabled = true) {
        // 不允许通过返回键关闭
    }
    
    // ========== 【全屏遮罩层】 ==========
    // 半透明黑色背景，覆盖整个屏幕，防止用户操作
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)) // 半透明黑色遮罩
            .pointerInput(Unit) {
                // 阻止所有点击事件
            },
        contentAlignment = Alignment.Center
    ) {
        // ========== 【转圈圈 + 文字提示】 ==========
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)  // 转圈圈和文字之间的间距
        ) {
            // ========== 【转圈圈组件 - CircularProgressIndicator】 ==========
            // Material3 提供的圆形进度指示器，自动旋转
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(48.dp),      // 尺寸：48dp × 48dp
                color = Color.White,                  // 颜色：白色（在黑色遮罩上更醒目）
                strokeWidth = 4.dp                   // 线条粗细：4dp
            )
            // ========== 【文字提示 - 智能分析中】 ==========
            Text(
                text = "Analyzing...",  // 智能分析中
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color.White,              // 文字颜色：白色
                    fontWeight = FontWeight(400),     // 字体粗细：正常
                    fontSize = 16.sp,                 // 字体大小：16sp（与 PhotoViewScreen 一致）
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center      // 文字居中
                )
            )
        }
    }
}
