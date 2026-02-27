package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.ExperimentalUnitApi
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import com.nxunai.aipulsedevice.MainActivity
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.SystemStateManager
import com.nxunai.aipulsedevice.utils.NetworkChecker
import com.nxunai.aipulsedevice.AppViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.viewmodel.HomeViewModel
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.screen.home.HomeScreenChinese
import com.nxunai.aipulsedevice.ui.screen.home.HomeScreenEnglish
import android.util.Log

/**
 * 系统验证结果（用于首页验证逻辑）
 */
sealed class SystemCheckResult {
    object Passed : SystemCheckResult() // 验证通过
    data class Failed(val reason: FailureReason) : SystemCheckResult() // 验证失败
    
    enum class FailureReason {
        DEVICE_SERIAL_INCOMPLETE,  // 设备序列号不完整
        NO_NETWORK,                // 无网络连接
        CONFIG_NOT_LOADED,          // 配置未加载
        NOT_ACTIVATED              // 未激活
    }
}


/**
 * 首页界面
 */
@OptIn(ExperimentalUnitApi::class)
@Composable
fun HomeScreen(
    statusBarViewModel: StatusBarViewModel,
    onTongueDiagnosisClick: () -> Unit = {},
    onFaceDiagnosisClick: () -> Unit = {},
    onAcupointRecognitionClick: () -> Unit = {},
    onPulseDiagnosisClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onReportClick: () -> Unit = {},
    onUserGuideClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 使用默认字体
    val customFontFamily = AppFontFamily

    // ========== 状态管理 ==========
    // 使用 DeviceConfigViewModel 统一管理设备配置和序列号
    val deviceConfigViewModel: DeviceConfigViewModel = viewModel(
        factory = AppViewModelFactory.createDeviceConfigViewModel(context)
    )
    
    // 使用 HomeViewModel 管理版本检查和更新
    val homeViewModel: HomeViewModel = viewModel(
        factory = AppViewModelFactory.createHomeViewModel(context, deviceConfigViewModel)
    )
    
    // 获取摄像头管理器 ViewModel（从 MainActivity）
    val mainActivity = context as? MainActivity
    val cameraManagerViewModel = mainActivity?.getCameraManagerViewModel()
    
    // 系统状态管理器（分别管理不同的状态）
    val systemStateManager = remember { 
        SystemStateManager(context, deviceConfigViewModel, cameraManagerViewModel) 
    }
    
    // ========== 从 SystemStateManager 收集各种状态 ==========
    val activationState by systemStateManager.activationState.collectAsState()
    val configState by systemStateManager.configState.collectAsState()
    val cameraState by systemStateManager.cameraState.collectAsState()
    
    // ========== 弹窗状态（根据不同的状态显示不同的弹窗） ==========
    var showSystemErrorDialog by remember { mutableStateOf(false) } // 设备序列号不完整
    var showActivationDialog by remember { mutableStateOf(false) } // 设备未激活
    var showConfigFailedDialog by remember { mutableStateOf(false) } // 配置获取失败
    var showNetworkDialog by remember { mutableStateOf(false) } // 网络不可用
    var showApiErrorDialog by remember { mutableStateOf(false) } // API错误（如设备不存在）
    var showCameraDialog by remember { mutableStateOf(false) } // 摄像头不可用
    var showConfigLoadingDialog by remember { mutableStateOf(false) } // 配置拉取中（提示用户稍后重试）
    // 系统错误消息：进入系统时显示通用消息，点击功能按钮时显示具体错误信息
    val defaultSystemErrorMessage = stringResource(R.string.system_error_message)
    val systemErrorContactManufacturer = stringResource(R.string.system_error_contact_manufacturer)
    var systemErrorMessage by remember { mutableStateOf(defaultSystemErrorMessage) }
    
    // ========== 强制更新相关状态（从 ViewModel 获取） ==========
    val showForceUpdateDialog by homeViewModel.showForceUpdateDialog.collectAsState()
    val forceUpdateResponse by homeViewModel.forceUpdateResponse.collectAsState()
    val isDownloading by homeViewModel.isDownloading.collectAsState()
    val downloadProgress by homeViewModel.downloadProgress.collectAsState()
    
    // 获取当前版本号
    val packageManager = context.packageManager
    val packageInfo = try {
        packageManager.getPackageInfo(context.packageName, 0)
    } catch (e: Exception) {
        null
    }
    val currentVersionName = packageInfo?.versionName ?: "1.0.0"

    // ========== 初始化：只读取状态，不获取配置 ==========
    // 配置已在启动页（SplashActivity）中获取完成，这里只从缓存读取状态
    LaunchedEffect(Unit) {
        // 从缓存加载设备序列号（启动页已经检测过，这里从 DataStore 读取）
        deviceConfigViewModel.loadDeviceSerialNumbers()
        // 从缓存加载配置状态（启动页已经获取并保存了配置，这里只是读取状态）
        deviceConfigViewModel.loadCachedConfig()
    }
    
    // ========== 监听设备序列号变化（只读取状态，不检测） ==========
    val deviceSerialNumbers by deviceConfigViewModel.deviceSerialNumbers.collectAsState()
    LaunchedEffect(deviceSerialNumbers) {
        // 只检查状态，不重新检测设备（检测在启动时已完成）
        systemStateManager.checkDeviceSerialNumber()
        // 设备序列号变化时，也需要重新检查配置状态（因为配置状态可能依赖设备序列号）
        systemStateManager.checkConfigState()
    }
    
    // ========== 监听配置状态变化 ==========
    val isConfigLoaded by deviceConfigViewModel.isConfigLoaded.collectAsState()
    val deviceConfig by deviceConfigViewModel.deviceConfig.collectAsState()
    val isActivated = deviceConfigViewModel.isActivated
    val configLoadFailureReason by deviceConfigViewModel.configLoadFailureReason.collectAsState()
    LaunchedEffect(isConfigLoaded, isActivated, deviceConfig, configLoadFailureReason) {
        // 当失败原因变化时，也需要重新检查配置状态
        systemStateManager.checkConfigState()
        systemStateManager.checkActivationState()
        
        // 配置加载完成后，且 api_address 不为空时，检查强制更新（只在APP启动时检测一次）
        if (isConfigLoaded && !deviceConfig?.apiAddress.isNullOrBlank()) {
            homeViewModel.checkForceUpdate(currentVersionName)
        }
    }
    
    // ========== 监听网络状态变化 ==========
    val isNetworkAvailable by statusBarViewModel.isNetworkAvailable.collectAsState()
    LaunchedEffect(isNetworkAvailable) {
        if (isNetworkAvailable) {
            deviceConfigViewModel.onNetworkAvailable()
        }
        systemStateManager.checkConfigState()
    }
    
    // ========== 延迟摄像头检测（系统启动完成后再检测） ==========
    var isSystemReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(3000)
        isSystemReady = true
        systemStateManager.checkCameraState()
    }
    
    // ========== 监听摄像头状态变化（支持USB热插拔，实时更新状态） ==========
    val cameraStateFromViewModel = cameraManagerViewModel?.cameraState?.collectAsState()
    LaunchedEffect(cameraStateFromViewModel?.value, isSystemReady) {
        // 系统启动完成后，实时监听USB摄像头热插拔
        // 当USB摄像头连接/断开时，CameraManagerViewModel会更新状态
        // 这里需要同步更新SystemStateManager的摄像头状态，防止已连接还提示未连接
        if (isSystemReady && cameraStateFromViewModel?.value != null) {
            systemStateManager.checkCameraState()
        }
    }
    
    // ========== 页面恢复时刷新激活状态 ==========
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (activationState is SystemStateManager.ActivationState.NotActivated && 
                    NetworkChecker.isNetworkAvailable(context)) {
                    CoroutineScope(Dispatchers.IO).launch {
                        systemStateManager.refreshActivationState()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    // ========== 统一的系统验证逻辑（封装，避免代码重复） ==========
    
    /**
     * 检查强制更新（必须在主板正常、已联网之后才检查）
     * @return true 如果有强制更新并已显示弹窗，false 如果没有强制更新或已检查过
     */
    fun checkForceUpdate(): Boolean {
        // 检查 api_address 是否为空
        val deviceConfig = deviceConfigViewModel.deviceConfig.value
        if (deviceConfig?.apiAddress.isNullOrBlank()) {
            return false
        }
        return homeViewModel.checkForceUpdate(currentVersionName)
    }
    
    // ========== 进入首页时触发统一验证（只执行一次，用户关闭弹窗后不再自动弹出） ==========
    var hasCheckedOnStartup by remember { mutableStateOf(false) } // 标记是否已经执行过进入首页验证
    var hasShownApiErrorDialog by remember { mutableStateOf(false) } // 标记是否已经显示过API错误弹窗
    
    /**
     * 进入首页时的自动验证逻辑
     * 验证顺序：主板/传感器 → 网络 → 强制更新
     * 如果主板或网络不正常，弹窗提示并停止后续检查
     * 如果主板和网络都正常，检查强制更新（是弹窗，否不做任何提示）
     */
    fun checkSystemOnStartup() {
        // 1) 检查主板/传感器
        val serialNumbers = deviceConfigViewModel.deviceSerialNumbers.value
        val hasAndroidBoard = !serialNumbers?.androidBoardSn.isNullOrEmpty()
        val hasSensor = !serialNumbers?.sensorBoardSn.isNullOrEmpty()
        
        if (!hasAndroidBoard || !hasSensor) {
            systemErrorMessage = systemErrorContactManufacturer
            showSystemErrorDialog = true
            return // 停止后续检查
        }
        
        // 2) 检查网络
        val hasNetwork = NetworkChecker.isNetworkAvailable(context)
        if (!hasNetwork) {
            showNetworkDialog = true
            return // 停止后续检查
        }
        
        // 2.5) 检查配置是否加载成功（如果有网络但配置加载失败，可能是API错误）
        if (!isConfigLoaded && configLoadFailureReason == DeviceConfigViewModel.ConfigLoadFailureReason.API_ERROR && !hasShownApiErrorDialog) {
            // API错误（如设备不存在），显示提示（只显示一次）
            hasShownApiErrorDialog = true
            showApiErrorDialog = true
            return // 停止后续检查
        }
        
        // 3) 主板正常 + 网络正常，检查强制更新
        checkForceUpdate()
    }
    
    // 只在首次进入首页时执行一次自动验证和弹窗
    LaunchedEffect(Unit) {
        // 延迟一小段时间，确保所有状态都已加载完成（设备序列号、配置等）
        kotlinx.coroutines.delay(800)
        
        // 只在首次进入时验证一次，避免重复弹窗
        // 用户关闭弹窗后，后续只有通过按钮点击才会触发验证和弹窗
        if (!hasCheckedOnStartup) {
            hasCheckedOnStartup = true
            checkSystemOnStartup()
        }
    }
    
    // 注意：不再监听状态变化自动重新验证
    // 进入首页时的自动弹窗只显示一次，用户关闭后不再自动弹出
    // 后续只有通过按钮点击才会触发验证和弹窗
    
    // ========== 功能按钮检查逻辑 ==========
    
    /**
     * 按钮点击时的系统验证逻辑
     * 验证顺序：主板/传感器 → 网络 → 强制更新 → 激活 → 摄像头（如果是摄像头类功能）
     * 每个步骤失败就弹窗提示并停止
     */
    fun checkSystemBeforeAction(action: () -> Unit) {
        // 1) 检查主板/传感器
        val serialNumbers = deviceConfigViewModel.deviceSerialNumbers.value
        val hasAndroidBoard = !serialNumbers?.androidBoardSn.isNullOrEmpty()
        val hasSensor = !serialNumbers?.sensorBoardSn.isNullOrEmpty()
        
        if (!hasAndroidBoard || !hasSensor) {
            systemErrorMessage = systemErrorContactManufacturer
            showSystemErrorDialog = true
            return // 停止后续检查
        }
        
        // 2) 检查网络
        val hasNetwork = NetworkChecker.isNetworkAvailable(context)
        if (!hasNetwork) {
            showNetworkDialog = true
            return // 停止后续检查
        }
        
        // 2.5) 检查配置是否加载成功（如果有网络但配置加载失败，可能是API错误）
        if (!isConfigLoaded && configLoadFailureReason == DeviceConfigViewModel.ConfigLoadFailureReason.API_ERROR) {
            // API错误（如设备不存在），显示提示
            showApiErrorDialog = true
            return // 停止后续检查
        }
        
        // 3) 检查强制更新（如果之前已经显示强制更新弹窗，则停止）
        if (showForceUpdateDialog) {
            return
        }
        
        // 如果还没检查过强制更新，先检查（异步，不阻塞）
        checkForceUpdate()
        // 注意：强制更新检查是异步的，如果检查后发现需要强制更新，会在后台显示弹窗
        // 这里不等待结果，继续后续检查（如果后续检查通过，用户点击功能时可能会再次触发强制更新检查）
        
        // 4) 检查激活状态
        if (!deviceConfigViewModel.isActivated) {
            showActivationDialog = true
            return // 停止后续检查
        }
        
        // 5) 所有检查通过，执行操作
        action()
    }
    
    /**
     * 摄像头类功能验证（穴位、舌诊、面诊）
     * 验证顺序：主板/传感器 → 网络 → 强制更新 → 激活 → USB摄像头
     */
    fun checkCameraBeforeAction(action: () -> Unit) {
        // 先执行系统验证（主板 → 网络 → 强制更新 → 激活）
        checkSystemBeforeAction {
            // 系统验证通过后，检查USB摄像头
            when (cameraState) {
                is SystemStateManager.CameraState.Unavailable -> {
                    showCameraDialog = true
                    return@checkSystemBeforeAction
                }
                is SystemStateManager.CameraState.Unknown -> {
                    systemStateManager.checkCameraState()
                    // 重新检查后如果还是不可用，显示弹窗
                    if (cameraState is SystemStateManager.CameraState.Unavailable) {
                        showCameraDialog = true
                        return@checkSystemBeforeAction
                    }
                }
                else -> {}
            }
            
            // USB摄像头可用，执行操作
            action()
        }
    }

    // 根据语言选择显示不同的UI
    when (currentLanguage) {
        LocaleHelper.Language.CHINESE -> {
            HomeScreenChinese(
                customFontFamily = customFontFamily,
                checkSystemBeforeAction = ::checkSystemBeforeAction,
                checkCameraBeforeAction = ::checkCameraBeforeAction,
                onTongueDiagnosisClick = onTongueDiagnosisClick,
                onFaceDiagnosisClick = onFaceDiagnosisClick,
                onAcupointRecognitionClick = onAcupointRecognitionClick,
                onPulseDiagnosisClick = onPulseDiagnosisClick,
                onSettingsClick = onSettingsClick,
                onReportClick = onReportClick,
                onUserGuideClick = onUserGuideClick
            )
        }
        LocaleHelper.Language.ENGLISH -> {
            HomeScreenEnglish(
                customFontFamily = customFontFamily,
                checkSystemBeforeAction = ::checkSystemBeforeAction,
                checkCameraBeforeAction = ::checkCameraBeforeAction,
                onTongueDiagnosisClick = onTongueDiagnosisClick,
                onFaceDiagnosisClick = onFaceDiagnosisClick,
                onAcupointRecognitionClick = onAcupointRecognitionClick,
                onPulseDiagnosisClick = onPulseDiagnosisClick,
                onSettingsClick = onSettingsClick,
                onReportClick = onReportClick,
                onUserGuideClick = onUserGuideClick
            )
        }
    }

    
    // 1. 系统错误弹窗（设备序列号不完整）
    CommonDialog(
        showDialog = showSystemErrorDialog,
        message = systemErrorMessage,
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                showSystemErrorDialog = false
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showSystemErrorDialog = false }
    )
    
    // 2. 设备未激活弹窗
    CommonDialog(
        showDialog = showActivationDialog,
        message = stringResource(R.string.device_not_activated_message),
        buttons = listOf(
            DialogButton(stringResource(R.string.later)) {
                showActivationDialog = false
            },
            DialogButton(stringResource(R.string.go_to_settings)) {
                showActivationDialog = false
                onSettingsClick()
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showActivationDialog = false }
    )
    
    // 3. 配置获取失败弹窗
    val configFailedMessage = when (val state = configState) {
        is SystemStateManager.ConfigState.Failed -> state.message
        else -> stringResource(R.string.config_fetch_failed_message)
    }
    CommonDialog(
        showDialog = showConfigFailedDialog,
        message = configFailedMessage,
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                showConfigFailedDialog = false
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showConfigFailedDialog = false }
    )
    
    // 4. 网络提示弹窗
    CommonDialog(
        showDialog = showNetworkDialog,
        message = stringResource(R.string.network_not_connected_message),
        buttons = listOf(
            DialogButton(stringResource(R.string.later)) {
                showNetworkDialog = false
            },
            DialogButton(stringResource(R.string.go_to_settings)) {
                showNetworkDialog = false
                onSettingsClick()
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showNetworkDialog = false }
    )
    
    // 4.5. API错误弹窗（如设备不存在、解析错误等）
    CommonDialog(
        showDialog = showApiErrorDialog,
        message = stringResource(R.string.api_error_message),
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                showApiErrorDialog = false
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showApiErrorDialog = false }
    )
    
    // 5. 摄像头不可用弹窗
    val cameraMessage = when (val state = cameraState) {
        is SystemStateManager.CameraState.Unavailable -> state.message
        else -> stringResource(R.string.usb_camera_not_connected)
    }
    CommonDialog(
        showDialog = showCameraDialog,
        message = cameraMessage,
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                showCameraDialog = false
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showCameraDialog = false }
    )

    // 6. 配置拉取中提示（点击后触发强制刷新配置，提示用户稍后再点）
    CommonDialog(
        showDialog = showConfigLoadingDialog,
        message = stringResource(R.string.config_loading_message),
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                showConfigLoadingDialog = false
            }
        ),
        dismissible = true,
        cancelable = true,
        onDismiss = { showConfigLoadingDialog = false }
    )
    
    // 6. 强制更新对话框（不允许关闭）
    val currentForceUpdateResponse = forceUpdateResponse
    if (showForceUpdateDialog && currentForceUpdateResponse != null && currentForceUpdateResponse.result != null) {
        ForceUpdateDialog(
            versionCheckResult = currentForceUpdateResponse.result!!,
            currentVersion = currentVersionName,
            isDownloading = isDownloading,
            downloadProgress = downloadProgress,
            onConfirm = {
                // 下载并安装更新
                val downloadUrl = currentForceUpdateResponse.result?.downloadUrl
                if (downloadUrl.isNullOrEmpty()) {
                    Log.e("HomeScreen", "下载链接为空")
                    return@ForceUpdateDialog
                }
                
                homeViewModel.downloadAndInstallUpdate(context, downloadUrl)
            },
            customFontFamily = customFontFamily
        )
    }
}

