package com.nxunai.aipulsedevice.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.ui.viewmodel.ChartDataPoint
import com.nxunai.aipulsedevice.utils.LocaleHelper

/**
 * 脉诊数据图表组件
 * 显示三条曲线：寸（第1列）、关（第4列）、尺（第7列）
 * 无背景色，直接绘制在背景图上
 */
@Composable
fun PulseChart(
    data: List<ChartDataPoint>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // 使用 Box 叠加 Canvas 和 Text 标签（始终显示）
        Box(modifier = Modifier.fillMaxSize()) {
            ChartCanvas(data = data)
            // Y轴标签使用 Text 组件叠加显示
            YAxisLabels(data = data)
            
            // 如果数据为空，显示提示文字（叠加在图表上）
            if (data.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    val currentLanguage = LocaleHelper.getCurrentLanguage()
                    Text(
                        text = when (currentLanguage) {
                            LocaleHelper.Language.CHINESE -> "等待数据..."
                            LocaleHelper.Language.ENGLISH -> "Waiting for data..."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4D2D1B).copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

/**
 * 图表绘制Canvas
 */
@Composable
fun ChartCanvas(
    data: List<ChartDataPoint>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        // 图表边距
        val paddingLeft = 60.dp.toPx()  // 左侧Y轴标签区域
        val paddingRight = 16.dp.toPx()
        val paddingTop = 16.dp.toPx()
        val paddingBottom = 40.dp.toPx()  // 底部X轴标签区域
        
        val chartWidth = width - paddingLeft - paddingRight
        val chartHeight = height - paddingTop - paddingBottom
        val chartStartX = paddingLeft
        val chartStartY = paddingTop
        val chartEndX = width - paddingRight
        val chartEndY = height - paddingBottom
        
        // 固定Y轴范围：0-5000（不再根据数据动态计算）
        val yMin = 0f
        val yMax = 5000f
        val yTicks = listOf(0, 1000, 2000, 3000, 4000, 5000)
        
        val yRange = yMax - yMin
        
        // 绘制Y轴刻度线（横向线条）
        yTicks.forEach { tick ->
            val y = chartEndY - (tick - yMin) / yRange * chartHeight
            
            // 绘制刻度线（横向线条）
            drawLine(
                color = Color.Gray.copy(alpha = 0.3f),
                start = Offset(chartStartX, y),
                end = Offset(chartEndX, y),
                strokeWidth = 1.dp.toPx()
            )
        }
        
        // 移除Y轴垂直线条，只保留横向刻度线和数字标签
        
        // 绘制X轴
        drawLine(
            color = Color.Gray,
            start = Offset(chartStartX, chartEndY),
            end = Offset(chartEndX, chartEndY),
            strokeWidth = 2.dp.toPx()
        )
        
        if (data.isNotEmpty()) {
            // 固定X轴为100个点
            val FIXED_POINT_COUNT = 100
            val pointCount = data.size
            // X轴步长：固定按100个点计算，确保X轴刻度一致
            val xStep = chartWidth / (FIXED_POINT_COUNT - 1).coerceAtLeast(1)
            
            // 定义三条曲线的颜色
            val color1 = Color(0xFF2196F3)  // 第1列 - 蓝色
            val color4 = Color(0xFF4CAF50)  // 第4列 - 绿色
            val color7 = Color(0xFFFF9800)  // 第7列 - 橙色
            
            // 绘制第1列曲线
            val path1 = Path()
            data.forEachIndexed { index, point ->
                // X轴位置：固定按100个点分配，数据点从左开始绘制
                val x = chartStartX + index * xStep
                val y = chartEndY - ((point.column1 - yMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                
                if (index == 0) {
                    path1.moveTo(x, y)
                } else {
                    path1.lineTo(x, y)
                }
            }
            drawPath(
                path = path1,
                color = color1,
                style = Stroke(width = 2.dp.toPx())
            )
            
            // 绘制第4列曲线
            val path4 = Path()
            data.forEachIndexed { index, point ->
                val x = chartStartX + index * xStep
                val y = chartEndY - ((point.column4 - yMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                
                if (index == 0) {
                    path4.moveTo(x, y)
                } else {
                    path4.lineTo(x, y)
                }
            }
            drawPath(
                path = path4,
                color = color4,
                style = Stroke(width = 2.dp.toPx())
            )
            
            // 绘制第7列曲线
            val path7 = Path()
            data.forEachIndexed { index, point ->
                val x = chartStartX + index * xStep
                val y = chartEndY - ((point.column7 - yMin) / yRange * chartHeight).coerceIn(0f, chartHeight)
                
                if (index == 0) {
                    path7.moveTo(x, y)
                } else {
                    path7.lineTo(x, y)
                }
            }
            drawPath(
                path = path7,
                color = color7,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Y轴标签组件（使用 Text 组件叠加显示）
 */
@Composable
fun YAxisLabels(
    data: List<ChartDataPoint>,
    modifier: Modifier = Modifier
) {
    // 固定Y轴范围：0-5000（与 ChartCanvas 保持一致）
    val yMin = 0f
    val yMax = 5000f
    val yTicks = listOf(0, 1000, 2000, 3000, 4000, 5000)
    
    val yRange = yMax - yMin
    
    // 使用 BoxWithConstraints 获取尺寸
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val paddingLeft = 60.dp
        val paddingTop = 16.dp
        val paddingBottom = 40.dp
        val chartHeight = maxHeight - paddingTop - paddingBottom
        
        yTicks.forEach { tick ->
            // 计算标签位置（与 ChartCanvas 中的计算保持一致）
            val yRatio = (tick - yMin) / yRange
            val yPosition = 1f - yRatio // 反转Y轴（从下往上）
            
            // 计算数字的Y位置，使其与横向线条对齐
            val textY = paddingTop + chartHeight * yPosition
            
            Text(
                text = tick.toString(),
                style = MaterialTheme.typography.bodySmall.copy(
                    textAlign = TextAlign.Left
                ),
                color = Color.Gray,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = 8.dp, // 显示在图表左侧，距离左边缘8dp
                        y = textY - 8.dp // 与横向线条对齐（减去文字高度的一半，使文字中心与线条对齐）
                    )
            )
        }
    }
}



