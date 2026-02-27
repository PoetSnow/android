package com.nxunai.aipulsedevice.data.usb

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbManager
import android.media.Image
import android.media.ImageReader
import android.util.Log
import android.view.Surface
import android.os.Handler
import android.os.Looper
import com.nxunai.aipulsedevice.utils.UsbDeviceFilter
import com.serenegiant.usb.UVCParam
import com.serenegiant.usb.UVCCamera
import com.serenegiant.usb.USBMonitor
import com.herohan.uvcapp.IImageCapture
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

/**
 * 直接 USB 摄像头管理器
 * 完全自己掌控 USB lifecycle，不使用 USBMonitor
 * libuvc 只负责 stream（视频流）
 * USB 拔插完全由应用自己决定
 */
class DirectUvcCameraManager(private val context: Context) {
    private val TAG = "DirectUvcCameraManager"
    
    // 统一设置目标帧率为 30fps
    private val TARGET_FPS = 30
    
    private val usbManager: UsbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    
    // 创建一个最小化的 USBMonitor 实例，仅用于创建 UsbControlBlock，不启动任何监听
    private val minimalUsbMonitor: USBMonitor by lazy {
        // 创建一个空的监听器，不执行任何操作
        val emptyListener = object : USBMonitor.OnDeviceConnectListener {
            override fun onAttach(device: UsbDevice) {}
            override fun onDetach(device: UsbDevice) {}
            override fun onDeviceOpen(device: UsbDevice, ctrlBlock: USBMonitor.UsbControlBlock, createNew: Boolean) {}
            override fun onDeviceClose(device: UsbDevice, ctrlBlock: USBMonitor.UsbControlBlock) {}
            override fun onCancel(device: UsbDevice) {}
        }
        USBMonitor(context, emptyListener, Handler(Looper.getMainLooper()))
    }
    
    // 当前打开的摄像头
    private var currentCamera: UVCCamera? = null
    private var currentDevice: UsbDevice? = null
    private var currentConnection: UsbDeviceConnection? = null
    private var currentControlBlock: USBMonitor.UsbControlBlock? = null
    
    // 预览 Surface（用于拍照后恢复预览）
    private var previewSurface: Surface? = null
    
    // ImageReader 用于拍照
    private var imageReader: ImageReader? = null
    
    // 摄像头状态回调
    var onCameraOpened: ((UsbDevice) -> Unit)? = null
    var onCameraClosed: ((UsbDevice) -> Unit)? = null
    var onError: ((UsbDevice, Exception) -> Unit)? = null
    
    /**
     * 检查设备是否是 USB 摄像头
     */
    fun isUsbCamera(device: UsbDevice?): Boolean {
        return UsbDeviceFilter.isUsbCamera(device)
    }
    
    /**
     * 获取所有 USB 摄像头设备列表
     */
    fun getCameraDeviceList(): List<UsbDevice> {
        val allDevices = usbManager.deviceList.values
        return UsbDeviceFilter.filterCameraDevices(allDevices)
    }
    
