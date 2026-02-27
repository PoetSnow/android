package com.nxunai.aipulsedevice.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.component.navigationbar.TopNavigationBarChinese
import com.nxunai.aipulsedevice.ui.component.navigationbar.TopNavigationBarEnglish

/**
 * 顶部导航栏组件
 * 根据当前语言自动选择中文或英文版本
 * 
 * @param title 导航栏标题文本
 * @param viewModel 状态栏ViewModel，用于获取网络和电量信息
 * @param modifier Modifier修饰符
 * @param showBackButtons 是否显示返回按钮（首页不显示，其他页面显示）
 * @param onBackClick 返回按钮点击事件
 * @param onBackHomeClick 返回首页按钮点击事件
 */
@Composable
fun TopNavigationBar(
    title: String,
    viewModel: StatusBarViewModel,
    modifier: Modifier = Modifier,
    showBackButtons: Boolean = false,
    onBackClick: () -> Unit = {},
    onBackHomeClick: () -> Unit = {}
) {
    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 根据语言选择对应的UI版本
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            TopNavigationBarEnglish(
                title = title,
                viewModel = viewModel,
                modifier = modifier,
                showBackButtons = showBackButtons,
                onBackClick = onBackClick,
                onBackHomeClick = onBackHomeClick
            )
        }
        LocaleHelper.Language.CHINESE -> {
            TopNavigationBarChinese(
                title = title,
                viewModel = viewModel,
                modifier = modifier,
                showBackButtons = showBackButtons,
                onBackClick = onBackClick,
                onBackHomeClick = onBackHomeClick
            )
        }
    }
}
