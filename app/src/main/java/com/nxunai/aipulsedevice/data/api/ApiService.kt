package com.nxunai.aipulsedevice.data.api

import android.R
import com.nxunai.aipulsedevice.data.model.DeviceStatus
import com.nxunai.aipulsedevice.data.model.DeviceConfig
import com.nxunai.aipulsedevice.data.model.DeviceConfigResponse
import com.nxunai.aipulsedevice.data.model.AcupointBodyListResponse
import com.nxunai.aipulsedevice.data.model.UploadImageResponse
import com.nxunai.aipulsedevice.data.model.SubmitAcupointRequest
import com.nxunai.aipulsedevice.data.model.SubmitAcupointResponse
import com.nxunai.aipulsedevice.data.model.SubmitTongueDiagnosisRequest
import com.nxunai.aipulsedevice.data.model.SubmitTongueDiagnosisResponse
import com.nxunai.aipulsedevice.data.model.SubmitFaceDiagnosisRequest
import com.nxunai.aipulsedevice.data.model.SubmitFaceDiagnosisResponse
import com.nxunai.aipulsedevice.data.model.FaceAnswerRequest
import com.nxunai.aipulsedevice.data.model.FaceAnswerResponse
import com.nxunai.aipulsedevice.data.model.AcupointStatusResponse
import com.nxunai.aipulsedevice.data.model.TongueStatusResponse
import com.nxunai.aipulsedevice.data.model.AcupointResultResponse
import com.nxunai.aipulsedevice.data.model.TongueListResponse
import com.nxunai.aipulsedevice.data.model.TongueDetailResponse
import com.nxunai.aipulsedevice.data.model.AcupointListResponse
import com.nxunai.aipulsedevice.data.model.PulseListResponse
import com.nxunai.aipulsedevice.data.model.FaceListResponse
import com.nxunai.aipulsedevice.data.model.FaceDetailResponse
import com.nxunai.aipulsedevice.data.model.ReportListResponse
import com.nxunai.aipulsedevice.data.model.ReportDetailResponse
import com.nxunai.aipulsedevice.data.model.UserGuideResponse
import com.nxunai.aipulsedevice.data.model.SampleImageResponse
import com.nxunai.aipulsedevice.data.model.VersionCheckResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API接口定义
 */
interface ApiService {
    /**
     * 获取设备状态
     * 注意：请根据实际接口地址修改
     */
    @GET("device/status")
    suspend fun getDeviceStatus(): Response<DeviceStatus>

    /**
     * 根据设备信息获取设备配置
     * @param android_device_sn 安卓设备序列号
     * @param pulse_device_sn 脉诊设备序列号
     */
    @GET("api/v1/device/product")
    suspend fun getDeviceConfig(
        @Query("android_device_sn") android_device_sn: String,
        @Query("pulse_device_sn") pulse_device_sn: String
    ): Response<DeviceConfigResponse>

