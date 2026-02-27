package com.nxunai.aipulsedevice

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nxunai.aipulsedevice.data.usb.UsbSerialManager
import com.nxunai.aipulsedevice.data.usb.DirectUvcCameraManager
import com.nxunai.aipulsedevice.navigation.NavRoutes
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel
import com.nxunai.aipulsedevice.ui.component.TopNavigationBar
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import com.nxunai.aipulsedevice.navigation.setupNavigation
import com.nxunai.aipulsedevice.ui.theme.AipulsedeviceTheme
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.utils.UsbDeviceFilter
import com.nxunai.aipulsedevice.ui.component.DialogButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.Locale

class MainActivity : ComponentActivity() {
    // USB 串口管理器（单例，用于自动连接）
    private val usbSerialManager: UsbSerialManager by lazy {
        val manager = UsbSerialManager(this)
        // 保存到 Application，供 ViewModel 使用
        (application as AipulseApplication).usbSerialManager = manager
        manager
    }

    // 摄像头状态 ViewModel（全局共享）
    private val _cameraManagerViewModel: com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel by lazy {
        com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel()
    }

    // UVC 摄像头管理器（使用 DirectUvcCameraManager，完全自己控制 USB lifecycle）
    // 不使用 CameraHelper，避免其内部的 USB 监听机制冲突
    private var _cameraManager: DirectUvcCameraManager? = null
    
    // CameraHelper 实例（仅用于拍照功能，不用于预览和 USB 管理）
    // 注意：由于我们已经禁用了 USBMonitor 的自动监听，这个实例不会干扰 DirectUvcCameraManager

    // 目标设备的 VID 和 PID（已迁移到 UsbDeviceFilter）
    // 保留这些常量以保持向后兼容，但建议使用 UsbDeviceFilter
    @Deprecated("使用 UsbDeviceFilter.SENSOR_VID 代替", ReplaceWith("UsbDeviceFilter.SENSOR_VID"))
    private val TARGET_VID = UsbDeviceFilter.SENSOR_VID
    @Deprecated("使用 UsbDeviceFilter.SENSOR_PID 代替", ReplaceWith("UsbDeviceFilter.SENSOR_PID"))
    private val TARGET_PID = UsbDeviceFilter.SENSOR_PID

    // 语言变更状态变量，用于触发 Compose 重新组合
    // 使用 MutableState 以便 Compose 能够观察到变化
    private val languageChangeState = mutableStateOf(0)


    override fun attachBaseContext(newBase: Context) {
        // 在 attachBaseContext 中应用语言配置（这是正确的方式）
        val savedLanguage = runBlocking {
            LocaleHelper.getLanguage(newBase)
        }
        val context = LocaleHelper.updateConfiguration(newBase, savedLanguage)
        super.attachBaseContext(context)
    }

