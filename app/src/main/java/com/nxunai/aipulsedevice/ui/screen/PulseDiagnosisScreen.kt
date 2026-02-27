package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.component.CommonDialog
import com.nxunai.aipulsedevice.ui.component.DialogButton
import com.nxunai.aipulsedevice.ui.viewmodel.PulseDiagnosisViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.PHASE_BOTH_DONE
import com.nxunai.aipulsedevice.ui.viewmodel.PHASE_IDLE
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.pulsediagnosis.PulseDiagnosisScreenChinese
import com.nxunai.aipulsedevice.ui.screen.pulsediagnosis.PulseDiagnosisScreenEnglish
import com.nxunai.aipulsedevice.ui.screen.pulsediagnosis.AnalysisLoadingOverlayChinese
import com.nxunai.aipulsedevice.ui.screen.pulsediagnosis.AnalysisLoadingOverlayEnglish

/**
 * 脉诊页面
 */
@Composable
fun PulseDiagnosisScreen(
    statusBarViewModel: StatusBarViewModel,
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {},
    onViewResultClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: PulseDiagnosisViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = AppViewModelFactory.createPulseDiagnosisViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val chartData by viewModel.chartData.collectAsState()
    val isLoadingResult by viewModel.isLoadingResult.collectAsState()
    val errorDialogMessage by viewModel.errorDialogMessage.collectAsState()
    
    // 单选按钮状态：0=开始, 1=停止, 2=查看结果
    // 按钮点击选中状态（手动控制）
    var clickedButton by remember { mutableStateOf<Int?>(null) }
    
    // 根据实际状态和点击状态设置选中状态
    val selectedButton: Int? = when {
        isLoadingResult -> 2 // 加载结果时，查看结果按钮选中
        clickedButton != null -> clickedButton // 优先使用点击选中的按钮
        uiState.isDiagnosing -> 0 // 检测中时，开始按钮保持选中（文本切换为"检测中"）
        else -> null // 其他情况不选中
    }
    
    // 全局字体（HYXuanSong75J）
    val customFontFamily = AppFontFamily
    
    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    LaunchedEffect(Unit) {
        viewModel.initData()
    }
    
    
    // 监听检测状态变化：当停止检测后（isDiagnosing变为false），清除所有按钮的选中状态
    LaunchedEffect(uiState.isDiagnosing) {
        if (!uiState.isDiagnosing) {
            // 停止检测完成后，清除所有按钮的选中状态
            clickedButton = null
        }
    }
    
    // 当离开界面时重置所有数据状态
    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetDiagnosisState()
        }
    }
    
    // 按钮状态和文本（仅阶段为「未开始」时可点开始；第二段由请换手确定后自动开始）
    val isStartSelected = selectedButton == 0
    val isStartEnabled = isConnected && !uiState.isDiagnosing && (uiState.detectionPhase == PHASE_IDLE)
    val startButtonText = if (uiState.isDiagnosing) {
        when (currentLanguage) {
            LocaleHelper.Language.CHINESE -> "检测中"
            LocaleHelper.Language.ENGLISH -> "Detecting"
        }
    } else {
        when (currentLanguage) {
            LocaleHelper.Language.CHINESE -> "开始"
            LocaleHelper.Language.ENGLISH -> "Start"
        }
    }
    val startButtonPainter = painterResource(
        id = if (isStartSelected) R.drawable.pulse_select else R.drawable.pulse_np_select
    )
    
    val isStopSelected = selectedButton == 1
    val isStopEnabled = isConnected && uiState.isDiagnosing
    val stopButtonPainter = painterResource(
        id = if (isStopSelected) R.drawable.pulse_select else R.drawable.pulse_np_select
    )
    
    val isViewResultSelected = selectedButton == 2
    val isViewResultEnabled = (uiState.detectionPhase == PHASE_BOTH_DONE) && !isLoadingResult && !uiState.isDiagnosing
    val viewResultButtonPainter = painterResource(
        id = if (isViewResultSelected) R.drawable.pulse_select else R.drawable.pulse_np_select
    )
    
    // 根据语言显示对应的UI
    when (currentLanguage) {
        LocaleHelper.Language.CHINESE -> {
            PulseDiagnosisScreenChinese(
                chartData = chartData,
                isStartSelected = isStartSelected,
                isStartEnabled = isStartEnabled,
                startButtonText = startButtonText,
                startButtonPainter = startButtonPainter,
                onStartClick = {
                    clickedButton = 0
                    viewModel.showNoticeDialog()
                },
                isStopSelected = isStopSelected,
                isStopEnabled = isStopEnabled,
                stopButtonPainter = stopButtonPainter,
                onStopClick = {
                    clickedButton = 1
                    viewModel.stopDiagnosis()
                },
                isViewResultSelected = isViewResultSelected,
                isViewResultEnabled = isViewResultEnabled,
                viewResultButtonPainter = viewResultButtonPainter,
                onViewResultClick = {
                    viewModel.viewResult(
                        onSuccess = { appointNo ->
                            onViewResultClick(appointNo)
                        },
                        onError = { errorMsg ->
                            viewModel.showErrorDialog(errorMsg)
                        }
                    )
                },
                customFontFamily = customFontFamily
            )
        }
        LocaleHelper.Language.ENGLISH -> {
            PulseDiagnosisScreenEnglish(
                chartData = chartData,
                isStartSelected = isStartSelected,
                isStartEnabled = isStartEnabled,
                startButtonText = startButtonText,
                startButtonPainter = startButtonPainter,
                onStartClick = {
                    clickedButton = 0
                    viewModel.showNoticeDialog()
                },
                isStopSelected = isStopSelected,
                isStopEnabled = isStopEnabled,
                stopButtonPainter = stopButtonPainter,
                onStopClick = {
                    clickedButton = 1
                    viewModel.stopDiagnosis()
                },
                isViewResultSelected = isViewResultSelected,
                isViewResultEnabled = isViewResultEnabled,
                viewResultButtonPainter = viewResultButtonPainter,
                onViewResultClick = {
                    viewModel.viewResult(
                        onSuccess = { appointNo ->
                            onViewResultClick(appointNo)
                        },
                        onError = { errorMsg ->
                            viewModel.showErrorDialog(errorMsg)
                        }
                    )
                },
                customFontFamily = customFontFamily
            )
        }
    }
    
    // 设备未连接弹窗（不可关闭，只能点击确定返回首页，放在最上层）
    CommonDialog(
        showDialog = !isConnected,
        message = stringResource(R.string.device_not_connected_message),
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                onBackHomeClick() // 返回首页
            }
        ),
        dismissible = false,
        cancelable = false
    )
    
    // 错误弹窗
    CommonDialog(
        showDialog = errorDialogMessage != null,
        message = errorDialogMessage ?: "",
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                viewModel.dismissErrorDialog()
            }
        ),
        dismissible = false,
        cancelable = false
    )
    
    // 检测须知弹窗（点击「开始检测」时显示，确定后开始第一段）
    CommonDialog(
        showDialog = uiState.showNoticeDialog,
        message = if (currentLanguage == LocaleHelper.Language.CHINESE) {
            "请先使用左手进行检测，完成后将提示您换手进行检测。每次检测约 ${viewModel.detectionDurationSeconds} 秒。"
        } else {
            "Please use your left hand for the measurement. You will then be prompted to switch hands for the next. Each measurement takes about ${viewModel.detectionDurationSeconds} seconds."
        },
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                viewModel.onNoticeConfirmed()
            }
        ),
        dismissible = false,
        cancelable = false
    )
    // 请换手弹窗（第一段设备自动结束后显示，确定后自动开始第二段）
    CommonDialog(
        showDialog = uiState.showSwitchHandDialog,
        message = if (currentLanguage == LocaleHelper.Language.CHINESE) {
            "左手检测已完成，请换用右手进行检测。"
        } else {
            "Left hand measurement complete. Please switch to your right hand for the next measurement."
        },
        buttons = listOf(
            DialogButton(stringResource(R.string.confirm)) {
                viewModel.onSwitchHandConfirmed()
            }
        ),
        dismissible = false,
        cancelable = false
    )
    
    // 全屏loading遮罩（分析中）
    if (isLoadingResult) {
        when (currentLanguage) {
            LocaleHelper.Language.CHINESE -> AnalysisLoadingOverlayChinese(customFontFamily)
            LocaleHelper.Language.ENGLISH -> AnalysisLoadingOverlayEnglish(customFontFamily)
        }
    }
}
