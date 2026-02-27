package com.nxunai.aipulsedevice.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * 语言管理工具类
 */
object LocaleHelper {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "locale_settings")
    private val LANGUAGE_KEY = stringPreferencesKey("language")
    
    // 全局语言状态（在应用启动时初始化）
    private val _currentLanguage = MutableStateFlow<Language?>(null)
    val currentLanguage: StateFlow<Language?> = _currentLanguage.asStateFlow()
    
    /**
     * 支持的语言列表
     */
    enum class Language(val code: String, val displayName: String) {
        CHINESE("zh", "中文"),
        ENGLISH("en", "English");
        
        companion object {
            fun fromCode(code: String): Language {
                return values().find { it.code == code } ?: CHINESE
            }
        }
    }
    
    /**
     * 初始化语言（在应用启动时调用，同步读取并缓存）
     */
    suspend fun initializeLanguage(context: Context) {
        val prefs = context.dataStore.data.first()
        val languageCode = prefs[LANGUAGE_KEY] ?: Language.CHINESE.code
        val language = Language.fromCode(languageCode)
        _currentLanguage.value = language
    }
    
    /**
     * 获取当前语言（从保存的设置中读取，如果没有则返回默认中文）
     * 优先使用缓存值，如果缓存为空则读取并更新缓存
     */
    suspend fun getLanguage(context: Context): Language {
        // 如果缓存已有值，直接返回
        _currentLanguage.value?.let { return it }
        
        // 否则读取并更新缓存
        val prefs = context.dataStore.data.first()
        val languageCode = prefs[LANGUAGE_KEY] ?: Language.CHINESE.code
        val language = Language.fromCode(languageCode)
        _currentLanguage.value = language
        return language
    }
    
    /**
     * 获取当前语言（同步版本，优先使用缓存）
     */
    fun getLanguageCached(): Language? {
        return _currentLanguage.value
    }
    
    /**
     * 保存语言设置
     */
    suspend fun setLanguage(context: Context, language: Language) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language.code
        }
        // 更新缓存
        _currentLanguage.value = language
    }
    
    /**
     * 同步获取当前语言（用于非协程环境，返回系统语言）
     */
    fun getLanguageSync(context: Context): Language {
        return Language.fromCode(getSystemLanguage(context))
    }
    
    /**
     * 获取系统语言
     */
    private fun getSystemLanguage(context: Context): String {
        val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
        return locale.language
    }
    
    /**
     * 应用语言设置到Context
     */
    fun updateConfiguration(context: Context, language: Language): Context {
        val locale = Locale(language.code)
        Locale.setDefault(locale)
        
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            context
        }
    }
    
    /**
     * 获取当前语言（Composable函数）
     * 优先使用全局缓存的语言值，避免首次渲染显示错误语言
     * 响应语言变化，当语言改变时会自动更新
     */
    @Composable
    fun getCurrentLanguage(): Language {
        val context = LocalContext.current
        // 优先使用缓存值，如果缓存为空则使用默认值
        var language by remember {
            mutableStateOf(
                getLanguageCached() ?: Language.CHINESE
            )
        }
        
        // 监听全局语言状态变化
        val cachedLanguage by currentLanguage.collectAsState()
        if (cachedLanguage != null && cachedLanguage != language) {
            language = cachedLanguage!!
        }
        
        // 如果缓存为空，异步读取并更新
        LaunchedEffect(context) {
            if (cachedLanguage == null) {
                language = getLanguage(context)
            }
        }
        
        return language
    }
}

