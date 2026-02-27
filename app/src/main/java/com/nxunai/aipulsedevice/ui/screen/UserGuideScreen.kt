package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.Composable
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.ui.screen.userguide.UserGuideScreenChinese
import com.nxunai.aipulsedevice.ui.screen.userguide.UserGuideScreenEnglish

/**
 * 用户指南页面
 * 根据当前语言选择显示中文或英文 UI
 * 所有实现已迁移到 userguide 目录下的独立文件中
 * 中英文 UI 完全分离，每个功能组件都有独立的中英文版本
 */
@Composable
fun UserGuideScreen(
    statusBarViewModel: StatusBarViewModel,
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {}
) {
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            UserGuideScreenEnglish(
                statusBarViewModel = statusBarViewModel,
                onBackClick = onBackClick,
                onBackHomeClick = onBackHomeClick
            )
        }
        else -> {
            UserGuideScreenChinese(
                statusBarViewModel = statusBarViewModel,
                onBackClick = onBackClick,
                onBackHomeClick = onBackHomeClick
            )
        }
    }
}
