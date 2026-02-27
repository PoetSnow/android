package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 设备配置数据模型（用于缓存和后续使用，只保留需要的字段）
 */
data class DeviceConfig(
    @SerializedName("product_sn")
    val productSn: String? = null, // 设备编号（产品序列号）
    
    @SerializedName("activate_scene")
    val activateScene: String? = null, // 用于后续请求的header
    
    @SerializedName("status")
    val status: Int? = null, // status=2 代表设备已激活
    
    @SerializedName("api_address")
    val apiAddress: String? = null, // 用于后续请求的API地址
    
    @SerializedName("activate_url")
    val activateUrl: String? = null, // 激活二维码URL
    
    @SerializedName("phone")
    val phone: String? = null, // 联系电话
    
    @SerializedName("email")
    val email: String? = null, // 联系邮箱
    
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

