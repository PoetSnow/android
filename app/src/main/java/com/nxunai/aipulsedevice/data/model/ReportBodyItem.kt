package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 三合一报告列表项
 */
data class ReportItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("report_url")
    val reportUrl: String?,

    @SerializedName("create_time")
    val createTime: String?
)

/**
 * 三合一报告列表结果
 */
data class ReportListResult(
    @SerializedName("items")
    val items: List<ReportItem>?,

    @SerializedName("total")
    val total: Int
)

/**
 * 三合一报告列表响应
 */
data class ReportListResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: ReportListResult?,

    @SerializedName("message")
    val message: String,

    @SerializedName("success")
    val success: Boolean
)

/**
 * 舌象数据（报告详情）
 */
data class ReportTongueShapeData(
    @SerializedName("explain")
    val explain: String?,

    @SerializedName("type")
    val type: String?,

    @SerializedName("dataType")
    val dataType: Int?
)

/**
 * 舌苔数据（报告详情）
 */
data class ReportTongueFurcoData(
    @SerializedName("explain")
    val explain: String?,

    @SerializedName("type")
    val type: String?
)

/**
 * 舌诊数据（报告详情）
 */
data class ReportTongueData(
    @SerializedName("frontImg")
    val frontImg: String?,

    @SerializedName("bottomImg")
    val bottomImg: String?,

    @SerializedName("tongueShape")
    val tongueShape: List<ReportTongueShapeData>?,

    @SerializedName("tonguefurco")
    val tonguefurco: ReportTongueFurcoData?,

    @SerializedName("result")
    val result: String?,

    @SerializedName("explanation")
    val explanation: String?,

    @SerializedName("tongueColourType")
    val tongueColourType: String?,

    @SerializedName("tongueColourExplain")
    val tongueColourExplain: String?,

    @SerializedName("subDiagProject")
    val subDiagProject: String?,

    @SerializedName("subDiagProjectDetail")
    val subDiagProjectDetail: String?
)

/**
 * 眼部数据（报告详情）
 */
data class ReportFaceEyeData(
    @SerializedName("type")
    val type: String?,

    @SerializedName("result")
    val result: String?,

    @SerializedName("diagnosticAnalysis")
    val diagnosticAnalysis: String?,

    @SerializedName("eyeBagDiagnosticAnalysis")
    val eyeBagDiagnosticAnalysis: String?,

    @SerializedName("eyeRelatedHazards")
    val eyeRelatedHazards: String?
)

/**
 * 面色数据（报告详情）
 */
data class ReportFaceComplexionData(
    @SerializedName("type")
    val type: String?,

    @SerializedName("result")
    val result: String?,

    @SerializedName("affectingOrgan")
    val affectingOrgan: String?,

    @SerializedName("diagnosticAnalysis")
    val diagnosticAnalysis: String?,

    @SerializedName("illnessHazard")
    val illnessHazard: String?,

    @SerializedName("baseExplain")
    val baseExplain: String?
)

/**
 * 面诊数据（报告详情）
 */
data class ReportFaceData(
    @SerializedName("img")
    val img: List<String>?,

    @SerializedName("eye")
    val eye: ReportFaceEyeData?,

    @SerializedName("complexion")
    val complexion: ReportFaceComplexionData?,

    @SerializedName("result")
    val result: String?
)

/**
 * 脉象结果数据（报告详情）
 */
data class ReportPulseResultData(
    @SerializedName("name")
    val name: String?,

    @SerializedName("score")
    val score: String?
)

/**
 * 脉诊数据（报告详情）
 */
data class ReportPulseData(
    @SerializedName("maixiangResultList")
    val maixiangResultList: List<ReportPulseResultData>?,

    @SerializedName("cunData")
    val cunData: List<Double>?,

    @SerializedName("guanData")
    val guanData: List<Double>?,

    @SerializedName("chiData")
    val chiData: List<Double>?,

    @SerializedName("diagnosis")
    val diagnosis: String?
)

/**
 * 诊断数据（报告详情）
 */
data class ReportDiagnosisData(
    @SerializedName("tongue")
    val tongue: ReportTongueData?,

    @SerializedName("face")
    val face: ReportFaceData?,

    @SerializedName("pulse")
    val pulse: ReportPulseData?
)

/**
 * 报告详情数据
 */
data class ReportDetailData(
    @SerializedName("id")
    val id: String?,

    @SerializedName("reportUrl")
    val reportUrl: String?,

    @SerializedName("date")
    val date: String?,

    @SerializedName("reportDataPdf")
    val reportDataPdf: ReportDiagnosisData?,

    @SerializedName("downloadUrl")
    val downloadUrl: String?
)

/**
 * 报告详情响应
 */
data class ReportDetailResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: ReportDetailData?,

    @SerializedName("message")
    val message: String?,

    @SerializedName("success")
    val success: Boolean
)