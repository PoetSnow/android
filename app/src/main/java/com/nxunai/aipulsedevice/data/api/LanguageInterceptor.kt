package com.nxunai.aipulsedevice.data.api

import android.content.Context
import com.nxunai.aipulsedevice.utils.LocaleHelper
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 语言拦截器
 * 为所有API请求添加  header
 */
class LanguageInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // 获取当前语言（同步方式）
        // 从APP设置中获取语言（不是系统语言）
        val currentLanguage =runBlocking {
            LocaleHelper.getLanguage(context)
        }
        val languageCode = currentLanguage.code
        
        // 添加  header
        val newRequest = request.newBuilder()
            .addHeader("Accept-Language", languageCode)
            .build()
        
        return chain.proceed(newRequest)
    }
}

