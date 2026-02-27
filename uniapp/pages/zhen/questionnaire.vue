<template>
  <view class="questionnaire-page">
    <view class="questionnaire-header">
      <view class="header-text">{{ t('zhen.questionnaire_tip1') }}</view>
      <view class="header-text">{{ t('zhen.questionnaire_tip2') }}</view>
    </view>

    <scroll-view scroll-y class="questionnaire-scroll">
      <view v-if="questionnaireData.questions.length > 0" class="question-list" :class="{ answering: isAnswering }">
        <view v-for="question in questionnaireData.questions" :key="question.subjectId" class="question-card">
          <view class="question-title-wrapper">
            <text class="question-title">{{ question.subjectTitle }}</text>
          </view>
          <view class="answer-options">
            <!-- 填空题 -->
            <template v-if="question.subjectType === 0">
              <input
                v-model="answers[question.subjectId]"
                class="age-input"
                type="number"
                :placeholder="question.answer[0].answerTitle"
                @blur="handleAgeInput(question.subjectId)" />
            </template>
            <!-- 单选题 -->
            <template v-if="question.subjectType === 1">
              <view
                v-for="option in question.answer"
                :key="option.answerCode"
                class="answer-btn"
                :class="{ active: answers[question.subjectId] === option.answerCode }"
                @click="selectAnswer(question.subjectId, option.answerCode)">
                {{ option.answerTitle }}
              </view>
            </template>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
  import { ref, reactive, computed } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { onLoad, onUnload } from '@dcloudio/uni-app'
  import { useUserStore } from '@/store/user.js'
  import { answerQuestion, answerTongueQuestion, checkTongueStatus } from '@/api/acupoint.js'

  const { t } = useI18n()
  const userStore = useUserStore()

  const face_id = ref(null)
  const tongue_id = ref(null)
  const appoint_no = ref('')
  const cameraSource = ref('tongue')

  const questionnaireData = reactive({ id: null, questions: [] })
  const answers = reactive({})
  const isAnswering = ref(false)

  // 轮询相关
  const isPolling = ref(false)
  const pollTimer = ref(null)
  const pollCount = ref(0)
  const pollingRetryCount = ref(0)
  const maxPollCount = 2
  const interval = 3000
  onUnload(() => {
    pollTimer && clearTimeout(pollTimer.value)
  })
  // 初始化答案
  function initializeAnswers() {
    for (const key in answers) delete answers[key]
    questionnaireData.questions.forEach(q => {
      answers[q.subjectId] = null
    })
  }

  // 是否答完
  const areAllQuestionsAnswered = computed(() =>
    questionnaireData.questions.every(q => {
      const a = answers[q.subjectId]
      return a !== null && a !== undefined && String(a).trim() !== ''
    })
  )

  // 选择答案
  function selectAnswer(questionId, answerCode) {
    if (isAnswering.value) return
    answers[questionId] = answerCode
    if (areAllQuestionsAnswered.value) submitAction()
  }

  // 填空题输入
  function handleAgeInput(questionId) {
    if (isAnswering.value) return
    const age = answers[questionId]
    if (!age || age <= 0) {
      uni.showToast({ title: t('zhen.please_input_valid_age'), icon: 'none' })
      return
    }
    if (areAllQuestionsAnswered.value) submitAction()
  }

  // 构造答案数组
  function buildAnswerPayload() {
    return questionnaireData.questions.map(q => ({
      subjectId: String(q.subjectId),
      answerCode: String(answers[q.subjectId])
    }))
  }

  // 提交答案
  function submitAction() {
    if (cameraSource.value === 'face') {
      submitAnswersByFace()
    } else {
      submitAnswersByTongue()
    }
  }

  // 舌诊答题
  async function submitAnswersByTongue() {
    isAnswering.value = true
    uni.showLoading({ title: t('zhen.please_wait'), mask: true })

    try {
      const payload = {
        tongue_id: tongue_id.value,
        appoint_no: appoint_no.value,
        answer: buildAnswerPayload()
      }
      const res = await answerTongueQuestion(payload)

      if (res.code === 200 && res.result) {
        if (res.result.isFinalResult + '' === '1') {
          startPollingForTongueResult()
        } else if (res.result.subject?.length > 0) {
          questionnaireData.questions = res.result.subject
          initializeAnswers()
        } else {
          startPollingForTongueResult()
        }
      } else {
        throw new Error(res.message || t('zhen.submit_answer_fail'))
      }
    } catch (err) {
      uni.showToast({ title: err.message, icon: 'none' })
    } finally {
      isAnswering.value = false
      uni.hideLoading()
    }
  }

  // 面诊答题
  async function submitAnswersByFace() {
    isAnswering.value = true
    uni.showLoading({ title: t('zhen.please_wait'), mask: true })

    try {
      const payload = {
        id: questionnaireData.id,
        appoint_no: appoint_no.value,
        answer: buildAnswerPayload()
      }
      const res = await answerQuestion(payload)

      if (res.code === 200 && res.result) {
        if (res.result.isFinalResult === '1') {
          uni.redirectTo({ url: `/pages/record/detail/index?id=${appoint_no.value}&source=face` })
        } else if (res.result.subject?.length > 0) {
          questionnaireData.questions = res.result.subject
          initializeAnswers()
        }
      } else {
        throw new Error(res.message || t('zhen.submit_answer_fail'))
      }
    } catch (err) {
      uni.showToast({ title: err.message, icon: 'none' })
    } finally {
      isAnswering.value = false
      uni.hideLoading()
    }
  }

  // 舌诊轮询
  async function startPollingForTongueResult() {
    if (pollingRetryCount.value === 0) pollCount.value = 0
    await new Promise(resolve => setTimeout(resolve, 300))
    uni.showLoading({ title: t('zhen.generating_report'), mask: true })

    pollTimer.value && clearTimeout(pollTimer.value)
    isPolling.value = true

    const loop = async () => {
      try {
        const statusRes = await checkTongueStatus(appoint_no.value)
        const status = statusRes.result?.status

        if (status === '000') {
          clearTimeout(pollTimer.value)
          uni.hideLoading()
          pollTimer.value = null
          pollingRetryCount.value = 0
          isPolling.value = false
          return uni.redirectTo({
            url: `/pages/record/detail/index?id=${appoint_no.value}&source=tongue`
          })
        }

        if (status === '101') {
          clearTimeout(pollTimer.value)
          isPolling.value = false
          pollingRetryCount.value = 0
          return uni.showToast({ title: statusRes.result.msg, icon: 'none' })
        }

        pollCount.value++
        if (pollCount.value >= maxPollCount) {
          clearTimeout(pollTimer.value)
          isPolling.value = false

          if (pollingRetryCount.value >= 1) {
            uni.showModal({
              title: t('common.confirm'),
              content: t('zhen.analysis_still_in_progress'),
              showCancel: false,
              confirmText: t('zhen.back_to_home'),
              success: res => {
                if (res.confirm) {
                  uni.hideLoading()
                  uni.reLaunch({ url: '/pages/index/index' })
                }
              },
              fail: () => {
                uni.hideLoading()
                uni.reLaunch({ url: '/pages/index/index' })
              }
            })
          } else {
            uni.showModal({
              title: t('common.confirm'),
              content: t('zhen.analysis_timeout'),
              confirmText: t('zhen.continue_waiting'),
              cancelText: t('zhen.check_later'),
              success: res => {
                if (res.confirm) {
                  pollingRetryCount.value++
                  pollCount.value = 0
                  isPolling.value = true
                  uni.showLoading()
                  pollTimer.value = setTimeout(loop, interval)
                } else {
                  uni.hideLoading()
                  uni.reLaunch({ url: '/pages/index/index' })
                }
              },
              fail: () => {
                uni.hideLoading()
                uni.reLaunch({ url: '/pages/index/index' })
              }
            })
          }
          return
        }

        pollTimer.value = setTimeout(loop, interval)
      } catch (err) {
        clearTimeout(pollTimer.value)
        isPolling.value = false
        pollingRetryCount.value = 0
        uni.hideLoading()
        uni.showToast({ title: err.message || t('zhen.analysis_error'), icon: 'none' })
      }
    }

    setTimeout(loop, 150)
  }

  // onLoad 获取题目
  onLoad(options => {
    // 设置页面标题
    uni.setNavigationBarTitle({ title: t('zhen.questionnaire.title') })
    
    if (options?.questionnaire) {
      if (options.cameraSource) cameraSource.value = options.cameraSource
      if (options.face_id) face_id.value = options.face_id
      if (options.tongue_id) tongue_id.value = options.tongue_id
      if (options.appoint_no) appoint_no.value = options.appoint_no

      try {
        const parsed = JSON.parse(decodeURIComponent(options.questionnaire))
        Object.assign(questionnaireData, parsed)
        initializeAnswers()
      } catch {
        setTimeout(() => uni.navigateBack(), 1500)
      }
    } else {
      setTimeout(() => uni.navigateBack(), 1500)
    }
  })