    /**
     * 打开 USB 摄像头
     * @param device USB 设备
     * @param surface 预览 Surface
     * @return true 如果成功打开，false 否则
     */
    fun openCamera(device: UsbDevice, surface: Surface? = null): Boolean {
        if (currentCamera != null && currentDevice != null) {
            if (UsbDeviceFilter.isSameDevice(currentDevice, device)) {
                return true
            } else {
                closeCamera()
            }
        }
        
        try {
            val controlBlock = createUsbControlBlock(device)
            if (controlBlock == null) {
                Log.e(TAG, "无法创建 UsbControlBlock: ${device.deviceName}")
                onError?.invoke(device, Exception("无法创建 UsbControlBlock"))
                return false
            }
            
            controlBlock.open()
            val camera = UVCCamera(UVCParam())
            val result = camera.open(controlBlock)
            if (result != 0) {
                Log.e(TAG, "打开摄像头失败: result=$result, device=${device.deviceName}")
                controlBlock.close()
                onError?.invoke(device, Exception("打开摄像头失败: result=$result"))
                return false
            }
            
            val supportedSizes = camera.supportedSizeList
            val previewSize = selectBestPreviewSize(supportedSizes)
            if (previewSize != null) {
                try {
                    camera.setPreviewSize(previewSize)
                } catch (e: Exception) {
                    Log.e(TAG, "设置预览大小异常", e)
                    throw e
                }
            } else {
                try {
                    camera.setPreviewSize(640, 480)
                } catch (e: Exception) {
                    try {
                        camera.setPreviewSize(320, 240)
                    } catch (e2: Exception) {
                        Log.e(TAG, "无法设置预览大小", e2)
                        throw e2
                    }
                }
            }
            
            currentCamera = camera
            currentDevice = device
            currentConnection = controlBlock.connection
            currentControlBlock = controlBlock
            
            if (surface != null) {
                try {
                    camera.setPreviewDisplay(surface)
                    camera.startPreview()
                } catch (e: Exception) {
                    Log.e(TAG, "开始预览异常", e)
                    throw e
                }
            }
            
            onCameraOpened?.invoke(device)
            return true
            
        } catch (e: Exception) {
            Log.e(TAG, "打开摄像头失败: ${device.deviceName}", e)
            onError?.invoke(device, e)
            currentControlBlock?.close()
            currentControlBlock = null
            currentConnection = null
            currentCamera = null
            currentDevice = null
            return false
        }
    }
    
    /**
     * 选择最佳预览尺寸（优先匹配 1920x1080@30fps）
     * @param supportedSizes 支持的尺寸列表
     * @param targetWidth 目标宽度（默认 1920）
     * @param targetHeight 目标高度（默认 1080）
     * @return 选中的尺寸，如果列表为空则返回 null
     */
    private fun selectBestPreviewSize(
        supportedSizes: List<com.serenegiant.usb.Size>?,
        targetWidth: Int = 1920,
        targetHeight: Int = 1080
    ): com.serenegiant.usb.Size? {
        if (supportedSizes == null || supportedSizes.isEmpty()) {
            return null
        }
        
        // 优先查找：精确匹配分辨率 + 30fps
        var selectedSize = supportedSizes.find { 
            it.width == targetWidth && it.height == targetHeight && it.fps == TARGET_FPS 
        }
        
        if (selectedSize == null) {
            // 降级：只匹配分辨率，选择最接近 30fps 的
            val sameResolutionSizes = supportedSizes.filter { 
                it.width == targetWidth && it.height == targetHeight 
            }
            if (sameResolutionSizes.isNotEmpty()) {
                selectedSize = sameResolutionSizes.minByOrNull { 
                    kotlin.math.abs(it.fps - TARGET_FPS) 
                }
            } else {
                // 最终降级：使用第一个支持的尺寸
                selectedSize = supportedSizes[0]
            }
        }
        
        return selectedSize
    }
    
    /**
     * 创建 UsbControlBlock
     * 使用反射来访问 USBMonitor 的私有方法
     */
    private fun createUsbControlBlock(device: UsbDevice): USBMonitor.UsbControlBlock? {
        return try {
            val constructor = USBMonitor.UsbControlBlock::class.java.getDeclaredConstructor(
                USBMonitor::class.java,
                UsbDevice::class.java
            )
            constructor.isAccessible = true
            constructor.newInstance(minimalUsbMonitor, device) as USBMonitor.UsbControlBlock
        } catch (e: Exception) {
            Log.e(TAG, "创建 UsbControlBlock 失败", e)
            null
        }
    }
    
    /**
     * 关闭摄像头
     */
    fun closeCamera() {
        val device = currentDevice
        currentDevice = null
        
        try {
            imageReader?.close()
            imageReader = null
            previewSurface = null
            
            currentCamera?.let { camera ->
                try {
                    camera.stopPreview()
                } catch (e: Exception) {
                    Log.w(TAG, "停止预览失败", e)
                }
                try {
                    camera.close()
                } catch (e: Exception) {
                    Log.w(TAG, "关闭摄像头失败", e)
                }
            }
            
            currentControlBlock?.let { block ->
                try {
                    block.close()
                } catch (e: Exception) {
                    Log.w(TAG, "关闭 UsbControlBlock 失败", e)
                }
            }
            
        } finally {
            currentCamera = null
            currentConnection = null
            currentControlBlock = null
            
            if (device != null) {
                onCameraClosed?.invoke(device)
            }
        }
    }
    
