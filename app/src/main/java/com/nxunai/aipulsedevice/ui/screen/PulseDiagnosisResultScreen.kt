package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.viewmodel.ChartDataPoint
import com.nxunai.aipulsedevice.data.api.PulseDiagnosisApi
import com.nxunai.aipulsedevice.data.api.ApiResult
import com.nxunai.aipulsedevice.AipulseApplication
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.pulsediagnosisresult.PulseDiagnosisResultScreenChinese
import com.nxunai.aipulsedevice.ui.screen.pulsediagnosisresult.PulseDiagnosisResultScreenEnglish
import com.nxunai.aipulsedevice.data.model.HandChartData
import com.nxunai.aipulsedevice.data.model.PulseDiagnosisInfo
import com.nxunai.aipulsedevice.data.model.PulseDiagnosisResultWrapper
import android.text.Html

private fun handChartToPoints(hand: HandChartData): List<ChartDataPoint> {
    val cun = hand.cunData
    val guan = hand.guanData
    val chi = hand.chiData
    if (cun.isEmpty() && guan.isEmpty() && chi.isEmpty()) return emptyList()
    val minLength = minOf(cun.size, guan.size, chi.size).coerceAtLeast(0)
    if (minLength == 0) return emptyList()
    val allPoints = (0 until minLength).map { index ->
        ChartDataPoint(
            column1 = cun.getOrNull(index)?.toInt() ?: 0,
            column4 = guan.getOrNull(index)?.toInt() ?: 0,
            column7 = chi.getOrNull(index)?.toInt() ?: 0
        )
    }
    return allPoints.dropLastWhile {
        it.column1 == 0 && it.column4 == 0 && it.column7 == 0
    }
}

private fun mapResultToDiagnosisInfo(wrapper: PulseDiagnosisResultWrapper): PulseDiagnosisInfo {
    val inner = wrapper.pulseDiagnosisInfo
    return PulseDiagnosisInfo(
        sRes = inner?.sRes,
        maixiangResultList = inner?.maixiangResultList ?: emptyList(),
        status = inner?.status,
        diagnosis = inner?.diagnosis,
        appointNo = wrapper.appointNo,
        createTime = wrapper.createTime,
        leftHandData = wrapper.leftGraphData,
        rightHandData = wrapper.rightGraphData
    )
}

