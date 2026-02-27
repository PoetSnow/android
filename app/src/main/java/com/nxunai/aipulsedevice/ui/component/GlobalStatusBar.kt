package com.nxunai.aipulsedevice.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Battery0Bar
import androidx.compose.material.icons.filled.Battery1Bar
import androidx.compose.material.icons.filled.Battery2Bar
import androidx.compose.material.icons.filled.Battery3Bar
import androidx.compose.material.icons.filled.Battery4Bar
import androidx.compose.material.icons.filled.Battery5Bar
import androidx.compose.material.icons.filled.Battery6Bar
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SignalWifi0Bar
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel

/**
 * 全局状态栏组件
 * 显示网络状态、电池电量、语言信息
 */
@Composable
fun GlobalStatusBar(
    viewModel: StatusBarViewModel,
    modifier: Modifier = Modifier
) {
    val networkStatus by viewModel.networkStatus.collectAsState()
    val batteryLevel by viewModel.batteryLevel.collectAsState()
    val isCharging by viewModel.isCharging.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧：网络状态
        NetworkStatusIndicator(networkStatus = networkStatus)
        
        Spacer(modifier = Modifier.weight(1f))
        
        // 中间：语言
        LanguageIndicator(language = currentLanguage)
        
        Spacer(modifier = Modifier.weight(1f))
        
        // 右侧：电池电量
        BatteryIndicator(
            batteryLevel = batteryLevel,
            isCharging = isCharging
        )
    }
}

/**
 * 网络状态指示器
 */
@Composable
private fun NetworkStatusIndicator(
    networkStatus: StatusBarViewModel.NetworkStatus
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val statusInfo = when (networkStatus) {
            StatusBarViewModel.NetworkStatus.WiFi -> {
                Pair(Icons.Default.SignalWifi4Bar, "WiFi")
            }
            StatusBarViewModel.NetworkStatus.Mobile -> {
                Pair(Icons.Default.SignalCellularAlt, "移动网络")
            }
            StatusBarViewModel.NetworkStatus.Ethernet -> {
                Pair(Icons.Default.SignalWifi4Bar, "以太网")
            }
            StatusBarViewModel.NetworkStatus.Connected -> {
                Pair(Icons.Default.SignalWifi4Bar, "已连接")
            }
            StatusBarViewModel.NetworkStatus.Disconnected -> {
                Pair(Icons.Default.WifiOff, "未连接")
            }
            StatusBarViewModel.NetworkStatus.Unknown -> {
                Pair(Icons.Default.SignalWifi0Bar, "未知")
            }
        }
        
        Icon(
            imageVector = statusInfo.first,
            contentDescription = statusInfo.second,
            modifier = Modifier.size(20.dp),
            tint = if (networkStatus == StatusBarViewModel.NetworkStatus.Disconnected) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
        Text(
            text = statusInfo.second,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 语言指示器
 */
@Composable
private fun LanguageIndicator(
    language: com.nxunai.aipulsedevice.utils.LocaleHelper.Language
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = language.displayName,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = language.displayName,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 电池电量指示器
 */
@Composable
private fun BatteryIndicator(
    batteryLevel: Int,
    isCharging: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // 电池图标
        val batteryIcon = when {
            isCharging -> Icons.Default.BatteryChargingFull
            batteryLevel >= 90 -> Icons.Default.Battery6Bar
            batteryLevel >= 75 -> Icons.Default.Battery5Bar
            batteryLevel >= 60 -> Icons.Default.Battery4Bar
            batteryLevel >= 45 -> Icons.Default.Battery3Bar
            batteryLevel >= 30 -> Icons.Default.Battery2Bar
            batteryLevel >= 15 -> Icons.Default.Battery1Bar
            else -> Icons.Default.Battery0Bar
        }
        
        Icon(
            imageVector = batteryIcon,
            contentDescription = "电池电量",
            modifier = Modifier.size(20.dp),
            tint = when {
                batteryLevel <= 15 -> MaterialTheme.colorScheme.error
                batteryLevel <= 30 -> Color(0xFFFF9800) // Orange
                else -> MaterialTheme.colorScheme.primary
            }
        )
        Text(
            text = "$batteryLevel%",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

