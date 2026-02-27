package com.nxunai.aipulsedevice.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import android.util.Log

/**
 * 字体大小管理器
 * 管理APP内的字体缩放比例，不影响系统设置
 */
class FontSizeManager(private val context: Context) {
    private val Context.fontSizeDataStore: DataStore<Preferences> by preferencesDataStore(name = "font_size")
    
    private val fontSizeScaleKey = floatPreferencesKey("font_size_scale")
    
    companion object {
        private const val TAG = "FontSizeManager"
        
        // 默认字体缩放比例（1.0 = 100%）
        const val DEFAULT_SCALE = 1.0f
        
        // 最小字体缩放比例（0.5 = 50%）
        const val MIN_SCALE = 0.5f
        
        // 最大字体缩放比例（2.0 = 200%）
        const val MAX_SCALE = 2.0f
        
        // 字体缩放步长
        const val SCALE_STEP = 0.1f
    }
    
    /**
     * 获取当前字体缩放比例
     * @return Flow<Float> 字体缩放比例（0.5f - 2.0f）
     */
    fun getFontSizeScale(): Flow<Float> {
        Log.d(TAG, "getFontSizeScale: 开始获取字体缩放比例")
        return try {
            context.fontSizeDataStore.data.map { preferences ->
                val scale = preferences[fontSizeScaleKey] ?: DEFAULT_SCALE
                Log.d(TAG, "getFontSizeScale: 从DataStore获取到缩放比例: $scale")
                scale
            }
        } catch (e: Exception) {
            Log.e(TAG, "getFontSizeScale: 获取字体缩放比例Flow失败: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * 获取当前字体缩放比例（同步方式）
     * @return Float 字体缩放比例
     */
    suspend fun getFontSizeScaleSync(): Float {
        return try {
            context.fontSizeDataStore.data.map { preferences ->
                preferences[fontSizeScaleKey] ?: DEFAULT_SCALE
            }.first()
        } catch (e: Exception) {
            Log.e(TAG, "获取字体缩放比例失败: ${e.message}", e)
            DEFAULT_SCALE
        }
    }
    
    /**
     * 设置字体缩放比例
     * @param scale 缩放比例（0.5f - 2.0f）
     */
    suspend fun setFontSizeScale(scale: Float) {
        try {
            val clampedScale = scale.coerceIn(MIN_SCALE, MAX_SCALE)
            context.fontSizeDataStore.edit { preferences ->
                preferences[fontSizeScaleKey] = clampedScale
            }
            Log.d(TAG, "字体缩放比例设置成功: $clampedScale")
        } catch (e: Exception) {
            Log.e(TAG, "设置字体缩放比例失败: ${e.message}", e)
        }
    }
    
    /**
     * 将缩放比例转换为百分比显示
     */
    fun scaleToPercentage(scale: Float): Int {
        return (scale * 100).toInt()
    }
    
    /**
     * 将百分比转换为缩放比例
     */
    fun percentageToScale(percentage: Int): Float {
        return (percentage / 100f).coerceIn(MIN_SCALE, MAX_SCALE)
    }
}

