package com.nxunai.aipulsedevice.ui.screen.facequestion

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxunai.aipulsedevice.R
import com.nxunai.aipulsedevice.data.model.FaceSubject

/**
 * 面诊问题列表页面英文UI
 */
@Composable
fun FaceQuestionScreenEnglish(
    customFontFamily: FontFamily,
    subjects: List<FaceSubject>,
    answers: MutableMap<Int, Any>,
    answersUpdateTrigger: Int,
    isLoading: Boolean,
    errorMessage: String?,
    onAnswerChange: (Int, Any) -> Unit,
    onSubmitClick: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图
        Image(
            painter = painterResource(id = R.drawable.home_bg),
            contentDescription = stringResource(R.string.home_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.None
        )
        
        // 内容背景图
        val resultBgPainter = painterResource(id = R.drawable.pulse_result_bg)
        Image(
            painter = resultBgPainter,
            contentDescription = null,
            modifier = Modifier
                .offset(x = 12.dp, y = 80.dp)
                .width(resultBgPainter.intrinsicSize.width.dp)
                .height(resultBgPainter.intrinsicSize.height.dp),
            contentScale = ContentScale.None
        )
        
        // 提示文字
        Text(
            text = "Please answer the following questions to help us better understand your physical condition",
            style = TextStyle(
                fontFamily = customFontFamily,
                color = Color(0xFF4D2D1B),
                fontWeight = FontWeight(400),
                fontSize = 22.sp,
                fontStyle = FontStyle.Normal,
                textDecoration = TextDecoration.None,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .offset(x = 171.dp, y = 110.dp)
                .width(682.dp)
                .height(30.dp)
        )
        
        // 分割线
        Box(
            modifier = Modifier
                .offset(x = 42.dp, y = 150.dp)
                .width(940.dp)
                .height(2.dp)
                .background(Color(0xFFF0E9D5))
        )
        
        // 问题列表（可滚动）
        Box(
            modifier = Modifier
                .offset(x = 12.dp, y = 80.dp)
                .width(resultBgPainter.intrinsicSize.width.dp)
                .height(resultBgPainter.intrinsicSize.height.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 100.dp, start = 220.dp, end = 220.dp)
            ) {
                // 问题列表
                subjects.forEach { subject ->
                    val subjectId = subject.subjectId ?: 0
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 40.dp)
                    ) {
                        when (subject.subjectType) {
                            0 -> {
                                // 填空题
                                Text(
                                    text = subject.subjectTitle ?: "",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = 18.sp,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 20.dp)
                                )
                                
                                // 输入框
                                val currentAnswer = answers[subjectId] as? String ?: ""
                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TextField(
                                        value = currentAnswer,
                                        onValueChange = { newValue ->
                                            onAnswerChange(subjectId, newValue)
                                        },
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .width(220.dp)
                                            .height(50.dp)
                                            .border(
                                                width = 1.dp,
                                                color = Color(0xFFC48C8C),
                                                shape = RoundedCornerShape(5.dp)
                                            ),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            focusedTextColor = Color(0xFF4D2D1B),
                                            unfocusedTextColor = Color(0xFF4D2D1B)
                                        ),
                                        shape = RoundedCornerShape(5.dp),
                                        textStyle = TextStyle(
                                            fontFamily = customFontFamily,
                                            color = Color(0xFF4D2D1B),
                                            fontSize = 14.sp,
                                            textAlign = TextAlign.Left
                                        ),
                                        singleLine = true
                                    )
                                }
                            }
                            1 -> {
                                // 单选题
                                Text(
                                    text = subject.subjectTitle ?: "",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF4D2D1B),
                                        fontWeight = FontWeight(400),
                                        fontSize = 18.sp,
                                        fontStyle = FontStyle.Normal,
                                        textDecoration = TextDecoration.None,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 20.dp)
                                )
                                
                                // 答案选项
                                val currentAnswerCode = answers[subjectId] as? Int
                                val trigger = answersUpdateTrigger // 用于触发重组
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    subject.answer?.take(2)?.forEachIndexed { answerIndex, answer ->
                                        val isSelected = currentAnswerCode == answer.answerCode
                                        val answerButtonPainter = painterResource(
                                            id = if (isSelected) R.drawable.btn_select else R.drawable.btn_noselect
                                        )
                                        
                                        if (answerIndex > 0) {
                                            Spacer(modifier = Modifier.width(20.dp))
                                        }
                                        
                                        Box(
                                            modifier = Modifier
                                                .width(answerButtonPainter.intrinsicSize.width.dp)
                                                .height(answerButtonPainter.intrinsicSize.height.dp)
                                                .pointerInput(subjectId, answerIndex, trigger) {
                                                    detectTapGestures {
                                                        onAnswerChange(subjectId, answer.answerCode ?: 0)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = answerButtonPainter,
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.FillBounds
                                            )
                                            
                                            Text(
                                                text = answer.answerTitle ?: "",
                                                style = TextStyle(
                                                    fontFamily = customFontFamily,
                                                    color = Color(0xFF4D2D1B),
                                                    fontWeight = FontWeight(400),
                                                    fontSize = 16.sp,
                                                    fontStyle = FontStyle.Normal,
                                                    textDecoration = TextDecoration.None,
                                                    textAlign = TextAlign.Center
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                // 未知类型
                                Text(
                                    text = "Unknown question type",
                                    style = TextStyle(
                                        fontFamily = customFontFamily,
                                        color = Color(0xFF999999),
                                        fontSize = 14.sp
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                
                // 提交按钮
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(50.dp)
                            .background(
                                color = if (isLoading) Color(0xFF999999) else Color(0xFFDC8A00),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    onSubmitClick()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Confirm",
                                style = TextStyle(
                                    fontFamily = customFontFamily,
                                    color = Color.White,
                                    fontWeight = FontWeight(500),
                                    fontSize = 18.sp,
                                    fontStyle = FontStyle.Normal,
                                    textDecoration = TextDecoration.None,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
        
        // 错误提示
        errorMessage?.let { error ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = error,
                    style = TextStyle(
                        fontFamily = customFontFamily,
                        color = Color.Red,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .background(
                            color = Color.White.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                onErrorDismiss()
                            }
                        }
                )
            }
        }
    }
}
