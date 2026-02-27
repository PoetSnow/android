package com.nxunai.aipulsedevice.data.model

import com.google.gson.annotations.SerializedName

/**
 * 穴位部位列表项
 */
data class AcupointBodyItem(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("bodyId")
    val bodyId: Int,
    
    @SerializedName("bodyName")
    val bodyName: String,
    
    @SerializedName("remark")
    val remark: String,
    
    @SerializedName("img_url")
    val imgUrl: String
)

/**
 * 穴位部位列表响应
 */
data class AcupointBodyListResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: List<AcupointBodyItem>?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 上传的文件信息
 */
data class UploadedFile(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("size")
    val size: Int,
    
    @SerializedName("path")
    val path: String,
    
    @SerializedName("url")
    val url: String
)

/**
 * 上传图片响应
 */
data class UploadImageResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: List<UploadedFile>?, // 上传的文件列表
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 提交穴位数据请求
 */
data class SubmitAcupointRequest(
    @SerializedName("acupointId")
    val acupointId: String, // 部位列表的 id（字符串）
    
    @SerializedName("picUrl")
    val picUrl: String // 上传图片返回的URL
)

/**
 * 提交穴位数据返回的结果
 */
data class SubmitAcupointResult(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("pic_url")
    val picUrl: String?,
    
    @SerializedName("body_info")
    val bodyInfo: Any?,
    
    @SerializedName("notify_code")
    val notifyCode: String?,
    
    @SerializedName("status")
    val status: String, // 状态：000=成功，201=等待生成，其他=错误
    
    @SerializedName("appoint_no")
    val appointNo: String, // 单据号，用于查询状态
    
    @SerializedName("err_msg")
    val errMsg: String?,
    
    @SerializedName("create_time")
    val createTime: String?,
    
    @SerializedName("modify_time")
    val modifyTime: String?
)

/**
 * 提交穴位数据响应
 */
data class SubmitAcupointResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: SubmitAcupointResult?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 状态查询响应结果
 */
data class AcupointStatusResult(
    @SerializedName("status")
    val status: String, // 状态：000=成功，201=等待生成，其他=错误
    
    @SerializedName("msg")
    val msg: String?
)

/**
 * 状态查询响应
 */
data class AcupointStatusResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: AcupointStatusResult?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 穴位信息
 */
data class AcupointInfo(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("acupoint_id")
    val acupointId: String,
    
    @SerializedName("sub_acupoint_id")
    val subAcupointId: Int,
    
    @SerializedName("parent_acupoint_id")
    val parentAcupointId: Int,
    
    @SerializedName("parent_acupoint_name")
    val parentAcupointName: String,
    
    @SerializedName("acupoint_name")
    val acupointName: String,
    
    @SerializedName("acupoint_pinyin")
    val acupointPinyin: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("x_axis")
    val xAxis: String, // 字符串格式的坐标
    
    @SerializedName("y_axis")
    val yAxis: String, // 字符串格式的坐标
    
    @SerializedName("body_part_id")
    val bodyPartId: Int,
    
    @SerializedName("body_part_name")
    val bodyPartName: String,
    
    @SerializedName("inter_code")
    val interCode: String?
)

/**
 * 身体部位信息
 */
data class BodyInfo(
    @SerializedName("body_id")
    val bodyId: Int,
    
    @SerializedName("body_name")
    val bodyName: String
)

/**
 * 穴位结果信息
 */
data class AcupointResultInfo(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("pic_url")
    val picUrl: String,
    
    @SerializedName("body_info")
    val bodyInfo: BodyInfo?,
    
    @SerializedName("notify_code")
    val notifyCode: String?,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("appoint_no")
    val appointNo: String,
    
    @SerializedName("err_msg")
    val errMsg: String?,
    
    @SerializedName("create_time")
    val createTime: String?,
    
    @SerializedName("modify_time")
    val modifyTime: String?,
    
    @SerializedName("acupointList")
    val acupointList: List<AcupointInfo>?
)

/**
 * 穴位结果响应
 */
data class AcupointResultResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: AcupointResultInfo?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)


/**
 * 穴位识别列表结果
 */
data class AcupointListResult(
    @SerializedName("items")
    val items: List<AcupointResultInfo>?,

    @SerializedName("total")
    val total: Int
)

/**
 * 穴位识别列表响应
 */
data class AcupointListResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("result")
    val result: AcupointListResult?,

    @SerializedName("message")
    val message: String,

    @SerializedName("success")
    val success: Boolean
)

