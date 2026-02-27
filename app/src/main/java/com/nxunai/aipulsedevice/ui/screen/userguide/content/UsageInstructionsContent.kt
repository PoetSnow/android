package com.nxunai.aipulsedevice.ui.screen.userguide.content

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.ImageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.ui.screen.userguide.UserGuidePaginationControls
import com.nxunai.aipulsedevice.utils.LocaleHelper

/**
 * 使用说明内容（共用）
 * 显示图片列表，按 sort 升序排序，每页显示一张图片
 */
@Composable
fun UsageInstructionsContent(
    result: com.nxunai.aipulsedevice.data.model.UserGuideResult?
) {
    val context = LocalContext.current
    val customFontFamily = AppFontFamily
    val currentLanguage = LocaleHelper.getCurrentLanguage()

    // 根据语言设置文本
    val noDataText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "No Data" else "暂无数据"
    val fullscreenPhotoText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Fullscreen Photo" else "全屏照片"
    val imageLoadFailedText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Image Load Failed" else "图片加载失败"
    val closeText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Close" else "关闭"
    val previousText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Previous" else "上一张"
    val nextText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Next" else "下一张"
    val usageInstructionsImageText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Usage Instructions Image" else "使用说明图片"

    // 从 docx 中提取图片列表，按 sort 升序排序
    val imageList = remember(result?.docx) {
        result?.docx
            ?.filter { !it.img.isNullOrEmpty() }
            ?.sortedBy { it.title_sort }
            ?.mapNotNull { it.img }
            ?: emptyList()
    }

    // 分页状态：每页显示一张图片
    var currentPage by rememberSaveable { mutableStateOf(1) }
    val pageSize = 1
    val totalPages = if (imageList.isNotEmpty()) imageList.size else 1

    // 获取当前页的图片
    val currentImageUrl = remember(imageList, currentPage) {
        val index = (currentPage - 1) * pageSize
        if (index >= 0 && index < imageList.size) {
            imageList[index]
        } else {
            null
        }
    }

    // 全屏显示状态
    var showFullScreen by remember { mutableStateOf(false) }
    // 全屏模式下的图片索引
    var fullScreenIndex by remember { mutableStateOf(0) }

    // 当进入全屏时，同步当前索引
    LaunchedEffect(showFullScreen) {
        if (showFullScreen && imageList.isNotEmpty()) {
            val currentIndex = (currentPage - 1) * pageSize
            fullScreenIndex = currentIndex.coerceIn(0, imageList.size - 1)
        }
    }

    // ImageLoader
    val imageLoader = remember {
        ImageLoader(context)
    }

    // 预加载相邻图片（前一张和后一张）
    LaunchedEffect(currentPage, imageList) {
        if (imageList.isNotEmpty()) {
            val currentIndex = (currentPage - 1) * pageSize
            
            // 预加载前一张
            if (currentIndex > 0) {
                imageList.getOrNull(currentIndex - 1)?.let { url ->
                    try {
                        imageLoader.enqueue(
                            ImageRequest.Builder(context)
                                .data(url)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        )
                    } catch (e: Exception) {
                        // 预加载失败不影响主流程
                    }
                }
            }
            // 预加载后一张
            if (currentIndex < imageList.size - 1) {
                imageList.getOrNull(currentIndex + 1)?.let { url ->
                    try {
                        imageLoader.enqueue(
                            ImageRequest.Builder(context)
                                .data(url)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        )
                    } catch (e: Exception) {
                        // 预加载失败不影响主流程
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (imageList.isNotEmpty()) {
            // 图片显示区域：width: 700px, height: 360px, top: 140px, left: 250px
            // 相对于右侧内容区域的偏移：x = 250 - 220 = 30dp, y = 140 - 90 = 50dp
            Box(
                modifier = Modifier
                    .offset(x = 30.dp, y = 50.dp)
                    .width(700.dp)
                    .height(360.dp)
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                currentImageUrl?.let { imageUrl ->
                    SubcomposeAsyncImage(
                        model = remember(imageUrl) {
                            ImageRequest.Builder(context)
                                .data(imageUrl)
                                .crossfade(200)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        },
                        imageLoader = imageLoader,
                        contentDescription = usageInstructionsImageText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    // 点击打开全屏预览
                                    showFullScreen = true
                                }
                            },
                        contentScale = ContentScale.Fit,
                        loading = {
                            // 加载时显示占位符（保持上一张图片或显示背景）
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF5F5F5))
                            )
                        },
                        error = {
                            // 加载失败时显示错误提示
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF5F5F5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = imageLoadFailedText,
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B).copy(alpha = 0.6f),
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        },
                        success = {
                            // 加载成功时显示图片
                            AsyncImage(
                                model = remember(imageUrl) {
                                    ImageRequest.Builder(context)
                                        .data(imageUrl)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                },
                                imageLoader = imageLoader,
                                contentDescription = usageInstructionsImageText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(),
                                contentScale = ContentScale.Fit
                            )
                        }
                    )
                }
            }

            // 分页控件：参考 ReportScreen 的分页效果
            // 相对于右侧内容区域的偏移：x = 530 - 220 = 310dp, y = 540 - 90 = 450dp
            UserGuidePaginationControls(
                currentPage = currentPage,
                totalPages = totalPages,
                onPreviousPage = {
                    if (currentPage > 1) {
                        currentPage--
                    }
                },
                onNextPage = {
                    if (currentPage < totalPages) {
                        currentPage++
                    }
                }
            )
        } else {
            // 如果没有内容，显示提示
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = noDataText,
                    style = TextStyle(
                        fontSize = 18.sp,
                        color = Color(0xFF4D2D1B).copy(alpha = 0.6f),
                        fontFamily = customFontFamily
                    )
                )
            }
        }

        // 全屏显示图片对话框
        if (showFullScreen && imageList.isNotEmpty()) {
            Dialog(
                onDismissRequest = {
                    showFullScreen = false
                    // 退出全屏时，同步索引到预览模式
                    if (imageList.isNotEmpty()) {
                        val newPage = (fullScreenIndex / pageSize) + 1
                        currentPage = newPage.coerceIn(1, totalPages)
                    }
                },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                // 全屏模式下的预加载逻辑
                val safeFullScreenIndex = fullScreenIndex.coerceIn(0, imageList.size - 1)
                
                // 预加载全屏模式下相邻的图片（前一张和后一张）
                LaunchedEffect(safeFullScreenIndex, imageList) {
                    if (imageList.isNotEmpty()) {
                        // 预加载前一张
                        if (safeFullScreenIndex > 0) {
                            imageList.getOrNull(safeFullScreenIndex - 1)?.let { url ->
                                try {
                                    imageLoader.enqueue(
                                        ImageRequest.Builder(context)
                                            .data(url)
                                            .size(Size.ORIGINAL)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    )
                                } catch (e: Exception) {
                                    // 预加载失败不影响主流程
                                }
                            }
                        }
                        // 预加载后一张
                        if (safeFullScreenIndex < imageList.size - 1) {
                            imageList.getOrNull(safeFullScreenIndex + 1)?.let { url ->
                                try {
                                    imageLoader.enqueue(
                                        ImageRequest.Builder(context)
                                            .data(url)
                                            .size(Size.ORIGINAL)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    )
                                } catch (e: Exception) {
                                    // 预加载失败不影响主流程
                                }
                            }
                        }
                    }
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    // 全屏图片显示区域
                    val fullScreenImageUrl = imageList.getOrNull(safeFullScreenIndex) ?: ""

                    if (fullScreenImageUrl.isNotEmpty()) {
                        SubcomposeAsyncImage(
                            model = remember(fullScreenImageUrl) {
                                ImageRequest.Builder(context)
                                    .data(fullScreenImageUrl)
                                    .size(Size.ORIGINAL)
                                    .crossfade(200)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .build()
                            },
                            imageLoader = imageLoader,
                            contentDescription = fullscreenPhotoText,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            loading = {
                                // 加载时显示黑色背景和加载指示器
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            },
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = imageLoadFailedText,
                                        style = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color.White,
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                            },
                            success = {
                                AsyncImage(
                                    model = remember(fullScreenImageUrl) {
                                        ImageRequest.Builder(context)
                                            .data(fullScreenImageUrl)
                                            .size(Size.ORIGINAL)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    },
                                    imageLoader = imageLoader,
                                    contentDescription = fullscreenPhotoText,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        )
                    }

                    // 关闭按钮（右上角）
                    IconButton(
                        onClick = {
                            showFullScreen = false
                            if (imageList.isNotEmpty()) {
                                val newPage = (safeFullScreenIndex / pageSize) + 1
                                currentPage = newPage.coerceIn(1, totalPages)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = closeText,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // 如果有多张图片，显示左右切换按钮和指示器
                    if (imageList.size > 1) {
                        // 左侧切换按钮
                        IconButton(
                            onClick = {
                                fullScreenIndex = if (fullScreenIndex > 0) {
                                    fullScreenIndex - 1
                                } else {
                                    imageList.size - 1
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = previousText,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        // 右侧切换按钮
                        IconButton(
                            onClick = {
                                fullScreenIndex = if (fullScreenIndex < imageList.size - 1) {
                                    fullScreenIndex + 1
                                } else {
                                    0
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = nextText,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        // 底部指示器
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 32.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            imageList.forEachIndexed { index, _ ->
                                Canvas(
                                    modifier = Modifier.size(8.dp)
                                ) {
                                    drawCircle(
                                        color = if (index == safeFullScreenIndex)
                                            Color.White
                                        else
                                            Color.White.copy(alpha = 0.5f),
                                        radius = size.minDimension / 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
