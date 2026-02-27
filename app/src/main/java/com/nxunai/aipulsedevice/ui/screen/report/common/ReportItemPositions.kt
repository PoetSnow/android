package com.nxunai.aipulsedevice.ui.screen.report.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

/**
 * 报告项位置配置数据类
 */
data class ReportItemPosition(
    val maskOffsetX: androidx.compose.ui.unit.Dp,
    val maskOffsetY: androidx.compose.ui.unit.Dp,
    val bitmapOffsetX: androidx.compose.ui.unit.Dp,
    val bitmapOffsetY: androidx.compose.ui.unit.Dp,
    // result文字位置（相对于内容区域）
    val resultTextOffsetX: androidx.compose.ui.unit.Dp,
    val resultTextOffsetY: androidx.compose.ui.unit.Dp,
    // create_time文字位置（相对于内容区域）
    val timeTextOffsetX: androidx.compose.ui.unit.Dp,
    val timeTextOffsetY: androidx.compose.ui.unit.Dp,
    // 按钮图片位置（相对于内容区域）
    val buttonImageOffsetX: androidx.compose.ui.unit.Dp,
    val buttonImageOffsetY: androidx.compose.ui.unit.Dp,
    // 按钮文字位置（相对于内容区域）
    val buttonTextOffsetX: androidx.compose.ui.unit.Dp,
    val buttonTextOffsetY: androidx.compose.ui.unit.Dp
)

/**
 * 三合一报告项位置配置
 */
data class ThreeInOneItemPosition(
    val bgOffsetX: androidx.compose.ui.unit.Dp,
    val bgOffsetY: androidx.compose.ui.unit.Dp,
    val resultTextOffsetX: androidx.compose.ui.unit.Dp,
    val resultTextOffsetY: androidx.compose.ui.unit.Dp,
    val timeTextOffsetX: androidx.compose.ui.unit.Dp,
    val timeTextOffsetY: androidx.compose.ui.unit.Dp,
    val buttonImageOffsetX: androidx.compose.ui.unit.Dp,
    val buttonImageOffsetY: androidx.compose.ui.unit.Dp,
    val buttonTextOffsetX: androidx.compose.ui.unit.Dp,
    val buttonTextOffsetY: androidx.compose.ui.unit.Dp
)

/**
 * 动态计算报告项位置配置（3列布局，每页最多9个）
 * 根据索引动态计算位置，避免写死坐标
 * 
 * @param count 需要计算的位置数量（最多9个，每页9个）
 * @return 位置配置列表
 */
@Composable
fun getReportItemPositions(count: Int = 9): List<ReportItemPosition> {
    return remember(count) {
        // 内容区域基准位置（相对于屏幕）
        val contentAreaLeft = 210.dp
        val contentAreaTop = 85.dp
        
        // 布局参数：3列，每行3个
        val columnsPerRow = 3
        
        // 第一行第一列的绝对位置（根据用户要求）
        val firstItemLeft = 250.dp
        val firstItemTop = 90.dp
        
        // 列间距：第一列到第二列的间距
        val columnSpacing = 250.dp  // 500 - 250 = 250
        
        // 行间距：第一行到第二行的间距
        val rowSpacing = 150.dp     // 240 - 90 = 150
        
        // 每个item内部元素的相对位置（相对于item左上角）
        val bitmapOffsetFromMaskX = (-12).dp  // 238 - 250 = -12
        val bitmapOffsetFromMaskY = 0.dp
        val resultTextOffsetFromMaskX = 10.dp  // 260 - 250 = 10
        val resultTextOffsetFromMaskY = 10.dp  // 100 - 90 = 10
        val timeTextOffsetFromMaskX = 10.dp   // 260 - 250 = 10
        val timeTextOffsetFromMaskY = 40.dp    // 130 - 90 = 40
        val buttonImageOffsetFromMaskX = 40.dp  // 290 - 250 = 40
        val buttonImageOffsetFromMaskY = 90.dp  // 180 - 90 = 90
        val buttonTextOffsetFromMaskX = 78.dp   // 328 - 250 = 78
        val buttonTextOffsetFromMaskY = 94.dp   // 184 - 90 = 94
        
        // 计算每个位置
        (0 until minOf(count, 9)).map { index ->
            // 计算行列位置（从0开始）
            val row = index / columnsPerRow
            val col = index % columnsPerRow
            
            // 计算item的绝对位置
            val itemLeft = firstItemLeft + columnSpacing * col
            val itemTop = firstItemTop + rowSpacing * row
            
            // 转换为相对于内容区域的位置
            val maskOffsetX = itemLeft - contentAreaLeft
            val maskOffsetY = itemTop - contentAreaTop
            
            // 计算内部元素的相对位置（相对于内容区域）
            ReportItemPosition(
                maskOffsetX = maskOffsetX,
                maskOffsetY = maskOffsetY,
                bitmapOffsetX = maskOffsetX + bitmapOffsetFromMaskX,
                bitmapOffsetY = maskOffsetY + bitmapOffsetFromMaskY,
                resultTextOffsetX = maskOffsetX + resultTextOffsetFromMaskX,
                resultTextOffsetY = maskOffsetY + resultTextOffsetFromMaskY,
                timeTextOffsetX = maskOffsetX + timeTextOffsetFromMaskX,
                timeTextOffsetY = maskOffsetY + timeTextOffsetFromMaskY,
                buttonImageOffsetX = maskOffsetX + buttonImageOffsetFromMaskX,
                buttonImageOffsetY = maskOffsetY + buttonImageOffsetFromMaskY,
                buttonTextOffsetX = maskOffsetX + buttonTextOffsetFromMaskX,
                buttonTextOffsetY = maskOffsetY + buttonTextOffsetFromMaskY
            )
        }
    }
}