    /**
     * 处理配置变更（语言切换）
     * 当使用 configChanges="locale|layoutDirection" 时，系统会调用此方法而不是重建 Activity
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)


        // 获取保存的语言设置并应用到新配置
        lifecycleScope.launch(Dispatchers.Main) {
            try {
                val savedLanguage = LocaleHelper.getLanguage(this@MainActivity)

                val locale = java.util.Locale(savedLanguage.code)

                // 更新配置
                newConfig.setLocale(locale)
                Locale.setDefault(locale)

                // 更新 Context 的配置
                // 注意：直接更新 Activity 的资源配置，而不是创建新的 Context
                // 这样可以确保所有组件都能正常工作
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    // Android N 及以上：需要更新 resources 配置
                    // 注意：createConfigurationContext 返回的 Context 不是 Activity，会导致某些操作失败
                    // 所以我们直接更新当前 Activity 的配置
                    @Suppress("DEPRECATION")
                    resources.updateConfiguration(newConfig, resources.displayMetrics)
                } else {
                    @Suppress("DEPRECATION")
                    resources.updateConfiguration(newConfig, resources.displayMetrics)
                }

                // 注意：我们直接更新了 Activity 的资源配置，所以 Compose 会自动使用新的配置

                // 触发 Compose 重新组合（通过更新状态变量）
                // 确保在主线程上更新状态
                languageChangeState.value = languageChangeState.value + 1

                // 验证 Context 的语言配置
                val currentLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    resources.configuration.locales[0]
                } else {
                    @Suppress("DEPRECATION")
                    resources.configuration.locale
                }

            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "处理配置变更失败: ${e.message}", e)
                e.printStackTrace()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 强制横屏显示
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        // ========== 优化1: 立即设置全屏模式（消除系统UI闪烁） ==========
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        // 确保窗口布局延伸到系统UI区域（全屏模式）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    )
        }

        // 立即隐藏系统UI（优化：不再延迟）
        hideSystemUI()

        // ========== 优化2: 注册USB摄像头插拔监听（支持热插拔） ==========
        // 注意：传感器设备是一体化的，不需要插拔监听
        // 只监听USB摄像头的插拔事件
        // 使用 DirectUvcCameraManager，完全自己控制 USB lifecycle
        val usbFilter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        registerReceiver(usbCameraReceiver, usbFilter)

        // ========== 初始化摄像头管理器 ==========
        // 使用 DirectUvcCameraManager，不使用 CameraHelper
        // 完全自己控制 USB lifecycle，不依赖 CameraHelper 的内部 USB 监听
        val cameraManager = DirectUvcCameraManager(this)
        _cameraManager = cameraManager
        
        // 设置回调
        cameraManager.onCameraOpened = { device ->
            _cameraManagerViewModel.updateState(
                hasCamera = true,
                isLoading = false,
                isPreviewing = false,
                currentDevice = device,
                error = null
            )
        }
        
        cameraManager.onCameraClosed = { device ->
            _cameraManagerViewModel.updateState(
                hasCamera = false,
                isLoading = false,
                isPreviewing = false,
                currentDevice = null,
                error = "USB 摄像头已断开连接"
            )
        }
        
        cameraManager.onError = { device, error ->
            android.util.Log.e("MainActivity", "摄像头错误: ${device.deviceName}, ${error.message}")
            _cameraManagerViewModel.updateState(
                hasCamera = false,
                isLoading = false,
                isPreviewing = false,
                error = "摄像头错误: ${error.message}"
            )
        }

        // 检测已插入的 USB 摄像头并打开
        // ========== 优化: 延迟摄像头初始化，让 UI 先渲染 ==========
        // 延迟 500ms 后再初始化摄像头，避免阻塞 UI 渲染
        lifecycleScope.launch(Dispatchers.Main) {
            kotlinx.coroutines.delay(500)
            detectAndOpenCamera()
        }

        // ========== 优化3: 并行化配置加载（提高启动速度） ==========
        val application = applicationContext as AipulseApplication

        // 注意：设备序列号检测已由 DeviceConfigViewModel 统一管理，这里不再重复检测
        // 只需要等待序列号检测完成后再连接USB设备
        lifecycleScope.launch {
            try {
                // 等待设备序列号检测完成（由 DeviceConfigViewModel 负责）
                // 最多等待3秒
                var retryCount = 0
                while (retryCount < 30) {
                    delay(100)
                    val deviceSerialNumbers = application.deviceSerialNumberManager.getDeviceSerialNumbers()
                    if (deviceSerialNumbers.isComplete()) {
                        // 序列号完整，继续连接USB设备
                        autoConnectUsbDevice()
                        return@launch
                    }
                    retryCount++
                }
                
                // 超时后也尝试连接USB设备（可能传感器未连接，但不影响摄像头功能）
                android.util.Log.w("MainActivity", "设备序列号检测超时，尝试连接USB设备")
                autoConnectUsbDevice()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "USB连接失败: ${e.message}", e)
            }
        }

        // 其他非关键配置（并行执行，不影响主流程）
        lifecycleScope.launch {
            try {
                // 检查应用安装位置和系统应用状态
                checkAppInstallLocation()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "检查应用安装位置失败: ${e.message}", e)
            }
        }

        lifecycleScope.launch {
            try {
                // 自动设置为默认 Launcher
                setAsDefaultLauncher()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "设置默认Launcher失败: ${e.message}", e)
            }
        }

        setContent {
            // 使用语言变更状态来触发 Compose 重新组合
            // 在 Compose 中创建一个状态来追踪语言变更
            var currentLanguageKey by remember { mutableStateOf(languageChangeState.value) }

            // 使用 LaunchedEffect 来监听状态变化
            LaunchedEffect(Unit) {
                // 定期检查语言变更状态（使用较短的延迟以确保及时响应）
                while (true) {
                    val newKey = languageChangeState.value
                    if (newKey != currentLanguageKey) {
                        currentLanguageKey = newKey
                        // 状态更新后，key 会触发重新组合
                    }
                    kotlinx.coroutines.delay(50) // 每50ms检查一次，确保及时响应
                }
            }

            // 使用 key 来强制重新组合整个内容
            // 当 currentLanguageKey 变化时，整个 Compose 树会重新组合
            key(currentLanguageKey) {
                // 直接使用 LocalContext.current，因为我们已经更新了 Activity 的资源配置
                AipulsedeviceTheme {
                    // 确保系统UI保持隐藏（优化：已提前设置，这里只作为保险）
                    val activity = LocalContext.current as? MainActivity
                    LaunchedEffect(Unit) {
                        // 短暂延迟后再次确认系统UI隐藏（防止某些情况下系统UI重新显示）
                        delay(50)
                        activity?.hideSystemUI()
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val context = LocalContext.current
                        val application = context.applicationContext as AipulseApplication

                        // 记录当前 Context 的语言配置
                        val currentLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            context.resources.configuration.locales[0]
                        } else {
                            @Suppress("DEPRECATION")
                            context.resources.configuration.locale
                        }

                        // 启动时检查设备序列号（从 DeviceConfigViewModel 读取，不再重复检测）
                        var showSystemErrorDialog by remember { mutableStateOf(false) }
                        
                        // 使用 DeviceConfigViewModel 统一管理设备序列号
                        val deviceConfigViewModel: com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel = viewModel(
                            factory = AppViewModelFactory.createDeviceConfigViewModel(context)
                        )
                        val deviceSerialNumbers by deviceConfigViewModel.deviceSerialNumbers.collectAsState()
                        
                        LaunchedEffect(deviceSerialNumbers) {
                            // 等待设备序列号检测完成（由 DeviceConfigViewModel 负责检测）
                            // 如果序列号不完整，显示错误弹窗
                            val currentSerialNumbers = deviceSerialNumbers // 使用局部变量以支持智能转换
                            if (currentSerialNumbers != null && !currentSerialNumbers.isComplete()) {
                                android.util.Log.e("MainActivity", "设备序列号不完整，显示系统错误弹窗: androidBoardSn=${currentSerialNumbers.androidBoardSn}, sensorBoardSn=${currentSerialNumbers.sensorBoardSn}")
                                showSystemErrorDialog = true
                            }
                        }

                        // 显示主界面
                        val navController = rememberNavController()

                        // 在 Activity 级别创建共享的 StatusBarViewModel，确保所有页面使用同一个实例
                        val statusBarViewModel: StatusBarViewModel = viewModel(
                            factory = AppViewModelFactory.createStatusBarViewModel(context)
                        )

                        // 获取当前路由，用于动态更新 TopNavigationBar
                        val currentBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = currentBackStackEntry?.destination?.route
                        
                        // 获取当前语言
                        val currentLanguage = LocaleHelper.getCurrentLanguage()

                        // 根据当前路由和语言决定标题（硬编码，不使用stringResource）
                        val title = when {
                            currentRoute == NavRoutes.Home.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Home"
                                    LocaleHelper.Language.CHINESE -> "首页"
                                }
                            }
                            currentRoute == NavRoutes.Settings.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Settings"
                                    LocaleHelper.Language.CHINESE -> "设置"
                                }
                            }
                            currentRoute == NavRoutes.PulseDiagnosis.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Pulse"
                                    LocaleHelper.Language.CHINESE -> "脉诊"
                                }
                            }
                            currentRoute == NavRoutes.TongueDiagnosis.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Tongue"
                                    LocaleHelper.Language.CHINESE -> "舌诊"
                                }
                            }
                            currentRoute == NavRoutes.FaceDiagnosis.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Face"
                                    LocaleHelper.Language.CHINESE -> "面诊"
                                }
                            }
                            currentRoute == NavRoutes.AcupointRecognition.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Acupoint"
                                    LocaleHelper.Language.CHINESE -> "穴位"
                                }
                            }
                            currentRoute == NavRoutes.Report.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Historical Comprehensive Report"
                                    LocaleHelper.Language.CHINESE -> "历史综合报告"
                                }
                            }
                            currentRoute == NavRoutes.UserGuide.route -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Usage Instructions"
                                    LocaleHelper.Language.CHINESE -> "使用说明"
                                }
                            }
                            currentRoute?.startsWith("report_details/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Report Details"
                                    LocaleHelper.Language.CHINESE -> "报告详情"
                                }
                            }
                            currentRoute?.startsWith("tongue_diagnosis_result/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Tongue Diagnosis Result"
                                    LocaleHelper.Language.CHINESE -> "舌诊结果"
                                }
                            }
                            currentRoute?.startsWith("photo_view/") == true -> {
                                // 优先从 Navigation arguments 中获取诊断模式
                                var diagnosisMode: String? = null

                                // 方法1: 从 arguments 获取
                                val encodedModeFromArgs = currentBackStackEntry?.arguments?.getString("diagnosisMode")
                                if (!encodedModeFromArgs.isNullOrEmpty()) {
                                    diagnosisMode = try {
                                        val decoded = java.net.URLDecoder.decode(encodedModeFromArgs, java.nio.charset.StandardCharsets.UTF_8.toString())
                                        decoded
                                    } catch (e: Exception) {
                                        android.util.Log.e("MainActivity", "URL解码失败: ${e.message}", e)
                                        encodedModeFromArgs
                                    }
                                }

                                // 方法2: 如果 arguments 中没有，从路由路径解析
                                if (diagnosisMode.isNullOrEmpty()) {
                                    val routeParts = currentRoute.split("/")
                                    if (routeParts.size >= 3) {
                                        val encodedMode = routeParts[2]
                                        diagnosisMode = try {
                                            val decoded = java.net.URLDecoder.decode(encodedMode, java.nio.charset.StandardCharsets.UTF_8.toString())
                                            decoded
                                        } catch (e: Exception) {
                                            android.util.Log.e("MainActivity", "URL解码失败: ${e.message}", e)
                                            encodedMode
                                        }
                                    }
                                }

                                // 根据诊断模式和语言生成标题
                                when (diagnosisMode) {
                                    "ACUPOINT" -> {
                                        when (currentLanguage) {
                                            LocaleHelper.Language.ENGLISH -> "Acupoint Preview"
                                            LocaleHelper.Language.CHINESE -> "穴位预览"
                                        }
                                    }
                                    "TONGUE" -> {
                                        when (currentLanguage) {
                                            LocaleHelper.Language.ENGLISH -> "Tongue Preview"
                                            LocaleHelper.Language.CHINESE -> "舌诊预览"
                                        }
                                    }
                                    "FACE" -> {
                                        when (currentLanguage) {
                                            LocaleHelper.Language.ENGLISH -> "Face Preview"
                                            LocaleHelper.Language.CHINESE -> "面诊预览"
                                        }
                                    }
                                    else -> {
                                        when (currentLanguage) {
                                            LocaleHelper.Language.ENGLISH -> "Preview"
                                            LocaleHelper.Language.CHINESE -> "预览"
                                        }
                                    }
                                }
                            }
                            currentRoute?.startsWith("tongue_photo_view/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Tongue Preview"
                                    LocaleHelper.Language.CHINESE -> "舌诊预览"
                                }
                            }
                            currentRoute?.startsWith("shoot_example/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Shoot Example"
                                    LocaleHelper.Language.CHINESE -> "拍摄示例"
                                }
                            }
                            currentRoute?.startsWith("acupoint_result/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Acupoint Result"
                                    LocaleHelper.Language.CHINESE -> "穴位结果"
                                }
                            }
                            currentRoute?.startsWith("pulse_diagnosis_result/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Pulse Diagnosis Result"
                                    LocaleHelper.Language.CHINESE -> "脉象结果"
                                }
                            }
                            currentRoute?.startsWith("face_question/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Face Question"
                                    LocaleHelper.Language.CHINESE -> "面诊问题"
                                }
                            }
                            currentRoute?.startsWith("face_diagnosis_result/") == true -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Face Diagnosis Result"
                                    LocaleHelper.Language.CHINESE -> "面诊结果"
                                }
                            }
                            else -> {
                                when (currentLanguage) {
                                    LocaleHelper.Language.ENGLISH -> "Home"
                                    LocaleHelper.Language.CHINESE -> "首页"
                                }
                            }
                        }
                        val showBackButtons = currentRoute != NavRoutes.Home.route

                        Box(modifier = Modifier.fillMaxSize()) {
                            // 导航内容（禁用默认动画）
                            NavHost(
                                navController = navController,
                                startDestination = NavRoutes.Home.route,
                                modifier = Modifier.fillMaxSize(),
                                enterTransition = { EnterTransition.None },
                                exitTransition = { ExitTransition.None },
                                popEnterTransition = { EnterTransition.None },
                                popExitTransition = { ExitTransition.None }
                            ) {
                                setupNavigation(
                                    navController = navController,
                                    statusBarViewModel = statusBarViewModel,
                                    onLanguageChanged = { language ->
                                        // 语言切换回调：使用配置变更而非重建Activity
                                        recreateWithLanguage(language)
                                    }
                                )
                            }

                            // 顶部导航栏（覆盖在内容上方，避免页面切换时重新创建）
                            TopNavigationBar(
                                title = title,
                                viewModel = statusBarViewModel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .align(Alignment.TopStart), // 确保在顶部
                                showBackButtons = showBackButtons,
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onBackHomeClick = {
                                    // 返回首页，清除所有返回栈
                                    navController.popBackStack(NavRoutes.Home.route, inclusive = false)
                                }
                            )
                            
                            // 启动时系统错误弹窗（设备序列号不完整）
                            CommonDialog(
                                showDialog = showSystemErrorDialog,
                                message = "系统错误，请联系设备厂商",
                                buttons = listOf(
                                    DialogButton("确定") {
                                        showSystemErrorDialog = false
                                        // 可以在这里选择退出应用或保持显示
                                        // finish() // 如果需要退出应用，取消注释
                                    }
                                ),
                                dismissible = false, // 不允许关闭，必须确认
                                cancelable = false,
                                onDismiss = { }
                            )
                        }
                    }
                }
            }
        }

        // 已注释：APP启动时不执行任何配置操作，直接渲染UI
        // 这些操作可以在需要时再执行（例如在设置页面）

        // // 在后台执行耗时操作，不阻塞UI显示
        // lifecycleScope.launch {
        //     // 检查应用安装位置和系统应用状态
        //     checkAppInstallLocation()
        //
        //     // 自动设置为默认 Launcher（避免询问对话框）
        //     setAsDefaultLauncher()
        //
        //     // 自动连接 USB 设备
        //     delay(500) // 延迟 500ms，确保 Activity 完全初始化
        //     autoConnectUsbDevice()
        // }
    }

    // ========== USB摄像头插拔广播接收器（支持热插拔） ==========
    // 注意：传感器设备（脉诊设备）是一体化的，不需要插拔监听
    // 只监听USB摄像头的插拔事件，排除脉诊设备的VID/PID
    // 使用 UsbDeviceFilter 统一过滤逻辑，确保摄像头和传感器完全隔离
    private val usbCameraReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    val device = intent.getParcelableExtra<android.hardware.usb.UsbDevice>(UsbManager.EXTRA_DEVICE)
                    device?.let {
                        // ========== 第一步：使用 UsbDeviceFilter 统一过滤 ==========
                        // 首先排除传感器设备，必须在检查是否是摄像头之前就排除
                        if (UsbDeviceFilter.isSensorDevice(it)) {
                            return@let
                        }
                        
                        // 检查是否是 USB 摄像头设备（UsbDeviceFilter 内部已经排除了传感器设备）
                        if (UsbDeviceFilter.isUsbCamera(it)) {
                            // 直接处理，不判断是否是同一个设备
                            handleUsbCameraAttached(it)
                        }
                    } ?: run {
                        android.util.Log.w("MainActivity", "USB设备插入广播中device为null")
                    }
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    val device = intent.getParcelableExtra<android.hardware.usb.UsbDevice>(UsbManager.EXTRA_DEVICE)
                    device?.let {
                        // ========== 第一步：使用 UsbDeviceFilter 统一过滤 ==========
                        // 首先排除传感器设备，必须在检查是否是摄像头之前就排除
                        if (UsbDeviceFilter.isSensorDevice(it)) {
                            return@let
                        }
                        
                        // 检查是否是 USB 摄像头设备（UsbDeviceFilter 内部已经排除了传感器设备）
                        if (UsbDeviceFilter.isUsbCamera(it)) {
                            // 直接处理，不判断是否是同一个设备
                            handleUsbCameraDetached(it)
                        }
                    } ?: run {
                        android.util.Log.w("MainActivity", "USB设备拔出广播中device为null")
                    }
                }
            }
        }
    }

    /**
     * 初始化摄像头管理器（已废弃，改用 DirectUvcCameraManager）
     * 设置 StateCallback 来处理摄像头状态变化
     * 在回调中过滤传感器设备，确保传感器设备不影响摄像头状态
     */
    @Deprecated("已改用 DirectUvcCameraManager，不再使用 CameraHelper")
    private fun initializeCameraHelper(helper: com.herohan.uvcapp.ICameraHelper) {
        // 此方法已废弃，不再使用
        // 所有逻辑已迁移到 DirectUvcCameraManager
        return
        /*
        // 创建 StateCallback 来处理摄像头状态变化
        val stateCallback = object : com.herohan.uvcapp.ICameraHelper.StateCallback {
            override fun onAttach(device: android.hardware.usb.UsbDevice) {
                // 过滤传感器设备（使用 UsbDeviceFilter 统一过滤）
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                
                // 检查设备是否已经被选择（避免传感器插拔时重复选择摄像头设备）
                // 使用 VID/PID 匹配，而不是 deviceId，因为系统重新枚举时 deviceId 可能会变化
                val currentDevice = _cameraManagerViewModel.cameraState.value.currentDevice
                if (currentDevice != null && 
                    currentDevice.vendorId == device.vendorId && 
                    currentDevice.productId == device.productId) {
                    return
                }
                
                // 注意：这里不自动选择设备，让 handleUsbCameraAttached 来处理
                // 这样可以避免 USBMonitor 的 DeviceCheckRunnable 触发不必要的设备选择
            }

            override fun onDeviceOpen(device: android.hardware.usb.UsbDevice, isFirstOpen: Boolean) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                
                val helper = _cameraHelper
                val currentDevice = _cameraManagerViewModel.cameraState.value.currentDevice
                
                // ========== 添加：如果摄像头已经打开，完全忽略 onDeviceOpen ==========
                // 这可以防止传感器插拔时 USB 总线状态变化导致摄像头设备被重新检测
                // 使用 VID/PID 匹配，而不是 deviceId，因为系统重新枚举时 deviceId 可能会变化
                if (helper != null && helper.isCameraOpened()) {
                    // 检查是否是同一个设备（通过 VID/PID 匹配）
                    // 系统重新枚举时 deviceId 可能会变化，但 VID/PID 不会变化
                    if (currentDevice != null && 
                        currentDevice.vendorId == device.vendorId && 
                        currentDevice.productId == device.productId) {
                        return
                    }
                    // 如果不是同一设备，可能是设备切换，但也要检查是否正在打开
                    if (_isOpeningCamera) {
                        return
                    }
                }
                // ========== 检查结束 ==========
                
                // 检查是否正在为同一设备打开摄像头（避免重复调用 openCamera）
                if (_isOpeningCamera && _openingCameraDeviceId == device.deviceId) {
                    return
                }
                
                // 检查设备是否已经是当前设备，如果不是新设备，可能是传感器插拔触发的重复事件
                val cameraState = _cameraManagerViewModel.cameraState.value
                
                // 如果设备已经被打开且摄像头已打开，可能是重复的 onDeviceOpen 事件，忽略
                if (!isFirstOpen && currentDevice != null && currentDevice.deviceId == device.deviceId) {
                    if (helper != null && helper.isCameraOpened()) {
                        return
                    }
                }
                
                _cameraManagerViewModel.updateState(
                    currentDevice = device,
                    isLoading = true
                )
                
                // 设备已完全打开后，延迟一点再打开摄像头，避免设备被占用
                // 这样可以避免传感器设备插拔时干扰摄像头打开
                if (helper != null) {
                    // 设置标志，避免重复调用
                    _isOpeningCamera = true
                    _openingCameraDeviceId = device.deviceId
                    
                    lifecycleScope.launch(Dispatchers.Main) {
                        try {
                            // 延迟 500ms，确保设备完全就绪，并且避免传感器插拔时的 USB 总线干扰
                            kotlinx.coroutines.delay(500)
                            
                            // 再次检查设备是否仍然是当前设备（避免在延迟期间设备被移除）
                            val currentDeviceAfterDelay = _cameraManagerViewModel.cameraState.value.currentDevice
                            if (currentDeviceAfterDelay != null && currentDeviceAfterDelay.deviceId == device.deviceId) {
                                // 检查摄像头是否已经打开（避免重复打开）
                                if (!helper.isCameraOpened()) {
                                    try {
                                        helper.openCamera()
                                    } catch (e: Exception) {
                                        android.util.Log.e("MainActivity", "StateCallback: 打开摄像头失败: ${e.message}", e)
                                        _cameraManagerViewModel.updateState(
                                            isLoading = false,
                                            hasCamera = false,
                                            error = "打开摄像头失败: ${e.message}"
                                        )
                                        // 清除标志
                                        _isOpeningCamera = false
                                        _openingCameraDeviceId = null
                                    }
                                } else {
                                    _cameraManagerViewModel.updateState(
                                        hasCamera = true,
                                        isLoading = false
                                    )
                                    // 清除标志
                                    _isOpeningCamera = false
                                    _openingCameraDeviceId = null
                                }
                            } else {
                                android.util.Log.w("MainActivity", "StateCallback: 设备已变更，取消打开摄像头")
                                // 清除标志
                                _isOpeningCamera = false
                                _openingCameraDeviceId = null
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("MainActivity", "StateCallback: 处理设备打开失败: ${e.message}", e)
                            // 清除标志
                            _isOpeningCamera = false
                            _openingCameraDeviceId = null
                        }
                    }
                }
            }

            override fun onCameraOpen(device: android.hardware.usb.UsbDevice) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                // 清除正在打开的标志
                _isOpeningCamera = false
                _openingCameraDeviceId = null
                
                _cameraManagerViewModel.updateState(
                    hasCamera = true,
                    isLoading = false,
                    isPreviewing = false,
                    currentDevice = device,
                    error = null
                )
            }

            override fun onCameraClose(device: android.hardware.usb.UsbDevice) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                _cameraManagerViewModel.updateState(
                    hasCamera = false,
                    isPreviewing = false
                )
            }

            override fun onDeviceClose(device: android.hardware.usb.UsbDevice) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                _cameraManagerViewModel.updateState(
                    hasCamera = false,
                    isLoading = false,
                    isPreviewing = false
                )
            }

            override fun onDetach(device: android.hardware.usb.UsbDevice) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                
                // ========== 添加：检查是否是传感器插拔导致的摄像头设备重新枚举 ==========
                // 插入传感器时，USB 总线需要分配资源，可能导致摄像头设备被暂时"断开"然后"重新连接"
                // 系统可能触发 onDetach 然后 onAttach
                // 如果摄像头正在使用中，我们应该忽略此次 onDetach 事件，等待 onAttach 事件
                val helper = _cameraHelper
                val currentDevice = _cameraManagerViewModel.cameraState.value.currentDevice
                
                if (helper != null && helper.isCameraOpened() && currentDevice != null) {
                    // 检查是否是同一个摄像头设备（通过 VID/PID 匹配）
                    // 系统重新枚举时 deviceId 可能会变化，但 VID/PID 不会变化
                    if (currentDevice.vendorId == device.vendorId && currentDevice.productId == device.productId) {
                        return // 完全忽略，不更新状态
                    }
                }
                // ========== 检查结束 ==========
                
                _cameraManagerViewModel.updateState(
                    hasCamera = false,
                    isLoading = false,
                    isPreviewing = false,
                    currentDevice = null,
                    error = "USB 摄像头已断开连接"
                )
            }

            override fun onCancel(device: android.hardware.usb.UsbDevice) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                android.util.Log.w("MainActivity", "StateCallback: 摄像头操作已取消: ${device.deviceName}")
                _cameraManagerViewModel.updateState(
                    isLoading = false,
                    hasCamera = false,
                    error = "摄像头操作已取消"
                )
            }

            override fun onError(device: android.hardware.usb.UsbDevice, e: com.herohan.uvcapp.CameraException) {
                // 过滤传感器设备
                if (UsbDeviceFilter.isSensorDevice(device)) {
                    return
                }
                android.util.Log.e("MainActivity", "StateCallback: 摄像头错误: ${device.deviceName}, ${e.message}")
                
                // 清除正在打开的标志
                _isOpeningCamera = false
                _openingCameraDeviceId = null
                
                // 错误码 CAMERA_OPEN_ERROR_BUSY 表示设备被占用，需要重新插拔
                val errorMessage = when (e.code) {
                    com.herohan.uvcapp.CameraException.CAMERA_OPEN_ERROR_BUSY -> {
                        "摄像头设备被占用，请重新插拔摄像头后重试"
                    }
                    else -> {
                        "摄像头错误: ${e.message}"
                    }
                }
                
                _cameraManagerViewModel.updateState(
                    isLoading = false,
                    hasCamera = false,
                    isPreviewing = false,
                    currentDevice = null, // 清除当前设备，避免状态不一致
                    error = errorMessage
                )
            }
        }
        
        // 设置 StateCallback
        helper.setStateCallback(stateCallback)
        
        // 标记为已初始化
        _cameraManagerViewModel.updateState(isInitialized = true)
        */
    }

