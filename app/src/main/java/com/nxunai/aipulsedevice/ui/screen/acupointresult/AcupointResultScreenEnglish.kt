package com.nxunai.aipulsedevice.ui.screen.acupointresult

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size as CoilSize
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.viewmodel.AcupointResultViewModel
import kotlin.math.sqrt

/**
 * Acupoint Result Screen (English)
 * Layout: image on left, body part buttons in middle, text description on right
 */
@Composable
fun AcupointResultScreenEnglish(
    appointNo: String,
    onBackClick: () -> Unit,
    viewModel: AcupointResultViewModel,
    uiState: com.nxunai.aipulsedevice.ui.viewmodel.AcupointResultUiState,
    customFontFamily: FontFamily
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    
    // Image display area dimensions and position (reference WEB version logic)
    var containerWidth by remember { mutableStateOf(0f) }
    var containerHeight by remember { mutableStateOf(0f) }
    var imageNaturalWidth by remember { mutableStateOf(0) }
    var imageNaturalHeight by remember { mutableStateOf(0) }
    var isImageLoaded by remember { mutableStateOf(false) }
    // Image actual rendered size (after proportional scaling)
    var renderedImageWidth by remember { mutableStateOf(0f) }
    var renderedImageHeight by remember { mutableStateOf(0f) }
    
    // Pre-fetch image original size (using Size.ORIGINAL to ensure real size)
    val picUrl = uiState.result?.picUrl
    LaunchedEffect(picUrl) {
        if (picUrl != null && imageNaturalWidth == 0) {
            try {
                val imageLoader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(picUrl)
                    .size(CoilSize.ORIGINAL) // Use original size
                    .build()
                val result = imageLoader.execute(request)
                if (result is SuccessResult) {
                    val drawable = result.drawable
                    val width = drawable.intrinsicWidth
                    val height = drawable.intrinsicHeight
                    if (width > 0 && height > 0) {
                        imageNaturalWidth = width
                        imageNaturalHeight = height
                        // After image size is obtained, set isImageLoaded to true
                        isImageLoaded = true
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AcupointResultScreen", "Failed to get image size: ${e.message}", e)
            }
        }
    }

    // Helper data class: stores image actual rendered size and offset
    data class RenderedSizeAndOffset(
        val width: Float,
        val height: Float,
        val offsetX: Float,
        val offsetY: Float
    )
    
    // Proportional scaling: calculate actual rendered size and offset based on image original size and container size
    // When using ContentScale.Fit, image will scale proportionally to fit container, may not fully fill container
    val renderedSizeAndOffset = remember(
        containerWidth, 
        containerHeight, 
        imageNaturalWidth, 
        imageNaturalHeight
    ) {
        if (containerWidth > 0f && containerHeight > 0f && 
            imageNaturalWidth > 0 && imageNaturalHeight > 0) {
            val containerAspectRatio = containerWidth / containerHeight
            val imageAspectRatio = imageNaturalWidth.toFloat() / imageNaturalHeight.toFloat()
            
            val renderedWidth: Float
            val renderedHeight: Float
            
            if (imageAspectRatio > containerAspectRatio) {
                // Image is wider, use width as reference (image width = container width)
                renderedWidth = containerWidth
                renderedHeight = (containerWidth / imageNaturalWidth.toFloat()) * imageNaturalHeight.toFloat()
            } else {
                // Image is taller or same ratio, use height as reference (image height = container height)
                renderedHeight = containerHeight
                renderedWidth = (containerHeight / imageNaturalHeight.toFloat()) * imageNaturalWidth.toFloat()
            }
            
            // Calculate image offset in container (center display)
            val offsetX = (containerWidth - renderedWidth) / 2f
            val offsetY = (containerHeight - renderedHeight) / 2f
            
            RenderedSizeAndOffset(renderedWidth, renderedHeight, offsetX, offsetY)
        } else {
            RenderedSizeAndOffset(0f, 0f, 0f, 0f)
        }
    }
    
    fun getScaledPosition(value: Float, axis: String): Float {
        if (imageNaturalWidth <= 0 || imageNaturalHeight <= 0 || 
            renderedSizeAndOffset.width <= 0f || renderedSizeAndOffset.height <= 0f) {
            return 0f
        }
        
        // Calculate scale ratio (proportional scaling, scaleX and scaleY should be equal)
        val scale = renderedSizeAndOffset.width / imageNaturalWidth
        
        // Calculate scaled coordinates and add image offset in container
        val scaledValue = value * scale
        return if (axis == "x") {
            scaledValue + renderedSizeAndOffset.offsetX
        } else {
            scaledValue + renderedSizeAndOffset.offsetY
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )
        
        // Overall layout: use absolute positioning
        // Image: 704*450, left 20dp, top 62dp
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = 62.dp)
                .width(704.dp)
                .height(450.dp)
        ) {
            // Image container (inner container, for coordinate calculation)
            // Image fixed height 450dp
            Box(
                modifier = Modifier
                    .width(704.dp)
                    .height(450.dp)
                    .onGloballyPositioned { coordinates ->
                        containerWidth = coordinates.size.width.toFloat()
                        containerHeight = coordinates.size.height.toFloat()
                        // After container size is obtained, if image size is also obtained, set isImageLoaded
                        if (imageNaturalWidth > 0 && imageNaturalHeight > 0 && containerWidth > 0f && containerHeight > 0f) {
                            isImageLoaded = true
                        }
                    }
            ) {
                if (uiState.isLoading) {
                    // Loading (show loading animation and prompt text)
                    Box(
                        modifier = Modifier.fillMaxSize(),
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
                                text = "Loading results...",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp
                                )
                            )
                        }
                    }
                } else if (uiState.error != null) {
                    // Error message
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.error ?: "Load Failed",
                            style = TextStyle(
                                fontFamily = customFontFamily,
                                color = Color(0xFF4D2D1B),
                                fontWeight = FontWeight(400),
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                } else {
                    val result = uiState.result
                    if (result?.picUrl != null) {
                        // Display image and acupoint annotations (reference WEB version)
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Image (width 100%, height proportional scaling)
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(result.picUrl)
                                    .size(CoilSize.ORIGINAL) // Use original size
                                    .build(),
                                contentDescription = "Acupoint Recognition Result Image",
                                modifier = Modifier
                                    .width(704.dp) // Fixed width 704dp
                                    .height(450.dp) // Fixed height 450dp
                                    .onGloballyPositioned { coordinates ->
                                        // Get image actual rendered size (AsyncImage component size)
                                        renderedImageWidth = coordinates.size.width.toFloat()
                                        renderedImageHeight = coordinates.size.height.toFloat()
                                    },
                                contentScale = ContentScale.Fit // Proportional scaling
                            )

                            // Check if there is selected body part and acupoint data
                            val selectedBodyPartName = uiState.selectedBodyPartName
                            val selectedAcupoints = remember(selectedBodyPartName, uiState.groupedAcupoints) {
                                if (selectedBodyPartName != null) {
                                    uiState.groupedAcupoints[selectedBodyPartName] ?: emptyList()
                                } else {
                                    emptyList()
                                }
                            }
                            
                            if (selectedBodyPartName != null && selectedAcupoints.isNotEmpty() && isImageLoaded &&
                                containerWidth > 0f && containerHeight > 0f) {
                                
                                // Calculate acupoint coordinates (using getScaledPosition)
                                // Container size = image actual rendered size, so coordinates are calculated directly based on container
                                val acupointPositions = remember(
                                    selectedAcupoints, 
                                    containerWidth, 
                                    containerHeight, 
                                    imageNaturalWidth, 
                                    imageNaturalHeight
                                ) {
                                    val positions = selectedAcupoints.map { acupoint ->
                                        val originalX = acupoint.xAxis.toFloatOrNull() ?: 0f
                                        val originalY = acupoint.yAxis.toFloatOrNull() ?: 0f
                                        val scaledX = getScaledPosition(originalX, "x")
                                        val scaledY = getScaledPosition(originalY, "y")
                                        Offset(scaledX, scaledY)
                                    }
                                    
                                    positions
                                }
                                
                                // Label left-right grouping (reference WEB version)
                                val leftLabels = remember(selectedAcupoints) {
                                    val mid = kotlin.math.ceil(selectedAcupoints.size / 2.0).toInt()
                                    selectedAcupoints.slice(0 until mid)
                                }
                                val rightLabels = remember(selectedAcupoints) {
                                    val mid = kotlin.math.ceil(selectedAcupoints.size / 2.0).toInt()
                                    selectedAcupoints.slice(mid until selectedAcupoints.size)
                                }
                                
                                // Calculate label fixed positions
                                val labelHeight = with(density) { 40.dp.toPx() } // Label height (increased for English text)
                                val labelWidth = with(density) { 100.dp.toPx() } // Label width (increased for English text)
                                
                                // Label fixed starting positions
                                val leftLabelStartX = with(density) { 50.dp.toPx() } // Left label first left 50dp
                                val leftLabelStartY = with(density) { 80.dp.toPx() } // Left label first top 80dp
                                val rightLabelStartX = with(density) { 590.dp.toPx() } // Right label left 590dp (adjusted for wider label)
                                val rightLabelStartY = with(density) { 80.dp.toPx() } // Right label top 80dp
                                
                                // Label vertical spacing
                                val leftLabelVerticalSpacing = with(density) { 10.dp.toPx() } // Left label vertical spacing 10dp
                                val rightLabelVerticalSpacing = with(density) { 10.dp.toPx() } // Right label vertical spacing 10dp
                                
                                // Calculate fixed Y coordinates for left labels (start from fixed position, arrange by spacing)
                                val leftLabelPositions = remember(leftLabels.size) {
                                    val positions = mutableListOf<Float>()
                                    leftLabels.forEachIndexed { index, _ ->
                                        val labelY = leftLabelStartY + index * (labelHeight + leftLabelVerticalSpacing)
                                        positions.add(labelY)
                                    }
                                    positions
                                }
                                
                                // Calculate fixed Y coordinates for right labels (start from fixed position, arrange by spacing)
                                val rightLabelPositions = remember(rightLabels.size) {
                                    val positions = mutableListOf<Float>()
                                    rightLabels.forEachIndexed { index, _ ->
                                        val labelY = rightLabelStartY + index * (labelHeight + rightLabelVerticalSpacing)
                                        positions.add(labelY)
                                    }
                                    positions
                                }
                                
                                // Mapping relationship between acupoints and labels
                                val acupointMap = remember(selectedAcupoints, acupointPositions) {
                                    selectedAcupoints.zip(acupointPositions).associate { (acupoint, position) ->
                                        acupoint.id to Pair(acupoint, position)
                                    }
                                }
                                
                                // Draw lines, acupoint points and labels (Canvas drawing, using fixed coordinate positioning)
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Draw acupoint points
                                    selectedAcupoints.forEachIndexed { index, acupoint ->
                                        val position = acupointPositions[index]
                                        val isSelected = acupoint == uiState.selectedAcupoint
                                        
                                        // Draw acupoint point (in image)
                                        drawCircle(
                                            color = Color.White,
                                            radius = with(density) { 3.dp.toPx() },
                                            center = position
                                        )
                                        drawCircle(
                                            color = if (isSelected) Color(0xFFFF3E3E) else Color(0xFF9177FF),
                                            radius = if (isSelected) with(density) { 5.dp.toPx() } else with(density) { 3.dp.toPx() },
                                            center = position
                                        )
                                    }
                                    
                                    // Draw connecting lines (from label position to acupoint point)
                                    leftLabels.forEachIndexed { index, acupoint ->
                                        val pointPosition = acupointPositions[selectedAcupoints.indexOf(acupoint)]
                                        val isSelected = acupoint == uiState.selectedAcupoint
                                        
                                        // Label position: fixed position left 50dp, top starts from 80dp
                                        val labelY = leftLabelPositions[index]
                                        val labelX = leftLabelStartX + labelWidth // Label right edge
                                        
                                        // Draw line (from label right edge to acupoint point)
                                        drawLine(
                                            start = Offset(labelX, labelY),
                                            end = pointPosition,
                                            color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                else Color(0xFF9177FF).copy(alpha = 0.8f),
                                            strokeWidth = if (isSelected) with(density) { 2.dp.toPx() } else with(density) { 1.dp.toPx() }
                                        )
                                    }
                                    
                                    rightLabels.forEachIndexed { index, acupoint ->
                                        val pointPosition = acupointPositions[selectedAcupoints.indexOf(acupoint)]
                                        val isSelected = acupoint == uiState.selectedAcupoint
                                        
                                        // Label position: fixed position left 600dp, top starts from 80dp
                                        val labelY = rightLabelPositions[index]
                                        val labelX = rightLabelStartX // Label left edge
                                        
                                        // Draw line (from label left edge to acupoint point)
                                        drawLine(
                                            start = Offset(labelX, labelY),
                                            end = pointPosition,
                                            color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                else Color(0xFF9177FF).copy(alpha = 0.8f),
                                            strokeWidth = if (isSelected) with(density) { 2.dp.toPx() } else with(density) { 1.dp.toPx() }
                                        )
                                    }
                                }
                                
                                // Click acupoint points in image (use separate Box, ensure below labels, don't intercept label clicks)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(selectedAcupoints, leftLabels, rightLabels, leftLabelPositions, rightLabelPositions) {
                                            detectTapGestures { tapOffset ->
                                                // Check if click is near acupoint point (exclude label area)
                                                val labelWidthPx = labelWidth
                                                val labelHeightPx = labelHeight
                                                
                                                // Label fixed starting positions
                                                val leftLabelStartXPx = with(density) { 50.dp.toPx() }
                                                val rightLabelStartXPx = with(density) { 590.dp.toPx() } // Adjusted for wider label
                                                
                                                // Check if clicked in left label area
                                                var isInLeftLabel = false
                                                leftLabels.forEachIndexed { idx, _ ->
                                                    if (!isInLeftLabel && idx < leftLabelPositions.size) {
                                                        val labelY = leftLabelPositions[idx]
                                                        val labelLeft = leftLabelStartXPx
                                                        val labelRight = leftLabelStartXPx + labelWidthPx
                                                        val labelTop = labelY - labelHeightPx / 2f
                                                        val labelBottom = labelY + labelHeightPx / 2f
                                                        if (tapOffset.x in labelLeft..labelRight && tapOffset.y in labelTop..labelBottom) {
                                                            isInLeftLabel = true
                                                        }
                                                    }
                                                }
                                                
                                                // Check if clicked in right label area
                                                var isInRightLabel = false
                                                rightLabels.forEachIndexed { idx, _ ->
                                                    if (!isInRightLabel && idx < rightLabelPositions.size) {
                                                        val labelY = rightLabelPositions[idx]
                                                        val labelLeft = rightLabelStartXPx
                                                        val labelRight = rightLabelStartXPx + labelWidthPx
                                                        val labelTop = labelY - labelHeightPx / 2f
                                                        val labelBottom = labelY + labelHeightPx / 2f
                                                        if (tapOffset.x in labelLeft..labelRight && tapOffset.y in labelTop..labelBottom) {
                                                            isInRightLabel = true
                                                        }
                                                    }
                                                }
                                                
                                                // If not in label area, check if clicked near acupoint point
                                                if (!isInLeftLabel && !isInRightLabel) {
                                                    selectedAcupoints.forEachIndexed { index, acupoint ->
                                                        val position = acupointPositions[index]
                                                        val distance = sqrt(
                                                            (tapOffset.x - position.x) * (tapOffset.x - position.x) +
                                                            (tapOffset.y - position.y) * (tapOffset.y - position.y)
                                                        )
                                                        if (distance < with(density) { 30.dp.toPx() }) {
                                                            viewModel.setSelectedAcupoint(acupoint)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                )
                                
                                // Left label text (use Text component, fixed on left side inside image, supports click)
                                // Note: labels need to be rendered last to ensure on top layer and can receive click events
                                leftLabels.forEachIndexed { index, acupoint ->
                                    val isSelected = acupoint == uiState.selectedAcupoint
                                    val labelY = leftLabelPositions[index]
                                    
                                    Box(
                                        modifier = Modifier
                                            .offset(
                                                x = 50.dp, // First left 50dp
                                                y = with(density) { (labelY - labelHeight / 2f).toDp() }
                                            )
                                            .width(100.dp) // Increased width for English text
                                            .height(40.dp) // Increased height for English text
                                            .background(
                                                color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                    else Color(0xFF9177FF).copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .pointerInput(acupoint) {
                                                detectTapGestures {
                                                    viewModel.setSelectedAcupoint(acupoint)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = acupoint.acupointName,
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            ),
                                            maxLines = 2
                                        )
                                    }
                                }
                                
                                // Right label text (use Text component, fixed on right side inside image, supports click)
                                // Note: labels need to be rendered last to ensure on top layer and can receive click events
                                rightLabels.forEachIndexed { index, acupoint ->
                                    val isSelected = acupoint == uiState.selectedAcupoint
                                    val labelY = rightLabelPositions[index]
                                    
                                    Box(
                                        modifier = Modifier
                                            .offset(
                                                x = 590.dp, // left 590dp (adjusted for wider label)
                                                y = with(density) { (labelY - labelHeight / 2f).toDp() }
                                            )
                                            .width(100.dp) // Increased width for English text
                                            .height(40.dp) // Increased height for English text
                                            .background(
                                                color = if (isSelected) Color(0xFFFF3E3E).copy(alpha = 0.9f) 
                                                    else Color(0xFF9177FF).copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .pointerInput(acupoint) {
                                                detectTapGestures {
                                                    viewModel.setSelectedAcupoint(acupoint)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = acupoint.acupointName,
                                            style = TextStyle(
                                                fontFamily = customFontFamily,
                                                color = Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            ),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Right side: acupoint description (original button position)
        // Position: top 80dp, left 800dp, width needs adjustment (screen 1024dp, 800+width cannot exceed 1024)
        // Only render description field with scroll support
        val selectedAcupoint = uiState.selectedAcupoint
        if (selectedAcupoint != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(start = 780.dp, end = 20.dp) // Left margin 780dp, right margin 20dp
                        .fillMaxWidth()
                        .height(400.dp) // Set fixed height for scrollable area
                        .verticalScroll(rememberScrollState()) // Add vertical scroll support
                ) {
                    Text(
                        text = selectedAcupoint.description,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(
                            fontFamily = customFontFamily,
                            color = Color(0xFF4D2D1B),
                            fontWeight = FontWeight(400),
                            fontSize = 19.sp, // Increased from 14.sp to 19.sp (+5dp)
                            textAlign = TextAlign.Left,
                            lineHeight = 32.sp, // Increased line height, larger spacing after line breaks
                            letterSpacing = 0.5.sp // Increased character spacing
                        ),
                        maxLines = Int.MAX_VALUE // Allow unlimited line breaks
                    )
                }
            }
        }
        
        // Bottom: body part list
        // Position: left 20dp, top 510dp
        val bodyBgPainter = painterResource(id = R.drawable.body)
        val bodyButtonHeight = 60.dp
        val bodyButtonWidth = 160.dp
        
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = 510.dp)
                .width((1024 - 20).dp) // Screen width 1024, minus 20
                .height(bodyButtonHeight) // Set height to button height
        ) {
            if (uiState.bodyPartNames.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(20.dp), // Button spacing 20dp
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp), // Left-right and top-bottom padding
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.bodyPartNames) { bodyPartName ->
                        val isSelected = bodyPartName == uiState.selectedBodyPartName
                        
                        Box(
                            modifier = Modifier
                                .width(bodyButtonWidth)
                                .height(bodyButtonHeight)
                                .pointerInput(bodyPartName) {
                                    detectTapGestures {
                                        // Unselecting not supported, can only select other parts
                                        if (!isSelected) {
                                            viewModel.setSelectedBodyPart(bodyPartName)
                                            // setSelectedBodyPart will automatically select first acupoint, no need to manually set
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = bodyBgPainter,
                                contentDescription = bodyPartName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds // Fill entire container, maintain aspect ratio
                            )
                            Text(
                                text = bodyPartName,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = if (isSelected) Color(0xFF4D2D1B) else Color(0xFF999999),
                                    fontWeight = FontWeight(400),
                                    fontSize = 18.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
        
        // Error dialog (reference acupoint photo screen dialog style)
        uiState.error?.let { errorMsg ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(390.dp)
                        .height(260.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.input_wifi),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 40.dp, vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Tip",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = errorMsg,
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color(0xFF4D2D1B),
                                    fontWeight = FontWeight(400),
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Left
                                )
                            )
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val btnOkPainter = painterResource(id = R.drawable.btn_ok)
                            Box(
                                modifier = Modifier
                                    .width(btnOkPainter.intrinsicSize.width.dp)
                                    .height(btnOkPainter.intrinsicSize.height.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            viewModel.clearError()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = btnOkPainter,
                                    contentDescription = "OK",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                                Text(
                                    text = "OK",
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
                    }
                }
            }
        }
    }
}