    /**
     * 上传图片
     * @param file 图片文件
     */
    @Multipart
    @POST("api/order/uploadfile")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part
    ): Response<Any>

    /**
     * 上传图片（新接口）
     * @param files 图片文件列表（支持多张和单张），参数名为 "files"
     */
    @Multipart
    @POST("api/v1/device/upload")
    suspend fun uploadImageV1(
        @Part vararg files: MultipartBody.Part
    ): Response<UploadImageResponse>

    /**
     * 获取穴位部位列表
     */
    @GET("api/v1/device/member-acupoint/list")
    suspend fun getAcupointBodyList(): Response<AcupointBodyListResponse>

    /**
     * 提交穴位数据
     * @param request 提交数据（acupointId 和 picUrl）
     */
    @POST("api/v1/device/member-acupoint")
    suspend fun submitAcupoint(
        @Body request: SubmitAcupointRequest
    ): Response<SubmitAcupointResponse>

    /**
     * 查询穴位单据状态
     * @param appointNo 单据号
     */
    @GET("api/v1/device/member-acupoint/info/status")
    suspend fun getAcupointStatus(
        @Query("appointNo") appointNo: String
    ): Response<AcupointStatusResponse>

    /**
     * 获取穴位结果信息
     * @param appointNo 单据号
     */
    @GET("api/v1/device/member-acupoint/info")
    suspend fun getAcupointResult(
        @Query("appointNo") appointNo: String
    ): Response<AcupointResultResponse>

    /**
     * 获取设备激活信息（包含激活状态和二维码链接）
     * 注意：请根据实际接口地址修改
     */
    @GET("device/activation")
    suspend fun getDeviceActivation(): Response<DeviceStatus>

    /**
     * 获取穴位识别记录
     * @param curPage curPage
     * @param pageSize pageSize
     */
    @GET("api/v1/device/member-acupoint")
    suspend fun getAcupointRecord(
        @Query("curPage") curPage: String,
        @Query("pageSize") pageSize: String
    ): Response<AcupointListResponse>

    /**
     * 获取舌诊记录
     * @param curPage curPage
     * @param pageSize pageSize
     */
    @GET("api/v1/device/member-tongue")
    suspend fun getTongueDiagnosisRecord(
        @Query("curPage") curPage: String,
        @Query("pageSize") pageSize: String
    ): Response<TongueListResponse>

    /**
     * 获取舌诊详情
     * @param appointNo 单据号
     */
    @GET("api/v1/device/member-tongue/info")
    suspend fun getTongueDiagnosisResult(
        @Query("appointNo") appointNo: String
    ): Response<TongueDetailResponse>

    /**
     * 获取脉诊记录
     * @param curPage curPage
     * @param pageSize pageSize
     */
    @GET("api/v1/device/member-pulse-diagnosis")
    suspend fun getPulseRecord(
        @Query("curPage") curPage: String,
        @Query("pageSize") pageSize: String
    ): Response<PulseListResponse>

    /**
     * 获取面诊记录
     * @param curPage curPage
     * @param pageSize pageSize
     */
    @GET("api/v1/device/member-face-diagnosis")
    suspend fun getFaceRecord(
        @Query("curPage") curPage: String,
        @Query("pageSize") pageSize: String
    ): Response<FaceListResponse>

    /**
     * 获取面诊详情
     * @param faceId 面诊业务单号
     */
    @GET("api/v1/device/member-face-diagnosis/info")
    suspend fun getFaceDiagnosisResult(
        @Query("faceId") faceId: String
    ): Response<FaceDetailResponse>

    /**
     * 获取三合一报告记录
     * @param curPage curPage
     * @param pageSize pageSize
     * @param date 日期参数（可选，格式：yyyy-MM-dd）
     */
    @GET("api/v1/device/member-pulse-diagnosis/report/list")
    suspend fun getReportRecord(
        @Query("curPage") curPage: String,
        @Query("pageSize") pageSize: String,
        @Query("date") date: String?
    ): Response<ReportListResponse>

    /**
     * 获取报告详情
     * @param repId 报告ID
     */
    @GET("api/v1/device/member-pulse-diagnosis/report")
    suspend fun getReportDetail(
        @Query("repId") repId: String
    ): Response<ReportDetailResponse>

    /**
     * 提交舌诊数据
     * @param request 提交数据（tongueFrontImg 和 tongueBottomImg）
     */
    @POST("api/v1/device/member-tongue")
    suspend fun submitTongueDiagnosis(
        @Body request: SubmitTongueDiagnosisRequest
    ): Response<SubmitTongueDiagnosisResponse>

    /**
     * 查询舌诊单据状态
     * @param appointNo 单据号
     */
    @GET("api/v1/device/member-tongue/info/status")
    suspend fun getTongueStatus(
        @Query("appointNo") appointNo: String
    ): Response<TongueStatusResponse>
    
    /**
     * 提交面诊数据
     * @param request 提交数据（faceImg, faceLeftImg, faceRightImg）
     */
    @POST("api/v1/device/member-face-diagnosis")
    suspend fun submitFaceDiagnosis(
        @Body request: SubmitFaceDiagnosisRequest
    ): Response<SubmitFaceDiagnosisResponse>
    
    /**
     * 提交面诊答案
     * @param request 提交数据（faceId 和 answer 列表）
     */
    @POST("api/v1/device/member-face-diagnosis/answer")
    suspend fun submitFaceAnswer(
        @Body request: FaceAnswerRequest
    ): Response<FaceAnswerResponse>
    
    /**
     * 检查最新版本
     */
    @GET("api/v1/public/check_update")
    suspend fun checkVersion(): Response<VersionCheckResponse>

    /**
     * 获取使用说明
     * */
    @GET("api/v1/device/config/userGuide")
    suspend fun getUserGuide(): Response<UserGuideResponse>


    /**
     * 获取拍摄示例
     * @param type 类型
     * @param languageType 语言
     * */
    @GET("api/v1/public/example-image")
    suspend fun getSampleImage(
        @Query("type") type: Int,
        @Query("language_type") languageType: String
    ): Response<SampleImageResponse>

}

