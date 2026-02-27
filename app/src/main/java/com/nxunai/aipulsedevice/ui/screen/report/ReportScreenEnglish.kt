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
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.screen.ReportScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemType
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenStrings
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemStyleConfig
import com.nxunai.aipulsedevice.ui.screen.report.content.*
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/** Report screen English hardcoded strings (UI separated, can adjust English layout/style independently). */
private val ReportScreenStringsEnglish = ReportScreenStrings(
    report = "Report",
    tongueDiagnosisRecord = "Tongue Diagnosis Record",
    faceDiagnosisRecord = "Face Diagnosis Record",
    acupointRecognitionRecord = "Acupoint Recognition Record",
    pulseDiagnosisRecord = "Pulse Diagnosis Record",
    threeInOneReport = "Three-in-One Report",
    settingsContentBackground = "Settings Content Background",
    previousPage = "Previous Page",
    nextPage = "Next Page",
    viewReport = "View Report",
    selectDate = "Please select date",
    query = "Query",
    reset = "Reset",
    reportPrefix = "Report #"
)

/** Report item English style config (can adjust English style independently) */
private val ReportItemStyleConfigEnglish = ReportItemStyleConfig(
    titleHeight = 38.dp,
    titleMaxLines = 2,
    titleWidth = 196.dp,
    timeHeight = 24.dp,
    timeMaxLines = 2,
    timeWidth = 180.dp,
    buttonTextWidth = 91.dp,  // 宽度：91px
    buttonTextOffsetX = (-14).dp  // 调整位置使 left = 314px (314 - 210 - 40 - 78 + 14 = 0, 实际需要: 314 - 210 - 40 = 64, 64 - 78 = -14)
)

/**
 * Report screen (English UI entry).
 * Hardcoded English strings, separated from Chinese UI; can adjust English layout and style independently.
 */
@Composable
fun ReportScreenEnglish(
    onBackClick: () -> Unit,
    onViewAcupointResultClick: (appointNo: String) -> Unit = {},
    onViewPulseResultClick: (appointNo: String) -> Unit = {},
    onViewTongueResultClick: (appointNo: String) -> Unit = {},
    onViewFaceResultClick: (faceId: String) -> Unit = {},
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val strings = ReportScreenStringsEnglish
    val styleConfig = ReportItemStyleConfigEnglish
    
    // Currently selected report item, default to Tongue Diagnosis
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
        // Background image
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = strings.report,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // First button: Tongue Diagnosis Record
        val isFirstSelected = selectedItem == ReportItemType.TongueDiagnosis
        Box(
            modifier = Modifier
                .offset(x = 5.dp, y = 110.dp)
                .width(200.dp)
                .height(60.dp)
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
            // 按钮文字：换行显示，第一行居中，opacity 0.5
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .alpha(if (isFirstSelected) 1.0f else 0.5f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Tongue",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = "Diagnosis Record",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // Second button: Face Diagnosis Record
        val isSecondSelected = selectedItem == ReportItemType.FaceDiagnosis
        Box(
            modifier = Modifier
                .offset(x = 5.dp, y = 190.dp)
                .width(200.dp)
                .height(60.dp)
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
            // 按钮文字：换行显示，第一行居中，opacity 0.5
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .alpha(if (isSecondSelected) 1.0f else 0.5f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Facial",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = "Diagnosis Record",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // Third button: Acupoint Recognition Record
        val isThirdSelected = selectedItem == ReportItemType.AcupointRecognition
        Box(
            modifier = Modifier
                .offset(x = 5.dp, y = 270.dp)
                .width(200.dp)
                .height(60.dp)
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
            // 按钮文字：换行显示，第一行居中，opacity 0.5
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .alpha(if (isThirdSelected) 1.0f else 0.5f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Acupoint",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = "Recognition Record",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // Fourth button: Pulse Diagnosis Record
        val isFourthSelected = selectedItem == ReportItemType.PulseDiagnosis
        Box(
            modifier = Modifier
                .offset(x = 5.dp, y = 350.dp)
                .width(200.dp)
                .height(60.dp)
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
            // 按钮文字：换行显示，第一行居中，opacity 0.5
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .alpha(if (isFourthSelected) 1.0f else 0.5f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Pulse",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = "Diagnosis Record",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // Fifth button: Three-in-One Report (Triple Combination Report)
        val isFifthSelected = selectedItem == ReportItemType.ThreeInOne
        Box(
            modifier = Modifier
                .offset(x = 5.dp, y = 430.dp)
                .width(200.dp)
                .height(60.dp)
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
            // 按钮文字：第一行前2个单词，第二行最后一个单词，第二行居中，opacity 0.5
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .alpha(if (isFifthSelected) 1.0f else 0.5f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Triple Combination",
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = "Report",
                    modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color(0xFF4D2D1B),
                        fontWeight = FontWeight(400),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Normal,
                        textDecoration = TextDecoration.None,
                        textAlign = TextAlign.Center  // 第二行居中
                    )
                )
            }
        }

        // Right content area
        Box(
            modifier = Modifier
                .offset(x = 210.dp, y = 70.dp)  // 调整为设计稿的 top: 70px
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

            // Display corresponding content based on selected button
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedItem) {
                    ReportItemType.TongueDiagnosis,
                    ReportItemType.FaceDiagnosis,
                    ReportItemType.PulseDiagnosis,
                    ReportItemType.AcupointRecognition -> {
                        // Tongue, Face, Pulse, Acupoint use English version standard report component
                        StandardReportContentEnglish(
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
                        // Three-in-one report uses independent English component
                        ThreeInOneReportContentEnglish(
                            strings = strings,
                            styleConfig = styleConfig,
                            onViewReportDetailClick = onViewReportDetailClick
                        )
                    }
                }
            }
        }
    }
}
