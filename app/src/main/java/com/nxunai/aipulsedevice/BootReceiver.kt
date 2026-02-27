package com.nxunai.aipulsedevice

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 开机启动广播接收器
 * 在设备开机完成后自动启动应用
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("BootReceiver", "收到广播: $action")
        
        // 支持多种开机广播
        if (action == Intent.ACTION_BOOT_COMPLETED || 
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON") {
            
            Log.d("BootReceiver", "检测到开机完成广播")
            
            // 检查应用安装位置
            val appInfo = try {
                context.packageManager.getApplicationInfo(context.packageName, 0)
            } catch (e: Exception) {
                Log.e("BootReceiver", "获取应用信息失败: ${e.message}", e)
                null
            }
            
            if (appInfo != null) {
                val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val isUpdatedSystemApp = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                val sourceDir = appInfo.sourceDir

            }
            
            // ========== 暂时注释：避免应用已启动后重复启动 SplashActivity ==========
            // 问题：应用作为 Launcher 已启动后，系统延迟发送 BOOT_COMPLETED 广播，
            // 导致 BootReceiver 再次启动 SplashActivity，造成启动页显示两次
            // 解决方案：检查应用是否已在运行，或暂时注释此段代码
            
            // 使用协程在后台线程异步执行延迟和启动操作，不占用主线程
            // 使用 SupervisorJob 确保即使子协程失败也不会影响其他协程
            // val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            // scope.launch {
            //     try {
            //         // 延迟一小段时间，确保系统完全启动（在后台线程执行）
            //         delay(2000)
            //
            //
            //         // 开机启动也必须先进入启动页，避免直接进入首页导致启动页看不到
            //         val splashIntent = Intent(context, SplashActivity::class.java)
            //         splashIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            //         splashIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            //         splashIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            //         // startActivity 可以在任何线程执行，Android 系统会处理
            //         context.startActivity(splashIntent)
            //     } catch (e: Exception) {
            //         Log.e("BootReceiver", "启动SplashActivity失败: ${e.message}", e)
            //         e.printStackTrace()
            //     }
            // }
        }
    }
}

