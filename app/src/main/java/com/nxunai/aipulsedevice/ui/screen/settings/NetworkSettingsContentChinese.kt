package com.nxunai.aipulsedevice.ui.screen.settings

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Wifi1Bar
import androidx.compose.material.icons.filled.Wifi2Bar
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.screen.WifiNetwork
import com.nxunai.aipulsedevice.ui.screen.WifiConnectResult
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

/**
 * 网络设置内容（中文UI）
 */
@Composable
fun NetworkSettingsContentChinese(
    statusBarViewModel: StatusBarViewModel
) {
    val context = LocalContext.current
    val wifiManager = remember { 
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    }
    
    // Wi-Fi开关状态（由UI控制，不通过广播同步）
    var isWifiEnabled by remember { 
        mutableStateOf(wifiManager?.isWifiEnabled ?: false)
    }
    
    // Wi-Fi网络列表
    var wifiNetworks by remember { 
        mutableStateOf(emptyList<WifiNetwork>())
    }
    
    // 已连接的网络SSID（从广播接收器中获取）
    var connectedSsid by remember { mutableStateOf<String?>(null) }
    
    // 密码输入对话框状态
    var showPasswordDialog by remember { mutableStateOf(false) }
    var selectedNetwork by remember { mutableStateOf<WifiNetwork?>(null) }
    var password by remember { mutableStateOf("") }
    
    // 错误提示对话框状态
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // 连接状态
    var isConnecting by remember { mutableStateOf(false) }
    
    // 判断网络是否需要密码（通过capabilities字段）
    fun isNetworkSecured(capabilities: String?): Boolean {
        if (capabilities.isNullOrEmpty()) return false
        return capabilities.contains("WPA", ignoreCase = true) ||
               capabilities.contains("WPA2", ignoreCase = true) ||
               capabilities.contains("WPA3", ignoreCase = true) ||
               capabilities.contains("WEP", ignoreCase = true) ||
               capabilities.contains("PSK", ignoreCase = true) ||
               capabilities.contains("EAP", ignoreCase = true)
    }
    
    // 获取当前已连接的Wi-Fi网络SSID
    fun getConnectedWifiSsid(): String? {
        if (wifiManager == null || !wifiManager.isWifiEnabled) {
            return null
        }
        
        val connectionInfo = wifiManager.connectionInfo ?: return null
        val ssid = connectionInfo.ssid?.replace("\"", "") ?: return null
        
        if (ssid.isEmpty() || ssid == "<unknown ssid>" || ssid == "0x" || ssid.startsWith("0x")) {
            return null
        }
        
        return ssid
    }
    
    // 处理扫描结果并更新网络列表
    fun updateWifiNetworks() {
        if (wifiManager == null || !wifiManager.isWifiEnabled) {
            wifiNetworks = emptyList()
            return
        }
        
        try {
            val scanResults = wifiManager.scanResults ?: emptyList()
            val currentConnectedSsid = connectedSsid
            
            val networks = mutableListOf<WifiNetwork>()
            
            scanResults
                .filter { result ->
                    val ssid = result.SSID
                    !ssid.isNullOrEmpty() && 
                    ssid != "<unknown ssid>" && 
                    ssid.trim().isNotEmpty()
                }
                .forEach { result ->
                    val ssid = result.SSID ?: ""
                    val isConnected = currentConnectedSsid != null && 
                        ssid.trim().equals(currentConnectedSsid.trim(), ignoreCase = true)
                    networks.add(
                        WifiNetwork(
                            ssid = ssid,
                            signalStrength = result.level,
                            isConnected = isConnected,
                            isSecured = isNetworkSecured(result.capabilities)
                        )
                    )
                }
    
            if (currentConnectedSsid != null) {
                val connectionInfo = wifiManager.connectionInfo
                val connectedRssi = connectionInfo?.rssi ?: -100
                
                val hasConnectedInList = networks.any { 
                    it.ssid.trim().equals(currentConnectedSsid.trim(), ignoreCase = true) 
                }
                
                if (!hasConnectedInList) {
                    val configuredNetworks = wifiManager.configuredNetworks
                    configuredNetworks?.find { config ->
                        config.SSID?.replace("\"", "") == currentConnectedSsid
                    }?.let { config ->
                        networks.add(
                            WifiNetwork(
                                ssid = currentConnectedSsid,
                                signalStrength = connectedRssi,
                                isConnected = true,
                                isSecured = !config.preSharedKey.isNullOrEmpty()
                            )
                        )
                    } ?: run {
                        networks.add(
                            WifiNetwork(
                                ssid = currentConnectedSsid,
                                signalStrength = connectedRssi,
                                isConnected = true,
                                isSecured = false
                            )
                        )
                    }
                } else {
                    networks.forEachIndexed { index, network ->
                        if (network.ssid.trim().equals(currentConnectedSsid.trim(), ignoreCase = true)) {
                            networks[index] = network.copy(
                                signalStrength = connectedRssi,
                                isConnected = true
                            )
                        }
                    }
                }
            }
            
            if (currentConnectedSsid != null) {
                networks.forEachIndexed { index, network ->
                    if (network.ssid.trim().equals(currentConnectedSsid.trim(), ignoreCase = true) && !network.isConnected) {
                        networks[index] = network.copy(isConnected = true)
                    }
                }
            }
            
            val distinctNetworks = networks.groupBy { it.ssid.trim() }.mapValues { (_, networkList) ->
                networkList.firstOrNull { it.isConnected } ?: networkList.first()
            }.values.toList()
            
            wifiNetworks = distinctNetworks
                .sortedWith(
                    compareByDescending<WifiNetwork> { it.isConnected }
                        .thenByDescending { it.signalStrength }
                )
            
            if (currentConnectedSsid != null) {
                wifiNetworks = wifiNetworks.map { network ->
                    if (network.ssid.trim().equals(currentConnectedSsid.trim(), ignoreCase = true) && !network.isConnected) {
                        network.copy(isConnected = true)
                    } else {
                        network
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("NetworkSettingsContent", "更新Wi-Fi网络列表失败: ${e.message}", e)
            if (wifiManager != null && wifiManager.isWifiEnabled) {
                val connectedSsid = getConnectedWifiSsid()
                if (connectedSsid != null) {
                    val connectionInfo = wifiManager.connectionInfo
                    val connectedRssi = connectionInfo?.rssi ?: -100
                    
                    val configuredNetworks = wifiManager.configuredNetworks
                    configuredNetworks?.find { it.SSID == "\"$connectedSsid\"" }?.let { config ->
                        wifiNetworks = listOf(
                            WifiNetwork(
                                ssid = connectedSsid,
                                signalStrength = connectedRssi,
                                isConnected = true,
                                isSecured = !config.preSharedKey.isNullOrEmpty()
                            )
                        )
                    }
                } else {
                    wifiNetworks = emptyList()
                }
            } else {
                wifiNetworks = emptyList()
            }
        }
    }
    
    // 连接Wi-Fi网络
    suspend fun connectToWifi(
        ssid: String,
        password: String,
        isSecured: Boolean
    ): WifiConnectResult {
        if (wifiManager == null) {
            return WifiConnectResult(false, null)
        }
        
        try {
            if (isSecured && password.isNotEmpty()) {
                val wifiConfig = android.net.wifi.WifiConfiguration().apply {
                    this.SSID = "\"$ssid\""
                    preSharedKey = "\"$password\""
                    allowedKeyManagement.set(android.net.wifi.WifiConfiguration.KeyMgmt.WPA_PSK)
                    allowedAuthAlgorithms.set(android.net.wifi.WifiConfiguration.AuthAlgorithm.OPEN)
                }
                
                var networkId = -1
                try {
                    val existingNetworks = wifiManager.configuredNetworks
                    val existingConfig = existingNetworks?.find { it.SSID == "\"$ssid\"" }
                    
                    if (existingConfig != null) {
                        networkId = existingConfig.networkId
                        wifiConfig.networkId = networkId
                        try {
                            val updateSuccess = wifiManager.updateNetwork(wifiConfig)
                            if (updateSuccess != -1) {
                                networkId = updateSuccess
                            } else {
                                try {
                                    wifiManager.removeNetwork(existingConfig.networkId)
                                    networkId = wifiManager.addNetwork(wifiConfig)
                                } catch (e: Exception) {
                                    networkId = wifiManager.addNetwork(wifiConfig)
                                }
                            }
                        } catch (e: Exception) {
                            networkId = wifiManager.addNetwork(wifiConfig)
                        }
                    } else {
                        networkId = wifiManager.addNetwork(wifiConfig)
                    }
                } catch (e: Exception) {
                    networkId = wifiManager.addNetwork(wifiConfig)
                }
                
                if (networkId != -1) {
                    val saveSuccess = try {
                        wifiManager.saveConfiguration()
                        true
                    } catch (e: Exception) {
                        false
                    }
                    
                    if (saveSuccess) {
                        val enableSuccess = wifiManager.enableNetwork(networkId, true)
                        if (enableSuccess) {
                            wifiManager.reconnect()
                            return WifiConnectResult(true)
                        }
                    }
                }
                            return WifiConnectResult(false, null)
            } else {
                val wifiConfig = android.net.wifi.WifiConfiguration().apply {
                    SSID = "\"$ssid\""
                    allowedKeyManagement.set(android.net.wifi.WifiConfiguration.KeyMgmt.NONE)
                }
                
                var networkId = -1
                try {
                    val existingNetworks = wifiManager.configuredNetworks
                    val existingConfig = existingNetworks?.find { it.SSID == "\"$ssid\"" }
                    
                    if (existingConfig != null) {
                        networkId = existingConfig.networkId
                        wifiConfig.networkId = networkId
                        try {
                            val updateSuccess = wifiManager.updateNetwork(wifiConfig)
                            if (updateSuccess != -1) {
                                networkId = updateSuccess
                            } else {
                                try {
                                    wifiManager.removeNetwork(existingConfig.networkId)
                                    networkId = wifiManager.addNetwork(wifiConfig)
                                } catch (e: Exception) {
                                    networkId = wifiManager.addNetwork(wifiConfig)
                                }
                            }
                        } catch (e: Exception) {
                            networkId = wifiManager.addNetwork(wifiConfig)
                        }
                    } else {
                        networkId = wifiManager.addNetwork(wifiConfig)
                    }
                } catch (e: Exception) {
                    networkId = wifiManager.addNetwork(wifiConfig)
                }
                
                if (networkId != -1) {
                    val saveSuccess = try {
                        wifiManager.saveConfiguration()
                        true
                    } catch (e: Exception) {
                        false
                    }
                    
                    if (saveSuccess) {
                        val enableSuccess = wifiManager.enableNetwork(networkId, true)
                        if (enableSuccess) {
                            wifiManager.reconnect()
                            return WifiConnectResult(true)
                        }
                    }
                }
                return WifiConnectResult(false, null)
            }
        } catch (e: Exception) {
            return WifiConnectResult(false, null)
        }
    }
    
    // 注册 BroadcastReceiver 监听网络开关和扫描结果
    DisposableEffect(Unit) {
        val wifiReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    WifiManager.WIFI_STATE_CHANGED_ACTION -> {
                        val wifiState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)
                        val isEnabled = wifiState == WifiManager.WIFI_STATE_ENABLED
                        
                        if (isEnabled) {
                            GlobalScope.launch {
                                kotlinx.coroutines.delay(800)
                                
                                GlobalScope.launch(Dispatchers.Main) {
                                    val ssid = getConnectedWifiSsid()
                                    connectedSsid = ssid
                                    updateWifiNetworks()
                                    
                                    if (ssid == null) {
                                        GlobalScope.launch {
                                            repeat(5) {
                                                kotlinx.coroutines.delay(1000)
                                                val retrySsid = getConnectedWifiSsid()
                                                if (retrySsid != null) {
                                                    GlobalScope.launch(Dispatchers.Main) {
                                                        connectedSsid = retrySsid
                                                        updateWifiNetworks()
                                                    }
                                                    return@launch
                                                }
                                            }
                                        }
                                    }
                                }
                                
                                try {
                                    kotlinx.coroutines.delay(200)
                                    wifiManager?.startScan()
                                } catch (e: Exception) {
                                    Log.e("NetworkSettingsContent", "触发扫描异常: ${e.message}", e)
                                }
                            }
                        } else {
                            GlobalScope.launch(Dispatchers.Main) {
                                connectedSsid = null
                                wifiNetworks = emptyList()
                            }
                        }
                    }
                    
                    WifiManager.SCAN_RESULTS_AVAILABLE_ACTION -> {
                        val scanSucceeded = intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
                        if (scanSucceeded) {
                            GlobalScope.launch(Dispatchers.Main) {
                                val ssid = getConnectedWifiSsid()
                                if (ssid != null && ssid != connectedSsid) {
                                    connectedSsid = ssid
                                }
                                updateWifiNetworks()
                            }
                        }
                    }
                }
            }
        }
        
        val intentFilter = IntentFilter().apply {
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        }
        context.registerReceiver(wifiReceiver, intentFilter)
        
        if (isWifiEnabled) {
            GlobalScope.launch(Dispatchers.Main) {
                kotlinx.coroutines.delay(500)
                val ssid = getConnectedWifiSsid()
                connectedSsid = ssid
                updateWifiNetworks()
                try {
                    wifiManager?.startScan()
                } catch (e: Exception) {
                    Log.e("NetworkSettingsContent", "初始化触发扫描异常: ${e.message}", e)
                }
            }
        }
        
        onDispose {
            try {
                context.unregisterReceiver(wifiReceiver)
            } catch (e: Exception) {
                Log.e("NetworkSettingsContent", "注销广播接收器失败: ${e.message}", e)
            }
        }
    }
    
    // 页面恢复（onResume）时刷新网络列表
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val actualState = wifiManager?.isWifiEnabled ?: false
                if (isWifiEnabled != actualState) {
                    isWifiEnabled = actualState
                }
                if (isWifiEnabled) {
                    updateWifiNetworks()
                    try {
                        wifiManager?.startScan()
                    } catch (e: Exception) {
                        Log.e("NetworkSettingsContent", "页面恢复触发扫描异常: ${e.message}", e)
                    }
                } else {
                    wifiNetworks = emptyList()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 30.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 顶部：无线局域网文字 + 开关
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "无线局域网",
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF4D2D1B)
                    )
                )
                
                Switch(
                    checked = isWifiEnabled,
                    onCheckedChange = { enabled ->
                        isWifiEnabled = enabled
                        wifiManager?.isWifiEnabled = enabled
                        
                        if (!enabled) {
                            wifiNetworks = emptyList()
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFFF8C42),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.Gray
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            if (isWifiEnabled) {
                if (wifiNetworks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "正在扫描网络…",
                            style = TextStyle(
                                fontSize = 16.sp,
                                color = Color(0xFF4D2D1B).copy(alpha = 0.6f)
                            )
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(
                            count = wifiNetworks.size,
                            key = { index -> wifiNetworks[index].ssid + index }
                        ) { index ->
                            val network = wifiNetworks[index]
                            WifiNetworkItemChinese(
                                network = network,
                                onClick = if (!network.isConnected) {
                                    {
                                        selectedNetwork = network
                                        password = ""
                                        showPasswordDialog = true
                                    }
                                } else {
                                    null
                                }
                            )
                            
                            if (index < wifiNetworks.size - 1) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFF4D2D1B).copy(alpha = 0.2f))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "请开启Wi-Fi以查看可用网络",
                        style = TextStyle(
                            fontSize = 16.sp,
                            color = Color(0xFF4D2D1B).copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    }
    
    // 自定义密码输入对话框
    if (showPasswordDialog && selectedNetwork != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .pointerInput(Unit) {
                    detectTapGestures {
                        showPasswordDialog = false
                        selectedNetwork = null
                        password = ""
                    }
                }
        ) {
            WifiPasswordDialogChinese(
                networkName = selectedNetwork!!.ssid,
                password = password,
                isConnecting = isConnecting,
                onPasswordChange = { password = it },
                onConfirm = {
                    isConnecting = true
                    GlobalScope.launch {
                        val result = connectToWifi(
                            ssid = selectedNetwork!!.ssid,
                            password = password,
                            isSecured = selectedNetwork!!.isSecured
                        )
                        
                        GlobalScope.launch(Dispatchers.Main) {
                            isConnecting = false
                            
                            if (result.success) {
                                showPasswordDialog = false
                                selectedNetwork = null
                                password = ""
                                GlobalScope.launch {
                                    kotlinx.coroutines.delay(2000)
                                    wifiManager?.startScan()
                                }
                            } else {
                                errorMessage = context.getString(R.string.connect_failed)
                                showErrorDialog = true
                            }
                        }
                    }
                },
                onDismiss = {
                    showPasswordDialog = false
                    selectedNetwork = null
                    password = ""
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (367 - 220).dp, y = (220 - 90).dp)
            )
        }
    }
    
    // 错误提示对话框
    if (showErrorDialog) {
        CommonDialog(
            showDialog = showErrorDialog,
            message = context.getString(R.string.connect_failed),
            buttons = listOf(
                DialogButton(context.getString(R.string.confirm)) {
                    showErrorDialog = false
                    errorMessage = null
                }
            ),
            dismissible = true,
            cancelable = true,
            onDismiss = {
                showErrorDialog = false
                errorMessage = null
            }
        )
    }
}

/**
 * Wi-Fi网络项（中文UI）
 */
@Composable
private fun WifiNetworkItemChinese(
    network: WifiNetwork,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures {
                            onClick()
                        }
                    }
                } else {
                    Modifier
                }
            )
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = network.ssid,
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF4D2D1B)
            )
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (network.isConnected) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.select_yes),
                        contentDescription = "已连接",
                        modifier = Modifier.size(24.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "已连接",
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight.Normal
                        )
                    )
                }
            } else {
                if (network.isSecured) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "需要密码",
                        tint = Color(0xFF4D2D1B),
                        modifier = Modifier.size(20.dp)
                    )
                }
                WifiSignalIcon(signalStrength = network.signalStrength)
            }
        }
    }
}