</script>

<style lang="scss" scoped>
  /* Styles remain the same as the original */
  .questionnaire-page {
    display: flex;
    flex-direction: column;
    height: 100vh;
    width: 100vw;
    background-color: #afa0ec;
    padding: 30rpx;
    box-sizing: border-box;
  }

  .questionnaire-header {
    padding: 20rpx 0 40rpx;
    color: #fff;
    text-align: left;
    .header-text {
      font-size: 32rpx;
      line-height: 1.5;
    }
  }

  .questionnaire-scroll {
    flex: 1;
    height: 0;
  }

  .question-list.answering {
    pointer-events: none;
    opacity: 0.7;
  }

  .question-card {
    background-color: #fff;
    border-radius: 20rpx;
    padding: 40rpx 30rpx;
    margin-bottom: 30rpx;
  }

  .question-title-wrapper {
    display: flex;
    align-items: center;
    margin-bottom: 40rpx;
    .question-title {
      font-size: 34rpx;
      font-weight: 600;
      color: #333;
    }
  }

  .answer-options {
    display: flex;
    flex-direction: column;
    gap: 30rpx;
  }

  .age-input {
    width: 100%;
    height: 90rpx;
    line-height: 90rpx;
    text-align: center;
    background-color: #fff;
    border: 1px solid #e0e0e0;
    border-radius: 45rpx;
    font-size: 32rpx;
    color: #333;
    box-sizing: border-box;
  }

  .answer-btn {
    width: 100%;
    height: 90rpx;
    line-height: 90rpx;
    text-align: center;
    background-color: #fff;
    color: #333;
    border: 1px solid #e0e0e0;
    border-radius: 45rpx;
    font-size: 32rpx;
    transition: all 0.2s;

    &.active {
      background-color: #8c6df6;
      color: #fff;
      border-color: #8c6df6;
      font-weight: 500;
    }
  }
</style>
