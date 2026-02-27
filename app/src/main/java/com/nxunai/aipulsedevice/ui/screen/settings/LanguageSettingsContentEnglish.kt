package com.nxunai.aipulsedevice.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nxunai.aipulsedevice.utils.LocaleHelper
import kotlinx.coroutines.launch

/**
 * 语言设置内容（英文UI）
 */
@Composable
fun LanguageSettingsContentEnglish(
    onLanguageChanged: ((LocaleHelper.Language) -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var currentLanguage by remember { mutableStateOf<LocaleHelper.Language?>(null) }
    
    // 异步获取当前语言（从APP设置中获取，不是系统语言）
    LaunchedEffect(Unit) {
        currentLanguage = LocaleHelper.getLanguage(context)
    }
    
    // 语言选项列表（简体中文、English）
    val languages = listOf(
        LocaleHelper.Language.CHINESE,
        LocaleHelper.Language.ENGLISH
    )
    
    // 切换语言
    fun switchLanguage(language: LocaleHelper.Language) {
        if (language == currentLanguage) {
            return
        }
        
        coroutineScope.launch {
            try {
                // 保存语言到缓存
                LocaleHelper.setLanguage(context, language)
                
                // 更新当前语言状态
                currentLanguage = language
                
                // 通知外部组件语言已更改
                onLanguageChanged?.invoke(language)
            } catch (e: Exception) {
                android.util.Log.e("LanguageSettingsContent", "切换语言失败: ${e.message}", e)
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 当前字体标题行（英文硬编码）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Current Font",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4D2D1B)
                )
                Text(
                    text = when (currentLanguage) {
                        LocaleHelper.Language.CHINESE -> "简体中文"
                        LocaleHelper.Language.ENGLISH -> "English"
                        null -> "English"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF4D2D1B)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 语言选项列表（每个选项之间添加分割线）
            languages.forEachIndexed { index, language ->
                LanguageOptionItemEnglish(
                    language = language,
                    isSelected = language == currentLanguage,
                    onClick = {
                        switchLanguage(language)
                    }
                )
                // 在每个选项之间添加分割线（最后一个不添加）
                if (index < languages.size - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF4D2D1B).copy(alpha = 0.3f))
                    )
                }
            }
        }
    }
}

/**
 * 语言选项项（英文UI）
 */
@Composable
private fun LanguageOptionItemEnglish(
    language: LocaleHelper.Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures {
                    onClick()
                }
            }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = when (language) {
                LocaleHelper.Language.CHINESE -> "简体中文"
                LocaleHelper.Language.ENGLISH -> "English"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF4D2D1B)
        )
        
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = Color(0xFFFF8C42), // 橙色对勾
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
