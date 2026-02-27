package com.nxunai.aipulsedevice.ui.screen.settings

import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel
import com.nxunai.aipulsedevice.utils.ApkInstaller
import kotlinx.coroutines.launch

/**
 * About Device Content (English UI)
 */
@Composable
fun DeviceActivationContentEnglish() {
    val context = LocalContext.current
    val customFontFamily = AppFontFamily
    
    val deviceConfigViewModel: DeviceConfigViewModel = viewModel(
        factory = AppViewModelFactory.createDeviceConfigViewModel(context)
    )
    
    val deviceConfig by deviceConfigViewModel.deviceConfig.collectAsState()
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showQrCodeDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var versionCheckResponse by remember { mutableStateOf<com.nxunai.aipulsedevice.data.model.VersionCheckResponse?>(null) }
    var isCheckingVersion by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    
    val packageManager = context.packageManager
    val packageInfo = try {
        packageManager.getPackageInfo(context.packageName, 0)
    } catch (e: Exception) {
        null
    }
    val currentVersionName = packageInfo?.versionName ?: "Unknown"
    
    val contactPhone = deviceConfig?.phone ?: "400-123-4567"
    val contactEmail = deviceConfig?.email ?: ""
    
    var showLatestVersionDialog by remember { mutableStateOf(false) }
    
    fun checkVersion() {
        coroutineScope.launch {
            isCheckingVersion = true
            try {
                val response = deviceConfigViewModel.checkVersion()
                if (response != null && response.success && response.code == 200) {
                    versionCheckResponse = response
                    val result = response.result
                    if (result != null && result.versionName != null) {
                        if (result.versionName != currentVersionName) {
                            showUpdateDialog = true
                        } else {
                            showLatestVersionDialog = true
                        }
                    } else {
                        showLatestVersionDialog = true
                    }
                } else {
                    showLatestVersionDialog = true
                }
            } catch (e: Exception) {
                errorMessage = context.getString(R.string.connect_failed)
                Log.e("DeviceActivationContent", "Version check failed: ${e.message}", e)
            } finally {
                isCheckingVersion = false
            }
        }
    }
    
    fun downloadAndInstall() {
        val downloadUrl = versionCheckResponse?.result?.downloadUrl
        if (downloadUrl.isNullOrEmpty()) {
            errorMessage = context.getString(R.string.download_url_empty)
            return
        }
        
        coroutineScope.launch {
            isDownloading = true
            downloadProgress = 0
            try {
                val apkFile = ApkInstaller.downloadApk(context, downloadUrl) { progress ->
                    downloadProgress = progress
                }
                
                if (apkFile != null) {
                    ApkInstaller.installApk(context, apkFile)
                    showUpdateDialog = false
                } else {
                    errorMessage = context.getString(R.string.download_failed)
                }
            } catch (e: Exception) {
                errorMessage = "${context.getString(R.string.download_exception)}: ${e.message}"
                Log.e("DeviceActivationContent", "Download failed: ${e.message}", e)
            } finally {
                isDownloading = false
                downloadProgress = 0
            }
        }
    }
    
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            
            try {
                // 先确保设备序列号已加载
                deviceConfigViewModel.loadDeviceSerialNumbers()
                
                // 等待序列号加载完成（最多等待2秒）
                var retryCount = 0
                while (retryCount < 20) {
                    val serialNumbers = deviceConfigViewModel.deviceSerialNumbers.value
                    if (serialNumbers != null) {
                        break
                    }
                    kotlinx.coroutines.delay(100)
                    retryCount++
                }
                
                // 然后获取配置
                val success = deviceConfigViewModel.fetchConfigIfNeeded(forceRefresh = true)
                if (!success) {
                    errorMessage = context.getString(R.string.failed_to_get_device_config)
                    Log.e("DeviceActivationContent", errorMessage ?: "")
                }
                isLoading = false
            } catch (e: Exception) {
                errorMessage = "${context.getString(R.string.request_exception)}: ${e.message}"
                Log.e("DeviceActivationContent", errorMessage ?: "", e)
                isLoading = false
            }
        }
        
        coroutineScope.launch {
            while (true) {
                kotlinx.coroutines.delay(5000)
                
                val currentConfig = deviceConfigViewModel.deviceConfig.value
                if (currentConfig == null || currentConfig.status != 2) {
                    val isNetworkAvailable = com.nxunai.aipulsedevice.utils.NetworkChecker.isNetworkAvailable(context)
                    if (isNetworkAvailable) {
                        val latestConfig = deviceConfigViewModel.checkActivationStatus()
                        if (latestConfig != null && latestConfig.status == 2) {
                            break
                        }
                    }
                } else {
                    break
                }
            }
        }
    }
    
    val deviceStatus = deviceConfig?.status ?: 0
    val isActivated = deviceStatus == 2
    val isDisabled = deviceStatus == 3
    
    val statusText = when (deviceStatus) {
        1 -> "Not Activated"
        2 -> "Activated"
        3 -> "Disabled"
        else -> "Not Activated"
    }
    val statusColor = when (deviceStatus) {
        1 -> Color(0xFFDC8A00)
        2 -> Color(0xFF4CAF50)
        3 -> Color(0xFFF44336)
        else -> Color(0xFFDC8A00)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 30.dp)
    ) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Loading…",
                        style = TextStyle(
                            fontSize = 18.sp,
                            color = Color(0xFF4D2D1B),
                            fontFamily = customFontFamily
                        )
                    )
                }
            }
            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Failed to get device information",
                        style = TextStyle(
                            fontSize = 18.sp,
                            color = Color(0xFF4D2D1B),
                            fontFamily = customFontFamily
                        )
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    AboutDeviceRowEnglish(
                        label = "Device Number",
                        content = deviceConfig?.productSn ?: "Unknown",
                        customFontFamily = customFontFamily,
                        onClick = null
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
                    )
                    
                    AboutDeviceRowEnglish(
                        label = "Status",
                        content = statusText,
                        customFontFamily = customFontFamily,
                        contentColor = statusColor,
                        onClick = if (deviceStatus == 1) {
                            { showQrCodeDialog = true }
                        } else {
                            null
                        }
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
                    )
                    
                    AboutDeviceRowEnglish(
                        label = "Contact Phone",
                        content = contactPhone,
                        customFontFamily = customFontFamily,
                        onClick = null
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
                    )
                    
                    if (contactEmail.isNotEmpty()) {
                        AboutDeviceRowEnglish(
                            label = "Contact Email",
                            content = contactEmail,
                            customFontFamily = customFontFamily,
                            onClick = null
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
                        )
                    }
                    
                    AboutDeviceRowEnglish(
                        label = "Version Number",
                        content = if (isCheckingVersion) "Checking…" else currentVersionName,
                        customFontFamily = customFontFamily,
                        onClick = { checkVersion() }
                    )
                }
            }
        }
    }
    
    val currentVersionCheckResponse = versionCheckResponse
    if (showUpdateDialog && currentVersionCheckResponse != null && currentVersionCheckResponse.result != null) {
        UpdateDialogEnglish(
            versionCheckResult = currentVersionCheckResponse.result!!,
            currentVersion = currentVersionName,
            isDownloading = isDownloading,
            downloadProgress = downloadProgress,
            onConfirm = { downloadAndInstall() },
            onDismiss = { 
                showUpdateDialog = false
                versionCheckResponse = null
            },
            customFontFamily = customFontFamily
        )
    }
    
    if (showLatestVersionDialog) {
        CommonDialog(
            showDialog = showLatestVersionDialog,
            message = context.getString(R.string.latest_version_message),
            buttons = listOf(
                DialogButton(context.getString(R.string.confirm)) {
                    showLatestVersionDialog = false
                }
            ),
            dismissible = true,
            cancelable = true,
            onDismiss = { showLatestVersionDialog = false }
        )
    }
    
    if (showQrCodeDialog && !isActivated) {
        QrCodeDialogEnglish(
            qrCodeUrl = deviceConfig?.activateUrl,
            onDismiss = { showQrCodeDialog = false },
            customFontFamily = customFontFamily
        )
    }
}