/**
 * 提交舌诊数据请求
 */
data class SubmitTongueDiagnosisRequest(
    @SerializedName("tongueFrontImg")
    val tongueFrontImg: String, // 舌面图片URL
    
    @SerializedName("tongueBottomImg")
    val tongueBottomImg: String // 舌底图片URL
)

/**
 * 提交舌诊数据返回的结果
 */
data class SubmitTongueDiagnosisResult(
    @SerializedName("id")
    val id: String?,
    
    @SerializedName("tongue_front_img")
    val tongueFrontImg: String?,
    
    @SerializedName("tongue_bottom_img")
    val tongueBottomImg: String?,
    
    @SerializedName("notify_code")
    val notifyCode: String?,
    
    @SerializedName("status")
    val status: String?, // 状态：000=成功，201=等待生成，其他=错误
    
    @SerializedName("appoint_no")
    val appointNo: String?, // 单据号
    
    @SerializedName("err_msg")
    val errMsg: String?,
    
    @SerializedName("medicine_total")
    val medicineTotal: Int?,
    
    @SerializedName("result")
    val result: String?,
    
    @SerializedName("explanation")
    val explanation: String?,
    
    @SerializedName("create_time")
    val createTime: String?,
    
    @SerializedName("modify_time")
    val modifyTime: String?
)

/**
 * 提交舌诊数据响应
 */
data class SubmitTongueDiagnosisResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: SubmitTongueDiagnosisResult?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 舌诊状态查询响应结果
 */
data class TongueStatusResult(
    @SerializedName("status")
    val status: String?, // 状态：000=成功，201=等待生成，其他=错误
    
    @SerializedName("msg")
    val msg: String?
)

/**
 * 舌诊状态查询响应
 */
data class TongueStatusResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: TongueStatusResult?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 面诊答案项
 */
data class FaceAnswer(
    @SerializedName("answerTitle")
    val answerTitle: String?,
    
    @SerializedName("answerCode")
    val answerCode: Int?
)

/**
 * 面诊问题项
 */
data class FaceSubject(
    @SerializedName("subjectId")
    val subjectId: Int?,
    
    @SerializedName("subjectTitle")
    val subjectTitle: String?,
    
    @SerializedName("subjectType")
    val subjectType: Int?, // 0=填空题，1=单选题
    
    @SerializedName("answer")
    val answer: List<FaceAnswer>?
)

/**
 * 提交面诊数据请求
 */
data class SubmitFaceDiagnosisRequest(
    @SerializedName("faceImg")
    val faceImg: String, // 正面图片URL
    
    @SerializedName("faceLeftImg")
    val faceLeftImg: String?, // 左侧图片URL（可选）
    
    @SerializedName("faceRightImg")
    val faceRightImg: String? // 右侧图片URL（可选）
)

/**
 * 提交面诊数据返回的结果
 */
data class SubmitFaceDiagnosisResult(
    @SerializedName("id")
    val id: String?,
    
    @SerializedName("faceId")
    val faceId: String?, // 面诊业务单号，相当于舌诊的appointNo
    
    @SerializedName("subject")
    val subject: List<FaceSubject>? // 问题列表
)

/**
 * 提交面诊数据响应
 */
data class SubmitFaceDiagnosisResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: SubmitFaceDiagnosisResult?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)

/**
 * 提交面诊答案的请求项
 */
data class FaceAnswerRequestItem(
    @SerializedName("subjectId")
    val subjectId: String, // 问题ID（字符串格式）
    
    @SerializedName("answerCode")
    val answerCode: String // 答案代码（字符串格式，填空题为文本内容，单选题为答案代码）
)

/**
 * 提交面诊答案的请求
 */
data class FaceAnswerRequest(
    @SerializedName("faceId")
    val faceId: String,
    
    @SerializedName("answer")
    val answer: List<FaceAnswerRequestItem>
)

/**
 * 提交面诊答案返回的结果
 */
data class FaceAnswerResponseResult(
    @SerializedName("id")
    val id: String?,
    
    @SerializedName("faceId")
    val faceId: String?,
    
    @SerializedName("isFinalResult")
    val isFinalResult: String?, // "1" 表示整个流程结束，否则继续渲染问题
    
    @SerializedName("subject")
    val subject: List<FaceSubject>? // 问题列表
)

/**
 * 提交面诊答案响应
 */
data class FaceAnswerResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("result")
    val result: FaceAnswerResponseResult?,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("success")
    val success: Boolean
)