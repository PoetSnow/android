package com.nxunai.aipulsedevice.ui.screen.report

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.screen.ReportScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemType
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenStrings
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemStyleConfig
import com.nxunai.aipulsedevice.ui.screen.report.content.*
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/** 报告页中文硬编码文案（UI 分离，可单独调整中文布局与样式） */
private val ReportScreenStringsChinese = ReportScreenStrings(
    report = "报告",
    tongueDiagnosisRecord = "舌诊记录",
    faceDiagnosisRecord = "面诊记录",
    acupointRecognitionRecord = "穴位识别记录",
    pulseDiagnosisRecord = "脉诊记录",
    threeInOneReport = "三合一报告",
    settingsContentBackground = "设置内容背景",
    previousPage = "上一页",
    nextPage = "下一页",
    viewReport = "查看报告",
    selectDate = "请选择日期",
    query = "查询",
    reset = "重置",
    reportPrefix = "报告#"
)

/** 报告项中文样式配置（可独立调整中文样式） */
private val ReportItemStyleConfigChinese = ReportItemStyleConfig(
    titleHeight = 38.dp,  // 增加标题高度以显示完整文字
    titleMaxLines = 2,    // 允许显示2行文字
    titleWidth = 196.dp,
    timeHeight = 19.dp,
    timeMaxLines = 1,
    timeWidth = 138.dp,
    buttonTextWidth = 80.dp,
    buttonTextOffsetX = (-9).dp
)

/**
 * 报告页（中文UI入口）
 * 硬编码中文文案，与英文 UI 分离，可针对中文做不同布局与样式调整。
 */
