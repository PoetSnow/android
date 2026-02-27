package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.Composable
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.tonguediagnosisresult.TongueDiagnosisResultScreenChinese
import com.nxunai.aipulsedevice.ui.screen.tonguediagnosisresult.TongueDiagnosisResultScreenEnglish

/**
 * 舌诊结果页面
 * 根据当前语言选择显示中文或英文 UI
 * 所有实现已迁移到 tonguediagnosisresult 目录下的独立文件中
 * 中英文 UI 完全分离，每个功能组件都有独立的中英文版本
 */
@Composable
fun TongueDiagnosisResultScreen(
    appointNo: String,
    onBackClick: () -> Unit
) {
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            TongueDiagnosisResultScreenEnglish(
                appointNo = appointNo,
                onBackClick = onBackClick
            )
        }
        else -> {
            TongueDiagnosisResultScreenChinese(
                appointNo = appointNo,
                onBackClick = onBackClick
            )
        }
    }
}