    /**
     * 开始预览
     * 使用 setPreviewDisplay + startPreview，而不是 startCapture
     */
    fun startPreview(surface: Surface) {
        currentCamera?.let { camera ->
            try {
                previewSurface = surface
                
                val currentSize = camera.previewSize
                if (currentSize == null) {
                    val supportedSizes = camera.supportedSizeList
                    val previewSize = selectBestPreviewSize(supportedSizes)
                    if (previewSize != null) {
                        try {
                            camera.setPreviewSize(previewSize)
                        } catch (e: Exception) {
                            Log.e(TAG, "设置预览大小失败", e)
                            throw e
                        }
                    } else {
                        try {
                            camera.setPreviewSize(640, 480)
                        } catch (e: Exception) {
                            Log.e(TAG, "设置默认预览大小失败", e)
                            throw e
                        }
                    }
                }
                
                camera.setPreviewDisplay(surface)
                camera.startPreview()
            } catch (e: Exception) {
                Log.e(TAG, "开始预览失败", e)
                onError?.invoke(currentDevice ?: return, e)
            }
        } ?: run {
            Log.w(TAG, "摄像头未打开，无法开始预览")
        }
    }
    
    /**
     * 停止预览
     */
    fun stopPreview() {
        currentCamera?.let { camera ->
            try {
                camera.stopPreview()
                previewSurface = null
            } catch (e: Exception) {
                Log.e(TAG, "停止预览失败", e)
            }
        }
    }
    
    /**
     * 检查摄像头是否已打开
     */
    fun isCameraOpened(): Boolean {
        return currentCamera != null && currentDevice != null
    }
    
    /**
     * 获取当前设备
     */
    fun getCurrentDevice(): UsbDevice? {
        return currentDevice
    }
    
