package com.nxunai.aipulsedevice.ui.screen.report.common

import androidx.compose.ui.unit.sp

/**
 * 报告项类型枚举
 */
enum class ReportItemType {
    TongueDiagnosis,      // 舌诊记录
    FaceDiagnosis,        // 面诊记录
    AcupointRecognition, // 穴位识别记录
    PulseDiagnosis,       // 脉诊记录
    ThreeInOne           // 三合一报告
}

/**
 * 字体大小常量（统一控制）
 */
object ReportScreenFontSizes {
    val fontSize22 = 22.sp  // 用于标题、按钮文字等
    val fontSize16 = 20.sp  // 用于按钮文字、重要内容等
    val fontSize14 = 18.sp  // 用于正文、时间等
}

/**
 * 报告页文案（中英文硬编码分离，由调用方传入）
 */
data class ReportScreenStrings(
    val report: String,
    val tongueDiagnosisRecord: String,
    val faceDiagnosisRecord: String,
    val acupointRecognitionRecord: String,
    val pulseDiagnosisRecord: String,
    val threeInOneReport: String,
    val settingsContentBackground: String,
    val previousPage: String,
    val nextPage: String,
    val viewReport: String,
    val selectDate: String,
    val query: String,
    val reset: String,
    val reportPrefix: String
)
