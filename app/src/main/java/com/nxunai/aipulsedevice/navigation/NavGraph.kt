package com.nxunai.aipulsedevice.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nxunai.aipulsedevice.ui.screen.AcupointRecognitionScreen
import com.nxunai.aipulsedevice.ui.screen.AcupointResultScreen
import com.nxunai.aipulsedevice.ui.screen.HomeScreen
import com.nxunai.aipulsedevice.ui.screen.PhotoViewScreen
import com.nxunai.aipulsedevice.ui.screen.PulseDiagnosisScreen
import com.nxunai.aipulsedevice.ui.screen.PulseDiagnosisResultScreen
import com.nxunai.aipulsedevice.ui.screen.ReportScreen
import com.nxunai.aipulsedevice.ui.screen.SettingsScreen
import com.nxunai.aipulsedevice.ui.screen.TongueDiagnosisScreen
import com.nxunai.aipulsedevice.ui.screen.TongueDiagnosisResultScreen
import com.nxunai.aipulsedevice.ui.screen.FaceDiagnosisScreen
import com.nxunai.aipulsedevice.ui.screen.FaceDiagnosisResultScreen
import com.nxunai.aipulsedevice.ui.screen.FaceQuestionScreen
import com.nxunai.aipulsedevice.ui.screen.ReportDetailsScreen
import com.nxunai.aipulsedevice.ui.screen.UserGuideScreen
import com.nxunai.aipulsedevice.ui.screen.ShootExampleScreen
import com.nxunai.aipulsedevice.ui.viewmodel.StatusBarViewModel
import com.nxunai.aipulsedevice.utils.LocaleHelper
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * 导航图配置
 */
