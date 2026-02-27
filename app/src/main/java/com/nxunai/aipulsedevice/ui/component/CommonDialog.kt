package com.nxunai.aipulsedevice.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/**
 * 对话框按钮配置
 */
data class DialogButton(
    val text: String,           // 按钮文本
    val onClick: () -> Unit     // 点击回调
)

/**
 * 通用对话框组件
 * 
 * @param showDialog 是否显示对话框
 * @param message 消息内容（支持多行文本）
 * @param buttons 按钮列表（横向排列）
 * @param dismissible 是否可点击外部关闭（默认true）
 * @param cancelable 是否可返回键关闭（默认true）
 * @param onDismiss 点击外部关闭时的回调（如果为null，则调用第一个按钮的回调）
 */
@Composable
fun CommonDialog(
    showDialog: Boolean,
    message: String,
    buttons: List<DialogButton>,
    dismissible: Boolean = true,
    cancelable: Boolean = true,
    onDismiss: (() -> Unit)? = null
) {
    if (!showDialog || message.isEmpty() || buttons.isEmpty()) return

    // 阻止返回键关闭弹窗（如果不可取消）
    if (!cancelable) {
        BackHandler(enabled = showDialog) {
            // 不允许通过返回键关闭
        }
    }

    val customFontFamily = AppFontFamily

    // 蒙版层：半透明黑色背景，覆盖整个屏幕
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .then(
                if (dismissible) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures {
                            // 点击蒙版外部区域关闭对话框
                            onDismiss?.invoke() ?: buttons.firstOrNull()?.onClick()
                        }
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // 对话框内容：使用背景图片 input_wifi.png
        Box(
            modifier = Modifier
                .width(390.dp)
                .height(260.dp),
            contentAlignment = Alignment.Center
        ) {
            // 背景图片 - 使用 FillBounds 确保完全填充，不留空白
            Image(
                painter = painterResource(id = R.drawable.input_wifi),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds // 改为 FillBounds，确保完全填充不留空白
            )
            
            // 内容区域
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 30.dp, end = 30.dp, top = 20.dp, bottom = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                // 消息区域（支持多行文本）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top=25.dp)
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        text = message,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            fontSize = 19.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight(400),
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            color = Color(0xFF4D2D1B),
                            textAlign = TextAlign.Left
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 3.dp)
                    )
                }
                
                // 按钮区域（横向排列）
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 预先计算按钮尺寸
                    val btnOkPainter = painterResource(id = R.drawable.btn_ok)
                    val defaultButtonWidth = 140.dp // 默认按钮宽度
                    val buttonHeight = 40.dp // 固定高度
                    
                    buttons.forEachIndexed { index, button ->
                        // 根据按钮文本动态设置宽度："Go to Settings" 使用更宽的按钮
                        val buttonWidth = when {
                            button.text.contains("Go to Settings", ignoreCase = true) -> 200.dp
                            button.text.contains("去设置", ignoreCase = true) -> 200.dp
                            else -> defaultButtonWidth
                        }
                        
                        Box(
                            modifier = Modifier
                                .width(buttonWidth) // 根据文本动态设置宽度
                                .height(buttonHeight) // 使用固定高度
                                .pointerInput(button) {
                                    detectTapGestures {
                                        button.onClick()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = btnOkPainter,
                                contentDescription = button.text,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds // 确保完全填充
                            )
                            Text(
                                text = button.text,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 22.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .fillMaxWidth(), // 填充整个按钮宽度
                                maxLines = 1, // 限制为单行，防止换行
                                overflow = TextOverflow.Ellipsis // 超出部分显示省略号
                            )
                        }
                        
                        // 按钮之间的间距（最后一个不添加）
                        if (index < buttons.size - 1) {
                            Spacer(modifier = Modifier.width(19.dp))
                        }
                    }
                }
            }
        }
    }
}
