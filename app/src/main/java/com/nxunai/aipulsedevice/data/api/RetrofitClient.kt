package com.nxunai.aipulsedevice.data.api

import android.content.Context
import com.nxunai.aipulsedevice.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端配置
 */
object
RetrofitClient {
    // 设备配置接口的BASE_URL（仅用于读取配置）
    // Debug和Release使用不同的配置接口地址
    private val CONFIG_BASE_URL: String
        get() = if (BuildConfig.DEBUG) {
            // Debug环境配置接口地址
            // 修改这里的 URL 来设置 Debug 环境的配置接口地址
            "http://192.168.1.160:8002/"
        } else {
            // Release环境配置接口地址
            // 修改这里的 URL 来设置 Release 环境的配置接口地址
            "https://device.sznxai.com/"
        }
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    /**
     * 创建带有语言拦截器和设备配置拦截器的 OkHttpClient
     */
    private fun createOkHttpClient(context: Context): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(LanguageInterceptor(context))
            .addInterceptor(DeviceConfigInterceptor(context))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS) // 增加连接超时时间
            .readTimeout(30, TimeUnit.SECONDS)    // 增加读取超时时间
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)       // 启用连接失败重试
            .build()
    }
    
    /**
     * 获取使用 api_address 作为 base URL 的 Retrofit 实例
     * 用于后续的API请求（使用从设备配置中获取的 api_address）
     * 注意：所有业务接口（包括上传、版本检查等）都必须使用从配置中获取的 api_address
     * @param apiAddress 从设备配置中获取的 api_address，不能为空
     * @return Retrofit 实例，如果 apiAddress 为空则返回 null
     */
    fun getApiRetrofit(context: Context, apiAddress: String?): Retrofit? {
        if (apiAddress.isNullOrBlank()) {
            return null
        }
        
        // 确保 baseUrl 以 / 结尾
        val baseUrl = if (apiAddress.endsWith("/")) apiAddress else "$apiAddress/"
        
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(createOkHttpClient(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * 获取使用 api_address 作为 base URL 的 API Service
     * 所有业务接口（包括上传、版本检查等）都使用此方法，传入从配置中获取的 api_address
     * @param apiAddress 从设备配置中获取的 api_address，不能为空
     * @return ApiService 实例，如果 apiAddress 为空则返回 null
     */
    fun getApiServiceWithAddress(context: Context, apiAddress: String?): ApiService? {
        return getApiRetrofit(context, apiAddress)?.create(ApiService::class.java)
    }
    
    /**
     * 获取配置接口的 Retrofit 实例（仅用于读取设备配置）
     * 使用 CONFIG_BASE_URL，区分 debug 和 release
     */
    private fun getConfigRetrofit(context: Context): Retrofit {
        return Retrofit.Builder()
            .baseUrl(CONFIG_BASE_URL)
            .client(createOkHttpClient(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * 获取配置接口的 API Service（仅用于读取设备配置）
     * 使用 CONFIG_BASE_URL，区分 debug 和 release
     */
    fun getConfigApiService(context: Context): ApiService {
        return getConfigRetrofit(context).create(ApiService::class.java)
    }
    
    /**
     * @deprecated 请使用 getConfigApiService(context) 获取配置接口，或使用 getApiServiceWithAddress(context, apiAddress) 获取业务接口
     * 此方法仅用于向后兼容，实际会返回配置接口的 Service
     */
    @Deprecated("请使用 getConfigApiService(context) 获取配置接口，或使用 getApiServiceWithAddress(context, apiAddress) 获取业务接口", 
                ReplaceWith("getConfigApiService(context)"))
    fun getApiService(context: Context): ApiService {
        return getConfigApiService(context)
    }
}