@Composable
private fun AboutDeviceRowEnglish(
    label: String,
    content: String,
    customFontFamily: FontFamily,
    contentColor: Color = Color(0xFF4D2D1B),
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
            .padding(vertical = 20.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF4D2D1B),
                fontFamily = customFontFamily
            )
        )
        
        Text(
            text = content,
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = contentColor,
                fontFamily = customFontFamily
            )
        )
    }
}

@Composable
private fun QrCodeDialogEnglish(
    qrCodeUrl: String?,
    onDismiss: () -> Unit,
    customFontFamily: FontFamily
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .pointerInput(Unit) {
                detectTapGestures {
                    onDismiss()
                }
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(400.dp)
                .height(450.dp)
                .pointerInput(Unit) {},
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.input_wifi),
                contentDescription = "QR Code dialog background",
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
                Text(
                    text = "Activation QR Code",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4D2D1B),
                        textAlign = TextAlign.Center
                    )
                )
                
                Box(
                    modifier = Modifier
                        .width(300.dp)
                        .height(300.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!qrCodeUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = qrCodeUrl,
                            contentDescription = "Activation QR Code",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Text(
                            text = "QR Code",
                            style = TextStyle(
                                fontSize = 16.sp,
                                color = Color(0xFF999999),
                                fontFamily = customFontFamily
                            )
                        )
                    }
                }
                
                Text(
                    text = "Please scan the QR code above to activate the device",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF4D2D1B),
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}

