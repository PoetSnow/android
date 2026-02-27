package com.nxunai.aipulsedevice.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * APK 下载和安装工具类
 */
object ApkInstaller {
    private const val FILE_PROVIDER_AUTHORITY = "com.nxunai.aipulsedevice.fileprovider"
    
    /**
     * 下载 APK 文件
     * @param context Context
     * @param downloadUrl 下载链接
     * @param onProgress 下载进度回调 (0-100)
     * @return 下载的文件，如果失败返回null
     */
    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: ((Int) -> Unit)? = null
    ): File? = withContext(Dispatchers.IO) {
        try {
            val url = URL(downloadUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            connection.connect()
            
            val contentLength = connection.contentLength.toLong() // 转换为 Long 避免溢出
            val inputStream: InputStream = connection.inputStream
            
            // 创建下载目录
            val downloadDir = File(context.getExternalFilesDir(null), "downloads")
            if (!downloadDir.exists()) {
                downloadDir.mkdirs()
            }
            
            // 创建临时文件
            val apkFile = File(downloadDir, "update.apk")
            if (apkFile.exists()) {
                apkFile.delete()
            }
            
            val outputStream = FileOutputStream(apkFile)
            // 增大缓冲区到64KB，提高下载速度
            val buffer = ByteArray(64 * 1024) // 64KB 缓冲区
            var totalBytesRead: Long = 0 // 使用 Long 避免溢出
            var bytesRead: Int
            var lastProgress = -1 // 上次更新的进度值（整数百分比）
            var lastProgressDecimal = -1.0 // 上次更新的进度值（小数，用于更精确的更新）
            var lastUpdateTime = System.currentTimeMillis() // 上次更新的时间
            
            // 初始进度为0
            if (contentLength > 0) {
                onProgress?.invoke(0)
            }
            
            // 更新间隔：每100ms更新一次，确保进度条流畅
            val updateInterval = 100L // 100毫秒
            
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalBytesRead += bytesRead
                
                // 只有当 contentLength > 0 时才计算进度
                if (contentLength > 0) {
                    val currentTime = System.currentTimeMillis()
                    // 计算精确的进度（保留小数）
                    val progressDecimal = (totalBytesRead * 100.0 / contentLength).coerceIn(0.0, 100.0)
                    // 整数进度（用于显示）
                    val progress = progressDecimal.toInt().coerceIn(0, 100)
                    
                    // 更新策略：
                    // 1. 如果整数百分比变化了，立即更新
                    // 2. 如果时间间隔达到100ms，也更新（即使百分比没变，也能看到进度条在动）
                    val timeSinceLastUpdate = currentTime - lastUpdateTime
                    val shouldUpdate = progress != lastProgress || 
                                      timeSinceLastUpdate >= updateInterval ||
                                      (progressDecimal - lastProgressDecimal) >= 0.1 // 每0.1%也更新
                    
                    if (shouldUpdate) {
                        lastProgress = progress
                        lastProgressDecimal = progressDecimal
                        lastUpdateTime = currentTime
                        onProgress?.invoke(progress)
                    }
                }
            }
            
            // 下载完成后，确保进度为100%
            if (contentLength > 0) {
                onProgress?.invoke(100)
            }
            
            outputStream.close()
            inputStream.close()
            connection.disconnect()
            
            apkFile
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 安装 APK 文件
     * @param context Context
     * @param apkFile APK 文件
     */
    fun installApk(context: Context, apkFile: File) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    // Android 7.0 及以上使用 FileProvider
                    val apkUri = FileProvider.getUriForFile(
                        context,
                        FILE_PROVIDER_AUTHORITY,
                        apkFile
                    )
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    // Android 7.0 以下直接使用 file://
                    setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive")
                }
            }
            
            context.startActivity(intent)
        } catch (e: Exception) {
            // 安装失败，静默处理
        }
    }
}