/**
 * Wi-Fi信号强度图标
 */
@Composable
private fun WifiSignalIcon(signalStrength: Int) {
    val signalLevel = when {
        signalStrength >= -55 -> 3
        signalStrength >= -70 -> 2
        signalStrength >= -85 -> 1
        else -> 0
    }
    
    val icon = when (signalLevel) {
        3 -> Icons.Default.Wifi
        2 -> Icons.Default.Wifi2Bar
        1 -> Icons.Default.Wifi1Bar
        else -> Icons.Default.WifiOff
    }
    
    Icon(
        imageVector = icon,
        contentDescription = "信号强度",
        tint = Color(0xFF4D2D1B),
        modifier = Modifier.size(24.dp)
    )
}

/**
 * Wi-Fi密码输入对话框（中文UI）
 */
@Composable
private fun WifiPasswordDialogChinese(
    networkName: String,
    password: String,
    isConnecting: Boolean = false,
    onPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customFontFamily = AppFontFamily
    
    Box(
        modifier = modifier
            .width(390.dp)
            .height(260.dp)
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.input_wifi),
            contentDescription = "密码输入背景",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "加入\"$networkName\"",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight(400),
                        fontStyle = FontStyle.Normal,
                        color = Color(0xFF4D2D1B),
                        textAlign = TextAlign.Left,
                        textDecoration = TextDecoration.None
                    )
                )
                
                Text(
                    text = "输入密码加入此无线局域网",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight(400),
                        fontStyle = FontStyle.Normal,
                        color = Color(0xFF4D2D1B),
                        textAlign = TextAlign.Left,
                        textDecoration = TextDecoration.None
                    )
                )
                
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    enabled = !isConnecting,
                    placeholder = {
                        Text(
                            text = "请输入密码",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight(400),
                                fontStyle = FontStyle.Normal,
                                color = Color(0xFF4D2D1B).copy(alpha = 0.6f)
                            )
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .width(220.dp)
                        .height(50.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF4D2D1B),
                        unfocusedTextColor = Color(0xFF4D2D1B),
                        focusedBorderColor = Color(0xFF4D2D1B),
                        unfocusedBorderColor = Color(0xFF4D2D1B).copy(alpha = 0.5f),
                        focusedPlaceholderColor = Color(0xFF4D2D1B).copy(alpha = 0.6f),
                        unfocusedPlaceholderColor = Color(0xFF4D2D1B).copy(alpha = 0.6f)
                    ),
                    textStyle = TextStyle(
                        fontFamily = customFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight(400),
                        fontStyle = FontStyle.Normal,
                        color = Color(0xFF4D2D1B),
                        textDecoration = TextDecoration.None
                    )
                )
            }
            
            Box(
                modifier = Modifier
                    .then(
                        if (!isConnecting) {
                            Modifier.pointerInput(Unit) {
                                detectTapGestures {
                                    onConfirm()
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val buttonText = if (isConnecting) "正在连接…" else "确定"
                Image(
                    painter = painterResource(id = R.drawable.btn_ok),
                    contentDescription = buttonText,
                    contentScale = ContentScale.None,
                    modifier = Modifier.alpha(if (isConnecting) 0.6f else 1f)
                )
                
                Text(
                    text = buttonText,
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
    }
}
