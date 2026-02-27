package com.nxunai.aipulsedevice.data.model

/**
 * 传感器数据
 */
data class SensorData(
    val timestamp: Long,
    val sensors: List<Int>, // 12个传感器数据，范围0-4095
    val pressureKpa: Double, // 气压，单位kPa
    val battery: Int, // 电池电量，0-100
    val rawLine: String // 原始数据行
)

/**
 * 原始数据行（14列整数）
 */
data class RawDataRow(
    val timestamp: Long,
    val columns: List<Int> // 14列整数数据
)

