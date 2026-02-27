package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 面诊列表项
 */
data class FaceItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("face_id")
    val faceId: String,

    @SerializedName("complexion_base_explain")
    val complexionBaseExplain: String?,

    @SerializedName("is_final_result")
    val isFinalResult: String?,

    @SerializedName("status")
    val status: String,

    @SerializedName("err_msg")
    val errMsg: String?,

    @SerializedName("create_time")
    val createTime: String?
)

/**
 * 面诊列表结果
 */
data class FaceListResult(
    @SerializedName("items")
    val items: List<FaceItem>?,

    @SerializedName("total")
    val total: Int
)

/**
 * 面诊列表响应
 */
data class FaceListResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: FaceListResult?,

    @SerializedName("message")
    val message: String,

    @SerializedName("success")
    val success: Boolean
)

/**
 * 眼部信息
 */
data class EyeInfo(
    @SerializedName("result")
    val result: String?,

    @SerializedName("eyeDiagnosticAnalysis")
    val eyeDiagnosticAnalysis: String?,

    @SerializedName("eyeBagDiagnosticAnalysis")
    val eyeBagDiagnosticAnalysis: String?,

    @SerializedName("relatedHazards")
    val relatedHazards: String?
)

/**
 * 面色信息
 */
data class ComplexionInfo(
    @SerializedName("result")
    val result: String?,

    @SerializedName("affectingOrgan")
    val affectingOrgan: String?,

    @SerializedName("diagnosticAnalysis")
    val diagnosticAnalysis: String?,

    @SerializedName("illnessHazard")
    val illnessHazard: String?,

    @SerializedName("complexionDetail")
    val complexionDetail: String?
)

/**
 * 调理建议信息
 */
data class SuggestInfo(
    @SerializedName("medicine")
    val medicine: String?,

    @SerializedName("food")
    val food: String?
)

/**
 * 调理方案信息
 */
data class ProgramInfo(
    @SerializedName("symptomsIntroduction")
    val symptomsIntroduction: String?,

    @SerializedName("clinicalExperience")
    val clinicalExperience: String?,

    @SerializedName("remarks")
    val remarks: String?,

    @SerializedName("diseaseTags")
    val diseaseTags: String?
)

/**
 * 诊断分析数据
 */
data class AnalysisData(
    @SerializedName("imgUrl")
    val imgUrl: String?,

    @SerializedName("illnessAnalysis")
    val illnessAnalysis: String?,

    @SerializedName("subTypeName")
    val subTypeName: String?,

    @SerializedName("typeName")
    val typeName: String?,

    @SerializedName("diet")
    val diet: String?,

    @SerializedName("illnessName")
    val illnessName: String?,

    @SerializedName("chineseMedicine")
    val chineseMedicine: String?,

    @SerializedName("illnessHazard")
    val illnessHazard: String?,

    @SerializedName("type")
    val type: String?
)

/**
 * 面诊详情信息
 */
data class FaceDiagnosisInfo(
    @SerializedName("faceId")
    val faceId: String?,

    @SerializedName("createTime")
    val createTime: String?,

    @SerializedName("faceImgPath")
    val faceImgPath: String?,

    @SerializedName("faceLeftImgPath")
    val faceLeftImgPath: String?,

    @SerializedName("faceRightImgPath")
    val faceRightImgPath: String?,

    @SerializedName("complexionBaseExplain")
    val complexionBaseExplain: String?,

    @SerializedName("eye")
    val eye: EyeInfo?,

    @SerializedName("analysisData")
    val analysisData: List<AnalysisData>?,

    @SerializedName("complexion")
    val complexion: ComplexionInfo?,

    @SerializedName("suggest")
    val suggest: SuggestInfo?,

    @SerializedName("program")
    val program: ProgramInfo?
)

/**
 * 面诊详情响应
 */
data class FaceDetailResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: FaceDiagnosisInfo?,

    @SerializedName("message")
    val message: String?,

    @SerializedName("success")
    val success: Boolean
)