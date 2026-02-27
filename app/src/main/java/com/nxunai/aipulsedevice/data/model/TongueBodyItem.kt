package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 舌诊列表项
 */
data class TongueItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("tongue_front_img")
    val tongueFrontImg: String?,

    @SerializedName("tongue_bottom_img")
    val tongueBottomImg: String?,

    @SerializedName("notify_code")
    val notifyCode: String?,

    @SerializedName("status")
    val status: String,

    @SerializedName("appoint_no")
    val appointNo: String,

    @SerializedName("err_msg")
    val errMsg: String?,

    @SerializedName("medicine_total")
    val medicineTotal: Int?,

    @SerializedName("result")
    val result: String?,

    @SerializedName("explanation")
    val explanation: String?,

    @SerializedName("create_time")
    val createTime: String?
)

/**
 * 舌诊列表结果
 */
data class TongueListResult(
    @SerializedName("items")
    val items: List<TongueItem>?,

    @SerializedName("total")
    val total: Int
)

/**
 * 舌诊列表响应
 */
data class TongueListResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: TongueListResult?,

    @SerializedName("message")
    val message: String,

    @SerializedName("success")
    val success: Boolean
)

/**
 * 舌形信息
 */
data class TongueShape(
    @SerializedName("id")
    val id: String?,

    @SerializedName("tongue_id")
    val tongueId: String?,

    @SerializedName("explain")
    val explain: String?,

    @SerializedName("type")
    val type: String?,

    @SerializedName("data_type")
    val dataType: Int?
)

/**
 * 体质信息
 */
data class TongueConstitution(
    @SerializedName("id")
    val id: String?,

    @SerializedName("tongue_id")
    val tongueId: String?,

    @SerializedName("inclination")
    val inclination: String?,

    @SerializedName("features")
    val features: String?,

    @SerializedName("common_diseases")
    val commonDiseases: String?,

    @SerializedName("dietary_advice_suitable")
    val dietaryAdviceSuitable: String?,

    @SerializedName("conditioning")
    val conditioning: String?,

    @SerializedName("type_name")
    val typeName: String?,

    @SerializedName("dietary_advice_avoid")
    val dietaryAdviceAvoid: String?,

    @SerializedName("dietary_advice")
    val dietaryAdvice: String?,

    @SerializedName("direction_name")
    val directionName: String?,

    @SerializedName("direction_code")
    val directionCode: String?,

    @SerializedName("type_code")
    val typeCode: String?
)

/**
 * 艾灸方案信息
 */
data class TongueMoxibustionProgram(
    @SerializedName("id")
    val id: String?,

    @SerializedName("tongue_id")
    val tongueId: String?,

    @SerializedName("symptoms_introduction")
    val symptomsIntroduction: String?,

    @SerializedName("clinical_experience")
    val clinicalExperience: String?,

    @SerializedName("remarks")
    val remarks: String?,

    @SerializedName("disease_tags")
    val diseaseTags: String?
)

/**
 * 舌诊详情信息
 */
data class TongueDetailInfo(
    @SerializedName("id")
    val id: String?,

    @SerializedName("tongue_front_img")
    val tongueFrontImg: String?,

    @SerializedName("tongue_bottom_img")
    val tongueBottomImg: String?,

    @SerializedName("notify_code")
    val notifyCode: String?,

    @SerializedName("status")
    val status: String?,

    @SerializedName("appoint_no")
    val appointNo: String?,

    @SerializedName("err_msg")
    val errMsg: String?,

    @SerializedName("medicine_total")
    val medicineTotal: Int?,

    @SerializedName("result")
    val result: String?,

    @SerializedName("explanation")
    val explanation: String?,

    @SerializedName("food_worse")
    val foodWorse: String?,

    @SerializedName("food_better")
    val foodBetter: String?,

    @SerializedName("medicine")
    val medicine: String?,

    @SerializedName("food")
    val food: String?,

    @SerializedName("sub_diag_project_detail")
    val subDiagProjectDetail: String?,

    @SerializedName("tonguefurcolour_explain")
    val tonguefurcolourExplain: String?,

    @SerializedName("tonguefurcolour_type")
    val tonguefurcolourType: String?,

    @SerializedName("tonguecolour_type")
    val tonguecolourType: String?,

    @SerializedName("sub_diag_project")
    val subDiagProject: String?,

    @SerializedName("tonguecolour_explain")
    val tonguecolourExplain: String?,

    @SerializedName("create_time")
    val createTime: String?,

    @SerializedName("corporeityResult")
    val corporeityResult: List<TongueConstitution>?,

    @SerializedName("program")
    val program: TongueMoxibustionProgram?,

    @SerializedName("tongueShape")
    val tongueShape: List<TongueShape>?
)

/**
 * 舌诊详情响应
 */
data class TongueDetailResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: TongueDetailInfo?,

    @SerializedName("message")
    val message: String?,

    @SerializedName("success")
    val success: Boolean?
)