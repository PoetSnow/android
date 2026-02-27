package com.nxunai.aipulsedevice.ui.screen


import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.screen.settings.DeviceActivationContentChinese
import com.nxunai.aipulsedevice.ui.screen.settings.DeviceActivationContentEnglish
import com.nxunai.aipulsedevice.ui.screen.settings.LanguageSettingsContentChinese
import com.nxunai.aipulsedevice.ui.screen.settings.LanguageSettingsContentEnglish
import com.nxunai.aipulsedevice.ui.screen.settings.NetworkSettingsContentChinese
import com.nxunai.aipulsedevice.ui.screen.settings.NetworkSettingsContentEnglish
import com.nxunai.aipulsedevice.ui.screen.settings.SettingsScreenChinese
import com.nxunai.aipulsedevice.ui.screen.settings.SettingsScreenEnglish
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.utils.*
import com.nxunai.aipulsedevice.utils.BrightnessManager

/**
 * 设置项枚举
 */
enum class SettingsItem {
    WiFi,            // WI-FI
    Language,        // 语言
    Brightness,      // 亮度
    AboutDevice,     // 关于本机（原设备激活）
    About,           // 关于我们
    Reboot,          // 重启
    // Shutdown         // 关机（暂时注释）
}


/**
 * 设置页面
 * 左右布局：左边是功能列表，右边是对应的功能操作区域
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    statusBarViewModel: StatusBarViewModel,
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {},
    onLanguageChanged: ((LocaleHelper.Language) -> Unit)? = null // 语言切换回调
) {
    val context = LocalContext.current
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 选中的设置项（默认选中 WiFi）
    var selectedItem by remember { mutableStateOf<SettingsItem?>(SettingsItem.WiFi) }
    
    // 重启对话框状态
    var showRebootDialog by remember { mutableStateOf(false) }
    
    // 语言切换回调
    val onLanguageChangedHandler: (LocaleHelper.Language) -> Unit = { newLanguage ->
        onLanguageChanged?.invoke(newLanguage)
    }
    
    // 根据当前语言显示对应的UI
    when (currentLanguage) {
        LocaleHelper.Language.CHINESE -> {
            SettingsScreenChinese(
                selectedItem = selectedItem,
                onItemSelected = { item -> selectedItem = item },
                onRebootClick = { showRebootDialog = true },
                content = {
                    // 根据选中的按钮显示对应的内容
                    when (selectedItem) {
                        SettingsItem.WiFi -> {
                            NetworkSettingsContentChinese(statusBarViewModel = statusBarViewModel)
                        }
                        SettingsItem.Language -> {
                            LanguageSettingsContentChinese(onLanguageChanged = onLanguageChangedHandler)
                        }
                        SettingsItem.Brightness -> {
                            BrightnessSettingsContent()
                        }
                        SettingsItem.AboutDevice -> {
                            DeviceActivationContentChinese()
                        }
                        null -> {
                            // 未选中任何项时，只显示背景图
                        }
                        else -> {
                            // 未选中任何项
                        }
                    }
                }
            )
        }
        LocaleHelper.Language.ENGLISH -> {
            SettingsScreenEnglish(
                selectedItem = selectedItem,
                onItemSelected = { item -> selectedItem = item },
                onRebootClick = { showRebootDialog = true },
                content = {
                    // 根据选中的按钮显示对应的内容
                    when (selectedItem) {
                        SettingsItem.WiFi -> {
                            NetworkSettingsContentEnglish(statusBarViewModel = statusBarViewModel)
                        }
                        SettingsItem.Language -> {
                            LanguageSettingsContentEnglish(onLanguageChanged = onLanguageChangedHandler)
                        }
                        SettingsItem.Brightness -> {
                            BrightnessSettingsContent()
                        }
                        SettingsItem.AboutDevice -> {
                            DeviceActivationContentEnglish()
                        }
                        null -> {
                            // 未选中任何项时，只显示背景图
                        }
                        else -> {
                            // 未选中任何项
                        }
                    }
                }
            )
        }
    }
    
    // 重启确认对话框
    if (showRebootDialog) {
        CommonDialog(
            showDialog = showRebootDialog,
            message = stringResource(R.string.confirm_reboot_message),
            buttons = listOf(
                DialogButton(stringResource(R.string.cancel)) {
                    showRebootDialog = false
                },
                DialogButton(stringResource(R.string.confirm)) {
                    showRebootDialog = false
                    // 执行重启操作
                    try {
                        val process = Runtime.getRuntime().exec("su")
                        val os = process.outputStream
                        os.write("reboot\n".toByteArray())
                        os.flush()
                        os.close()
                    } catch (e: Exception) {
                        Log.e("SettingsScreen", "重启失败: ${e.message}", e)
                    }
                }
            ),
            dismissible = true,
            cancelable = true,
            onDismiss = { showRebootDialog = false }
        )
    }
}

// SettingsMenuItem 已不再使用，按钮逻辑已移至 SettingsScreenChinese.kt 和 SettingsScreenEnglish.kt

// LanguageSettingsContent 已移至 settings/LanguageSettingsContentChinese.kt 和 LanguageSettingsContentEnglish.kt

/**
 * Wi-Fi网络信息
 */
internal data class WifiNetwork(
    val ssid: String,
    val signalStrength: Int, // RSSI值，范围通常为-100到0
    val isConnected: Boolean = false,
    val isSecured: Boolean = false // 是否需要密码
)


/**
 * Wi-Fi 连接结果
 */
