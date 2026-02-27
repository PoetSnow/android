package com.nxunai.aipulsedevice.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.ExperimentalUnitApi
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import com.nxunai.aipulsedevice.R

/**
 * 首页英文UI
 */
@OptIn(ExperimentalUnitApi::class)
@Composable
fun HomeScreenEnglish(
    customFontFamily: FontFamily,
    checkSystemBeforeAction: (() -> Unit) -> Unit,
    checkCameraBeforeAction: (() -> Unit) -> Unit,
    onTongueDiagnosisClick: () -> Unit,
    onFaceDiagnosisClick: () -> Unit,
    onAcupointRecognitionClick: () -> Unit,
    onPulseDiagnosisClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onReportClick: () -> Unit,
    onUserGuideClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图：1024x600，绝对定位在 (0, 0)
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "Home Background",
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 脉诊图片：位置 top: 80px, left: 200px，使用原图尺寸
        val pulsePainter = painterResource(id = R.drawable.pulse)
        Image(
            painter = pulsePainter,
            contentDescription = "Pulse",
            modifier = Modifier
                .offset(x = 200.dp, y = 80.dp)
                .width(pulsePainter.intrinsicSize.width.dp)
                .height(pulsePainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        checkSystemBeforeAction(onPulseDiagnosisClick)
                    }
                },
            contentScale = ContentScale.None
        )

        // 脉诊文字：top: 240px, left: 298px, font-size: 22px（英文硬编码）
        Text(
            text = "Pulse Diagnosis",
            modifier = Modifier
                .offset(x = 245.dp, y = 240.dp),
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

        // 面诊图片：位置 top: 280px, left: 200px，使用原图尺寸
        val facePainter = painterResource(id = R.drawable.face)
        Image(
            painter = facePainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 200.dp, y = 280.dp)
                .width(facePainter.intrinsicSize.width.dp)
                .height(facePainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        checkCameraBeforeAction(onFaceDiagnosisClick)
                    }
                },
            contentScale = ContentScale.None
        )

        // 面诊文字：top: 440px, left: 298px, font-size: 22px（英文硬编码）
        Text(
            text = "Facial Diagnosis",
            modifier = Modifier
                .offset(x = 243.dp, y = 440.dp),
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

        // 舌诊图片：位置 top: 80px, left: 584px，使用原图尺寸
        val tonguePainter = painterResource(id = R.drawable.tongue)
        Image(
            painter = tonguePainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 584.dp, y = 80.dp)
                .width(tonguePainter.intrinsicSize.width.dp)
                .height(tonguePainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        checkCameraBeforeAction(onTongueDiagnosisClick)
                    }
                },
            contentScale = ContentScale.None
        )

        // 舌诊文字：top: 240px, left: 682px, font-size: 22px（英文硬编码）
        Text(
            text = "Tongue Diagnosis",
            modifier = Modifier
                .offset(x = 621.dp, y = 240.dp),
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

        // 穴位识别图片：位置 top: 280px, left: 584px，使用原图尺寸
        val acupointPainter = painterResource(id = R.drawable.acupoint)
        Image(
            painter = acupointPainter,
            contentDescription = "Acupoint",
            modifier = Modifier
                .offset(x = 584.dp, y = 280.dp)
                .width(acupointPainter.intrinsicSize.width.dp)
                .height(acupointPainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        checkCameraBeforeAction(onAcupointRecognitionClick)
                    }
                },
            contentScale = ContentScale.None
        )

        // 穴位文字：top: 440px, left: 682px, font-size: 22px（英文硬编码）
        Text(
            text = "Acupoint",
            modifier = Modifier
                .offset(x = 662.dp, y = 440.dp),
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

        // 报告图片：使用 home_report.png，使用原图尺寸
        val reportPainter = painterResource(id = R.drawable.home_report)
        Image(
            painter = reportPainter,
            contentDescription = "Report",
            modifier = Modifier
                .offset(x = 362.dp, y = 495.dp)
                .width(reportPainter.intrinsicSize.width.dp)
                .height(reportPainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        checkSystemBeforeAction(onReportClick)
                    }
                },
            contentScale = ContentScale.None
        )

        // 检测报告文字：top: 515px, left: 468px, font-size: 22px（英文硬编码）
        Text(
            text = "Report",
            modifier = Modifier
                .offset(x = 469.dp, y = 510.dp),
            style = TextStyle(
                fontFamily = customFontFamily,
                color = Color(0xFF4D2D1B),
                fontWeight = FontWeight(400),
                fontSize = 30.sp,
                fontStyle = FontStyle.Normal,
                textDecoration = TextDecoration.None,
                textAlign = TextAlign.Left
            )
        )

        // 左上背景：setting_homebg.png - top: 480px; left: 774px
        val settingHomeBgPainter1 = painterResource(id = R.drawable.setting_homebg)
        Image(
            painter = settingHomeBgPainter1,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 774.dp, y = 480.dp)
                .width(settingHomeBgPainter1.intrinsicSize.width.dp)
                .height(settingHomeBgPainter1.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )

        // 左下图标：help.png - top: 515px; left: 810px
        val helpPainter = painterResource(id = R.drawable.help)
        Image(
            painter = helpPainter,
            contentDescription = "Guide",
            modifier = Modifier
                .offset(x = 810.dp, y = 515.dp)
                .width(helpPainter.intrinsicSize.width.dp)
                .height(helpPainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        // 帮助按钮也需要验证，错误情况下显示提示，不进入页面
                        checkSystemBeforeAction {
                            onUserGuideClick()
                        }
                    }
                },
            contentScale = ContentScale.None
        )

        // 右上背景：setting_homebg.png - top: 480px; left: 904px
        val settingHomeBgPainter2 = painterResource(id = R.drawable.setting_homebg)
        Image(
            painter = settingHomeBgPainter2,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 904.dp, y = 480.dp)
                .width(settingHomeBgPainter2.intrinsicSize.width.dp)
                .height(settingHomeBgPainter2.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )

        // 右下图标：setting.png - top: 515px; left: 938px
        val settingPainter = painterResource(id = R.drawable.setting)
        // 设置按钮：不需要任何系统检查，直接进入设置界面
        Image(
            painter = settingPainter,
            contentDescription = "Settings",
            modifier = Modifier
                .offset(x = 938.dp, y = 515.dp)
                .width(settingPainter.intrinsicSize.width.dp)
                .height(settingPainter.intrinsicSize.height.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        // 设置界面不需要任何限制，直接进入
                        onSettingsClick()
                    }
                },
            contentScale = ContentScale.None
        )
    }
}
