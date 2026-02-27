package com.nxunai.aipulsedevice.ui.screen.userguide

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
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
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.ui.screen.userguide.content.UsageInstructionsContent
import com.nxunai.aipulsedevice.ui.screen.userguide.content.VideoContent
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily

/**
 * User Guide Screen (English)
 * Left-right layout: left side is function list, right side is corresponding function operation area
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGuideScreenEnglish(
    statusBarViewModel: StatusBarViewModel,
    onBackClick: () -> Unit,
    onBackHomeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: com.nxunai.aipulsedevice.ui.viewmodel.UserGuideViewModel = viewModel(
        factory = AppViewModelFactory.createUserGuideViewModel(context)
    )
    val uiState by viewModel.uiState.collectAsState()

    // Fetch data when page enters
    LaunchedEffect(Unit) {
        viewModel.fetchUserGuide()
    }

    // Determine if loading state should be shown: only show when actually loading
    val shouldShowLoading = uiState.isLoading

    // Currently selected guide item, default to first (Usage Instructions)
    var selectedItem by remember {
        mutableStateOf<UserGuideItem?>(UserGuideItem.UsageInstructions)
    }

    // Use absolute positioning layout, similar to settings page
    Box(modifier = Modifier.fillMaxSize()) {
        // Background image: home_bg.png, fill entire screen
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = "User Guide Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )

        val customFontFamily = AppFontFamily

        val buttonHeight = 50.dp
        val buttonSpacing = 30.dp
        val firstButtonTop = 100.dp
        val buttons = listOf(
            Pair("Instructions for Use", UserGuideItem.UsageInstructions),
            Pair("Video", UserGuideItem.Video)
        )

        // Create buttons
        buttons.forEachIndexed { index, (text, item) ->
            val isSelected = selectedItem == item
            
            // 第一个按钮特殊样式
            if (index == 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 5.dp, y = 105.dp) // left: 5px, top: 105px
                        .width(200.dp)
                        .height(40.dp)
                        .pointerInput(item) {
                            detectTapGestures {
                                selectedItem = item
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val buttonResId = if (isSelected)
                        R.drawable.btn_select
                    else
                        R.drawable.btn_noselect
                    Image(
                        painter = painterResource(id = buttonResId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    // Button text - 文本宽度162px，居中显示
                    Text(
                        text = text,
                        modifier = Modifier.width(162.dp), // width: 162px
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontSize = 18.sp, // font-size: 18px
                            fontWeight = FontWeight(400),
                            fontStyle = FontStyle.Normal,
                            textDecoration = TextDecoration.None,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            } else {
                // 其他按钮保持原有样式
                val yOffset = firstButtonTop + ((index * (buttonHeight + buttonSpacing).value).dp)
                Box(
                    modifier = Modifier
                        .offset(x = 5.dp, y = yOffset) // left: 5px, top: 105px
                        .width(200.dp)
                        .height(40.dp)
                        .height(buttonHeight)
                        .pointerInput(item) {
                            detectTapGestures {
                                selectedItem = item
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Button background image
                    val buttonResId = if (isSelected)
                        R.drawable.btn_select
                    else
                        R.drawable.btn_noselect
                    Image(
                        painter = painterResource(id = buttonResId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    // Button text
                    Text(
                        text = text,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(
                            color = Color(0xFF4D2D1B),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }

        // Right content area: width: 760px, height: 490px, top: 90px, left: 220px
        Box(
            modifier = Modifier
                .offset(x = 220.dp, y = 90.dp)
                .width(760.dp)
                .height(490.dp)
        ) {
            // Right content area background image
            Image(
                painter = painterResource(id = R.drawable.setting_bg),
                contentDescription = "User Guide Content Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.None
            )

            // Display corresponding content based on selected button (only show after data loading completes)
            if (!shouldShowLoading && uiState.error == null && uiState.result != null) {
                when (selectedItem) {
                    UserGuideItem.UsageInstructions -> {
                        UsageInstructionsContent(uiState.result)
                    }

                    UserGuideItem.Video -> {
                        VideoContent(uiState.result)
                    }

                    null -> {
                        // When no item is selected, only show background image
                    }
                }
            }

            // Display loading or error message (only show within right content area)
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
                                color = Color.Red,
                                fontWeight = FontWeight(600),
                                fontSize = 18.sp
                            )
                        )
                        Text(
                            text = errorMsg,
                            style = TextStyle(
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
}