@Composable
private fun UpdateDialogEnglish(
    versionCheckResult: com.nxunai.aipulsedevice.data.model.VersionCheckResult,
    currentVersion: String,
    isDownloading: Boolean,
    downloadProgress: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    customFontFamily: FontFamily
) {
    val isForceUpdate = versionCheckResult.forceUpdate
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .pointerInput(Unit) {
                detectTapGestures {
                    if (!isForceUpdate && !isDownloading) {
                        onDismiss()
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(400.dp)
                .height(280.dp)
                .pointerInput(Unit) {},
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.input_wifi),
                contentDescription = "Update dialog background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 30.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.force_update_message),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF4D2D1B),
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    if (isDownloading) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${androidx.compose.ui.res.stringResource(R.string.downloading)}: $downloadProgress%",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    fontSize = 14.sp,
                                    color = Color(0xFF4D2D1B)
                                )
                            )
                            LinearProgressIndicator(
                                progress = downloadProgress / 100f,
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = Color(0xFFFF8C42),
                                trackColor = Color(0xFF4D2D1B).copy(alpha = 0.2f)
                            )
                        }
                    }
                }
                
                if (isForceUpdate) {
                    Box(
                        modifier = Modifier
                            .height(60.dp)
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    if (!isDownloading) {
                                        onConfirm()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.btn_ok),
                            contentDescription = androidx.compose.ui.res.stringResource(R.string.update),
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = if (isDownloading) androidx.compose.ui.res.stringResource(R.string.downloading) else androidx.compose.ui.res.stringResource(R.string.update),
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.W500,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                                color = Color(0xFF4D2D1B),
                                textAlign = TextAlign.Center,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.None
                            )
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
                    ) {
                        if (!isDownloading) {
                            Box(
                                modifier = Modifier
                                    .height(60.dp)
                                    .width(120.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            onDismiss()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.btn_ok),
                                    contentDescription = androidx.compose.ui.res.stringResource(R.string.cancel),
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = androidx.compose.ui.res.stringResource(R.string.cancel),
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.W500,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                                        color = Color(0xFF4D2D1B),
                                        textAlign = TextAlign.Center,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.None
                                    )
                                )
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .height(60.dp)
                                .width(120.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        if (!isDownloading) {
                                            onConfirm()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.btn_ok),
                                contentDescription = androidx.compose.ui.res.stringResource(R.string.update),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = if (isDownloading) androidx.compose.ui.res.stringResource(R.string.downloading) else androidx.compose.ui.res.stringResource(R.string.update),
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.W500,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                                    color = Color(0xFF4D2D1B),
                                    textAlign = TextAlign.Center,
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.None
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
