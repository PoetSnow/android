package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 脉诊诊断信息响应数据模型
 */
data class PulseDiagnosisInfoResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: PulseDiagnosisResultWrapper?,
    
    @SerializedName("message")
    val message: String?,
    
    @SerializedName("success")
    val success: Boolean?,
    
    @SerializedName("err_msg")
    val errMsg: String? = null
)

/**
 * 接口返回的 result 外层结构（含左手/右手图表）
 */
data class PulseDiagnosisResultWrapper(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("appoint_no")
    val appointNo: String? = null,
    @SerializedName("left_pulse_id")
    val leftPulseId: String? = null,
    @SerializedName("right_pulse_id")
    val rightPulseId: String? = null,
    @SerializedName("pulse_diagnosis_info")
    val pulseDiagnosisInfo: PulseDiagnosisInfoInner? = null,
    @SerializedName("left_graph_data")
    val leftGraphData: HandChartData? = null,
    @SerializedName("right_graph_data")
    val rightGraphData: HandChartData? = null,
    @SerializedName("create_time")
    val createTime: String? = null,
    @SerializedName("left_status")
    val leftStatus: String? = null,
    @SerializedName("right_status")
    val rightStatus: String? = null,
    @SerializedName("status")
    val status: String? = null
)

/**
 * 接口 result.pulse_diagnosis_info 内层（无图表数组）
 */
data class PulseDiagnosisInfoInner(
    @SerializedName("s_res")
    val sRes: String? = null,
    @SerializedName("maixiangResultList")
    val maixiangResultList: List<MaixiangResult> = emptyList(),
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("diagnosis")
    val diagnosis: String? = null,
    @SerializedName("err_msg")
    val errMsg: String? = null
)

/**
 * 单侧手图表数据（left_graph_data / right_graph_data）
 */
data class HandChartData(
    @SerializedName("cun_data")
    val cunData: List<Double> = emptyList(),
    @SerializedName("guan_data")
    val guanData: List<Double> = emptyList(),
    @SerializedName("chi_data")
    val chiData: List<Double> = emptyList()
)

/**
 * 脉诊诊断信息（UI 使用，由 result 映射得到）
 */
data class PulseDiagnosisInfo(
    @SerializedName("s_res")
    val sRes: String? = null,  // 脉象结果字符串
    
    @SerializedName("cun_data")
    val cunData: List<Double> = emptyList(),  // 兼容旧结构
    
    @SerializedName("guan_data")
    val guanData: List<Double> = emptyList(),
    
    @SerializedName("chi_data")
    val chiData: List<Double> = emptyList(),
    
    @SerializedName("maixiangResultList")
    val maixiangResultList: List<MaixiangResult> = emptyList(),
    
    @SerializedName("appoint_no")
    val appointNo: String? = null,
    
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("create_time")
    val createTime: String? = null,
    
    @SerializedName("diagnosis")
    val diagnosis: String? = null,  // 调理建议（HTML格式）
    
    @SerializedName("left_hand_data")
    val leftHandData: HandChartData? = null,
    
    @SerializedName("right_hand_data")
    val rightHandData: HandChartData? = null
)

/**
 * 脉象结果项
 */
data class MaixiangResult(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("score")
    val score: String
)

/**
 * 提交脉诊数据响应（用于获取appointNo）
 */
data class PulseDiagnosisSubmitResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: SubmitResult?,
    
    @SerializedName("message")
    val message: String?,
    
    @SerializedName("success")
    val success: Boolean?
)

/**
 * 提交结果
 */
data class SubmitResult(
    @SerializedName("appoint_no")
    val appointNo: String,
    
    @SerializedName("status")
    val status: String
)


/**
 * 脉诊列表项
 */
data class PulseItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("s_res")
    val sRes: String?,

    @SerializedName("appoint_no")
    val appointNo: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("create_time")
    val createTime: String?
)

/**
 * 脉诊列表结果
 */
data class PulseListResult(
    @SerializedName("items")
    val items: List<PulseItem>?,

    @SerializedName("total")
    val total: Int
)

/**
 * 脉诊列表响应
 */
data class PulseListResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: PulseListResult?,

    @SerializedName("message")
    val message: String,

    @SerializedName("success")
    val success: Boolean
)