    /**
     * 检测并打开已插入的 USB 摄像头
     * APP 启动时调用，检测已插入的摄像头并打开
     * 使用 DirectUvcCameraManager 管理摄像头
     * 排除脉诊设备（使用 UsbDeviceFilter 统一过滤）
     */
    private fun detectAndOpenCamera() {
        val cameraManager = _cameraManager
        if (cameraManager == null) {
            android.util.Log.e("MainActivity", "DirectUvcCameraManager 未初始化")
            return
        }
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 使用 DirectUvcCameraManager 获取摄像头设备列表
                val cameraDevices = cameraManager.getCameraDeviceList()
                
                if (cameraDevices.isNotEmpty()) {
                    // 找到摄像头，打开第一个
                    handleUsbCameraAttached(cameraDevices[0])
                } else {
                    android.util.Log.w("MainActivity", "未检测到 USB 摄像头设备")
                    // 没有找到摄像头，明确设置isLoading为false，避免一直显示加载状态
                    // 切换到主线程更新 UI 状态
                    withContext(Dispatchers.Main) {
                        _cameraManagerViewModel.updateState(
                            isLoading = false,
                            hasCamera = false,
                            error = "未检测到 USB 摄像头，请连接 USB 摄像头后重试"
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "========== 检测 USB 设备失败 ==========")
                android.util.Log.e("MainActivity", "异常类型: ${e.javaClass.simpleName}")
                android.util.Log.e("MainActivity", "异常消息: ${e.message}", e)
                e.printStackTrace()
                // 检测失败时，也要设置isLoading为false
                // 切换到主线程更新 UI 状态
                withContext(Dispatchers.Main) {
                    _cameraManagerViewModel.updateState(
                        isLoading = false,
                        hasCamera = false,
                        error = "检测 USB 设备失败: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * 处理 USB 摄像头插入
     * 使用 DirectUvcCameraManager 打开摄像头
     * 注意：系统APP，权限肯定存在，不需要检查权限
     */
    private fun handleUsbCameraAttached(device: android.hardware.usb.UsbDevice) {
        // 再次确认不是传感器设备（双重检查，确保安全）
        if (UsbDeviceFilter.isSensorDevice(device)) {
            return
        }

        val cameraManager = _cameraManager
        if (cameraManager == null) {
            android.util.Log.e("MainActivity", "DirectUvcCameraManager 未初始化")
            android.util.Log.e("MainActivity", "DirectUvcCameraManager 为 null，无法打开摄像头")
            _cameraManagerViewModel.updateState(
                isLoading = false,
                hasCamera = false,
                error = "摄像头管理器未初始化"
            )
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 如果摄像头已经打开，先关闭
                val isOpened = cameraManager.isCameraOpened()
                
                if (isOpened) {
                    cameraManager.closeCamera()
                }
                
                // 设置加载状态
                _cameraManagerViewModel.updateState(
                    currentDevice = device,
                    isLoading = true,
                    error = null
                )

                // 使用 DirectUvcCameraManager 打开摄像头
                // 注意：暂时不传入 surface，等需要预览时再调用 startPreview
                val success = cameraManager.openCamera(device, null)
                
                if (!success) {
                    android.util.Log.e("MainActivity", "打开摄像头失败: ${device.deviceName}")
                    _cameraManagerViewModel.updateState(
                        isLoading = false,
                        hasCamera = false,
                        error = "打开摄像头失败"
                    )
                }
                // 成功时，状态由 onCameraOpened 回调更新
                
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "处理 USB 摄像头插入失败: ${e.message}", e)
                e.printStackTrace()
                
                // 打开失败时，明确设置isLoading为false
                _cameraManagerViewModel.updateState(
                    isLoading = false,
                    hasCamera = false,
                    error = "打开摄像头失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 处理 USB 摄像头拔出
     * 完全关闭摄像头，确保重新插入时可以正确打开
     */
    private fun handleUsbCameraDetached(device: android.hardware.usb.UsbDevice) {
        // 先更新状态
        _cameraManagerViewModel.updateState(
            hasCamera = false,
            isLoading = false,
            isPreviewing = false,
            currentDevice = null,
            error = "USB 摄像头已断开连接，请重新连接摄像头后重试"
        )

        // 关闭摄像头
        val cameraManager = _cameraManager
        if (cameraManager != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    cameraManager.closeCamera()
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "处理 USB 摄像头拔出失败: ${e.message}", e)
                }
            }
        }
    }

    /**
     * 释放摄像头资源（已废弃，改用 DirectUvcCameraManager）
     * 注意：只能在 onDestroy 中调用，确保只调用一次
     * 不依赖 delay，严格按照顺序调用：stopPreview -> closeCamera -> release
     */
    @Deprecated("已改用 DirectUvcCameraManager，不再使用此方法")
    private suspend fun releaseCameraHelper() {
        // 此方法已废弃，不再使用
        // 资源释放由 DirectUvcCameraManager.release() 处理
    }

    /**
     * 获取摄像头管理器 ViewModel（供界面使用）
     */
    fun getCameraManagerViewModel(): com.nxunai.aipulsedevice.ui.viewmodel.CameraManagerViewModel {
        return _cameraManagerViewModel
    }

    override fun onDestroy() {
        super.onDestroy()
        
        // 取消注册USB摄像头插拔监听
        try {
            unregisterReceiver(usbCameraReceiver)
        } catch (e: Exception) {
            // 可能已经取消注册，忽略错误
        }

        // 释放 DirectUvcCameraManager
        _cameraManager?.release()
        _cameraManager = null
        
    }

    /**
     * 获取 DirectUvcCameraManager 实例（供外部访问）
     * MainActivity 负责创建和释放 DirectUvcCameraManager，页面可以正常使用预览、拍照等功能
     */
    fun getCameraManager(): DirectUvcCameraManager? {
        return _cameraManager
    }
    

    /**
     * 检查应用安装位置和系统应用状态
     */
    private fun checkAppInstallLocation() {
        // 检查应用安装位置（已移除详细日志）
    }

    /**
     * 自动设置为默认 Launcher（避免询问对话框）
     * 如果应用是系统应用，系统会自动将其设为默认 Launcher
     * 如果不是系统应用，此方法会尝试设置为默认（需要系统权限）
     */
    private fun setAsDefaultLauncher() {
        try {
            val componentName = ComponentName(this, MainActivity::class.java)
            val packageManager = packageManager

            // 方法1: 检查是否已经是默认 Launcher
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolveInfos = packageManager.queryIntentActivities(
                homeIntent,
                PackageManager.MATCH_DEFAULT_ONLY
            )

            // 获取当前默认的 HOME Activity
            val defaultHome = packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)

            val isDefault = defaultHome != null &&
                    defaultHome.activityInfo.packageName == packageName &&
                    defaultHome.activityInfo.name == MainActivity::class.java.name

            if (isDefault) {
                return
            }

            try {
                val intent = Intent("android.intent.action.SET_DEFAULT_HOME")
                intent.putExtra("package", packageName)
                intent.putExtra("class", MainActivity::class.java.name)
                sendBroadcast(intent)
            } catch (e: Exception) {
                // 忽略错误
            }

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    Intent(Settings.ACTION_HOME_SETTINGS)
                }
            } catch (e: Exception) {
                // 忽略错误
            }

            try {
                packageManager.clearPackagePreferredActivities(packageName)
                val intentFilter = IntentFilter(Intent.ACTION_MAIN)
                intentFilter.addCategory(Intent.CATEGORY_HOME)
                intentFilter.addCategory(Intent.CATEGORY_DEFAULT)

                packageManager.addPreferredActivity(
                    intentFilter,
                    PackageManager.MATCH_DEFAULT_ONLY,
                    arrayOf(componentName),
                    componentName
                )
            } catch (e: Exception) {
                // 忽略错误
            }

        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "设置默认 Launcher 失败: ${e.message}", e)
        }
    }

