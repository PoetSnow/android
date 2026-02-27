package com.nxunai.aipulsedevice.ui.screen.report.content

import android.app.DatePickerDialog
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.data.model.ReportItem
import com.nxunai.aipulsedevice.ui.screen.ReportScreenFontSizes
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportScreenStrings
import com.nxunai.aipulsedevice.ui.screen.report.common.ReportItemStyleConfig
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.AppViewModelFactory
import com.nxunai.aipulsedevice.ui.viewmodel.ReportViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Three-in-one report content (English version)
 */
@Composable
fun ThreeInOneReportContentEnglish(
    strings: ReportScreenStrings,
    styleConfig: ReportItemStyleConfig,
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val reportViewModel: ReportViewModel = viewModel(
        factory = AppViewModelFactory.createReportViewModel(context)
    )
    val uiState by reportViewModel.reportUiState.collectAsState()
    val customFontFamily = AppFontFamily

    val calendar = Calendar.getInstance()
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val searchText = remember(selectedDate) {
        selectedDate?.let { dateFormat.format(it) } ?: ""
    }

    val currentQueryDate = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        reportViewModel.fetchReportList(curPage = 1, pageSize = 6, date = null)
    }

    val reportDataList = remember { mutableStateListOf<ReportItem>() }
    LaunchedEffect(uiState.reportList) {
        reportDataList.clear()
        reportDataList.addAll(uiState.reportList)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Search input box
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = 15.dp)
                .width(220.dp)
                .height(40.dp)  // Increase height: from 30.dp to 40.dp
                .border(1.dp, Color(0xFFC48C8C), RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFFFFF), RoundedCornerShape(5.dp))
            )

            Box(
                modifier = Modifier
                    .offset(x = 10.dp, y = 0.dp)
                    .width(200.dp)
                    .height(40.dp)  // Increase height: from 30.dp to 40.dp
                    .pointerInput(Unit) {
                        detectTapGestures {
                            showDatePicker = true
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchText.isEmpty()) {
                    Text(
                        text = strings.selectDate,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFFB2998A),
                            fontWeight = FontWeight(400),
                            fontSize = ReportScreenFontSizes.fontSize14,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Left
                        )
                    )
                } else {
                    Text(
                        text = searchText,
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = ReportScreenFontSizes.fontSize14,
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Left
                        )
                    )
                }
            }

            LaunchedEffect(showDatePicker) {
                if (showDatePicker) {
                    val datePickerDialog = DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            val newCalendar = Calendar.getInstance()
                            newCalendar.set(year, month, dayOfMonth)
                            selectedDate = newCalendar.time
                            showDatePicker = false
                            val selectedDateStr = dateFormat.format(newCalendar.time)
                            currentQueryDate.value = selectedDateStr
                            Log.d("ThreeInOneReportContent", "Select date: $selectedDateStr")
                            reportViewModel.fetchReportList(
                                curPage = 1,
                                pageSize = 6,
                                date = selectedDateStr
                            )
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    datePickerDialog.setOnCancelListener {
                        showDatePicker = false
                    }
                    datePickerDialog.setOnDismissListener {
                        showDatePicker = false
                    }
                    datePickerDialog.show()
                }
            }
        }

        // Query button
        Box(
            modifier = Modifier
                .offset(x = 250.dp, y = 15.dp)
                .padding(top = 3.dp)
                .width(80.dp)
                .height(40.dp)  // Increase height: from 30.dp to 40.dp
                .pointerInput(searchText) {
                    detectTapGestures {
                        val queryDate = if (searchText.isNotEmpty()) searchText else null
                        currentQueryDate.value = queryDate
                        Log.d("ThreeInOneReportContent", "Click query button, date: $queryDate")
                        reportViewModel.fetchReportList(
                            curPage = 1,
                            pageSize = 6,
                            date = queryDate
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.btn_ok),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            // Button text: centered inside button image
            Text(
                text = strings.query,
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize16,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Reset button
        Box(
            modifier = Modifier
                .offset(x = 340.dp, y = 15.dp)
                .padding(top = 3.dp)
                .width(80.dp)
                .height(40.dp)  // Increase height: from 30.dp to 40.dp
                .pointerInput(Unit) {
                    detectTapGestures {
                        selectedDate = null
                        currentQueryDate.value = null
                        Log.d("ThreeInOneReportContent", "Click reset button, clear date parameter")
                        reportViewModel.fetchReportList(
                            curPage = 1,
                            pageSize = 6,
                            date = null
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.btn_ok),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            // Button text: centered inside button image
            Text(
                text = strings.reset,
                style = TextStyle(
                    fontFamily = customFontFamily,
                    color = Color(0xFF4D2D1B),
                    fontWeight = FontWeight(400),
                    fontSize = ReportScreenFontSizes.fontSize16,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.None,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Render list items (using grid layout: 3 columns, max 6 per page)
        Column(
            modifier = Modifier
                .offset(x = 0.dp, y = 60.dp)  // Leave space for date selection area
                .fillMaxWidth()
                .padding(top = 20.dp, start = 20.dp, end = 25.dp)
        ) {
            // Loading state: show loading indicator
            if (uiState.isLoading && reportDataList.isEmpty()) {
                // Reserve card area space, show loading indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),  // Reserve space for 2 rows of cards
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = Color(0xFF4D2D1B),
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "Loading...",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportScreenFontSizes.fontSize16
                            )
                        )
                    }
                }
            } else {
                // Card grid: only takes actual content space (2 rows, 3 columns each)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),  // Card spacing 8.dp
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.wrapContentHeight()  // Only take actual content height, don't fill remaining space
                ) {
                    if (reportDataList.isEmpty()) {
                        // Empty data placeholder: spans entire grid area
                        item(span = { GridItemSpan(3) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No Data",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF999999),
                                        fontWeight = FontWeight(400),
                                        fontSize = ReportScreenFontSizes.fontSize16
                                    )
                                )
                            }
                        }
                    } else {
                        items(reportDataList) { reportItem ->
                            ThreeInOneReportItemEnglish(
                                reportPrefix = strings.reportPrefix,
                                viewReportText = strings.viewReport,
                                styleConfig = styleConfig,
                                data = reportItem,
                                onViewReportDetailClick = onViewReportDetailClick
                            )
                        }
                    }
                }
            }
            
            // Pagination controls: right after cards, using relative positioning
            // Only show pagination when data is loaded (avoid position jumping during loading)
            if (!uiState.isLoading && reportDataList.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)  // Spacing between cards and pagination
                        .height(50.dp),  // Give pagination controls enough space
                    contentAlignment = Alignment.Center
                ) {
                    // Use relative positioning pagination (no absolute offset)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous page button
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(30.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        if (uiState.currentPage > 1) {
                                            reportViewModel.fetchReportList(
                                                curPage = uiState.currentPage - 1,
                                                pageSize = 6,
                                                date = currentQueryDate.value
                                            )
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
                        
                        Spacer(modifier = Modifier.width(43.dp))  // Spacing between previous and number
                        
                        // Page number
                        Text(
                            text = "${uiState.currentPage}",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = ReportScreenFontSizes.fontSize22
                            )
                        )
                        
                        Spacer(modifier = Modifier.width(43.dp))  // Spacing between number and next
                        
                        // Next page button
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(30.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        val totalPages = if (uiState.total > 0) (uiState.total + uiState.pageSize - 1) / uiState.pageSize else 1
                                        if (uiState.currentPage < totalPages) {
                                            reportViewModel.fetchReportList(
                                                curPage = uiState.currentPage + 1,
                                                pageSize = 6,
                                                date = currentQueryDate.value
                                            )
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
                    }
                }
            }
        }
    }
}

