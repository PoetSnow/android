package com.nxunai.aipulsedevice.utils

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.provider.Settings
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * 设备信息数据类
 */
data class AndroidBoardInfo(
    val androidId: String,
    val serialNumber: String?, // Android 主板 SN
    val manufacturer: String,
    val model: String,
    val brand: String,
    val device: String,
    val product: String,
    val hardware: String,
    val board: String,
    val sdkVersion: Int,
    val release: String,
    val fingerprint: String
)

/**
 * USB 设备信息数据类
 */
data class UsbDeviceInfo(
    val deviceName: String,
    val vendorId: String,
    val productId: String,
    val serialNumber: String?,
    val manufacturerName: String?,
    val productName: String?,
    val deviceClass: Int,
    val deviceSubclass: Int,
    val protocol: Int,
    val version: String
)

/**
 * 设备信息工具类
 */
object DeviceInfoHelper {
    
    /**
     * 获取 Android 主板信息
     */
    fun getAndroidBoardInfo(context: Context): AndroidBoardInfo {
        return AndroidBoardInfo(
            androidId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: "unknown",
            serialNumber = getAndroidBoardSerialNumber(), // 获取主板SN
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            brand = Build.BRAND,
            device = Build.DEVICE,
            product = Build.PRODUCT,
            hardware = Build.HARDWARE,
            board = Build.BOARD,
            sdkVersion = Build.VERSION.SDK_INT,
            release = Build.VERSION.RELEASE,
            fingerprint = Build.FINGERPRINT
        )
    }
    