    /**
     * 检查网络是否可用（使用NetworkChecker工具类）
     */
    private fun checkNetworkAvailable(): Boolean {
        return com.nxunai.aipulsedevice.utils.NetworkChecker.isNetworkAvailable(this)
    }

    /**
     * 自动连接指定的 USB 设备
     */
    private fun autoConnectUsbDevice() {
        try {
            val driver = usbSerialManager.findDeviceByVidPid(UsbDeviceFilter.SENSOR_VID, UsbDeviceFilter.SENSOR_PID)
            if (driver != null) {
                val usbManager = getSystemService(USB_SERVICE) as UsbManager
                val device = driver.device

                if (usbManager.hasPermission(device)) {
                    usbSerialManager.requestPermission(driver, createPermissionIntent())
                } else {
                    usbSerialManager.requestPermission(driver, createPermissionIntent())
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "自动连接 USB 设备失败: ${e.message}", e)
        }
    }

    /**
     * 创建 USB 权限请求 Intent
     */
    private fun createPermissionIntent(): PendingIntent {
        val intent = Intent(usbSerialManager.actionPermission)
        return PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * 隐藏系统UI（状态栏和导航栏）
     * 使用沉浸式全屏模式 + 系统广播
     */
    fun hideSystemUI() {
        try {
            sendSystemUIBroadcast(true)

            WindowCompat.setDecorFitsSystemWindows(window, false)
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            windowInsetsController?.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                or View.SYSTEM_UI_FLAG_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        )
            }

            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "隐藏系统UI失败: ${e.message}", e)
        }
    }

    /**
     * 显示系统UI（状态栏和导航栏）
     */
    private fun showSystemUI() {
        try {
            sendSystemUIBroadcast(false)
            WindowCompat.setDecorFitsSystemWindows(window, true)
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            windowInsetsController?.show(WindowInsetsCompat.Type.systemBars())

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        )
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "显示系统UI失败: ${e.message}", e)
        }
    }

    /**
     * 发送系统UI显示/隐藏广播
     * @param hide true=隐藏, false=显示
     */
    private fun sendSystemUIBroadcast(hide: Boolean) {
        try {
            if (hide) {
                sendBroadcast(Intent("gzpeite.intent.systemui.hidenavigation"))
                sendBroadcast(Intent("gzpeite.intent.systemui.hidestatusbar"))
            } else {
                sendBroadcast(Intent("gzpeite.intent.systemui.shownavigation"))
                sendBroadcast(Intent("gzpeite.intent.systemui.showstatusbar"))
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "发送系统UI广播失败: ${e.message}", e)
        }
    }

    /**
     * 当窗口获得焦点时，确保系统UI保持隐藏
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // if (hasFocus) {
        //     // 窗口获得焦点时确保系统UI显示
        //     window.decorView.post {
        //         showSystemUI()  // 已注释：如需显示导航栏，取消注释
        //     }
        // }
    }

    override fun onResume() {
        super.onResume()
        // 每次恢复时确保系统UI显示
        // window.decorView.post {
        //     showSystemUI()  // 已注释：如需显示导航栏，取消注释此行
        // }
    }

    override fun onPause() {
        super.onPause()
        // 可选：暂停时显示系统UI（如果需要）
        // showSystemUI()
    }

    /**
     * 应用语言更改（使用配置变更而非重建 Activity）
     * 注意：由于使用了 configChanges="locale|layoutDirection"，
     * 系统不会重建 Activity，而是调用 onConfigurationChanged()
     * 这样可以避免释放和重新创建 CameraHelper，解决"设备被占用"的问题
     */
    fun recreateWithLanguage(language: LocaleHelper.Language) {
        lifecycleScope.launch(Dispatchers.Main) {
            try {
                // 1. 保存语言设置
                LocaleHelper.setLanguage(this@MainActivity, language)

                // 2. 手动触发配置变更
                // 通过更新 Configuration 并调用 onConfigurationChanged 来应用语言变更
                val config = Configuration(resources.configuration)
                val locale = java.util.Locale(language.code)
                config.setLocale(locale)
                Locale.setDefault(locale)

                // 更新资源配置
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    // Android N 及以上：创建新的配置上下文
                    createConfigurationContext(config)
                    // 注意：这里主要是为了更新配置，实际的语言切换由 onConfigurationChanged 处理
                } else {
                    @Suppress("DEPRECATION")
                    resources.updateConfiguration(config, resources.displayMetrics)
                }

                // 3. 手动调用 onConfigurationChanged 来触发 Compose 重新组合
                onConfigurationChanged(config)
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "语言切换失败: ${e.message}", e)
                e.printStackTrace()
            }
        }
    }
}