    /**
     * 拍照
     * @param outputStream 输出流，用于接收图片数据
     * @param callback 回调函数
     */
    fun takePicture(
        outputStream: java.io.OutputStream,
        callback: IImageCapture.OnImageCaptureCallback
    ) {
        val camera = currentCamera
        val device = currentDevice
        
        if (camera == null || device == null) {
            Log.e(TAG, "摄像头未打开，无法拍照")
            callback.onError(
                IImageCapture.ERROR_INVALID_CAMERA,
                "摄像头未打开",
                IllegalStateException("摄像头未打开")
            )
            return
        }
        
        val currentPreviewSize = camera.previewSize
        if (currentPreviewSize == null) {
            Log.e(TAG, "预览大小未设置，无法拍照")
            callback.onError(
                IImageCapture.ERROR_INVALID_CAMERA,
                "预览大小未设置",
                IllegalStateException("预览大小未设置")
            )
            return
        }
        
        val supportedSizes = camera.supportedSizeList
        var captureSize = currentPreviewSize
        
        val targetSize = selectBestPreviewSize(supportedSizes)
        if (targetSize != null) {
            captureSize = targetSize
        }
        
        val width = captureSize.width
        val height = captureSize.height
        
        val needSwitchResolution = currentPreviewSize.width != width || currentPreviewSize.height != height
        var originalPreviewSurface: Surface? = null
        
        if (needSwitchResolution) {
            originalPreviewSurface = previewSurface
        }
        
        try {
            // 创建 ImageReader
            if (imageReader != null) {
                imageReader?.close()
            }
            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1)
            val reader = imageReader!!
            
            reader.setOnImageAvailableListener({ reader ->
                var image: Image? = null
                try {
                    image = reader.acquireLatestImage()
                    if (image != null) {
                        val planes = image.planes
                        if (planes.isNotEmpty()) {
                            val plane = planes[0]
                            val buffer = plane.buffer
                            val pixelStride = plane.pixelStride
                            val rowStride = plane.rowStride
                            val rowPadding = rowStride - pixelStride * width
                            
                            val bmp = Bitmap.createBitmap(
                                width + rowPadding / pixelStride,
                                height,
                                Bitmap.Config.ARGB_8888
                            )
                            bmp.copyPixelsFromBuffer(buffer)
                            
                            val finalBitmap = if (rowPadding > 0) {
                                Bitmap.createBitmap(bmp, 0, 0, width, height)
                            } else {
                                bmp
                            }
                            
                            val jpegQuality = 95
                            val jpegStream = ByteArrayOutputStream()
                            finalBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, jpegStream)
                            val jpegBytes = jpegStream.toByteArray()
                            
                            outputStream.write(jpegBytes)
                            outputStream.flush()
                            
                            val outputFileResults = try {
                                val innerClass = Class.forName("com.herohan.uvcapp.IImageCapture\$OutputFileResults")
                                val constructor = innerClass.getDeclaredConstructor(android.net.Uri::class.java)
                                constructor.isAccessible = true
                                constructor.newInstance(null as android.net.Uri?) as IImageCapture.OutputFileResults
                            } catch (e: Exception) {
                                try {
                                    val kClass = IImageCapture.OutputFileResults::class
                                    val constructor = kClass.java.getDeclaredConstructor(android.net.Uri::class.java)
                                    constructor.isAccessible = true
                                    constructor.newInstance(null as android.net.Uri?) as IImageCapture.OutputFileResults
                                } catch (e2: Exception) {
                                    Log.e(TAG, "创建 OutputFileResults 失败", e2)
                                    throw IllegalStateException("无法创建 OutputFileResults 对象", e2)
                                }
                            }
                            callback.onImageSaved(outputFileResults)
                            
                            finalBitmap.recycle()
                            if (finalBitmap != bmp) {
                                bmp.recycle()
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "处理图像数据失败", e)
                    callback.onError(
                        IImageCapture.ERROR_CAPTURE_FAILED,
                        "处理图像数据失败: ${e.message}",
                        e
                    )
                } finally {
                    image?.close()
                    reader.setOnImageAvailableListener(null, null)
                    imageReader?.close()
                    imageReader = null
                    
                    if (needSwitchResolution && originalPreviewSurface != null && currentPreviewSize != null) {
                        try {
                            camera.stopPreview()
                            camera.setPreviewSize(currentPreviewSize)
                            camera.setPreviewDisplay(originalPreviewSurface)
                            camera.startPreview()
                        } catch (e: Exception) {
                            Log.e(TAG, "恢复预览失败", e)
                        }
                    } else {
                        previewSurface?.let { surface ->
                            try {
                                camera.setPreviewDisplay(surface)
                                camera.startPreview()
                            } catch (e: Exception) {
                                Log.e(TAG, "恢复预览失败", e)
                            }
                        }
                    }
                }
            }, Handler(Looper.getMainLooper()))
            
            if (needSwitchResolution) {
                try {
                    camera.stopPreview()
                    camera.setPreviewSize(captureSize)
                } catch (e: Exception) {
                    Log.e(TAG, "切换分辨率失败", e)
                    callback.onError(
                        IImageCapture.ERROR_CAPTURE_FAILED,
                        "切换分辨率失败: ${e.message}",
                        e
                    )
                    return
                }
            }
            
            camera.setPreviewDisplay(reader.surface)
            if (needSwitchResolution) {
                camera.startPreview()
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "拍照异常", e)
            callback.onError(
                IImageCapture.ERROR_UNKNOWN,
                "拍照异常: ${e.message}",
                e
            )
        }
    }
    
    /**
     * 释放所有资源
     */
    fun release() {
        closeCamera()
        
        // 释放 ImageReader
        imageReader?.close()
        imageReader = null
        
        // 销毁最小化的 USBMonitor
        try {
            minimalUsbMonitor.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "销毁 USBMonitor 失败", e)
        }
    }
}
