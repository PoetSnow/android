package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

/**
 * 版本检查接口响应模型
 */
data class VersionCheckResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("result")
    @JsonAdapter(VersionCheckResultAdapter::class)
    val result: VersionCheckResult? = null
)

/**
 * 版本检查结果数据模型
 */
data class VersionCheckResult(
    @SerializedName("version_code")
    val versionCode: Int? = null, // 版本代码
    
    @SerializedName("version_name")
    val versionName: String? = null, // 最新版本号
    
    @SerializedName("force_update")
    val forceUpdate: Boolean = false, // 是否强制更新
    
    @SerializedName("download_url")
    val downloadUrl: String? = null, // 下载链接
    
    @SerializedName("changelog")
    val changelog: String? = null, // 更新日志
    
    @SerializedName("create_time")
    val createTime: String? = null // 创建时间
)
