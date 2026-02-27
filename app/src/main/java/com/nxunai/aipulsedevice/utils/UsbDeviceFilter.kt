package com.nxunai.aipulsedevice.utils

import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbConstants

/**
 * USB 设备过滤器工具类
 * 用于统一管理 USB 设备的过滤逻辑，确保摄像头和传感器完全隔离
 */
object UsbDeviceFilter {
    /**
     * 传感器设备的 Vendor ID
     */
    const val SENSOR_VID = 0x0483
    
    /**
     * 传感器设备的 Product ID
     */
    const val SENSOR_PID = 0x5740
    
    /**
     * 检查是否是传感器设备
     * @param device USB 设备
     * @return true 如果是传感器设备，false 否则
     */
    fun isSensorDevice(device: UsbDevice?): Boolean {
        if (device == null) return false
        return device.vendorId == SENSOR_VID && device.productId == SENSOR_PID
    }
    
    /**
     * 检查是否是 USB 摄像头设备
     * @param device USB 设备
     * @return true 如果是 USB 摄像头设备，false 否则
     */
    fun isUsbCamera(device: UsbDevice?): Boolean {
        if (device == null) return false
        
        // 首先排除传感器设备
        if (isSensorDevice(device)) {
            return false
        }
        
        // 检查设备类是否为视频类
        if (device.deviceClass == UsbConstants.USB_CLASS_VIDEO ||
            device.deviceSubclass == UsbConstants.USB_CLASS_VIDEO) {
            return true
        }
        
        // 检查接口类是否为视频类
        val interfaceCount = device.interfaceCount
        for (i in 0 until interfaceCount) {
            val intf = device.getInterface(i)
            if (intf.interfaceClass == UsbConstants.USB_CLASS_VIDEO) {
                return true
            }
        }
        
        return false
    }
    
    /**
     * 检查两个设备是否是同一个设备（通过 VID/PID 匹配）
     * 使用 VID/PID 而不是 deviceId，因为系统重新枚举时 deviceId 可能会变化
     * 
     * @param device1 第一个设备
     * @param device2 第二个设备
     * @return true 如果是同一个设备，false 否则
     */
    fun isSameDevice(device1: UsbDevice?, device2: UsbDevice?): Boolean {
        if (device1 == null || device2 == null) return false
        return device1.vendorId == device2.vendorId && device1.productId == device2.productId
    }
    
    /**
     * 过滤设备列表，只返回 USB 摄像头设备
     * @param devices 设备列表
     * @return 过滤后的摄像头设备列表
     */
    fun filterCameraDevices(devices: Collection<UsbDevice>): List<UsbDevice> {
        return devices.filter { isUsbCamera(it) }
    }
    
    /**
     * 过滤设备列表，只返回传感器设备
     * @param devices 设备列表
     * @return 过滤后的传感器设备列表
     */
    fun filterSensorDevices(devices: Collection<UsbDevice>): List<UsbDevice> {
        return devices.filter { isSensorDevice(it) }
    }
}
