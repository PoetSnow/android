package com.nxunai.aipulsedevice.ui.screen.userguide.content

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.nxunai.aipulsedevice.utils.LocaleHelper

/**
 * 视频内容（共用）- 使用 Media3 ExoPlayer
 */
@Composable
fun VideoContent(
    result: com.nxunai.aipulsedevice.data.model.UserGuideResult?
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val customFontFamily = AppFontFamily
    val currentLanguage = LocaleHelper.getCurrentLanguage()

    // 根据语言设置文本
    val noDataText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "No Data" else "暂无数据"
    val loadFailedText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Load Failed" else "加载失败"
    val fullscreenText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Fullscreen" else "全屏"
    val closeText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Close" else "关闭"
    val videoText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Video" else "视频"
    
    // 错误消息文本
    val networkErrorText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Network connection failed" else "网络连接失败"
    val httpErrorText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "HTTP error" else "HTTP错误"
    val videoFormatErrorText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Video format error" else "视频格式错误"
    val unsupportedFormatText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Unsupported video format" else "不支持的视频格式"
    val playbackErrorText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Playback error" else "播放错误"
    val urlFormatErrorText = if (currentLanguage == LocaleHelper.Language.ENGLISH) "Video URL format error" else "视频URL格式错误"

    // 视频URL
    val videoUrl = remember(result?.video) {
        result?.video ?: ""
    }

    // 是否开始播放
    var isPlaying by remember { mutableStateOf(false) }

    // 视频播放状态
    var isVideoReady by remember { mutableStateOf(false) }
    var isFirstFrameRendered by remember { mutableStateOf(false) }
    var videoError by remember { mutableStateOf<String?>(null) }

    // 全屏播放状态
    var showFullScreen by remember { mutableStateOf(false) }

    // 创建单个 ExoPlayer 实例（用于普通播放和全屏播放）
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    // 设置播放器监听器
    DisposableEffect(exoPlayer) {
        val mainHandler = Handler(Looper.getMainLooper())
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                // 确保在主线程更新状态
                mainHandler.post {
                    when (playbackState) {
                        Player.STATE_READY -> {
                            android.util.Log.d("VideoContent", "ExoPlayer ready")
                            isVideoReady = true
                            videoError = null
                        }
                        Player.STATE_BUFFERING -> {
                            android.util.Log.d("VideoContent", "ExoPlayer buffering")
                        }
                        Player.STATE_ENDED -> {
                            android.util.Log.d("VideoContent", "ExoPlayer playback ended")
                        }
                        Player.STATE_IDLE -> {
                            android.util.Log.d("VideoContent", "ExoPlayer idle")
                        }
                    }
                }
            }

            override fun onRenderedFirstFrame() {
                android.util.Log.d("VideoContent", "ExoPlayer first frame rendered")
                mainHandler.post {
                    isFirstFrameRendered = true
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                android.util.Log.e("VideoContent", "ExoPlayer playback error: ${error.message}", error)
                // 确保在主线程更新状态
                mainHandler.post {
                    videoError = when (error.errorCode) {
                        androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                        androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> networkErrorText
                        androidx.media3.common.PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> httpErrorText
                        androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED -> videoFormatErrorText
                        androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED -> unsupportedFormatText
                        else -> "$playbackErrorText: ${error.message}"
                    }
                    isVideoReady = false
                    isFirstFrameRendered = false
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // 管理 ExoPlayer 生命周期
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (isPlaying && isVideoReady && !exoPlayer.isPlaying) {
                        exoPlayer.play()
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    // 在组件销毁时释放 ExoPlayer
    DisposableEffect(Unit) {
        onDispose {
            try {
                exoPlayer.release()
                android.util.Log.d("VideoContent", "ExoPlayer released")
            } catch (e: Exception) {
                android.util.Log.e("VideoContent", "Failed to release ExoPlayer: ${e.message}", e)
            }
        }
    }

    // 只负责设置资源
    LaunchedEffect(videoUrl) {
        if (videoUrl.isNotEmpty()) {
            try {
                android.util.Log.d("VideoContent", "Setting video URL: $videoUrl")
                val mediaItem = MediaItem.fromUri(videoUrl)
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
                isVideoReady = false
                isFirstFrameRendered = false
                videoError = null
            } catch (e: Exception) {
                android.util.Log.e("VideoContent", "Failed to set video URL: ${e.message}", e)
                videoError = "$urlFormatErrorText: ${e.message}"
                isVideoReady = false
                isFirstFrameRendered = false
            }
        }
    }

    // 只负责播放控制
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            exoPlayer.play()
        } else {
            exoPlayer.pause()
        }
    }

    // 创建单个 PlayerView 实例（使用 remember 确保只创建一个）
    val playerView = remember {
        PlayerView(context).apply {
            player = exoPlayer
            useController = true
            controllerShowTimeoutMs = 3000
            controllerAutoShow = true
            setBackgroundColor(android.graphics.Color.BLACK)
            resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
            setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }

    // 根据全屏状态更新 PlayerView 设置
    LaunchedEffect(showFullScreen) {
        playerView.keepScreenOn = showFullScreen
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (videoUrl.isNotEmpty()) {
            // 单个 PlayerView - 始终存在，通过 modifier 控制尺寸和位置
            AndroidView(
                factory = { playerView },
                update = { view ->
                    // 确保播放器正确绑定
                    if (view.player != exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier
                    .then(
                        if (isPlaying) {
                            if (showFullScreen) {
                                // 全屏模式：填充整个屏幕
                                Modifier.fillMaxSize()
                            } else {
                                // 普通模式：指定位置和尺寸
                                // 视频预览区域：width: 650px, height: 360px
                                // 右侧内容区域：width: 760px, height: 490px, top: 90px, left: 220px
                                // 所以相对于右侧内容区域的偏移：x = 275 - 220 = 55dp, y = 155 - 90 = 65dp
                                Modifier
                                    .offset(x = 55.dp, y = 65.dp)
                                    .width(650.dp)
                                    .height(360.dp)
                                    .clipToBounds()
                            }
                        } else {
                            Modifier
                                .alpha(if (isPlaying) 1f else 0f)
                                .pointerInput(Unit) {} // 防止点透
                        }
                    )
            )

            // 普通播放时的内容区域（非全屏且未播放时显示预览背景）
            if (!isPlaying && !showFullScreen) {
                Box(
                    modifier = Modifier
                        .offset(x = 55.dp, y = 65.dp)
                        .width(650.dp)
                        .height(360.dp)
                        .background(Color(0xFF404040))
                )
            }

            // 开始按钮：width: 60px, height: 60px, top: 305px, left: 570px
            // 相对于右侧内容区域的偏移：x = 570 - 220 = 350dp, y = 305 - 90 = 215dp
            if (!isPlaying && !showFullScreen) {
                Box(
                    modifier = Modifier
                        .offset(x = 350.dp, y = 215.dp)
                        .width(60.dp)
                        .height(60.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                isPlaying = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // 开始按钮图片：video_but.png
                    Image(
                        painter = painterResource(id = R.drawable.video_but),
                        contentDescription = videoText,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.None
                    )
                }
            }

            // Overlay 层：加载提示、错误提示、控制按钮
            Box(modifier = Modifier.fillMaxSize()) {
                // 普通播放时的 Overlay（非全屏）
                if (isPlaying && !showFullScreen) {
                    // 普通播放区域的位置和尺寸
                    Box(
                        modifier = Modifier
                            .offset(x = 55.dp, y = 65.dp)
                            .width(650.dp)
                            .height(360.dp)
                    ) {
                        // 全屏按钮（右上角）- 使用半透明背景使其更柔和
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .size(40.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        showFullScreen = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = fullscreenText,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // 加载中提示（只在首帧未渲染且无错误时显示，使用更轻的遮罩）
                        if (!isFirstFrameRendered && videoError == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(48.dp),
                                    color = Color.White,
                                    strokeWidth = 4.dp
                                )
                            }
                        }

                        // 错误提示（最后声明，在最上层）
                        if (videoError != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = loadFailedText,
                                        style = TextStyle(
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = customFontFamily
                                        )
                                    )
                                    Text(
                                        text = videoError ?: "",
                                        style = TextStyle(
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontFamily = customFontFamily
                                        ),
                                        modifier = Modifier.padding(horizontal = 32.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 全屏时的 Overlay
                if (showFullScreen && isPlaying) {
                    // 加载中提示（只在首帧未渲染且无错误时显示，使用更轻的遮罩）
                    if (!isFirstFrameRendered && videoError == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(48.dp),
                                color = Color.White,
                                strokeWidth = 4.dp
                            )
                        }
                    }

                    // 错误提示
                    if (videoError != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = loadFailedText,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = customFontFamily
                                    )
                                )
                                Text(
                                    text = videoError ?: "",
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontFamily = customFontFamily
                                    ),
                                    modifier = Modifier.padding(horizontal = 32.dp)
                                )
                            }
                        }
                    }

                    // 关闭按钮（右上角）- 放在最顶层，添加半透明背景降低亮度
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                                shape = androidx.compose.foundation.shape.CircleShape
                            )
                            .size(40.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    showFullScreen = false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = closeText,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        } else {
            // 如果没有视频URL，显示提示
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
    }
}
