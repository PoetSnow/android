package com.nxunai.aipulsedevice.ui.screen.facediagnosisresult

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/**
 * Face Diagnosis Result Screen (English)
 */
@Composable
fun FaceDiagnosisResultScreenEnglish(
    faceId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.FaceResultViewModel = viewModel(
        factory = AppViewModelFactory.createFaceResultViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()
    val customFontFamily = AppFontFamily

    // Current content type: 0=Diagnosis Result, 1=Suggestion Advice
    var currentContentType by remember { mutableStateOf(0) }
    
    // Detection Result Tab selection: 0=Result Analysis, 1=Pathological Significance
    var selectedDetectionTab by remember { mutableStateOf(0) }
    
    // Eye Color Tab selection: 0=Result Interpretation, 1=Pathological Significance
    var selectedEyeTab by remember { mutableStateOf(0) }
    
    // Suggestion Advice Tab selection: 0=Traditional Medicine, 1=Dietary Therapy
    var selectedSuggestionTab by remember { mutableStateOf(0) } // Default selected "Traditional Medicine"

    // Fetch data when page enters
    LaunchedEffect(faceId) {
        if (faceId.isNotEmpty()) {
            // ViewModel method internally sets isLoading = true
            viewModel.fetchFaceDiagnosisResult(faceId)
        }
    }

    // Determine if loading state should be shown: loading or no data and no error (initial state)
    val shouldShowLoading = uiState.isLoading || (uiState.result == null && uiState.error == null)

    Box(modifier = Modifier.fillMaxSize()) {
        // Background image: consistent with home page
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "Background Image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        // Content background image: pulse_result_bg, position top: 140px, left: 12px, width: 1000px, height: 440px
        val resultBgPainter = painterResource(id = R.drawable.tongue_result_bg)
        Image(
            painter = resultBgPainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 12.dp, y = 140.dp)
                .width(1000.dp)
                .height(440.dp),
            contentScale = ContentScale.None
        )

        // Display different layouts based on content type (only show when not loading, no error, and has data)
        if (!shouldShowLoading && uiState.error == null && uiState.result != null) {
            // Tab button area
            // Diagnosis Result tab button
            val isDiagnosisSelected = currentContentType == 0
            // Image: width: 200px, height: 40px, top: 80px, left: 302px
            Box(
                modifier = Modifier
                    .offset(x = 302.dp, y = 80.dp)
                    .width(200.dp)
                    .height(40.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 0
                        }
                    }
            ) {
                Image(
                    painter = painterResource(
                        id = if (isDiagnosisSelected) R.drawable.btn_select else R.drawable.btn_noselect
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
            }
            // Text: width: 146px, height: 19px, top: 91px, left: 329px, opacity: 0.5 (when not selected)
            Text(
                text = "Clinical Manifestati",
                modifier = Modifier
                    .offset(x = 329.dp, y = 91.dp)
                    .width(146.dp)
                    .height(19.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 0
                        }
                    },
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B).copy(alpha = if (isDiagnosisSelected) 1f else 0.5f),
                    fontWeight = FontWeight(400),
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )

            // Suggestion Advice tab button
            val isSuggestionSelected = currentContentType == 1
            // Image: width: 200px, height: 40px, top: 80px, left: 552px
            Box(
                modifier = Modifier
                    .offset(x = 552.dp, y = 80.dp)
                    .width(200.dp)
                    .height(40.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 1
                        }
                    }
            ) {
                Image(
                    painter = painterResource(
                        id = if (isSuggestionSelected) R.drawable.btn_select else R.drawable.btn_noselect
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
            }
            // Text: width: 146px, height: 19px, top: 91px, left: 579px
            Text(
                text = "Regulation Suggestio",
                modifier = Modifier
                    .offset(x = 579.dp, y = 91.dp)
                    .width(146.dp)
                    .height(19.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            currentContentType = 1
                        }
                    },
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B).copy(alpha = if (isSuggestionSelected) 1f else 0.5f),
                    fontWeight = FontWeight(400),
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                )
            )

            // Content display area: directly use user-provided coordinates (relative to screen)
            // Background image: top: 140dp, left: 12dp, width: 1000dp, height: 440dp
            val result = uiState.result
            
            if (currentContentType == 0) {
                // Symptoms content area: three-column layout
                
                // Three titles (coordinates relative to screen)
                // Detection Results: top: 180px, left: 42px
                Text(
                    text = "Detection Results",
                    modifier = Modifier
                        .offset(x = 42.dp, y = 180.dp)
                        .width(174.dp)
                        .height(30.dp),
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
                
                // Lungs: top: 180px, left: 382px
                Text(
                    text = "Lungs",
                    modifier = Modifier
                        .offset(x = 382.dp, y = 180.dp)
                        .width(59.dp)
                        .height(30.dp),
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
                
                // Eye Color: top: 180px, left: 702px
                Text(
                    text = "Eye Color",
                    modifier = Modifier
                        .offset(x = 702.dp, y = 180.dp)
                        .width(187.dp)
                        .height(30.dp),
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
                
                // Face result image: face_result_01.jpg, position relative to screen
                Image(
                    painter = painterResource(id = R.drawable.face_result_01),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = 104.dp, y = 230.dp) // Absolute position relative to screen
                        .width(100.dp)
                        .height(100.dp),
                    contentScale = ContentScale.Crop
                )
                
                // Two separator lines (coordinates relative to screen)
                // Rectangle 1: top: 200px, left: 336px
                Box(
                    modifier = Modifier
                        .offset(x = 336.dp, y = 200.dp)
                        .width(2.dp)
                        .height(340.dp)
                        .background(Color(0xFFF0E9D5))
                )
                
                // Rectangle 2: top: 200px, left: 686px
                Box(
                    modifier = Modifier
                        .offset(x = 686.dp, y = 200.dp)
                        .width(2.dp)
                        .height(340.dp)
                        .background(Color(0xFFF0E9D5))
                )
                
                // Three content areas
                // Part 1: Detection Result (left: 32px to 336px, width: 304px)
                // Position below the image: image bottom is at 230 + 100 = 330px
                Box(
                    modifier = Modifier
                        .offset(x = 32.dp, y = 340.dp) // Position below image (230 + 100 = 330px, add 10px spacing)
                        .width(304.dp) // 336px - 32px = 304px
                        .height(320.dp) // 340px - 20px = 320px
                    ) {
                    // Display detection result title content: result?.complexion?.result
                    val detectionResult = result?.complexion?.result ?: ""
                    Text(
                        text = detectionResult.ifEmpty { "No Data" },
                        modifier = Modifier
                            .offset(x = 78.dp, y = 0.dp) // left: 110px - 32px = 78px, top: 0px from Box
                            .width(88.dp)
                            .height(30.dp),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab button: Result Analysis
                    // top: 371px (366px + 5px), left: 49px (relative to screen), Box offset: x=32dp, y=340dp
                    val isAnalysisSelected = selectedDetectionTab == 0
                    Text(
                        text = "Result Analysis",
                        modifier = Modifier
                            .offset(x = 17.dp, y = 31.dp) // left: 49px - 32px = 17px, top: 371px - 340px = 31px
                            .width(109.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedDetectionTab = 0
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isAnalysisSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab button: Pathological Signif
                    // top: 371px (366px + 5px), left: 180px (relative to screen), Box offset: x=32dp, y=340dp
                    val isHazardSelected = selectedDetectionTab == 1
                    Text(
                        text = "Pathological Signif",
                        modifier = Modifier
                            .offset(x = 148.dp, y = 31.dp) // left: 180px - 32px = 148px, top: 371px - 340px = 31px
                            .width(135.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedDetectionTab = 1
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isHazardSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab selected indicator: display rectangle at bottom of text
                    // Calculate left position based on selected Tab to center indicator below Tab text
                    val indicatorLeft = remember(selectedDetectionTab) {
                        when (selectedDetectionTab) {
                            0 -> 17.dp + 109.dp / 2 - 30.dp / 2 // Result Analysis: left: 17dp, width: 109dp
                            1 -> 148.dp + 135.dp / 2 - 30.dp / 2 // Pathological Signif: left: 148dp, width: 135dp
                            else -> 17.dp + 109.dp / 2 - 30.dp / 2
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorLeft, y = 53.dp) // top: 371px + 22px = 393px, relative to Box: 393 - 340 = 53dp
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )
                    
                    // Tab separator line
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 59.dp) // Below indicator (393px + 6px = 399px, relative to Box: 399 - 340 = 59dp)
                            .width(260.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // Tab content display area (below separator line)
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 61.dp) // Start below separator line
                            .width(304.dp)
                            .height(140.dp) // Remaining height
                    ) {
                        val tabContent = remember(selectedDetectionTab, result) {
                            when (selectedDetectionTab) {
                                0 -> result?.complexion?.diagnosticAnalysis ?: ""
                                1 -> result?.complexion?.illnessHazard ?: ""
                                else -> ""
                            }
                        }
                        Text(
                            text = tabContent.ifEmpty { "No Data" },
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Left,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                        )
                    }
                }
                
                // Part 2: Lung - contains face_result_02.jpg image and text below
                Box(
                    modifier = Modifier
                        .offset(x = 382.dp, y = 230.dp) // Start at same position as image
                        .width(280.dp)
                        .height(320.dp)
                    ) {
                    // Face result image: face_result_02.jpg, centered in Lungs section
                    // Box width: 280px, image width: 100px, so image left = (280 - 100) / 2 = 90px relative to Box
                    Image(
                        painter = painterResource(id = R.drawable.face_result_02),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = 90.dp, y = 0.dp) // Centered horizontally in Box: (280 - 100) / 2 = 90px
                            .width(100.dp)
                            .height(100.dp),
                        contentScale = ContentScale.Crop
                    )
                    
                    // Display lung-related content below image (scrollable)
                    // Image height: 100px, text starts at 110px (10px spacing)
                    // Text area height: Box height(320dp) - image height(100dp) - spacing(10dp) = 210dp
                    val lungContent = result?.complexionBaseExplain ?: ""
                    Column(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 110.dp) // Below image (100px + 10px spacing)
                            .width(280.dp)
                            .height(210.dp) // Remaining height for text area
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = lungContent.ifEmpty { "No Data" },
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Left,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        )
                    }
                }
                
                // Part 3: Eye Color - contains face_result_03.jpg image and content below
                Box(
                    modifier = Modifier
                        .offset(x = 702.dp, y = 230.dp) // Start at same position as image
                        .width(310.dp) // Background image right boundary(12px + 1000px = 1012px) - 702px = 310px
                        .height(320.dp) // 340px - 20px = 320px
                    ) {
                    // Face result image: face_result_03.jpg, centered in Eye Color section
                    // Box width: 310px, image width: 100px, so image left = (310 - 100) / 2 = 105px relative to Box
                    Image(
                        painter = painterResource(id = R.drawable.face_result_03),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = 105.dp, y = 0.dp) // Centered horizontally in Box: (310 - 100) / 2 = 105px
                            .width(100.dp)
                            .height(100.dp),
                        contentScale = ContentScale.Fit // Scale proportionally to fit within bounds
                    )
                    
                    // Display eye color title content: result?.eye?.result
                    // Positioned below image, centered
                    val eyeResult = result?.eye?.result ?: ""
                    Text(
                        text = eyeResult.ifEmpty { "No Data" },
                        modifier = Modifier
                            .offset(x = 111.dp, y = 100.dp) // Below image: (310 - 88) / 2 = 111px, top: 105px (adjusted up 5px from 110px)
                            .width(88.dp)
                            .height(30.dp),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab button: Result Analysis
                    // top: 366px, left: 709px (relative to screen), Box offset: x=702dp, y=230dp
                    val isAnalysisSelected = selectedEyeTab == 0
                    Text(
                        text = "Result Analysis",
                        modifier = Modifier
                            .offset(x = 7.dp, y = 136.dp) // left: 709px - 702px = 7px, top: 366px - 230px = 136px
                            .width(109.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedEyeTab = 0
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isAnalysisSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab button: Pathological Signif
                    // top: 366px, left: 840px (relative to screen), Box offset: x=702dp, y=230dp
                    val isHazardSelected = selectedEyeTab == 1
                    Text(
                        text = "Pathological Signif",
                        modifier = Modifier
                            .offset(x = 138.dp, y = 136.dp) // left: 840px - 702px = 138px, top: 366px - 230px = 136px
                            .width(135.dp)
                            .height(22.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedEyeTab = 1
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isHazardSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab selected indicator: display rectangle at bottom of text
                    // Calculate left position based on selected Tab to center indicator below Tab text
                    val eyeIndicatorLeft = remember(selectedEyeTab) {
                        when (selectedEyeTab) {
                            0 -> 7.dp + 109.dp / 2 - 30.dp / 2 // Result Analysis: left: 7dp, width: 109dp
                            1 -> 138.dp + 135.dp / 2 - 30.dp / 2 // Pathological Signif: left: 138dp, width: 135dp
                            else -> 7.dp + 109.dp / 2 - 30.dp / 2
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .offset(x = eyeIndicatorLeft, y = 158.dp) // Below tab buttons (136px + 22px = 158px)
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )
                    
                    // Tab separator line
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 164.dp) // Below indicator (158px + 6px = 164px)
                            .width(260.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // Tab content display area (scrollable)
                    Column(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 166.dp) // Start below separator line
                            .width(300.dp) // Reduced by 10dp: 310dp - 10dp = 300dp
                            .height(154.dp) // Remaining height: 320px - 166px = 154px
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        val eyeTabContent = remember(selectedEyeTab, result) {
                            when (selectedEyeTab) {
                                0 -> result?.eye?.eyeDiagnosticAnalysis ?: ""
                                1 -> result?.eye?.relatedHazards ?: ""
                                else -> ""
                            }
                        }
                        Text(
                            text = eyeTabContent.ifEmpty { "No Data" },
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Justify,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        )
                    }
                }
            } else {
                // Suggestion Advice: use Tab to switch display Traditional Medicine and Dietary Therapy
                val contentLeft = 42.dp // Background image left(12dp) + 30dp margin
                val contentTop = 160.dp // Background image top(140dp) + 20dp margin
                val contentWidth = 940.dp // Background image width(1000dp) - left and right margins(60dp)
                val contentHeight = 400.dp // Background image height(440dp) - top and bottom margins(40dp)
                
                Box(
                    modifier = Modifier
                        .offset(x = contentLeft, y = contentTop)
                        .width(contentWidth)
                        .height(contentHeight)
                ) {
                    // Traditional Medicine Tab button: width: 51px, height: 30px, top: 170px, left: 417px
                    val isMedicineSelected = selectedSuggestionTab == 0
                    Text(
                        text = "TCM",
                        modifier = Modifier
                            .offset(x = 375.dp, y = 10.dp) // left: 417px - 42px = 375px, top: 170px - 160px = 10px
                            .width(51.dp)
                            .height(30.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedSuggestionTab = 0
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isMedicineSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Dietotherapy Tab button: width: 131px, height: 30px, top: 170px, left: 517px
                    val isFoodSelected = selectedSuggestionTab == 1
                    Text(
                        text = "Dietotherapy",
                        modifier = Modifier
                            .offset(x = 475.dp, y = 10.dp) // left: 517px - 42px = 475px, top: 170px - 160px = 10px
                            .width(131.dp)
                            .height(30.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selectedSuggestionTab = 1
                                }
                            },
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = if (isFoodSelected) Color(0xFFDC8A00) else Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 22.sp,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    // Tab selected indicator: display rectangle at bottom of text
                    // width: 30px, height: 6px, top: 204px
                    // Calculate left position based on selected Tab to center indicator below Tab text
                    val indicatorLeft = remember(selectedSuggestionTab) {
                        when (selectedSuggestionTab) {
                            0 -> 375.dp + 51.dp / 2 - 30.dp / 2 // TCM: left: 375dp, width: 51dp
                            1 -> 475.dp + 131.dp / 2 - 30.dp / 2 // Dietotherapy: left: 475dp, width: 131dp
                            else -> 375.dp + 51.dp / 2 - 30.dp / 2
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorLeft, y = 44.dp) // Below tab buttons: top: 204px - 160px = 44px (relative to Box)
                            .width(30.dp)
                            .height(6.dp)
                            .background(Color(0xFFDC8A00))
                    )
                    
                    // Separator line: width: 260px, height: 2px, top: 208px, left: 382px
                    Box(
                        modifier = Modifier
                            .offset(x = 382.dp - contentLeft, y = 208.dp - contentTop)
                            .width(260.dp)
                            .height(2.dp)
                            .background(Color(0xFFF0E9D5))
                    )
                    
                    // Content display area (scrollable): below separator line
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 220.dp - contentTop) // Start below separator line
                            .fillMaxWidth()
                            .height(contentHeight - (220.dp - contentTop))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (selectedSuggestionTab == 0) {
                                // Traditional Medicine: display plain text
                                val medicineContent = result?.suggest?.medicine ?: ""
                                Text(
                                    text = medicineContent.ifEmpty { "No Data" },
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = 16.sp,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left,
                                        lineHeight = 24.sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()
                                )
                            } else {
                                // Dietary Therapy: only display result.suggest.food
                                val foodContent = result?.suggest?.food ?: ""
                                Text(
                                    text = foodContent.ifEmpty { "No Data" },
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = 16.sp,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Left,
                                        lineHeight = 24.sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Display loading or error message (placed last, naturally displayed on top layer)
        if (shouldShowLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = Color(0xFF4D2D1B),
                        strokeWidth = 4.dp
                    )
                    Text(
                        text = "Loading...",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 18.sp
                        )
                    )
                }
            }
        } else if (uiState.error != null) {
            val errorMsg = uiState.error ?: "Unknown Error"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Load Failed",
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color.Red,
                            fontWeight = FontWeight(600),
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = errorMsg,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }
    }
}
