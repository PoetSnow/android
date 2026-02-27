package com.nxunai.aipulsedevice.ui.screen.report.common

import androidx.compose.ui.unit.dp

/**
 * 报告项样式配置（中英文分离，可独立调整样式）
 */
data class ReportItemStyleConfig(
    val titleHeight: androidx.compose.ui.unit.Dp,      // 标题高度
    val titleMaxLines: Int,                            // 标题最大行数
    val titleWidth: androidx.compose.ui.unit.Dp,       // 标题宽度
    val timeHeight: androidx.compose.ui.unit.Dp,       // 日期高度
    val timeMaxLines: Int,                              // 日期最大行数
    val timeWidth: androidx.compose.ui.unit.Dp,        // 日期宽度
    val buttonTextWidth: androidx.compose.ui.unit.Dp,   // 按钮文字宽度
    val buttonTextOffsetX: androidx.compose.ui.unit.Dp  // 按钮文字X偏移（相对于buttonTextOffsetX）
)