    /**
     * 获取 Android 主板序列号（SN）
     * 尝试多种方式获取，优先级从高到低
     */
    fun getAndroidBoardSerialNumber(): String? {
        // 方法1: 使用 Build.getSerial() (需要 READ_PHONE_STATE 权限，Android 8.0+)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val serial = Build.getSerial()
                if (serial != Build.UNKNOWN && serial.isNotEmpty()) {
                    return serial
                }
            }
        } catch (e: SecurityException) {
            // 权限不足，继续尝试其他方法
            android.util.Log.w("DeviceInfoHelper", "无法通过 Build.getSerial() 获取SN: ${e.message}")
        } catch (e: Exception) {
            android.util.Log.w("DeviceInfoHelper", "获取SN异常: ${e.message}")
        }
        
        // 方法2: 通过系统属性获取（某些厂商可能使用）
        val systemProperties = listOf(
            "ro.serialno",           // 通用系统属性
            "ril.serialnumber",      // 某些设备使用
            "ro.boot.serialno",      // 启动时序列号
            "sys.serialnumber",      // 系统序列号
            "ro.serial",             // 简化版本
            "ro.product.serial"      // 产品序列号
        )
        
        for (property in systemProperties) {
            try {
                val process = Runtime.getRuntime().exec("getprop $property")
                val reader = BufferedReader(InputStreamReader(process.inputStream))
                val serial = reader.readLine()?.trim()
                reader.close()
                process.waitFor()
                
                if (!serial.isNullOrEmpty() && serial != "unknown" && serial != "null") {
                    return serial
                }
            } catch (e: Exception) {
                // 继续尝试下一个属性
                continue
            }
        }
        
        // 方法3: 尝试通过 Build.SERIAL (已废弃，但某些旧设备可能仍可用)
        try {
            @Suppress("DEPRECATION")
            val serial = Build.SERIAL
            if (serial != Build.UNKNOWN && serial.isNotEmpty()) {
                return serial
            }
        } catch (e: Exception) {
            // 忽略异常
        }
        
        return null
    }
    
    /**
     * 获取所有 USB 设备信息
     */
    fun getUsbDevicesInfo(context: Context): List<UsbDeviceInfo> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
            ?: return emptyList()
        
        val deviceList = usbManager.deviceList
        val usbDevices = mutableListOf<UsbDeviceInfo>()
        
        for (device in deviceList.values) {
            try {
                // 安全地处理版本号
                // device.version 在某些设备上可能是 Int 或 String 类型，需要统一处理
                val versionInt: Int = try {
                    val versionValue = device.version
                    when {
                        versionValue is Int -> {
                            // 如果是 Int 类型，直接使用
                            if (versionValue < 0) 0 else versionValue
                        }
                        versionValue is String -> {
                            // 如果是 String 类型（例如 "2.0"），需要解析
                            try {
                                // 尝试解析为浮点数，然后转换为版本号格式
                                val versionFloat = versionValue.toFloatOrNull() ?: 0f
                                val major = versionFloat.toInt()
                                val minor = ((versionFloat - major) * 10).toInt()
                                // 转换为 USB 版本号格式：高字节是主版本号，低字节是次版本号
                                (major shl 8) or minor
                            } catch (e: Exception) {
                                android.util.Log.w("DeviceInfoHelper", "解析版本号字符串失败: $versionValue", e)
                                0
                            }
                        }
                        else -> {
                            // 其他类型，尝试转换为字符串再解析
                            try {
                                val versionStr = versionValue.toString()
                                val versionFloat = versionStr.toFloatOrNull() ?: 0f
                                val major = versionFloat.toInt()
                                val minor = ((versionFloat - major) * 10).toInt()
                                (major shl 8) or minor
                            } catch (e: Exception) {
                                android.util.Log.w("DeviceInfoHelper", "转换版本号失败: $versionValue", e)
                                0
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("DeviceInfoHelper", "获取USB设备版本失败: ${e.message}", e)
                    0
                }
                
                // USB 版本号格式：高字节是主版本号，低字节是次版本号
                // 例如：0x0200 = 主版本 2，次版本 0
                val majorVersion: Int = (versionInt shr 8) and 0xFF
                val minorVersion: Int = versionInt and 0xFF
                
                val deviceInfo = UsbDeviceInfo(
                    deviceName = try { device.deviceName ?: "unknown" } catch (e: Exception) { "unknown" },
                    vendorId = String.format("0x%04X", device.vendorId),
                    productId = String.format("0x%04X", device.productId),
                    serialNumber = try { device.serialNumber } catch (e: Exception) { null },
                    manufacturerName = try { device.manufacturerName } catch (e: Exception) { null },
                    productName = try { device.productName } catch (e: Exception) { null },
                    deviceClass = device.deviceClass,
                    deviceSubclass = device.deviceSubclass,
                    protocol = device.deviceProtocol,
                    version = String.format("%d.%d", majorVersion, minorVersion)
                )
                usbDevices.add(deviceInfo)
            } catch (e: Exception) {
                android.util.Log.e("DeviceInfoHelper", "处理USB设备信息失败: ${e.message}", e)
                // 继续处理下一个设备，不中断整个流程
                continue
            }
        }
        
        return usbDevices
    }
    
    /**
     * 获取设备唯一标识符（使用 Android ID）
     */
    fun getDeviceUniqueId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"
    }
    
    /**
     * 获取 USB 设备类名称
     */
    fun getUsbDeviceClassName(deviceClass: Int): String {
        // USB 设备类常量值（根据 USB 规范）
        return when (deviceClass) {
            0x00 -> "Per Interface"  // USB_CLASS_PER_INTERFACE
            0x01 -> "Audio"  // USB_CLASS_AUDIO
            0x02 -> "Communications"  // USB_CLASS_COMM
            0x03 -> "HID (Human Interface Device)"  // USB_CLASS_HID
            0x05 -> "Physical"  // USB_CLASS_PHYSICA
            0x06 -> "Image"  // USB_CLASS_IMAGE
            0x07 -> "Printer"  // USB_CLASS_PRINTER
            0x08 -> "Mass Storage"  // USB_CLASS_MASS_STORAGE
            0x09 -> "Hub"  // USB_CLASS_HUB
            0x0A -> "CDC Data"  // USB_CLASS_CDC_DATA
            0x0B -> "Smart Card"  // USB_CLASS_CSCID
            0x0D -> "Content Security"  // USB_CLASS_CONTENT_SEC
            0x0E -> "Video"  // USB_CLASS_VIDEO
            0xE0 -> "Wireless Controller"  // USB_CLASS_WIRELESS_CONTROLLER
            0xEF -> "Miscellaneous"  // USB_CLASS_MISC
            0xFE -> "Application Specific"  // USB_CLASS_APP_SPEC
            0xFF -> "Vendor Specific"  // USB_CLASS_VENDOR_SPEC
            else -> "Unknown (0x${String.format("%02X", deviceClass)})"
        }
    }
}

