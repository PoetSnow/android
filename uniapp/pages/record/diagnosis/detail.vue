<template>
  <view class="diagnosis-detail-container">
    <view v-if="loading" class="loading-state">
      <text class="loading-text">{{ t('common.loading') }}</text>
    </view>

    <view v-else-if="diagnosisDetail" class="detail-content">
      <!-- 基本信息 -->
      <view class="info-card">
        <view class="card-title">{{ t('diagnosis.detail.basic_info') }}</view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.patient_name') }}：</text>
          <text class="value">{{ diagnosisDetail.patient_name || '-' }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.patient_age') }}：</text>
          <text class="value">{{ diagnosisDetail.patient_age || '-' }} {{ diagnosisDetail.patient_age ? t('diagnosis.detail.years_old') : '' }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.patient_gender') }}：</text>
          <text class="value">{{ getGenderText(diagnosisDetail.patient_gender) }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.diagnosis_date') }}：</text>
          <text class="value">{{ formatDate(diagnosisDetail.diagnosis_date) }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.doctor_name') }}：</text>
          <text class="value">{{ diagnosisDetail.doctor_name || '-' }}</text>
        </view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.diagnosis_type') }}：</text>
          <text class="value">{{ diagnosisDetail.diagnosis_type || '-' }}</text>
        </view>
      </view>

      <!-- 诊断内容 -->
      <view class="info-card">
        <view class="card-title">{{ t('diagnosis.detail.diagnosis_content') }}</view>
        
        <view class="content-section" v-if="diagnosisDetail.main_complaint">
          <view class="section-title">{{ t('diagnosis.detail.main_complaint') }}</view>
          <view class="section-content">{{ diagnosisDetail.main_complaint }}</view>
        </view>
        
        <view class="content-section" v-if="diagnosisDetail.present_illness">
          <view class="section-title">{{ t('diagnosis.detail.present_illness') }}</view>
          <view class="section-content">{{ diagnosisDetail.present_illness }}</view>
        </view>
        
        <view class="content-section" v-if="diagnosisDetail.diagnosis_result">
          <view class="section-title">{{ t('diagnosis.detail.diagnosis_result') }}</view>
          <view class="section-content">{{ diagnosisDetail.diagnosis_result }}</view>
        </view>
        
        <view class="content-section" v-if="diagnosisDetail.treatment_plan">
          <view class="section-title">{{ t('diagnosis.detail.treatment_plan') }}</view>
          <view class="section-content">{{ diagnosisDetail.treatment_plan }}</view>
        </view>
        
        <view class="content-section" v-if="diagnosisDetail.prescription">
          <view class="section-title">{{ t('diagnosis.detail.prescription') }}</view>
          <view class="section-content">{{ diagnosisDetail.prescription }}</view>
        </view>
        
        <view class="content-section" v-if="diagnosisDetail.remarks">
          <view class="section-title">{{ t('diagnosis.detail.remarks') }}</view>
          <view class="section-content">{{ diagnosisDetail.remarks }}</view>
        </view>
      </view>

      <!-- 开票信息 -->
      <view class="info-card">
        <view class="card-title">{{ t('diagnosis.detail.invoice_info') }}</view>
        
        <view class="info-row">
          <text class="label">{{ t('diagnosis.detail.invoice_status') }}：</text>
          <view class="invoice-badge" :class="{ invoiced: diagnosisDetail.is_invoiced }">
            {{ diagnosisDetail.is_invoiced ? t('diagnosis.detail.invoiced') : t('diagnosis.detail.not_invoiced') }}
          </view>
        </view>
        
        <view v-if="diagnosisDetail.is_invoiced">
          <view class="info-row" v-if="diagnosisDetail.invoice_number">
            <text class="label">{{ t('diagnosis.detail.invoice_number') }}：</text>
            <text class="value">{{ diagnosisDetail.invoice_number }}</text>
          </view>
          
          <view class="info-row" v-if="diagnosisDetail.invoice_date">
            <text class="label">{{ t('diagnosis.detail.invoice_date') }}：</text>
            <text class="value">{{ formatDate(diagnosisDetail.invoice_date) }}</text>
          </view>
          
          <view class="info-row" v-if="diagnosisDetail.invoice_amount">
            <text class="label">{{ t('diagnosis.detail.invoice_amount') }}：</text>
            <text class="value amount">¥{{ diagnosisDetail.invoice_amount }}</text>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-state">
      <text class="empty-text">{{ t('common.no_more_data') }}</text>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  // import { getDiagnosisDetail } from '@/api/order.js'

  const { t } = useI18n()

  const diagnosisDetail = ref(null)
  const loading = ref(true)
  const diagnosisId = ref('')

  // 模拟数据
  const mockDiagnosisDetails = {
    '1': {
      id: 1,
      patient_name: '张三',
      patient_age: 35,
      patient_gender: 'male',
      diagnosis_date: '2024-01-15 10:30:00',
      doctor_name: '李医生',
      diagnosis_type: '中医内科',
      main_complaint: '患者主诉胃脘部疼痛，伴有食欲不振，已有3个月。疼痛呈隐痛，餐后加重。',
      present_illness: '患者3个月前开始出现胃脘部疼痛，开始时疼痛轻微，未予重视。近1个月来症状加重，伴有食欲不振、腹胀。曾在外院做胃镜检查，诊断为慢性浅表性胃炎。服用西药治疗，效果不明显。',
      diagnosis_result: '中医诊断：胃脘痛（脾胃虚寒型）\n西医诊断：慢性浅表性胃炎',
      treatment_plan: '1. 温中健脾，和胃止痛\n2. 针灸治疗：中脘、足三里、脾俞、胃俞\n3. 中药调理：香砂六君子汤加减',
      prescription: '党参15g、白术12g、茯苓12g、甘草6g、陈皮10g、半夏10g、木香6g、砂仁6g',
      remarks: '注意饮食调理，忌食生冷油腻食物。保持情绪舒畅，避免过度劳累。',
      amount: 200,
      is_invoiced: false
    },
    '2': {
      id: 2,
      patient_name: '李四',
      patient_age: 42,
      patient_gender: 'male',
      diagnosis_date: '2024-01-14 14:20:00',
      doctor_name: '王医生',
      diagnosis_type: '针灸科',
      main_complaint: '左侧颈肩部疼痛，活动受限，已有半年。',
      present_illness: '患者半年前因长期伏案工作，开始出现颈肩部不适。近2个月来症状加重，左侧颈肩部疼痛明显，头部转动受限，伴有头晕。',
      diagnosis_result: '中医诊断：颈项痹痛（风寒湿痹型）\n西医诊断：颈椎病',
      treatment_plan: '1. 针灸治疗为主\n2. 配合推拿手法\n3. 功能锻炼指导',
      prescription: '针刺穴位：风池、肩井、天宗、后溪、悬钟',
      remarks: '建议进行颈椎功能锻炼，改善工作姿势。',
      amount: 150,
      is_invoiced: true,
      invoice_number: 'INV20240114001',
      invoice_date: '2024-01-14',
      invoice_amount: 150
    },
    '3': {
      id: 3,
      patient_name: '王五',
      patient_age: 28,
      patient_gender: 'female',
      diagnosis_date: '2024-01-13 09:15:00',
      doctor_name: '赵医生',
      diagnosis_type: '推拿科',
      main_complaint: '腰部酸痛，久坐后加重。',
      present_illness: '患者因工作需要长时间久坐，2个月前开始出现腰部酸痛不适，久坐后加重，活动后稍有缓解。',
      diagnosis_result: '中医诊断：腰痛（气滞血瘀型）\n西医诊断：腰肌劳损',
      treatment_plan: '1. 推拿治疗\n2. 功能锻炼\n3. 改善工作姿势',
      prescription: '推拿手法：滚法、揉法、按法、拿法等',
      remarks: '避免久坐，每小时起身活动。加强腰背肌锻炼。',
      amount: 180,
      is_invoiced: false
    },
    '4': {
      id: 4,
      patient_name: '赵六',
      patient_age: 38,
      patient_gender: 'female',
      diagnosis_date: '2024-01-12 16:45:00',
      doctor_name: '李医生',
      diagnosis_type: '中医妇科',
      main_complaint: '月经不调，经期腹痛。',
      present_illness: '患者近半年来月经周期不规律，经期腹痛明显，伴有腰酸。',
      diagnosis_result: '中医诊断：月经不调（气滞血瘀型）',
      treatment_plan: '1. 中药调理\n2. 针灸辅助治疗\n3. 情志调理',
      prescription: '当归12g、川芎10g、白芍12g、熟地15g、香附10g',
      remarks: '注意保暖，避免受寒。保持心情舒畅。',
      amount: 220,
      is_invoiced: false
    },
    '5': {
      id: 5,
      patient_name: '钱七',
      patient_age: 8,
      patient_gender: 'male',
      diagnosis_date: '2024-01-11 11:00:00',
      doctor_name: '刘医生',
      diagnosis_type: '中医儿科',
      main_complaint: '反复感冒，体质虚弱。',
      present_illness: '患儿近3个月来反复感冒，每月发作2-3次，伴有食欲不振。',
      diagnosis_result: '中医诊断：体虚感冒（肺脾气虚型）',
      treatment_plan: '1. 中药调理\n2. 小儿推拿\n3. 增强体质',
      prescription: '太子参10g、白术8g、茯苓8g、陈皮6g、防风6g',
      remarks: '注意营养均衡，适当运动。避免到人群密集场所。',
      amount: 160,
      is_invoiced: true,
      invoice_number: 'INV20240111001',
      invoice_date: '2024-01-11',
      invoice_amount: 160
    }
  }

  onMounted(() => {
    uni.setNavigationBarTitle({
      title: t('diagnosis.detail.title')
    })
    
    // 获取路由参数（兼容多种方式）
    try {
      const pages = getCurrentPages()
      if (pages && pages.length > 0) {
        const currentPage = pages[pages.length - 1]
        // 尝试多种方式获取参数
        if (currentPage.options && currentPage.options.id) {
          diagnosisId.value = currentPage.options.id
        } else if (currentPage.$page && currentPage.$page.options && currentPage.$page.options.id) {
          diagnosisId.value = currentPage.$page.options.id
        }
      }
      
      console.log('获取到的 diagnosisId:', diagnosisId.value)
      
      if (diagnosisId.value) {
        loadData()
      } else {
        console.error('未获取到诊断记录ID')
        uni.showToast({
          title: '参数错误',
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('获取路由参数失败:', error)
      uni.showToast({
        title: '页面加载失败',
        icon: 'none'
      })
    }
  })

  // 加载详情数据
  const loadData = async () => {
    loading.value = true

    // 模拟网络延迟
    setTimeout(() => {
      try {
        // 使用模拟数据
        diagnosisDetail.value = mockDiagnosisDetails[diagnosisId.value]
        
        if (!diagnosisDetail.value) {
          uni.showToast({
            title: t('common.request_failed'),
            icon: 'none'
          })
        }
      } catch (error) {
        console.error('加载诊断详情失败:', error)
        uni.showToast({
          title: t('common.request_failed'),
          icon: 'none'
        })
      } finally {
        loading.value = false
      }
    }, 500)

    /* 实际接口调用代码（已注释）
    try {
      const res = await getDiagnosisDetail(diagnosisId.value)
      
      if (res.code === 0 || res.code === 200) {
        diagnosisDetail.value = res.data || res.result
      } else {
        uni.showToast({
          title: res.message || t('common.request_failed'),
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载诊断详情失败:', error)
      uni.showToast({
        title: t('common.request_failed'),
        icon: 'none'
      })
    } finally {
      loading.value = false
    }
    */
  }

  // 格式化日期
  const formatDate = (dateStr) => {
    if (!dateStr) return '-'
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hour = String(date.getHours()).padStart(2, '0')
    const minute = String(date.getMinutes()).padStart(2, '0')
    return `${year}-${month}-${day} ${hour}:${minute}`
  }

  // 获取性别文本
  const getGenderText = (gender) => {
    if (gender === 'male' || gender === '男' || gender === 1) {
      return t('diagnosis.detail.male')
    } else if (gender === 'female' || gender === '女' || gender === 2) {
      return t('diagnosis.detail.female')
    }
    return t('diagnosis.detail.unknown')
  }
</script>

<style scoped lang="scss">
.diagnosis-detail-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 100rpx 0;

  .loading-text {
    font-size: 28rpx;
    color: #999;
  }
}

.detail-content {
  .info-card {
    background: #fff;
    border-radius: 12rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);

    .card-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 24rpx;
      padding-bottom: 16rpx;
      border-bottom: 2rpx solid #f0f0f0;
    }

    .info-row {
      display: flex;
      align-items: center;
      margin-bottom: 20rpx;
      font-size: 28rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .label {
        color: #999;
        min-width: 180rpx;
      }

      .value {
        flex: 1;
        color: #333;

        &.amount {
          color: #ff6b35;
          font-weight: bold;
        }
      }

      .invoice-badge {
        padding: 8rpx 16rpx;
        border-radius: 20rpx;
        font-size: 22rpx;
        background: #fff3e0;
        color: #ff9800;

        &.invoiced {
          background: #e8f5e9;
          color: #4caf50;
        }
      }
    }

    .content-section {
      margin-bottom: 24rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .section-title {
        font-size: 28rpx;
        font-weight: bold;
        color: #666;
        margin-bottom: 12rpx;
      }

      .section-content {
        font-size: 28rpx;
        color: #333;
        line-height: 1.8;
        padding: 20rpx;
        background: #f8f8f8;
        border-radius: 8rpx;
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;

  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}
</style>

