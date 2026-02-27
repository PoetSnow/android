package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 设备配置接口响应模型
 */
data class DeviceConfigResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("result")
    val result: DeviceConfigResult? = null
)

/**
 * 设备配置结果数据模型（只保留需要的字段）
 */
data class DeviceConfigResult(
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
    val email: String? = null // 联系邮箱
)
