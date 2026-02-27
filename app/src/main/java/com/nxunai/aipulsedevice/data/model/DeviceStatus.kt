package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 设备状态数据模型
 */
data class DeviceStatus(
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("deviceId")
    val deviceId: String? = null,
    @SerializedName("version")
    val version: String? = null,
    @SerializedName("online")
    val online: Boolean = false,
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis(),
    @SerializedName("activated")
    val activated: Boolean = false, // 是否已激活
    @SerializedName("qrCodeUrl")
    val qrCodeUrl: String? = null // 二维码图片链接
)

/**
 * 用户指南响应数据模型
 */
data class UserGuideResponse(
    @SerializedName("code")
    val code: Int = 0,
    @SerializedName("result")
    val result: UserGuideResult? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("success")
    val success: Boolean = false
)

/**
 * 用户指南结果数据模型
 */
data class UserGuideResult(
    @SerializedName("docx")
    val docx: List<SampleImageItem> = emptyList(),
    @SerializedName("video")
    val video: String? = null
)

/**
 * 拍摄示例响应数据模型
 */
data class SampleImageResponse(
    @SerializedName("code")
    val code: Int = 0,
    @SerializedName("result")
    val result: SampleImageResult? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("success")
    val success: Boolean = false
)

/**
 * 拍摄示例结果数据模型
 */
data class SampleImageResult(
    @SerializedName("items")
    val items: List<SampleImageItem> = emptyList(),
    @SerializedName("total")
    val total: Int = 0
)

/**
 * 拍摄示例项数据模型
 */
data class SampleImageItem(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("type")
    val type: Int = 0,
    @SerializedName("language_type")
    val languageType: String? = null,
    @SerializedName("img")
    val img: String? = null,
    @SerializedName("sort")
    val sort: Int = 0,
    @SerializedName("title_sort")
    val title_sort: Int = 0
)


