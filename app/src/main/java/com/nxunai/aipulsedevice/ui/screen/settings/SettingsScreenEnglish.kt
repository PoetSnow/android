package com.nxunai.aipulsedevice.ui.screen.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.screen.SettingsItem

/**
 * 设置页面英文UI（主布局）
 */
@Composable
fun SettingsScreenEnglish(
    selectedItem: SettingsItem?,
    onItemSelected: (SettingsItem) -> Unit,
    onRebootClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：home_bg.png，填充整个屏幕
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "Settings Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 屏幕可用高度：600 - 60(顶部导航) = 540px
        // 按钮高度：50px
        val buttonHeight = 50.dp
        val firstGroupButtonSpacing = 30.dp // 第一组按钮之间的间距
        val dividerSpacing = 20.dp // 分割线与按钮的间距
        val firstButtonTop = 100.dp // 第一个按钮的top位置

        // 第一组按钮配置：文本、对应的SettingsItem（英文硬编码）
        val firstGroupButtons = listOf(
            Pair("Wi-Fi", SettingsItem.WiFi),
            Pair("Language", SettingsItem.Language),
            Pair("Brightness", SettingsItem.Brightness),
            Pair("About Device", SettingsItem.AboutDevice)
        )

        // 创建第一组按钮
        firstGroupButtons.forEachIndexed { index, (text, item) ->
            val yOffset = firstButtonTop + ((index * (buttonHeight + firstGroupButtonSpacing).value).dp)
            val isSelected = selectedItem == item

            Box(
                modifier = Modifier
                    .offset(x = 30.dp, y = yOffset)
                    .width(150.dp)
                    .height(buttonHeight)
                    .pointerInput(item) {
                        detectTapGestures {
                            onItemSelected(item)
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

        // 分割线：在第一组最后一个按钮下方
        val firstGroupLastButtonBottom = firstButtonTop + ((firstGroupButtons.size * (buttonHeight + firstGroupButtonSpacing).value).dp) - firstGroupButtonSpacing
        val dividerY = firstGroupLastButtonBottom + dividerSpacing

        Box(
            modifier = Modifier
                .offset(x = 30.dp, y = dividerY)
                .width(150.dp)
                .height(1.dp)
                .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
        )

        // 第二组按钮配置：重启（英文硬编码）
        val secondGroupButtons = listOf(
            Pair("Reboot", SettingsItem.Reboot)
        )

        // 创建第二组按钮（在分割线下方）
        secondGroupButtons.forEachIndexed { index, (text, item) ->
            val secondGroupFirstButtonTop = dividerY + dividerSpacing
            val secondGroupButtonSpacing = 30.dp // 第二组按钮之间的间距（与第一组保持一致）
            val yOffset = secondGroupFirstButtonTop + ((index * (buttonHeight + secondGroupButtonSpacing).value).dp)
            val isSelected = selectedItem == item

            Box(
                modifier = Modifier
                    .offset(x = 30.dp, y = yOffset)
                    .width(150.dp)
                    .height(buttonHeight)
                    .pointerInput(item) {
                        detectTapGestures {
                            when (item) {
                                SettingsItem.Reboot -> {
                                    onRebootClick()
                                }
                                else -> {
                                    onItemSelected(item)
                                }
                            }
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
                contentDescription = "Settings Content Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )

            // 内容区域（由外部传入）
            content()
        }
    }
}
