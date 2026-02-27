package com.nxunai.aipulsedevice.ui.viewmodel

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.herohan.uvcapp.ICameraHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 摄像头管理器 ViewModel
 * 统一管理 USB 摄像头的生命周期和状态
 */
class CameraManagerViewModel : ViewModel() {
    
    data class CameraState(
        val isInitialized: Boolean = false,
        val hasCamera: Boolean = false,
        val isLoading: Boolean = false,
        val isPreviewing: Boolean = false,
        val error: String? = null,
        val currentDevice: UsbDevice? = null
    )
    
    private val _cameraState = MutableStateFlow(CameraState())
    val cameraState: StateFlow<CameraState> = _cameraState.asStateFlow()
    
    /**
     * 更新摄像头状态
     */
    fun updateState(
        isInitialized: Boolean = _cameraState.value.isInitialized,
        hasCamera: Boolean = _cameraState.value.hasCamera,
        isLoading: Boolean = _cameraState.value.isLoading,
        isPreviewing: Boolean = _cameraState.value.isPreviewing,
        error: String? = _cameraState.value.error,
        currentDevice: UsbDevice? = _cameraState.value.currentDevice
    ) {
        val oldState = _cameraState.value
        val newState = CameraState(
            isInitialized = isInitialized,
            hasCamera = hasCamera,
            isLoading = isLoading,
            isPreviewing = isPreviewing,
            error = error,
            currentDevice = currentDevice
        )
        
        _cameraState.value = newState
    }
    
    /**
     * 设置错误信息
     */
    fun setError(error: String?) {
        _cameraState.value = _cameraState.value.copy(error = error)
    }
    
    /**
     * 清除错误
     */
    fun clearError() {
        _cameraState.value = _cameraState.value.copy(error = null)
    }
}