@Composable
fun ReportScreenChinese(
    onBackClick: () -> Unit,
    onViewAcupointResultClick: (appointNo: String) -> Unit = {},
    onViewPulseResultClick: (appointNo: String) -> Unit = {},
    onViewTongueResultClick: (appointNo: String) -> Unit = {},
    onViewFaceResultClick: (faceId: String) -> Unit = {},
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val strings = ReportScreenStringsChinese
    val styleConfig = ReportItemStyleConfigChinese
    
    // 当前选中的报告项，默认选中舌诊记录
    var selectedItemName by rememberSaveable {
        mutableStateOf(ReportItemType.TongueDiagnosis.name)
    }
    val selectedItem = remember(selectedItemName) {
        try {
            ReportItemType.valueOf(selectedItemName)
        } catch (e: Exception) {
            ReportItemType.TongueDiagnosis
        }
    }

    val customFontFamily = AppFontFamily

    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = strings.report,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // 第一个按钮：舌诊记录
        val isFirstSelected = selectedItem == ReportItemType.TongueDiagnosis
        Box(
            modifier = Modifier
                .offset(x = 10.dp, y = 100.dp)
                .width(180.dp)
                .height(50.dp)
                .pointerInput(ReportItemType.TongueDiagnosis) {
                    detectTapGestures {
                        selectedItemName = ReportItemType.TongueDiagnosis.name
                    }
                }
        ) {
            Image(
                painter = painterResource(id = if (isFirstSelected) R.drawable.btn_select else R.drawable.btn_noselect),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
        Box(
            modifier = Modifier
                .offset(x = 56.dp, y = 110.dp)
                .width(88.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.tongueDiagnosisRecord,
                modifier = Modifier.fillMaxWidth().alpha(if (isFirstSelected) 1.0f else 0.5f),
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }

        // 第二个按钮：面诊记录
        val isSecondSelected = selectedItem == ReportItemType.FaceDiagnosis
        Box(
            modifier = Modifier
                .offset(x = 10.dp, y = 180.dp)
                .width(180.dp)
                .height(50.dp)
                .pointerInput(ReportItemType.FaceDiagnosis) {
                    detectTapGestures {
                        selectedItemName = ReportItemType.FaceDiagnosis.name
                    }
                }
        ) {
            Image(
                painter = painterResource(id = if (isSecondSelected) R.drawable.btn_select else R.drawable.btn_noselect),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
        Box(
            modifier = Modifier
                .offset(x = 56.dp, y = 190.dp)
                .width(88.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.faceDiagnosisRecord,
                modifier = Modifier.fillMaxWidth().alpha(if (isSecondSelected) 1.0f else 0.5f),
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }

        // 第三个按钮：穴位识别记录
        val isThirdSelected = selectedItem == ReportItemType.AcupointRecognition
        Box(
            modifier = Modifier
                .offset(x = 10.dp, y = 260.dp)
                .width(180.dp)
                .height(50.dp)
                .pointerInput(ReportItemType.AcupointRecognition) {
                    detectTapGestures {
                        selectedItemName = ReportItemType.AcupointRecognition.name
                    }
                }
        ) {
            Image(
                painter = painterResource(id = if (isThirdSelected) R.drawable.btn_select else R.drawable.btn_noselect),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
        Box(
            modifier = Modifier
                .offset(x = 34.dp, y = 270.dp)
                .width(132.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.acupointRecognitionRecord,
                modifier = Modifier.fillMaxWidth().alpha(if (isThirdSelected) 1.0f else 0.5f),
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }

        // 第四个按钮：脉诊记录
        val isFourthSelected = selectedItem == ReportItemType.PulseDiagnosis
        Box(
            modifier = Modifier
                .offset(x = 10.dp, y = 330.dp)
                .width(180.dp)
                .height(50.dp)
                .pointerInput(ReportItemType.PulseDiagnosis) {
                    detectTapGestures {
                        selectedItemName = ReportItemType.PulseDiagnosis.name
                    }
                }
        ) {
            Image(
                painter = painterResource(id = if (isFourthSelected) R.drawable.btn_select else R.drawable.btn_noselect),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
        Box(
            modifier = Modifier
                .offset(x = 56.dp, y = 340.dp)
                .width(88.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.pulseDiagnosisRecord,
                modifier = Modifier.fillMaxWidth().alpha(if (isFourthSelected) 1.0f else 0.5f),
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }

        // 第五个按钮：三合一报告
        val isFifthSelected = selectedItem == ReportItemType.ThreeInOne
        Box(
            modifier = Modifier
                .offset(x = 10.dp, y = 400.dp)
                .width(180.dp)
                .height(50.dp)
                .pointerInput(ReportItemType.ThreeInOne) {
                    detectTapGestures {
                        selectedItemName = ReportItemType.ThreeInOne.name
                    }
                }
        ) {
            Image(
                painter = painterResource(id = if (isFifthSelected) R.drawable.btn_select else R.drawable.btn_noselect),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
        Box(
            modifier = Modifier
                .offset(x = 45.dp, y = 410.dp)
                .width(110.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.threeInOneReport,
                modifier = Modifier.fillMaxWidth().alpha(if (isFifthSelected) 1.0f else 0.5f),
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize22,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )
        }

        // 右侧内容区域
        Box(
            modifier = Modifier
                .offset(x = 210.dp, y = 70.dp) 
                .width(800.dp)
                .height(520.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.setting_bg),
                contentDescription = strings.settingsContentBackground,
                modifier = Modifier
                    .fillMaxSize()  
                    .width(800.dp)  
                    .height(520.dp),  
                contentScale = ContentScale.FillBounds
            )
            // 根据选中的按钮显示对应的内容
            when (selectedItem) {
                ReportItemType.TongueDiagnosis,
                ReportItemType.FaceDiagnosis,
                ReportItemType.PulseDiagnosis,
                ReportItemType.AcupointRecognition -> {
                    // 舌诊、面诊、脉诊、穴位识别使用中文版标准报告组件
                    StandardReportContentChinese(
                        reportType = selectedItem,
                        strings = strings,
                        styleConfig = styleConfig,
                        onViewTongueResultClick = onViewTongueResultClick,
                        onViewFaceResultClick = onViewFaceResultClick,
                        onViewPulseResultClick = onViewPulseResultClick,
                        onViewAcupointResultClick = onViewAcupointResultClick
                    )
                }
                ReportItemType.ThreeInOne -> {
                    // 三合一报告使用独立的中文组件
                    ThreeInOneReportContentChinese(
                        strings = strings,
                        styleConfig = styleConfig,
                        onViewReportDetailClick = onViewReportDetailClick
                    )
                }
            }
        }
    }
}
