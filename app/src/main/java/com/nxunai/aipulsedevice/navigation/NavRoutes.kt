package com.nxunai.aipulsedevice.navigation

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * 导航路由定义
 */
sealed class NavRoutes(val route: String) {
    object Home : NavRoutes("home")
    object TongueDiagnosis : NavRoutes("tongue_diagnosis")
    object FaceDiagnosis : NavRoutes("face_diagnosis")
    object PulseDiagnosis : NavRoutes("pulse_diagnosis")
    object PulseDiagnosisResult : NavRoutes("pulse_diagnosis_result/{appointNo}") {
        fun createRoute(appointNo: String): String {
            val encoded = URLEncoder.encode(appointNo, StandardCharsets.UTF_8.toString())
            return "pulse_diagnosis_result/$encoded"
        }
    }
    object AcupointRecognition : NavRoutes("acupoint_recognition")
    object Settings : NavRoutes("settings")
    object UserGuide : NavRoutes("user_guide")
    object PhotoView : NavRoutes("photo_view/{photoPath}/{diagnosisMode}/{acupointId}") {
        fun createRoute(photoPath: String, diagnosisMode: String, acupointId: String? = null): String {
            val encoded = URLEncoder.encode(photoPath, StandardCharsets.UTF_8.toString())
            val encodedMode = URLEncoder.encode(diagnosisMode, StandardCharsets.UTF_8.toString())
            val acupointIdParam = acupointId ?: ""
            val encodedAcupointId = URLEncoder.encode(acupointIdParam, StandardCharsets.UTF_8.toString())
            return "photo_view/$encoded/$encodedMode/$encodedAcupointId"
        }
    }
    object TonguePhotoView : NavRoutes("tongue_photo_view/{photoPaths}") {
        fun createRoute(photoPaths: List<String>): String {
            // 使用逗号分隔多张照片路径，然后URL编码
            val pathsString = photoPaths.joinToString(",")
            val encoded = URLEncoder.encode(pathsString, StandardCharsets.UTF_8.toString())
            return "tongue_photo_view/$encoded"
        }
    }
    object AcupointResult : NavRoutes("acupoint_result/{appointNo}") {
        fun createRoute(appointNo: String): String {
            val encoded = URLEncoder.encode(appointNo, StandardCharsets.UTF_8.toString())
            return "acupoint_result/$encoded"
        }
    }
    object Report : NavRoutes("report")
    object TongueDiagnosisResult : NavRoutes("tongue_diagnosis_result/{appointNo}") {
        fun createRoute(appointNo: String): String {
            val encoded = URLEncoder.encode(appointNo, StandardCharsets.UTF_8.toString())
            return "tongue_diagnosis_result/$encoded"
        }
    }
    object FaceDiagnosisResult : NavRoutes("face_diagnosis_result/{faceId}") {
        fun createRoute(faceId: String): String {
            val encoded = URLEncoder.encode(faceId, StandardCharsets.UTF_8.toString())
            return "face_diagnosis_result/$encoded"
        }
    }
    object ReportDetails : NavRoutes("report_details/{repId}") {
        fun createRoute(repId: String): String {
            val encoded = URLEncoder.encode(repId, StandardCharsets.UTF_8.toString())
            return "report_details/$encoded"
        }
    }
    object ShootExample : NavRoutes("shoot_example/{exampleType}") {
        fun createRoute(exampleType: Int): String {
            return "shoot_example/$exampleType"
        }
    }

    object FaceQuestion : NavRoutes("face_question/{faceId}/{subjectsJson}") {
        fun createRoute(faceId: String, subjectsJson: String): String {
            val encodedFaceId = URLEncoder.encode(faceId, StandardCharsets.UTF_8.toString())
            val encodedSubjects = URLEncoder.encode(subjectsJson, StandardCharsets.UTF_8.toString())
            return "face_question/$encodedFaceId/$encodedSubjects"

        }
    }
}

