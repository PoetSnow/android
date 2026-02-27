package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.report.ReportScreenChinese
import com.nxunai.aipulsedevice.ui.screen.report.ReportScreenEnglish

/**
 * 字体大小常量（统一控制）
 */
object ReportScreenFontSizes {
    val fontSize22 = 22.sp  // 用于标题、按钮文字等
    val fontSize16 = 20.sp  // 用于按钮文字、重要内容等
    val fontSize14 = 18.sp  // 用于正文、时间等
}

/**
 * 报告页面
 * 根据当前语言选择显示中文或英文 UI
 * 所有实现已迁移到 report 目录下的独立文件中
 * 中英文 UI 完全分离，每个功能组件都有独立的中英文版本
 */
@Composable
fun ReportScreen(
    onBackClick: () -> Unit,
    onViewAcupointResultClick: (appointNo: String) -> Unit = {},
    onViewPulseResultClick: (appointNo: String) -> Unit = {},
    onViewTongueResultClick: (appointNo: String) -> Unit = {},
    onViewFaceResultClick: (faceId: String) -> Unit = {},
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            ReportScreenEnglish(
                onBackClick = onBackClick,
                onViewAcupointResultClick = onViewAcupointResultClick,
                onViewPulseResultClick = onViewPulseResultClick,
                onViewTongueResultClick = onViewTongueResultClick,
                onViewFaceResultClick = onViewFaceResultClick,
                onViewReportDetailClick = onViewReportDetailClick
            )
        }
        else -> {
            ReportScreenChinese(
                onBackClick = onBackClick,
                onViewAcupointResultClick = onViewAcupointResultClick,
                onViewPulseResultClick = onViewPulseResultClick,
                onViewTongueResultClick = onViewTongueResultClick,
                onViewFaceResultClick = onViewFaceResultClick,
                onViewReportDetailClick = onViewReportDetailClick
            )
        }
    }
}
