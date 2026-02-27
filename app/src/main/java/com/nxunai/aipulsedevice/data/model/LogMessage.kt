package com.nxunai.aipulsedevice.data.model

/**
 * 日志消息
 */
data class LogMessage(
    val timestamp: String,
    val message: String,
    val type: LogType
)

/**
 * 日志类型
 */
enum class LogType {
    INFO, SUCCESS, WARNING, ERROR
}

