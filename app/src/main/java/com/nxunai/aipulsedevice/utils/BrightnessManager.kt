package com.nxunai.aipulsedevice.utils

import android.app.Activity
import android.content.ContentResolver
import android.provider.Settings
import android.util.Log

/**
 * 屏幕亮度管理器
 * 用于调节系统全局亮度和窗口亮度
 */
object BrightnessManager {
    private const val TAG = "BrightnessManager"
    
    /**
     * 设置系统全局亮度
     * @param contentResolver ContentResolver
     * @param brightness 亮度值，范围：0-255
     * @return 是否设置成功
     */
    fun setSystemBrightness(contentResolver: ContentResolver, brightness: Int): Boolean {
        return try {
            val brightnessValue = brightness.coerceIn(0, 255)
            Settings.System.putInt(
                contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                brightnessValue
            )
            Log.d(TAG, "系统亮度设置成功: $brightnessValue")
            true
        } catch (e: Exception) {
            Log.e(TAG, "设置系统亮度失败: ${e.message}", e)
            false
        }
    }
    
    /**
     * 获取当前系统亮度
     * @param contentResolver ContentResolver
     * @return 亮度值，范围：0-255，失败返回默认值128
     */
    fun getSystemBrightness(contentResolver: ContentResolver): Int {
        return try {
            Settings.System.getInt(
                contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                128 // 默认值
            )
        } catch (e: Exception) {
            Log.e(TAG, "获取系统亮度失败: ${e.message}", e)
            128 // 默认值
        }
    }
    
    /**
     * 设置窗口亮度（仅影响当前Activity）
     * @param activity Activity
     * @param brightness 亮度值，范围：0.0f - 1.0f（0.0 = 最暗，1.0 = 最亮）
     * @return 是否设置成功
     */
    fun setWindowBrightness(activity: Activity, brightness: Float): Boolean {
        return try {
            val brightnessValue = brightness.coerceIn(0f, 1f)
            activity.window.attributes = activity.window.attributes.apply {
                screenBrightness = brightnessValue
            }
            activity.window.attributes = activity.window.attributes // 应用更改
            Log.d(TAG, "窗口亮度设置成功: $brightnessValue")
            true
        } catch (e: Exception) {
            Log.e(TAG, "设置窗口亮度失败: ${e.message}", e)
            false
        }
    }
    
    /**
     * 将系统亮度值（0-255）转换为窗口亮度值（0.0f-1.0f）
     */
    fun systemToWindowBrightness(systemBrightness: Int): Float {
        return (systemBrightness.coerceIn(0, 255) / 255f)
    }
    
    /**
     * 将窗口亮度值（0.0f-1.0f）转换为系统亮度值（0-255）
     */
    fun windowToSystemBrightness(windowBrightness: Float): Int {
        return (windowBrightness.coerceIn(0f, 1f) * 255).toInt()
    }
}