internal data class WifiConnectResult(
    val success: Boolean,
    val errorMessage: String? = null
)

/**
 * 获取自定义字体
 */
@Composable
private fun getCustomFontFamily(context: android.content.Context): FontFamily {
    return AppFontFamily
}

/**
 * 亮度设置内容
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrightnessSettingsContent() {
    val context = LocalContext.current
    val activity = context as? androidx.activity.ComponentActivity
    var brightness by remember { mutableStateOf(50) } // 0-100 百分比
    
    // 获取当前亮度
    LaunchedEffect(Unit) {
        val systemBrightness = BrightnessManager.getSystemBrightness(context.contentResolver)
        brightness = ((systemBrightness / 255f) * 100f).toInt()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 30.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 亮度控制：左边暗图标 + 滑块 + 右边亮图标
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左边：暗图标
                Icon(
                    imageVector = Icons.Default.Brightness2, // 暗图标
                    contentDescription = "暗",
                    tint = Color(0xFF4D2D1B),
                    modifier = Modifier.size(32.dp)
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 中间：亮度滑块（自定义样式：宽度540px，高度20px，渐变背景，圆形滑动键）
                @OptIn(ExperimentalMaterial3Api::class)
                Slider(
                    value = brightness.toFloat(),
                    onValueChange = { newValue ->
                        brightness = newValue.toInt()
                        val systemBrightness = ((newValue / 100f) * 255f).toInt()
                        BrightnessManager.setSystemBrightness(context.contentResolver, systemBrightness)
                        activity?.let {
                            val windowBrightness = BrightnessManager.systemToWindowBrightness(systemBrightness)
                            BrightnessManager.setWindowBrightness(it, windowBrightness)
                        }
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.width(540.dp).height(20.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Transparent, // 使用自定义thumb，所以设为透明
                        activeTrackColor = Color.Transparent, // 使用自定义track，所以设为透明
                        inactiveTrackColor = Color.Transparent
                    ),
                    track = { sliderPositions ->
                        // 自定义track：矩形，圆角15px，渐变背景（左边#F3C669，右边#FCF4E2），带阴影
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .shadow(
                                    elevation = 5.dp,
                                    shape = RoundedCornerShape(15.dp),
                                    ambientColor = Color(0x80BA871F), // rgba(186, 135, 31, 0.5)
                                    spotColor = Color(0x80BA871F)
                                )
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFF3C669), // 左边颜色
                                            Color(0xFFFCF4E2)  // 右边颜色
                                        )
                                    ),
                                    shape = RoundedCornerShape(15.dp)
                                )
                        )
                    },
                    thumb = {
                        // 自定义thumb：圆形，30x30px，白色背景，3px边框（#4D2D1B），带阴影
                        // box-shadow: 0px 5px 5px 0px rgba(0, 0, 0, 0.2)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .shadow(
                                    elevation = 5.dp,
                                    shape = CircleShape,
                                    ambientColor = Color(0x33000000), // rgba(0, 0, 0, 0.2)
                                    spotColor = Color(0x33000000),
                                    clip = false
                                )
                        ) {
                            // 绘制白色圆形背景和边框
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = 3.dp,
                                        color = Color(0xFF4D2D1B),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 右边：亮图标
                Icon(
                    imageVector = Icons.Default.Brightness7, // 亮图标
                    contentDescription = "亮",
                    tint = Color(0xFF4D2D1B),
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // 亮度快捷按钮：0%、50%、100%
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 0% 按钮
                BrightnessQuickButton(
                    text = "0%",
                    onClick = {
                        brightness = 0
                        val systemBrightness = 0
                        BrightnessManager.setSystemBrightness(context.contentResolver, systemBrightness)
                        activity?.let {
                            val windowBrightness = BrightnessManager.systemToWindowBrightness(systemBrightness)
                            BrightnessManager.setWindowBrightness(it, windowBrightness)
                        }
                    }
                )
                
                // 50% 按钮
                BrightnessQuickButton(
                    text = "50%",
                    onClick = {
                        brightness = 50
                        val systemBrightness = ((50 / 100f) * 255f).toInt()
                        BrightnessManager.setSystemBrightness(context.contentResolver, systemBrightness)
                        activity?.let {
                            val windowBrightness = BrightnessManager.systemToWindowBrightness(systemBrightness)
                            BrightnessManager.setWindowBrightness(it, windowBrightness)
                        }
                    }
                )
                
                // 100% 按钮
                BrightnessQuickButton(
                    text = "100%",
                    onClick = {
                        brightness = 100
                        val systemBrightness = 255
                        BrightnessManager.setSystemBrightness(context.contentResolver, systemBrightness)
                        activity?.let {
                            val windowBrightness = BrightnessManager.systemToWindowBrightness(systemBrightness)
                            BrightnessManager.setWindowBrightness(it, windowBrightness)
                        }
                    }
                )
            }
        }
    }
}

/**
 * 亮度快捷按钮
 */
@Composable
private fun BrightnessQuickButton(
    text: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val customFontFamily = getCustomFontFamily(context)
    
    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures {
                    onClick()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 按钮背景图
        Image(
            painter = painterResource(id = R.drawable.btn_ok),
            contentDescription = text,
            contentScale = ContentScale.None
        )
        
        // 按钮文字
        Text(
            text = text,
            style = TextStyle(
                fontFamily = customFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight(400),
                fontStyle = FontStyle.Normal,
                color = Color(0xFF4D2D1B),
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.None
            )
        )
    }
}