/**
 * 强制更新对话框（不允许关闭）
 */
@Composable
private fun ForceUpdateDialog(
    versionCheckResult: com.nxunai.aipulsedevice.data.model.VersionCheckResult,
    currentVersion: String,
    isDownloading: Boolean,
    downloadProgress: Int,
    onConfirm: () -> Unit,
    customFontFamily: FontFamily
) {
    val context = LocalContext.current
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)) // 更深的背景遮罩
            .pointerInput(Unit) {
                // 阻止点击遮罩层关闭对话框（强制更新不允许关闭）
            }
    ) {
        // 对话框内容：居中显示
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(400.dp)
                .height(280.dp)
                .pointerInput(Unit) {
                    // 阻止点击事件冒泡
                },
            contentAlignment = Alignment.Center
        ) {
            // 背景图：input_wifi.png（复用Wi-Fi密码对话框的背景）
            Image(
                painter = painterResource(id = R.drawable.input_wifi),
                contentDescription = stringResource(R.string.force_update_dialog_background),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            
            // 内容区域
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 30.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 顶部：提示文字
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.force_update_message),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF4D2D1B),
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // 下载进度（仅在下载时显示）
                    if (isDownloading) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${stringResource(R.string.downloading)}: $downloadProgress%",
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
                
                // 底部：更新按钮（强制更新只有更新按钮，没有取消按钮）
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
                        contentDescription = stringResource(R.string.update),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = if (isDownloading) stringResource(R.string.downloading) else stringResource(R.string.update),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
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
}