/**
 * Three-in-one report item component (English version)
 * Uses relative layout - all elements positioned relative to the card container, referencing tongue diagnosis card style
 */
@Composable
private fun ThreeInOneReportItemEnglish(
    reportPrefix: String,
    viewReportText: String,
    styleConfig: ReportItemStyleConfig,
    data: ReportItem? = null,
    onViewReportDetailClick: (repId: String) -> Unit = {}
) {
    val customFontFamily = AppFontFamily

    data?.let { reportItem ->
        val displayText = reportPrefix + reportItem.id
        
        if (displayText.isNotEmpty() || reportItem.createTime?.isNotEmpty() == true) {
            // Card container: Use Column layout, all elements naturally arranged
            Column(
                modifier = Modifier.fillMaxWidth(),  // Automatically fill grid column width
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Card background area
                Box(modifier = Modifier.height(130.dp)) {
                    // Background image
                    Image(
                        painter = painterResource(id = R.drawable.report_bg_xiao),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    // Card content area: Use Column for vertical arrangement
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 5.dp)
                    ) {
                        // Title text
                        Box(
                            modifier = Modifier
                                .width(styleConfig.titleWidth)
                                .height(styleConfig.titleHeight),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = displayText,
                                modifier = Modifier.fillMaxWidth(),
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = ReportScreenFontSizes.fontSize16,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left
                                ),
                                maxLines = styleConfig.titleMaxLines,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = ReportScreenFontSizes.fontSize16 * 1.2f
                            )
                        }

                        // Spacing between title and time: 5dp
                        Spacer(modifier = Modifier.height(5.dp))

                        // Time text
                        Text(
                            text = reportItem.createTime ?: "",
                            modifier = Modifier
                                .width(200.dp)
                                .height(styleConfig.timeHeight),
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFFB2998A),
                                fontWeight = FontWeight(400),
                                fontSize = ReportScreenFontSizes.fontSize14,
                                fontStyle = FontStyle.Normal,
                                textDecoration = TextDecoration.None,
                                textAlign = TextAlign.Left
                            ),
                            maxLines = styleConfig.timeMaxLines,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = ReportScreenFontSizes.fontSize14 * 1.2f
                        )

                        // Remaining space for button (use weight to auto-fill)
                        Spacer(modifier = Modifier.weight(1f))

                        // Button: image and text both inside button container
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(170.dp)
                                .height(50.dp)
                                .pointerInput(reportItem.id) {
                                    detectTapGestures {
                                        Log.d("ThreeInOneReportItemEnglish", "Click view report: ${reportItem.id}")
                                        onViewReportDetailClick(reportItem.id)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Button background image
                            Image(
                                painter = painterResource(id = R.drawable.btn_ok),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            // Button text: centered inside button image
                            Text(
                                text = viewReportText,
                                modifier = Modifier.width(91.dp),
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

