package com.nxunai.aipulsedevice

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nxunai.aipulsedevice.data.repository.DeviceRepository
import com.nxunai.aipulsedevice.ui.viewmodel.HomeViewModel
import com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel
import com.nxunai.aipulsedevice.utils.DeviceSerialNumberManager
import com.nxunai.aipulsedevice.utils.LocaleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean
/**
 * Application类
 * 在应用启动时请求设备状态并缓存
 */
class AipulseApplication : Application() {
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    
    // 配置加载状态标志（使用原子变量，线程安全）
    // 已注释：不再等待配置加载，直接显示主界面
    // @Volatile
    // var isConfigReady: Boolean = false
    //     private set
    
    // Repository实例
    val deviceRepository: DeviceRepository by lazy {
        DeviceRepository(context = this)
    }
    
    // 设备序列号管理器
    val deviceSerialNumberManager: DeviceSerialNumberManager by lazy {
        DeviceSerialNumberManager(context = this)
    }
    
    // USB 串口管理器（单例，用于自动连接）
    var usbSerialManager: com.nxunai.aipulsedevice.data.usb.UsbSerialManager? = null
    
    
    override fun onCreate() {
        super.onCreate()
        
        // 在应用启动时初始化语言（同步读取并缓存）
        runBlocking {
            LocaleHelper.initializeLanguage(this@AipulseApplication)
        }
        
        // 每次 APP 启动时，重置设备序列号检测状态（确保每次启动都重新检测）
        com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel.resetDetectionState()
        
        // 已注释：APP启动时不读取任何配置，直接渲染UI
        // 配置加载可以在需要时再执行（例如在设置页面或设备信息页面）
        
        // // 异步启动配置加载（不阻塞Application启动，后台继续加载）
        // applicationScope.launch {
        //     try {
        //         // 加载必要配置：设备序列号初始化
        //         deviceSerialNumberManager.initialize()
        //         
        //         // 配置加载完成（已注释：不再等待配置）
        //         // isConfigReady = true
        //     } catch (e: Exception) {
        //         // 即使失败也标记为完成，避免无限等待（已注释：不再等待配置）
        //         // isConfigReady = true
        //     }
        // }
        
        // // 在后台请求设备状态，失败不影响应用启动（非必要配置）
        // applicationScope.launch {
        //     try {
        //         deviceRepository.fetchDeviceStatus()
        //     } catch (e: Exception) {
        //         // 静默处理错误
        //     }
        // }
    }
    
    companion object {
        /**
         * 获取Application实例
         */
        fun get(context: Context): AipulseApplication {
            return context.applicationContext as AipulseApplication
        }
    }
}

/**
 * ViewModelFactory
 */
object AppViewModelFactory {
    fun createHomeViewModel(
        context: Context,
        deviceConfigViewModel: DeviceConfigViewModel
    ): ViewModelProvider.Factory {
        val application = AipulseApplication.get(context)
        return viewModelFactory {
            initializer {
                HomeViewModel(application.deviceRepository, deviceConfigViewModel)
            }
        }
    }
    
    fun createPulseDiagnosisViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.PulseDiagnosisViewModel(context)
            }
        }
    }
    
    fun createAcupointRecognitionViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.AcupointRecognitionViewModel(context)
            }
        }
    }
    
    fun createStatusBarViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel(context)
            }
        }
    }
    
    fun createAcupointResultViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.AcupointResultViewModel(context)
            }
        }
    }

    fun createReportViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.ReportViewModel(context)
            }
        }
    }

    fun createTongueResultViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.TongueResultViewModel(context)
            }
        }
    }

    fun createFaceResultViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.FaceResultViewModel(context)
            }
        }
    }

    fun createReportDetailsViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.ReportDetailsViewModel(context)
            }
        }
    }

    fun createUserGuideViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.UserGuideViewModel(context)
            }
        }
    }

    fun createShootExampleViewModel(context: Context): ViewModelProvider.Factory {
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.ShootExampleViewModel(context)
            }
        }
    }
    
    fun createDeviceConfigViewModel(context: Context): ViewModelProvider.Factory {
        val application = AipulseApplication.get(context)
        return viewModelFactory {
            initializer {
                com.nxunai.aipulsedevice.ui.viewmodel.DeviceConfigViewModel(
                    context = context,
                    deviceRepository = application.deviceRepository,
                    deviceSerialNumberManager = application.deviceSerialNumberManager
                )
            }
        }
    }
}

