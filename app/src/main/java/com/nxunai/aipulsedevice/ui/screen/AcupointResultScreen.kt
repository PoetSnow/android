package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.acupointresult.AcupointResultScreenChinese
import com.nxunai.aipulsedevice.ui.screen.acupointresult.AcupointResultScreenEnglish

/**
 * 穴位结果界面
 * 根据当前语言选择显示中文或英文 UI
 * 所有实现已迁移到 acupointresult 目录下的独立文件中
 * 中英文 UI 完全分离，每个功能组件都有独立的中英文版本
 */
@Composable
fun AcupointResultScreen(
    appointNo: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.AcupointResultViewModel = viewModel(
        factory = AppViewModelFactory.createAcupointResultViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val customFontFamily = AppFontFamily
    
    // 页面进入时获取数据
    LaunchedEffect(appointNo) {
        viewModel.fetchAcupointResult(appointNo)
    }
    
    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 根据语言选择UI
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            AcupointResultScreenEnglish(
                appointNo = appointNo,
                onBackClick = onBackClick,
                viewModel = viewModel,
                uiState = uiState,
                customFontFamily = customFontFamily
            )
        }
        else -> {
            AcupointResultScreenChinese(
                appointNo = appointNo,
                onBackClick = onBackClick,
                viewModel = viewModel,
                uiState = uiState,
                customFontFamily = customFontFamily
            )
        }
    }
}

