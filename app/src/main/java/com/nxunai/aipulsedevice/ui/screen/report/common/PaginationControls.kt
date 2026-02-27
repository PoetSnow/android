package com.nxunai.aipulsedevice.ui.screen.report.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenStrings
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/**
 * 分页控制组件
 * 包含上一页、下一页按钮和页面数字显示
 */
@Composable
fun PaginationControls(
    strings: ReportScreenStrings,
    currentPage: Int,
    totalPages: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    val customFontFamily = AppFontFamily
    // 内容区域位置：left: 210px, top: 85px
    // 分页控件位置（绝对位置）转换为相对位置
    // 上一页：left: 530px, top: 540px -> 相对位置：left = 530 - 210 = 320px, top = 540 - 85 = 455px
    // 下一页：left: 660px, top: 540px -> 相对位置：left = 660 - 210 = 450px, top = 540 - 85 = 455px
    // 页面数字：left: 603px, top: 540px -> 相对位置：left = 603 - 210 = 393px, top = 540 - 85 = 455px

    // 上一页按钮：width: 30px, height: 30px
    Box(
        modifier = Modifier
            .offset(x = 320.dp, y = 445.dp) // 530 - 210 = 320, 540 - 85 = 455
            .width(30.dp)
            .height(30.dp)
            .pointerInput(Unit) {
                detectTapGestures {
                    if (currentPage > 1) {
                        onPreviousPage()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.report_previous_bu),
            contentDescription = strings.previousPage,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    // 下一页按钮：width: 30px, height: 30px
    Box(
        modifier = Modifier
            .offset(x = 450.dp, y = 445.dp) // 660 - 210 = 450, 540 - 85 = 455
            .width(30.dp)
            .height(30.dp)
            .pointerInput(Unit) {
                detectTapGestures {
                    if (currentPage < totalPages) {
                        onNextPage()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.report_next_bu),
            contentDescription = strings.nextPage,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    // 页面数字：width: 13px, height: 30px
    Box(
        modifier = Modifier
            .offset(x = 393.dp, y = 445.dp) // 603 - 210 = 393, 540 - 85 = 455
            .width(13.dp)
            .height(30.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "$currentPage",
            style = TextStyle(
                fontFamily = customFontFamily,
                color = Color(0xFF4D2D1B),
                fontWeight = FontWeight(400),
                fontSize = ReportScreenFontSizes.fontSize22,
                fontStyle = FontStyle.Normal,
                textDecoration = TextDecoration.None,
                textAlign = TextAlign.Left
            )
        )
    }
}