fun NavGraphBuilder.setupNavigation(
    navController: NavController,
    statusBarViewModel: StatusBarViewModel,
    onLanguageChanged: ((LocaleHelper.Language) -> Unit)? = null
) {
    composable(
        route = NavRoutes.Home.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        HomeScreen(
            statusBarViewModel = statusBarViewModel,
            onTongueDiagnosisClick = {
                navController.navigate(NavRoutes.TongueDiagnosis.route)
            },
            onFaceDiagnosisClick = {
                navController.navigate(NavRoutes.FaceDiagnosis.route)
            },
            onAcupointRecognitionClick = {
                navController.navigate(NavRoutes.AcupointRecognition.route)
            },
            onPulseDiagnosisClick = {
                navController.navigate(NavRoutes.PulseDiagnosis.route)
            },
            onSettingsClick = {
                navController.navigate(NavRoutes.Settings.route)
            },
            onReportClick = {
                navController.navigate(NavRoutes.Report.route)
            },
            onUserGuideClick = {
                navController.navigate(NavRoutes.UserGuide.route)
            }
        )
    }

    composable(
        route = NavRoutes.PulseDiagnosis.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        PulseDiagnosisScreen(
            statusBarViewModel = statusBarViewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onBackHomeClick = {
                // 返回首页，清除所有返回栈
                navController.popBackStack(NavRoutes.Home.route, inclusive = false)
            },
            onViewResultClick = { appointNo ->
                // 使用appointNo创建导航路由并导航
                try {
                    val route = NavRoutes.PulseDiagnosisResult.createRoute(appointNo)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到结果页面失败: ${e.message}", e)
                }
            }
        )
    }

    composable(
        route = NavRoutes.PulseDiagnosisResult.route,
        arguments = listOf(
            navArgument("appointNo") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedAppointNo = backStackEntry.arguments?.getString("appointNo") ?: ""
        val appointNo = try {
            java.net.URLDecoder.decode(encodedAppointNo, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedAppointNo
        }
        PulseDiagnosisResultScreen(
            appointNo = appointNo,
            onBackClick = {
                navController.popBackStack()
            }
        )
    }

    composable(
        route = NavRoutes.FaceDiagnosisResult.route,
        arguments = listOf(
            navArgument("faceId") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedFaceId = backStackEntry.arguments?.getString("faceId") ?: ""
        val faceId = try {
            java.net.URLDecoder.decode(encodedFaceId, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedFaceId
        }
        FaceDiagnosisResultScreen(
            faceId = faceId,
            onBackClick = {
                navController.popBackStack()
            }
        )
    }

    composable(
        route = NavRoutes.Report.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        ReportScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onViewAcupointResultClick = { appointNo ->
                // 使用appointNo创建导航路由并导航到 AcupointResultScreen
                try {
                    val route = NavRoutes.AcupointResult.createRoute(appointNo)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到穴位结果页面失败: ${e.message}", e)
                }
            },
            onViewPulseResultClick = { appointNo ->
                // 使用appointNo创建导航路由并导航到 PulseDiagnosisResultScreen
                try {
                    val route = NavRoutes.PulseDiagnosisResult.createRoute(appointNo)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到脉诊结果页面失败: ${e.message}", e)
                }
            },
            onViewTongueResultClick = { appointNo ->
                // 使用appointNo创建导航路由并导航到 TongueDiagnosisResultScreen
                try {
                    val route = NavRoutes.TongueDiagnosisResult.createRoute(appointNo)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到舌诊结果页面失败: ${e.message}", e)
                }
            },
            onViewFaceResultClick = { faceId ->
                // 使用faceId创建导航路由并导航到 FaceDiagnosisResultScreen
                try {
                    val route = NavRoutes.FaceDiagnosisResult.createRoute(faceId)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到面诊结果页面失败: ${e.message}", e)
                }
            },
            onViewReportDetailClick = { repId ->
                // 使用repId创建导航路由并导航到 ReportDetailsScreen
                try {
                    val route = NavRoutes.ReportDetails.createRoute(repId)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到报告详情页面失败: ${e.message}", e)
                }
            }
        )
    }

    composable(
        route = NavRoutes.Settings.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        SettingsScreen(
            statusBarViewModel = statusBarViewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onBackHomeClick = {
                // 返回首页，清除所有返回栈
                navController.popBackStack(NavRoutes.Home.route, inclusive = false)
            },
            onLanguageChanged = onLanguageChanged
        )
    }

    composable(
        route = NavRoutes.UserGuide.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        UserGuideScreen(
            statusBarViewModel = statusBarViewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onBackHomeClick = {
                // 返回首页，清除所有返回栈
                navController.popBackStack(NavRoutes.Home.route, inclusive = false)
            }
        )
    }

    composable(
        route = NavRoutes.TongueDiagnosis.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        TongueDiagnosisScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onBackHomeClick = {
                // 返回首页，清除所有返回栈
                navController.popBackStack(NavRoutes.Home.route, inclusive = false)
            },
            onPhotoTaken = { photoPathsString ->
                // 舌诊照片处理：跳转到预览页面
                try {
                    // photoPathsString 是用逗号分隔的多张照片路径
                    val photoPaths = photoPathsString.split(",").filter { it.isNotBlank() }
                    if (photoPaths.isNotEmpty()) {
                        val route = NavRoutes.TonguePhotoView.createRoute(photoPaths)
                        navController.navigate(route)
                    }
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到舌诊预览页面失败: ${e.message}", e)
                }
            },
            onShootExampleClick = { exampleType ->
                try {
                    val route = NavRoutes.ShootExample.createRoute(exampleType)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到拍摄示例页面失败: ${e.message}", e)
                }
            }
        )
    }

    composable(
        route = NavRoutes.FaceDiagnosis.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        FaceDiagnosisScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onBackHomeClick = {
                // 返回首页，清除所有返回栈
                navController.popBackStack(NavRoutes.Home.route, inclusive = false)
            },
            onPhotoTaken = { photoPathsString ->
                // 面诊照片处理：跳转到预览页面
                try {
                    // photoPathsString 格式：front:path|left:path|right:path（使用明确的类型标识）
                    // 如果某张照片被跳过，对应位置为 left: 或 right:（没有路径）
                    // 保持原始格式，以便 PhotoViewScreen 和 ViewModel 知道照片类型和顺序
                    val route = NavRoutes.PhotoView.createRoute(
                        photoPath = photoPathsString, // 传递原始格式（带类型标识）
                        diagnosisMode = "FACE",
                        acupointId = null
                    )
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到面诊预览页面失败: ${e.message}", e)
                }
            },
            onShootExampleClick = { exampleType ->
                try {
                    val route = NavRoutes.ShootExample.createRoute(exampleType)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到拍摄示例页面失败: ${e.message}", e)
                }
            }
        )
    }

    composable(
        route = NavRoutes.TongueDiagnosisResult.route,
        arguments = listOf(
            navArgument("appointNo") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedAppointNo = backStackEntry.arguments?.getString("appointNo") ?: ""
        val appointNo = try {
            java.net.URLDecoder.decode(encodedAppointNo, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedAppointNo
        }
        TongueDiagnosisResultScreen(
            appointNo = appointNo,
            onBackClick = {
                navController.popBackStack()
            }
        )
    }

    composable(
        route = NavRoutes.ReportDetails.route,
        arguments = listOf(
            navArgument("repId") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedRepId = backStackEntry.arguments?.getString("repId") ?: ""
        val repId = try {
            java.net.URLDecoder.decode(encodedRepId, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedRepId
        }
        ReportDetailsScreen(
            repId = repId,
            onBackClick = {
                navController.popBackStack()
            }
        )
    }

    composable(
        route = NavRoutes.AcupointRecognition.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        AcupointRecognitionScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onBackHomeClick = {
                // 返回首页，清除所有返回栈
                navController.popBackStack(NavRoutes.Home.route, inclusive = false)
            },
            onPhotoTaken = { photoPath, acupointId ->
                try {
                    val route = NavRoutes.PhotoView.createRoute(
                        photoPath = photoPath,
                        diagnosisMode = "ACUPOINT",
                        acupointId = acupointId
                    )
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("AcupointRecognition", "导航失败: ${e.message}", e)
                    e.printStackTrace()
                }
            },
            onShootExampleClick = { exampleType ->
                try {
                    val route = NavRoutes.ShootExample.createRoute(exampleType)
                    navController.navigate(route)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到拍摄示例页面失败: ${e.message}", e)
                }
            }
        )
    }

    composable(
        route = NavRoutes.ShootExample.route,
        arguments = listOf(
            navArgument("exampleType") { type = NavType.IntType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val exampleType = backStackEntry.arguments?.getInt("exampleType") ?: 4
        ShootExampleScreen(
            exampleType = exampleType,
            onBackClick = {
                navController.popBackStack()
            }
        )
    }

    composable(
        route = NavRoutes.PhotoView.route,
        arguments = listOf(
            navArgument("photoPath") { type = NavType.StringType },
            navArgument("diagnosisMode") { type = NavType.StringType },
            navArgument("acupointId") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedPath = backStackEntry.arguments?.getString("photoPath") ?: ""
        val photoPath = try {
            java.net.URLDecoder.decode(encodedPath, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedPath
        }
        val encodedMode = backStackEntry.arguments?.getString("diagnosisMode") ?: "TONGUE"
        val diagnosisMode = try {
            val decoded = java.net.URLDecoder.decode(encodedMode, StandardCharsets.UTF_8.toString())
            when (decoded) {
                "ACUPOINT" -> com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.ACUPOINT
                "FACE" -> com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.FACE
                else -> com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.TONGUE
            }
        } catch (e: Exception) {
            com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.TONGUE
        }
        val encodedAcupointId = backStackEntry.arguments?.getString("acupointId") ?: ""
        val acupointId = try {
            val decoded =
                java.net.URLDecoder.decode(encodedAcupointId, StandardCharsets.UTF_8.toString())
            if (decoded.isBlank()) null else decoded
        } catch (e: Exception) {
            null
        }
        // 检查是否有多个照片路径
        // 面诊模式使用 | 分隔符，格式：front:path|left:path|right:path（带类型标识）
        // 其他模式使用逗号分隔符
        val photoPathsList = when {
            diagnosisMode == com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.FACE && photoPath.contains("|") -> {
                // 面诊模式：解析 front:path|left:path|right:path 格式
                photoPath.split("|").mapNotNull { part ->
                    // 提取路径部分（去掉类型标识）
                    when {
                        part.startsWith("front:") -> part.substringAfter("front:").takeIf { it.isNotBlank() }
                        part.startsWith("left:") -> part.substringAfter("left:").takeIf { it.isNotBlank() }
                        part.startsWith("right:") -> part.substringAfter("right:").takeIf { it.isNotBlank() }
                        else -> null
                    }
                }.filter { it.isNotBlank() }
            }
            photoPath.contains(",") -> {
                // 其他模式：使用逗号分隔
                photoPath.split(",").filter { it.isNotBlank() }
            }
            else -> {
                emptyList()
            }
        }

        PhotoViewScreen(
            photoPath = photoPath,
            diagnosisMode = diagnosisMode,
            acupointId = acupointId,
            photoPaths = photoPathsList, // 传递多张照片路径（如果有）
            onBackClick = {
                navController.popBackStack()
            },
            onConfirm = { resultId ->
                // 上传成功，根据诊断模式跳转到对应的结果界面
                try {
                    when (diagnosisMode) {
                        com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.FACE -> {
                            // 面诊模式：跳转到面诊结果页面
                            val route = NavRoutes.FaceDiagnosisResult.createRoute(resultId)
                            navController.navigate(route) {
                                // 清除返回栈，避免返回到照片预览界面
                                popUpTo(NavRoutes.FaceDiagnosis.route) {
                                    inclusive = false
                                }
                            }
                        }

                        com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.ACUPOINT -> {
                            // 穴位识别模式：跳转到穴位结果页面
                            val route = NavRoutes.AcupointResult.createRoute(resultId)
                            navController.navigate(route) {
                                // 清除返回栈，避免返回到照片预览界面
                                popUpTo(NavRoutes.AcupointRecognition.route) {
                                    inclusive = false
                                }
                            }
                        }

                        else -> {
                            // 其他模式（如舌诊）已经在 PhotoViewScreen 内部处理
                            navController.popBackStack()
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "导航到结果界面失败: ${e.message}", e)
                    navController.popBackStack()
                }
            },
            onRetake = {
                // 重拍，返回上一页，可以重新拍照
                navController.popBackStack()
            },
            onNavigateToResult = { resultData ->
                // 用于舌诊和面诊模式，跳转到结果页面或问题列表页面
                when (diagnosisMode) {
                    com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.TONGUE -> {
                        try {
                            val route = NavRoutes.TongueDiagnosisResult.createRoute(resultData)
                            navController.navigate(route) {
                                // 清除返回栈，避免返回到照片预览界面
                                popUpTo(NavRoutes.TongueDiagnosis.route) {
                                    inclusive = false
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e(
                                "NavGraph",
                                "舌诊跳转到结果页面失败: ${e.message}",
                                e
                            )
                            navController.popBackStack()
                        }
                    }

                    com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.FACE -> {
                        try {
                            // resultData 格式：faceId|subjectsJson
                            val parts = resultData.split("|", limit = 2)
                            if (parts.size == 2) {
                                val faceId = parts[0]
                                val subjectsJson = parts[1]
                                val route = NavRoutes.FaceQuestion.createRoute(faceId, subjectsJson)
                                navController.navigate(route) {
                                    // 清除返回栈，避免返回到照片预览界面
                                    popUpTo(NavRoutes.FaceDiagnosis.route) {
                                        inclusive = false
                                    }
                                }
                            } else {
                                // 如果没有问题列表，直接跳转到结果页面
                                val route = NavRoutes.FaceDiagnosisResult.createRoute(resultData)
                                navController.navigate(route) {
                                    popUpTo(NavRoutes.FaceDiagnosis.route) {
                                        inclusive = false
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e(
                                "NavGraph",
                                "面诊跳转到问题列表页面失败: ${e.message}",
                                e
                            )
                            navController.popBackStack()
                        }
                    }

                    else -> {
                        // 其他模式不需要此回调
                    }
                }
            }
        )
    }

    composable(
        route = NavRoutes.TonguePhotoView.route,
        arguments = listOf(
            navArgument("photoPaths") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedPaths = backStackEntry.arguments?.getString("photoPaths") ?: ""
        val photoPathsString = try {
            java.net.URLDecoder.decode(encodedPaths, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedPaths
        }
        val photoPaths = photoPathsString.split(",").filter { it.isNotBlank() }

        // 复用PhotoViewScreen，设置为舌诊模式
        PhotoViewScreen(
            photoPath = photoPaths.firstOrNull() ?: "",
            diagnosisMode = com.nxunai.aipulsedevice.ui.screen.DiagnosisMode.TONGUE,
            acupointId = null, // 舌诊不需要acupointId
            photoPaths = photoPaths, // 传递多张照片路径
            onBackClick = {
                navController.popBackStack()
            },
            onConfirm = { appointNo ->
                // 舌诊成功
            },
            onRetake = {
                // 重拍，返回上一页（舌诊页面），可以重新拍照
                navController.popBackStack()
            },
            onNavigateToResult = { appointNo ->
                // 跳转到舌诊结果页面
                try {
                    val route = NavRoutes.TongueDiagnosisResult.createRoute(appointNo)
                    navController.navigate(route) {
                        // 清除返回栈，避免返回到照片预览界面
                        popUpTo(NavRoutes.TongueDiagnosis.route) {
                            inclusive = false
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "舌诊跳转到结果页面失败: ${e.message}", e)
                    navController.popBackStack()
                }
            }
        )
    }

    composable(
        route = NavRoutes.AcupointResult.route,
        arguments = listOf(
            navArgument("appointNo") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedAppointNo = backStackEntry.arguments?.getString("appointNo") ?: ""
        val appointNo = try {
            java.net.URLDecoder.decode(encodedAppointNo, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedAppointNo
        }
        AcupointResultScreen(
            appointNo = appointNo,
            onBackClick = {
                // 返回到穴位识别界面（因为跳转时已经清除了 PhotoView 的返回栈）
                // 使用 saveState 和 restoreState 确保返回栈正确
                try {
                    navController.popBackStack(
                        NavRoutes.AcupointRecognition.route,
                        inclusive = false
                    )
                } catch (e: Exception) {
                    // 如果失败（返回栈中没有穴位识别界面），返回到首页
                    android.util.Log.w(
                        "NavGraph",
                        "返回到穴位识别界面失败，返回到首页: ${e.message}"
                    )
                    navController.popBackStack(NavRoutes.Home.route, inclusive = false)
                }
            }
        )
    }

    composable(
        route = NavRoutes.FaceQuestion.route,
        arguments = listOf(
            navArgument("faceId") { type = NavType.StringType },
            navArgument("subjectsJson") { type = NavType.StringType }
        ),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { backStackEntry ->
        val encodedFaceId = backStackEntry.arguments?.getString("faceId") ?: ""
        val faceId = try {
            java.net.URLDecoder.decode(encodedFaceId, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedFaceId
        }
        val encodedSubjectsJson = backStackEntry.arguments?.getString("subjectsJson") ?: ""
        val subjectsJson = try {
            java.net.URLDecoder.decode(encodedSubjectsJson, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            encodedSubjectsJson
        }
        FaceQuestionScreen(
            faceId = faceId,
            subjectsJson = subjectsJson,
            onBackClick = {
                navController.popBackStack()
            },
            onSubmit = { faceId ->
                // 提交答案后，跳转到面诊结果页面
                try {
                    val route = NavRoutes.FaceDiagnosisResult.createRoute(faceId)
                    navController.navigate(route) {
                        // 清除返回栈，避免返回到问题列表界面
                        popUpTo(NavRoutes.FaceDiagnosis.route) {
                            inclusive = false
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "面诊跳转到结果页面失败: ${e.message}", e)
                    navController.popBackStack()
                }
            }
        )
    }
}

