package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.reportdetails.ReportDetailsScreenChinese
import com.nxunai.aipulsedevice.ui.screen.reportdetails.ReportDetailsScreenEnglish

/**
 * 字体大小常量（统一控制）
 */
object ReportDetailsScreenFontSizes {
    val fontSize22 = 24.sp  // 用于标题、Tab文字等
    val fontSize18 = 20.sp  // 用于加载提示、错误信息、标题等
    val fontSize16 = 18.sp  // 用于按钮文字、重要内容等
    val fontSize14 = 16.sp  // 用于正文、时间等
    val fontSize12 = 12.sp  // 用于小字、图表标签等
    val fontSize10 = 10.sp  // 用于很小的文字
}

/**
 * Tab类型枚举
 */
enum class TabType(val id: Int) {
    TONGUE(0),    // 舌诊
    FACE(1),      // 面诊
    PULSE(2),     // 脉诊
    SUGGESTION(3) // 调理建议
}

/**
 * 报告详情页面
 * 根据当前语言选择显示中文或英文 UI
 * 所有实现已迁移到 reportdetails 目录下的独立文件中
 * 中英文 UI 完全分离，每个功能组件都有独立的中英文版本
 */
@Composable
fun ReportDetailsScreen(
    repId: String,
    onBackClick: () -> Unit
) {
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            ReportDetailsScreenEnglish(
                repId = repId,
                onBackClick = onBackClick
            )
        }
        else -> {
            ReportDetailsScreenChinese(
                repId = repId,
                onBackClick = onBackClick
            )
        }
    }
}