/**
 * 脉诊结果页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseDiagnosisResultScreen(
    appointNo: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as AipulseApplication
    val api = remember { PulseDiagnosisApi(context) }
    
    // 全局字体（HYXuanSong75J）
    val customFontFamily = AppFontFamily
    
    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 当前显示的内容类型：0=查看结果，1=调理建议
    var currentContentType by remember { mutableStateOf(0) }
    
    // 加载状态
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // 诊断信息数据
    var diagnosisInfo by remember { 
        mutableStateOf<com.nxunai.aipulsedevice.data.model.PulseDiagnosisInfo?>(null) 
    }
    
    // 左手/右手图表数据分开
    val (chartDataLeft, chartDataRight) = remember(diagnosisInfo) {
        val info = diagnosisInfo
        if (info == null) Pair(emptyList<ChartDataPoint>(), emptyList())
        else {
            val left = info.leftHandData?.let { handChartToPoints(it) } ?: emptyList()
            val right = info.rightHandData?.let { handChartToPoints(it) } ?: emptyList()
            Pair(left, right)
        }
    }
    // 当前选中的手：0=左手，1=右手
    var selectedHand by remember { mutableStateOf(0) }
    val chartData = if (selectedHand == 0) chartDataLeft else chartDataRight

    // 有数据：有图表或脉象/调理建议任一即可
    val hasData = diagnosisInfo != null && (
        chartDataLeft.isNotEmpty() ||
        chartDataRight.isNotEmpty() ||
        (diagnosisInfo?.sRes?.isNotBlank() == true) ||
        (diagnosisInfo?.diagnosis?.isNotBlank() == true)
    )
    
    // 脉象类型列表（从接口返回的s_res中解析，只使用接口数据，不使用静态数据）
    val displayPulseTypes = remember(diagnosisInfo) {
        diagnosisInfo?.sRes?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
    }
    
    // 选中的脉象类型（默认选中第一个）
    var selectedPulseType by remember(diagnosisInfo) { 
        mutableStateOf(0) 
    }
    
    // 根据选中的脉象类型获取对应的描述文本
    val resultDataText = remember(selectedPulseType, diagnosisInfo, displayPulseTypes, currentLanguage) {
        val info = diagnosisInfo
        if (info != null && info.maixiangResultList.isNotEmpty()) {
            val selectedName = displayPulseTypes.getOrNull(selectedPulseType) ?: ""
            info.maixiangResultList.find { it.score == selectedName }?.name ?: ""
        } else {
            when (currentLanguage) {
                LocaleHelper.Language.ENGLISH -> "No data"
                else -> "暂无数据"
            }
        }
    }
    
    // 调理建议内容（将HTML转换为纯文本）
    val suggestionData = remember(diagnosisInfo?.diagnosis) {
        diagnosisInfo?.diagnosis?.let { html ->
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString()
                } else {
                    @Suppress("DEPRECATION")
                    Html.fromHtml(html).toString()
                }
            } catch (e: Exception) {
                html // 如果解析失败，返回原始HTML
            }
        } ?: ""
    }
    
    // Tab水平滚动状态
    val tabScrollState = rememberScrollState()
    
    // 内容类型变更回调
    val onContentTypeChange: (Int) -> Unit = { newType ->
        currentContentType = newType
    }
    
    // 脉象类型选择回调
    val onPulseTypeSelected: (Int) -> Unit = { index ->
        selectedPulseType = index
    }
    // 左右手切换回调
    val onHandSelected: (Int) -> Unit = { hand -> selectedHand = hand }

    // 调用接口获取数据
    LaunchedEffect(appointNo) {
        if (appointNo.isNotEmpty()) {
            isLoading = true
            errorMessage = null
            
            val result = api.getPulseDiagnosisInfo(appointNo)
            
            when (result) {
                is ApiResult.Success -> {
                    if (result.data.code == 200 && result.data.result != null) {
                        val wrapper = result.data.result
                        diagnosisInfo = mapResultToDiagnosisInfo(wrapper)
                        val pulseTypes = diagnosisInfo?.sRes?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
                        selectedPulseType = if (pulseTypes.isNotEmpty()) 0 else 0
                    } else {
                        errorMessage = result.data.message ?: when (currentLanguage) {
                            LocaleHelper.Language.ENGLISH -> "Failed to get data"
                            else -> "获取数据失败"
                        }
                    }
                }
                is ApiResult.Error -> {
                    errorMessage = result.message
                }
            }
            
            isLoading = false
        }
    }
    
    // 根据语言选择显示对应的UI
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            PulseDiagnosisResultScreenEnglish(
                customFontFamily = customFontFamily,
                currentContentType = currentContentType,
                hasData = hasData,
                displayPulseTypes = displayPulseTypes,
                selectedPulseType = selectedPulseType,
                resultDataText = resultDataText,
                suggestionData = suggestionData,
                chartData = chartData,
                chartDataLeft = chartDataLeft,
                chartDataRight = chartDataRight,
                selectedHand = selectedHand,
                onHandSelected = onHandSelected,
                tabScrollState = tabScrollState,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onContentTypeChange = onContentTypeChange,
                onPulseTypeSelected = onPulseTypeSelected
            )
        }
        else -> {
            PulseDiagnosisResultScreenChinese(
                customFontFamily = customFontFamily,
                currentContentType = currentContentType,
                hasData = hasData,
                displayPulseTypes = displayPulseTypes,
                selectedPulseType = selectedPulseType,
                resultDataText = resultDataText,
                suggestionData = suggestionData,
                chartData = chartData,
                chartDataLeft = chartDataLeft,
                chartDataRight = chartDataRight,
                selectedHand = selectedHand,
                onHandSelected = onHandSelected,
                tabScrollState = tabScrollState,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onContentTypeChange = onContentTypeChange,
                onPulseTypeSelected = onPulseTypeSelected
            )
        }
    }
}
