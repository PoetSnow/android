package com.nxunai.aipulsedevice

import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel
import com.nxunai.aipulsedevice.utils.NetworkChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 启动页 Activity
 * 启动流程：
 * 1. Theme 的 windowBackground 立即显示 splash_0_1.png（< 16ms）
 * 2. SplashActivity 立即 setContentView
 * 3. 使用 AnimationDrawable 播放帧动画（frame_001 到 frame_050）
 * 4. 配置加载完成
 * 5. 进入 MainActivity
 */
class SplashActivity : AppCompatActivity() {
    
    private var hasNavigated = false // 防止重复跳转
    // 暂时注释掉动画相关代码，用于测试验证
    // private val animationDurationMs = 5000L // 一轮动画时长：50帧 × 100ms = 5000ms
    
    /**
     * 后台线程预加载所有帧
     * 在 IO 线程加载，不阻塞主线程
     * 暂时注释掉，用于测试验证
     */
    // private suspend fun preloadFrames(): List<Drawable> =
    //     withContext(Dispatchers.IO) {
    //         val frames = mutableListOf<Drawable>()
    //         val preloadStartTime = System.currentTimeMillis()
    //         
    //         for (i in 1..50) {
    //             val frameNumber = String.format("%03d", i) // 格式化为 001, 002, ..., 050
    //             val resourceName = "frame_$frameNumber"
    //             val resourceId = resources.getIdentifier(resourceName, "drawable", packageName)
    //             
    //             if (resourceId != 0) {
    //                 ContextCompat.getDrawable(this@SplashActivity, resourceId)?.let {
    //                     frames.add(it)
    //                 }
    //             }
    //         }
    //         
    //         frames
    //     }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 【步骤 2】立即设置布局（< 16ms）
        // Theme 的 windowBackground 已经在 Activity 启动时显示 splash_0_1.png（步骤 1）
        // 布局背景透明，windowBackground 会一直显示
        setContentView(R.layout.activity_splash)

        // 【步骤 3】显示静态图片（暂时注释掉动画，用于测试验证）
        val splashImage = findViewById<ImageView>(R.id.splashImage)
        splashImage.visibility = android.view.View.VISIBLE
        
        // 显示静态图，确保用户立即看到画面（< 16ms）
        splashImage.setImageResource(R.drawable.splash_0_1)
        
        // 暂时注释掉动画相关代码，用于测试验证
        // 后台预加载帧，然后主线程组装并播放
        // lifecycleScope.launch {
        //     // 后台预加载所有帧
        //     val frames = preloadFrames()
        //     
        //     // 回到主线程组装 AnimationDrawable 并播放
        //     val animationDrawable = AnimationDrawable().apply {
        //         isOneShot = false
        //         val frameDuration = 100 // 每帧 100ms，50 帧共 5 秒
        //         frames.forEach { addFrame(it, frameDuration) }
        //     }
        //     
        //     splashImage.setImageDrawable(animationDrawable)
        //     animationDrawable.start()
        //     
        //     // 启动动画播放轮数监听
        //     startAnimationRoundListener()
        // }

        // 【步骤 4】后台加载配置（不阻塞 UI）
        lifecycleScope.launch {
            // 配置加载超时时间（避免无限等待）
            val configLoadTimeoutMs = 10000L
            // 最小显示时间（避免闪烁），暂时设置为1秒用于测试
            val minDisplayTimeMs = 1000L
            val startTime = System.currentTimeMillis()
            
            try {
                // 1. 获取 DeviceConfigViewModel（在后台执行，不阻塞 UI）
                val deviceConfigViewModel = ViewModelProvider(
                    this@SplashActivity,
                    AppViewModelFactory.createDeviceConfigViewModel(this@SplashActivity)
                )[DeviceConfigViewModel::class.java]
                
                // 2. 加载设备序列号
                deviceConfigViewModel.loadDeviceSerialNumbers()
                
                // 3. 检查网络状态并获取配置
                val hasNetwork = NetworkChecker.isNetworkAvailable(this@SplashActivity)
                
                if (hasNetwork) {
                    // 等待设备序列号加载完成（最多等待 3 秒）
                    var retryCount = 0
                    while (retryCount < 30 && deviceConfigViewModel.deviceSerialNumbers.value == null) {
                        delay(100)
                        retryCount++
                    }
                    
                    // 后台获取配置（等待结果，配置完成后立即跳转）
                    lifecycleScope.launch(Dispatchers.IO) {
                        try {
                            withTimeoutOrNull(configLoadTimeoutMs) {
                                deviceConfigViewModel.fetchConfigIfNeeded()
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("SplashActivity", "后台配置加载异常: ${e.message}", e)
                        } finally {
                            // 配置加载完成（成功或失败），确保最小显示时间后跳转
                            val elapsedTime = System.currentTimeMillis() - startTime
                            val remainingTime = minDisplayTimeMs - elapsedTime
                            if (remainingTime > 0) {
                                delay(remainingTime)
                            }
                            navigateToMain()
                        }
                    }
                } else {
                    // 没有网络，标记为失败（配置在后台继续尝试，但标记失败原因）
                    deviceConfigViewModel.setConfigLoadFailureReason(
                        DeviceConfigViewModel.ConfigLoadFailureReason.NO_NETWORK
                    )
                    // 确保最小显示时间后跳转
                    val elapsedTime = System.currentTimeMillis() - startTime
                    val remainingTime = minDisplayTimeMs - elapsedTime
                    if (remainingTime > 0) {
                        delay(remainingTime)
                    }
                    navigateToMain()
                }
            } catch (e: Exception) {
                android.util.Log.e("SplashActivity", "配置加载异常: ${e.message}", e)
                // 配置加载异常不影响跳转，继续在后台尝试
                // 如果是网络异常，标记失败原因
                if (!NetworkChecker.isNetworkAvailable(this@SplashActivity)) {
                    try {
                        val deviceConfigViewModel = ViewModelProvider(
                            this@SplashActivity,
                            AppViewModelFactory.createDeviceConfigViewModel(this@SplashActivity)
                        )[DeviceConfigViewModel::class.java]
                        deviceConfigViewModel.setConfigLoadFailureReason(
                            DeviceConfigViewModel.ConfigLoadFailureReason.NO_NETWORK
                        )
                    } catch (ex: Exception) {
                        android.util.Log.e("SplashActivity", "设置失败原因异常: ${ex.message}", ex)
                    }
                }
                // 确保最小显示时间后跳转
                val elapsedTime = System.currentTimeMillis() - startTime
                val remainingTime = minDisplayTimeMs - elapsedTime
                if (remainingTime > 0) {
                    delay(remainingTime)
                }
                navigateToMain()
            }
        }
    }

    
    /**
     * 播放一轮动画后立即跳转，配置在后台继续加载
     * 暂时注释掉，用于测试验证
     */
    // private fun startAnimationRoundListener() {
    //     lifecycleScope.launch {
    //         // 等待一轮动画播放完成
    //         delay(animationDurationMs)
    //         
    //         // 播放一轮后立即跳转，不等待配置加载完成
    //         navigateToMain()
    //     }
    // }
    
    /**
     * 跳转到主界面
     */
    private fun navigateToMain() {
        if (hasNavigated) {
            return
        }
        hasNavigated = true
        
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
