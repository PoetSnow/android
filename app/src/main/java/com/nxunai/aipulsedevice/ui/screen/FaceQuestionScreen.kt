package com.nxunai.aipulsedevice.ui.screen

import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.nxunai.aipulsedevice.ui.theme.AppFontFamily
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.data.model.FaceSubject
import com.nxunai.aipulsedevice.data.model.FaceAnswerRequest
import com.nxunai.aipulsedevice.data.model.FaceAnswerRequestItem
import com.nxunai.aipulsedevice.data.api.RetrofitClient
import com.nxunai.aipulsedevice.AipulseApplication
import com.nxunai.aipulsedevice.utils.LocaleHelper
import com.nxunai.aipulsedevice.ui.screen.facequestion.FaceQuestionScreenChinese
import com.nxunai.aipulsedevice.ui.screen.facequestion.FaceQuestionScreenEnglish
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first

/**
 * 面诊问题列表页面
 */
@Composable
fun FaceQuestionScreen(
    faceId: String,
    subjectsJson: String, // 问题列表的 JSON 字符串
    onBackClick: () -> Unit,
    onSubmit: (String) -> Unit // 提交答案后跳转到结果页面，参数为 faceId
) {
    val context = LocalContext.current
    val customFontFamily = AppFontFamily
    val coroutineScope = rememberCoroutineScope()
    
    // 获取当前语言
    val currentLanguage = LocaleHelper.getCurrentLanguage()
    
    // 解析问题列表（使用 mutableStateOf 以便更新）
    var subjects by remember(subjectsJson) {
        mutableStateOf(
            try {
                val gson = Gson()
                val type = object : TypeToken<List<FaceSubject>>() {}.type
                gson.fromJson<List<FaceSubject>>(subjectsJson, type) ?: emptyList()
            } catch (e: Exception) {
                android.util.Log.e("FaceQuestionScreen", "解析问题列表失败: ${e.message}", e)
                emptyList()
            }
        )
    }
    
    // 存储每个问题的答案：key 为 subjectId，value 为答案（填空题为文本，单选题为 answerCode）
    val answers = remember {
        mutableStateMapOf<Int, Any>()
    }
    
    // 用于触发重组的状态变量（当 answers 更新时）
    var answersUpdateTrigger by remember { mutableStateOf(0) }
    
    // 加载状态和错误状态
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // 获取 API Service
    suspend fun getApiService(): com.nxunai.aipulsedevice.data.api.ApiService? {
        val application = context.applicationContext as AipulseApplication
        val apiAddress = try {
            application.deviceRepository.getDeviceConfig().first()?.apiAddress
        } catch (e: Exception) {
            android.util.Log.e("FaceQuestionScreen", "获取 API 地址失败: ${e.message}", e)
            null
        }
        return RetrofitClient.getApiServiceWithAddress(context, apiAddress)
    }
    
    // 提交答案
    fun submitAnswers() {
        if (isLoading) return
        
        // 检查是否所有问题都已回答且答案有效
        val unansweredSubjects = subjects.filter { subject ->
            val subjectId = subject.subjectId ?: 0
            val answer = answers[subjectId]
            
            // 检查答案是否存在
            if (answer == null) {
                return@filter true // 未回答
            }
            
            // 根据问题类型验证答案有效性
            when (subject.subjectType) {
                0 -> {
                    // 填空题：答案不能为空字符串
                    val textAnswer = answer as? String ?: ""
                    textAnswer.isBlank()
                }
                1 -> {
                    // 单选题：答案不能为 null，且必须在有效答案列表中
                    val codeAnswer = answer as? Int
                    if (codeAnswer == null) {
                        true // 未回答
                    } else {
                        // 检查答案是否在有效答案列表中
                        val validAnswerCodes = subject.answer?.mapNotNull { it.answerCode } ?: emptyList()
                        !validAnswerCodes.contains(codeAnswer)
                    }
                }
                else -> {
                    // 未知类型：视为未回答
                    true
                }
            }
        }
        
        if (unansweredSubjects.isNotEmpty()) {
            errorMessage = when (currentLanguage) {
                LocaleHelper.Language.ENGLISH -> "Please answer all questions"
                else -> "请回答所有问题"
            }
            return
        }
        
        coroutineScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    isLoading = true
                    errorMessage = null
                }
                
                // 构建请求参数
                val answerList = subjects.mapNotNull { subject ->
                    val subjectId = subject.subjectId ?: 0
                    val answer = answers[subjectId]
                    if (answer != null) {
                        FaceAnswerRequestItem(
                            subjectId = subjectId.toString(),
                            answerCode = when (answer) {
                                is String -> answer // 填空题：直接使用文本
                                is Int -> answer.toString() // 单选题：转换为字符串
                                else -> answer.toString()
                            }
                        )
                    } else {
                        null
                    }
                }
                
                val request = FaceAnswerRequest(
                    faceId = faceId,
                    answer = answerList
                )
                
                // 调用 API
                val apiService = getApiService() ?: run {
                    android.util.Log.e("FaceQuestionScreen", "api_address 为空，无法提交答案")
                    withContext(Dispatchers.Main) {
                        isLoading = false
                        errorMessage = context.getString(R.string.connect_failed)
                    }
                    return@launch
                }
                val response = apiService.submitFaceAnswer(request)
                
                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = when (currentLanguage) {
                        LocaleHelper.Language.ENGLISH -> "Failed to submit answers: ${response.code()} ${response.message()}"
                        else -> "提交答案失败: ${response.code()} ${response.message()}"
                    }
                    android.util.Log.e("FaceQuestionScreen", errorMsg)
                    withContext(Dispatchers.Main) {
                        isLoading = false
                        errorMessage = errorMsg
                    }
                    return@launch
                }
                
                val resultBody = response.body()!!
                if (!resultBody.success || resultBody.code != 200) {
                    val errorMsg = when (currentLanguage) {
                        LocaleHelper.Language.ENGLISH -> "Failed to submit answers: ${resultBody.message}"
                        else -> "提交答案失败: ${resultBody.message}"
                    }
                    android.util.Log.e("FaceQuestionScreen", errorMsg)
                    withContext(Dispatchers.Main) {
                        isLoading = false
                        errorMessage = errorMsg
                    }
                    return@launch
                }
                
                val result = resultBody.result
                if (result == null) {
                    val errorMsg = when (currentLanguage) {
                        LocaleHelper.Language.ENGLISH -> "Failed to submit answers: No data received"
                        else -> "提交答案失败: 未获取到数据"
                    }
                    android.util.Log.e("FaceQuestionScreen", errorMsg)
                    withContext(Dispatchers.Main) {
                        isLoading = false
                        errorMessage = errorMsg
                    }
                    return@launch
                }
                
                withContext(Dispatchers.Main) {
                    isLoading = false
                    
                    if (result.isFinalResult == "1") {
                        // 流程结束，跳转到结果页面
                        onSubmit(result.faceId ?: faceId)
                    } else {
                        // 继续显示新问题
                        result.subject?.let { newSubjects ->
                            subjects = newSubjects
                            answers.clear()
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("FaceQuestionScreen", "提交答案异常: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    isLoading = false
                    errorMessage = context.getString(R.string.connect_failed)
                }
            }
        }
    }
    
    // 答案变更回调
    val onAnswerChange: (Int, Any) -> Unit = { subjectId, answer ->
        answers[subjectId] = answer
        answersUpdateTrigger++
    }
    
    // 提交按钮点击回调
    val onSubmitClick: () -> Unit = {
        submitAnswers()
    }
    
    // 错误提示关闭回调
    val onErrorDismiss: () -> Unit = {
        errorMessage = null
    }
    
    // 根据语言选择显示对应的UI
    when (currentLanguage) {
        LocaleHelper.Language.ENGLISH -> {
            FaceQuestionScreenEnglish(
                customFontFamily = customFontFamily,
                subjects = subjects,
                answers = answers,
                answersUpdateTrigger = answersUpdateTrigger,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onAnswerChange = onAnswerChange,
                onSubmitClick = onSubmitClick,
                onErrorDismiss = onErrorDismiss
            )
        }
        else -> {
            FaceQuestionScreenChinese(
                customFontFamily = customFontFamily,
                subjects = subjects,
                answers = answers,
                answersUpdateTrigger = answersUpdateTrigger,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onAnswerChange = onAnswerChange,
                onSubmitClick = onSubmitClick,
                onErrorDismiss = onErrorDismiss
            )
        }
    }
}
