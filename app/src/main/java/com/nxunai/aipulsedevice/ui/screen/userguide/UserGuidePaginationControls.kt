package com.nxunai.aipulsedevice.ui.screen.userguide

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.utils.LocaleHelper

/**
 * 用户指南分页控件（共用）
 * 参考 ReportScreen 的 PaginationControls
 */
@Composable
fun UserGuidePaginationControls(
    currentPage: Int,
    totalPages: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    val customFontFamily = AppFontFamily
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 根据语言设置文本
    val previousPageText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Previous Page" else "上一页"
    val nextPageText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Next Page" else "下一页"
    
    // 相对于右侧内容区域的偏移：x = 530 - 220 = 310dp, y = 540 - 90 = 450dp

    // 上一页按钮：width: 30px, height: 30px
    Box(
        modifier = Modifier
            .offset(x = 310.dp, y = 425.dp)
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
            contentDescription = previousPageText,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    // 下一页按钮：width: 30px, height: 30px
    Box(
        modifier = Modifier
            .offset(x = 440.dp, y = 425.dp) // 660 - 220 = 440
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
            contentDescription = nextPageText,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    // 页面数字：width: 13px, height: 30px
    Box(
        modifier = Modifier
            .offset(x = 383.dp, y = 425.dp) // 603 - 220 = 383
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
                fontSize = 22.sp,
                fontStyle = FontStyle.Normal,
                textDecoration = TextDecoration.None,
                textAlign = TextAlign.Left
            )
        )
    }
}
