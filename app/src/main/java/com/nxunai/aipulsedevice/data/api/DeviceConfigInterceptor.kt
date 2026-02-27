package com.nxunai.aipulsedevice.data.api

import android.content.Context
import com.nxunai.aipulsedevice.AipulseApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 设备配置拦截器
 * 用于在请求头中添加 activate_scene
 */
class DeviceConfigInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // 从缓存中获取设备配置
        val application = context.applicationContext as? AipulseApplication
        val activateScene = if (application != null) {
            try {
                runBlocking {
                    val config = application.deviceRepository.getDeviceConfig().first()
                    config?.activateScene
                }
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
        
        // 如果有 activate_scene，添加到请求头
        val newRequest = if (activateScene != null && activateScene.isNotEmpty()) {
            originalRequest.newBuilder()
//                .header("activate_scene", activateScene)
                .header("Authorization", activateScene)
                .build()
        } else {
            originalRequest
        }
        
        return chain.proceed(newRequest)
    }
}
