<template>
  <view class="container">
    <!-- 卡片信息 -->
    <view class="card">
      <view class="info">
        <view>📅 {{ currentDate }}</view>
        <view>👤 {{ memberInfo.name || memberInfo.username || t('order.select_member') }}</view>
        <view>🎂 {{ memberInfo.date_of_birth || t('order.not_filled') }}</view>
      </view>
      <button class="member-btn" @click="gotoMemberSelect">{{ t('order.choose_member') }}</button>
    </view>

    <!-- 可折叠表单区域 -->
    <view class="form-section">
      <view class="collapse-header row-flex" @click="formCollapsed = !formCollapsed">
        <!-- <text class="form-label">诊断信息</text> -->
        <view class="flex-spacer"></view>
        <text class="collapse-arrow">{{ formCollapsed ? '▼' : '▲' }}</text>
      </view>

      <view v-show="!formCollapsed">
        <!-- 治疗目的 多选 点击高亮 -->
        <view class="form-row">
          <view class="form-label full-width">{{ t('order.purpose') }}</view>
          <view class="select-group left-align">
            <view
              v-for="item in purposeOptions"
              :key="item"
              class="select-item"
              :class="{ selected: formData.objective_list.includes(item) }"
              @click="togglePurpose(item)"
              >{{ item }}
            </view>
          </view>
        </view>
        <!-- 疼痛方式 单选 点击高亮 -->
        <view class="form-row">
          <view class="form-label full-width">{{ t('order.pain_type') }}</view>
          <view class="select-group left-align">
            <view
              v-for="item in painTypeOptions"
              :key="item"
              class="select-item"
              :class="{ selected: formData.pain_mode === item }"
              @click="selectPainType(item)"
              >{{ item }}</view
            >
          </view>
        </view>
        <!-- 疼痛指数 单选 点击高亮 -->
        <view class="form-row">
          <view class="form-label full-width">{{ t('order.pain_index') }}</view>
          <view class="select-group left-align">
            <view
              v-for="item in painIndex"
              :key="item"
              class="select-item"
              :class="{ selected: formData.pain_value === item }"
              @click="selectPainIndex(item)"
              >{{ item }}</view
            >
          </view>
        </view>
        <!-- 是否有困难仰卧或者俯卧 单选 点击高亮 -->
        <view class="form-row">
          <view class="form-label full-width">{{ t('order.sleep_difficulty') }}</view>
          <view class="select-group left-align">
            <view class="select-item" :class="{ selected: formData.type === true }" @click="selectSleepy('是')">{{
              t('order.common_yes')
            }}</view>
            <view class="select-item" :class="{ selected: formData.type === false }" @click="selectSleepy('否')">{{
              t('order.common_no')
            }}</view>
          </view>
        </view>
      </view>
    </view>

    <!-- 主诉/检查/症状合并为一个折叠面板 -->
    <view class="form-section">
      <view class="collapse-header row-flex" @click="collapse.zhusuGroup = !collapse.zhusuGroup">
        <!-- <text class="form-label">主诉/检查/症状</text> -->
        <view class="flex-spacer"></view>
        <text class="collapse-arrow">{{ collapse.zhusuGroup ? '▼' : '▲' }}</text>
      </view>
      <view v-show="!collapse.zhusuGroup">
        <!-- 主诉 -->
        <view class="form-row row-flex">
          <view class="form-label">{{ t('order.main_complaint') }}</view>
          <view class="flex-spacer"></view>
          <button class="fill-helper-btn" @click.stop="gotoZhusuHelper">{{ t('order.fill_helper') }}</button>
        </view>
        <textarea
          v-model="formData.main_complaint"
          class="form-textarea"
          :placeholder="t('order.input_main_complaint')"
          disabled />
        <!-- 检查 -->
        <view class="form-row row-flex">
          <view class="form-label">{{ t('order.inspect') }}</view>
          <view class="flex-spacer"></view>
          <button class="fill-helper-btn" @click.stop="gotoJianchaHelper">{{ t('order.fill_helper') }}</button>
        </view>
        <textarea v-model="formData.inspect" class="form-textarea" :placeholder="t('order.input_inspect')" disabled />
        <!-- 症状 -->
        <view class="form-row row-flex">
          <view class="form-label">{{ t('order.symptom') }}</view>
          <view class="flex-spacer"></view>
          <button class="fill-helper-btn" @click.stop="gotoZhengzhuangHelper">{{ t('order.fill_helper') }}</button>
        </view>
        <textarea v-model="formData.symptom" class="form-textarea" :placeholder="t('order.input_symptom')" disabled />

        <!-- 部位 -->
        <view class="form-row row-flex">
          <view class="form-label">{{ t('order.part') }}</view>
          <view class="flex-spacer"></view>
          <button class="fill-helper-btn" @click.stop="gotoBodyHelper">{{ t('order.fill_helper') }}</button>
        </view>
        <textarea v-model="formData.part" class="form-textarea" :placeholder="t('order.input_part')" disabled />

        <!-- 治疗方法 -->
        <view class="form-row row-flex">
          <view class="form-label">{{ t('order.method') }}</view>
          <view class="flex-spacer"></view>
          <button class="fill-helper-btn" @click.stop="gotoTreatmentmethodHelper">{{ t('order.fill_helper') }}</button>
        </view>
        <textarea v-model="formData.method" class="form-textarea" :placeholder="t('order.input_method')" disabled />

        <!-- 结果 -->
        <view class="form-row row-flex">
          <view class="form-label">{{ t('order.result') }}</view>
          <view class="flex-spacer"></view>
          <button class="fill-helper-btn" @click.stop="gotoResultHelper">{{ t('order.fill_helper') }}</button>
        </view>
        <textarea v-model="formData.result" class="form-textarea" :placeholder="t('order.input_result')" disabled />

        <view class="form-row">
          <view class="form-label">{{ t('order.plan') }}</view>

          <view style="display: flex; align-items: center; flex-wrap: wrap; gap: 8px">
            <text>{{ t('order.beforeDays') }}</text>

            <picker :range="daysOptions" :value="planDayIndex" @change="onPlanDayChange">
              <view class="custom-picker">
                <text>{{ formData.plan_day || '' }}</text>
                <text class="arrow">&#9662;</text>
              </view>
            </picker>

            <text>{{ t('order.afterDays') }}</text>

            <picker :range="timesOptions" :value="planTimesIndex" @change="onPlanTimesChange">
              <view class="custom-picker">
                <text>{{ formData.plan_ce || '' }}</text>
                <text class="arrow">&#9662;</text>
              </view>
            </picker>

            <text>{{ t('order.timesSuffix') }}</text>
          </view>
        </view>
        <!-- 补充说明 -->
        <view class="form-row">
          <view class="form-label">{{ t('order.describe') }}</view>
          <textarea v-model="formData.describe" class="form-textarea" :placeholder="t('order.input_describe')" />
        </view>
        <!-- 文档上传 -->
        <view class="form-row">
          <view class="form-label">{{ t('order.document') }}</view>
          <view class="upload-area" @click="chooseFile">
            <view v-if="!formData.files.length">{{ t('order.drag_upload') }}</view>
            <view v-else>
              <view v-for="(file, idx) in formData.files" :key="file.url" class="uploaded-file">
                <text class="file-name">{{ file.name }}</text>
                <button class="delete-btn" @click.stop="removeFile(idx)">{{ t('order.common_delete') }}</button>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 产品选择区 -->
    <view v-if="shouldShowProductSelection" class="form-section">
      <view class="section-header">
        <text class="section-title">📦 {{ t('order.selected_products') }}</text>
      </view>

      <!-- 已选产品列表 -->
      <view v-if="selectedProducts.length > 0" class="selected-products-list">
        <view v-for="(product, index) in selectedProducts" :key="product.id" class="selected-product-item">
          <view class="product-info-group">
            <image :src="product.show_img" class="product-thumb" />
            <view class="product-info">
              <view class="product-title">{{ product.name }}</view>
              <view class="product-meta">
                <!-- <text class="product-price">￥{{ product.price }}</text> -->
                <text class="product-duration">{{ product.duration }}{{ t('order.order_minute') }}</text>
                <text class="product-type" style="font-size: 12px; color: #666; margin-left: 8px">
                  ({{ getProductTypeText(product.type) }})
                </text>
              </view>
            </view>
          </view>
          <button class="remove-product-btn" @click="removeProduct(index)">{{ t('order.remove_product') }}</button>
        </view>
      </view>

      <!-- 选择产品按钮 -->
      <view class="product-selection-buttons">
        <button
          class="fill-helper-btn"
          @click="gotoProductSelect('0')"
          :class="{ 'disabled-btn': !formData.objective_list.includes(t('order.purpose_massage')) }">
          {{ t('order.select_massage_product') }}
        </button>
        <button
          class="fill-helper-btn"
          @click="gotoProductSelect('1')"
          :class="{ 'disabled-btn': !formData.objective_list.includes(t('order.purpose_acupuncture')) }">
          {{ t('order.select_acupuncture_product') }}
        </button>
      </view>

      <!-- 提示信息 -->
      <view
        v-if="
          !formData.objective_list.includes(t('order.purpose_massage')) &&
          !formData.objective_list.includes(t('order.purpose_acupuncture'))
        "
        class="selection-tip">
        <text class="tip-text">💡 {{ t('order.select_purpose_tip') }}</text>
      </view>
    </view>

    <!-- 签名状态展示区 -->
    <view class="form-section">
      <view class="form-row row-flex">
        <view class="flex-spacer"></view>
        <view v-if="signImage" class="signature-row">
          <image :src="signImage" class="signature-thumb" />
          <button class="fill-helper-btn signature-btn" @click="gotoSign">{{ t('order.re_sign') }}</button>
        </view>
        <view v-else>
          <button class="fill-helper-btn" @click="gotoSign">{{ t('order.go_sign') }}</button>
        </view>
      </view>
    </view>

    <!-- 固定底部提交按钮 -->
    <view class="fixed-bottom-btn">
      <button class="fill-btn" @click="submitForm">{{ t('order.common_submit') }}</button>
    </view>
  </view>
</template>

<script setup>
  import { ref, reactive, computed, onMounted } from 'vue'
  import { onLoad, onReady, onShow } from '@dcloudio/uni-app'
  import { useUserStore } from '@/store/user.js'
  import { treatmentRecord, uploadInfoBase } from '@/api/order.js'
  import { resetSignature } from '@/api/user.js'
  import { useI18n } from 'vue-i18n'
  import { uploadFileToOSS } from '@/utils/oss-upload.js'

  // 1. 初始化 (i18n, store)
  const { t } = useI18n()
  const userStore = useUserStore()

  // 2. 静态数据
  const painIndex = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
  const daysOptions = [1, 2, 3, 5, 7, 10, 14, 30]
  const timesOptions = [1, 2, 3, 5, 7, 10]

  // 3. 响应式状态 (ref & reactive)
  const formData = reactive({
    objective_list: [], // 治疗目的
    pain_mode: '', // 疼痛方式
    pain_value: '', // 疼痛指数
    type: '', // 是否有困难仰卧或者俯卧
    main_complaint: '', // 主诉
    inspect: '', // 检查
    symptom: '', // 症状
    part: '', // 部位
    method: '', // 治疗方法
    result: '', // 结果
    plan_day: '', // 治疗天数
    plan_ce: '', // 治疗次数
    describe: '', // 补充说明
    signature: '', // 签名文件路径
    patient_id: '', // 会员id
    files: [], // 存储所有已上传文件对象 {name, url, id, save_name}
    file_id: [], // 存储所有已上传文件的id
    selected_products: [], // 已选产品ID列表
    good_id: null, // 兼容旧的单个产品ID

    // 存储选择的id
    main_complaint_ids: [],
    inspect_ids: [],
    symptom_ids: [],
    part_ids: [],
    method_ids: [],
    result_ids: []
  })

  const planDayIndex = ref(null)
  const planTimesIndex = ref(null)
  const formCollapsed = ref(false)
  const collapse = ref({ zhusuGroup: false })
  const currentDate = ref(getToday())

  const memberInfo = ref({})
  const selectedProducts = ref([]) // 已选产品完整信息列表
  const signImage = ref('') // 当前签名图片URL

  // 用于暂存从助手页回传的数据，避免重复渲染
  const zhusuSelected = ref([])
  const jianchaSelected = ref([])
  const zhengzhuangSelected = ref([])
  const bodySelected = ref([])
  const treatmentmethodSelected = ref([])
  const resultSelected = ref([])
  const fromZhongYao = ref(false) // 标记是否从中药处方页跳转

  // 4. Computed 属性
  const userInfo = computed(() => userStore.userInfo)

  const purposeOptions = computed(() => {
    const options = [t('order.purpose_massage'), t('order.purpose_acupuncture')]
    if (fromZhongYao.value) {
      options.push(t('order.purpose_medicine'))
    }
    return options
  })

  const painTypeOptions = computed(() => [
    t('order.pain_type_1'),
    t('order.pain_type_2'),
    t('order.pain_type_3'),
    t('order.pain_type_4')
  ])

  // 产品选择区域始终显示
  const shouldShowProductSelection = computed(() => true)

  // 5. 生命周期钩子
  onLoad(options => {
    // 检查是否从中药处方页跳转
    if (options && options.from === 'zhong') {
      fromZhongYao.value = true
    }
  })

  onReady(() => {
    uni.setNavigationBarTitle({
      title: t('order.title')
    })
  })

  onMounted(() => {
    if (userInfo.value.signature) {
      signImage.value = userInfo.value.signature
    }
  })

  onShow(() => {
    // 监听各种选择页面回传的数据
    uni.$once('signImage', img => {
      signImage.value = img
    })

    uni.$once('memberSelected', member => {
      memberInfo.value = member
      currentDate.value = getToday()
      formData.patient_id = member.id
    })

    uni.$once('productSelected', product => {
      const existingIndex = selectedProducts.value.findIndex(p => p.id === product.id)
      if (existingIndex === -1) {
        selectedProducts.value.push({ ...product })
        updateFormDataProducts()
      } else {
        console.log('产品已存在，跳过添加')
      }
    })

    // 处理从本地存储恢复数据的兜底逻辑
    handleStorageData('helper_selected_product', localProduct => {
      const existingIndex = selectedProducts.value.findIndex(p => p.id === localProduct.id)
      if (existingIndex === -1) {
        selectedProducts.value.push({ ...localProduct })
        updateFormDataProducts()
      }
    })

    handleStorageData('helper_selected_mainComplaint', data => {
      zhusuSelected.value = data
      const displayTexts = data.map(item => getDisplayText(item))
      formData.main_complaint = displayTexts.join('，')
      formData.main_complaint_ids = data.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
    })

    handleStorageData('helper_selected_examination', data => {
      jianchaSelected.value = data
      const displayTexts = data.map(item => getDisplayText(item))
      formData.inspect = displayTexts.join('，')
      formData.inspect_ids = data.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
    })

    handleStorageData('helper_selected_symptom', data => {
      zhengzhuangSelected.value = data
      const displayTexts = data.map(item => getDisplayText(item))
      formData.symptom = displayTexts.join('，')
      formData.symptom_ids = data.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
    })

    handleStorageData('helper_selected_area', data => {
      bodySelected.value = data
      const displayTexts = data.map(item => getDisplayText(item))
      formData.part = displayTexts.join('，')
      formData.part_ids = data.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
    })

    handleStorageData('helper_selected_method', data => {
      treatmentmethodSelected.value = data
      const displayTexts = data.map(item => getDisplayText(item))
      formData.method = displayTexts.join('，')
      formData.method_ids = data.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
    })

    handleStorageData('helper_selected_outcome', data => {
      resultSelected.value = data
      const displayTexts = data.map(item => getDisplayText(item))
      formData.result = displayTexts.join('，')
      formData.result_ids = data.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
    })

    handleStorageData('helper_selected_member', data => {
      memberInfo.value = data
      currentDate.value = getToday()
      formData.patient_id = data.id
    })
  })

  // 6. 方法
  function getToday() {
    const d = new Date()
    const y = d.getFullYear()
    const m = (d.getMonth() + 1).toString().padStart(2, '0')
    const day = d.getDate().toString().padStart(2, '0')
    return `${y}-${m}-${day}`
  }

  // 提取的本地存储处理函数
  function handleStorageData(key, callback) {
    const data = uni.getStorageSync(key)
    if (data) {
      callback(data)
      uni.removeStorageSync(key)
    }
  }

  // 更新 formData 中的产品ID列表
  function updateFormDataProducts() {
    formData.selected_products = selectedProducts.value.map(p => p.id)
    if (selectedProducts.value.length > 0) {
      formData.good_id = selectedProducts.value[0].id
    } else {
      formData.good_id = null
    }
  }

  function togglePurpose(item) {
    const idx = formData.objective_list.indexOf(item)
    if (idx > -1) {
      formData.objective_list.splice(idx, 1)
      if (item === t('order.purpose_acupuncture')) clearAcupunctureProducts()
      else if (item === t('order.purpose_massage')) clearMassageProducts()
    } else {
      formData.objective_list.push(item)
    }
  }

  function selectPainType(item) {
    formData.pain_mode = item
  }

  function selectPainIndex(item) {
    formData.pain_value = item
  }

  function selectSleepy(val) {
    formData.type = val === '是'
  }

  function validateForm() {
    if (!formData.signature) {
      uni.showToast({ title: '请先完成签名', icon: 'none' })
      return false
    }
    return true
  }

  async function submitForm() {
    formData.signature = userInfo.value.signature_path
    formData.file_id = formData.files.map(file => file.id)
    formData.objective = formData.objective_list.join(';')

    if (!validateForm()) return

    const allProductIds = formData.selected_products || []
    if (formData.objective_list.length > 0 && allProductIds.length === 0) {
      uni.showToast({ title: t('order.select_product'), icon: 'error' })
      return
    }

    if (!formData.patient_id) {
      uni.showToast({ title: t('order.select_member'), icon: 'error' })
      return
    }

    // 创建一个干净的提交对象，避免提交 null 值
    const submissionData = {}
    for (const key in formData) {
      if (formData[key] !== null && formData[key] !== '') {
        // 对于文本字段，将id数组拼接成字符串（使用英文逗号）
        if (key === 'main_complaint') {
          submissionData[key] = formData.main_complaint_ids && formData.main_complaint_ids.length > 0 
            ? formData.main_complaint_ids.join(',') 
            : ''
        } else if (key === 'inspect') {
          submissionData[key] = formData.inspect_ids && formData.inspect_ids.length > 0 
            ? formData.inspect_ids.join(',') 
            : ''
        } else if (key === 'symptom') {
          submissionData[key] = formData.symptom_ids && formData.symptom_ids.length > 0 
            ? formData.symptom_ids.join(',') 
            : ''
        } else if (key === 'part') {
          submissionData[key] = formData.part_ids && formData.part_ids.length > 0 
            ? formData.part_ids.join(',') 
            : ''
        } else if (key === 'method') {
          submissionData[key] = formData.method_ids && formData.method_ids.length > 0 
            ? formData.method_ids.join(',') 
            : ''
        } else if (key === 'result') {
          submissionData[key] = formData.result_ids && formData.result_ids.length > 0 
            ? formData.result_ids.join(',') 
            : ''
        } else {
          submissionData[key] = formData[key]
        }
      }
    }

    try {
      const res = await treatmentRecord(submissionData)
      if (res.code === 200) {
        uni.showToast({ title: res.message, icon: 'success' })
        uni.switchTab({ url: '/pages/my/my' })
      } else {
        uni.showToast({ title: res.message, icon: 'error' })
      }
    } catch (error) {
      console.error('提交失败:', error)
      uni.showToast({ title: '提交失败，请重试', icon: 'error' })
    }
  }

  function gotoSign() {
    uni.navigateTo({
      url: '/pages/order/sign',
      events: {
        signImage: img => {
          signImage.value = img
          updateUserSign(img)
        }
      }
    })
  }

  async function updateUserSign(img) {
    try {
      const res = await resetSignature({ signature: img, user_id: userInfo.value.id })
      if (res.code === 200) {
        // 更新 Pinia store 和本地缓存
        const updatedUserInfo = {
          ...userInfo.value,
          signature: res.result.url,
          signature_path: res.result.save_path
        }
        userStore.updateUserInfo(updatedUserInfo) // 假设 store 有一个 setUserInfo action
        signImage.value = res.result.url
      }
    } catch (error) {
      console.error('更新签名失败:', error)
    }
  }

  function gotoMemberSelect() {
    uni.navigateTo({ url: '/pages/order/member-select' })
  }

  function gotoProductSelect(type) {
    if (type === '0' && !formData.objective_list.includes(t('order.purpose_massage'))) {
      uni.showToast({ title: t('order.select_massage_purpose_first'), icon: 'none' })
      return
    }
    if (type === '1' && !formData.objective_list.includes(t('order.purpose_acupuncture'))) {
      uni.showToast({ title: t('order.select_acupuncture_purpose_first'), icon: 'none' })
      return
    }
    uni.navigateTo({ url: `/pages/order/product-select?type=${type}` })
  }

  // 当前选择的文件类型：'image' 或 'document'
  const currentFileType = ref('')

  function chooseFile() {
    // 显示选择器，让用户选择是选择图片还是文档
    uni.showActionSheet({
      itemList: [t('order.select_image'), t('order.select_document')],
      success: (res) => {
        if (res.tapIndex === 0) {
          // 选择图片
          currentFileType.value = 'image'
          chooseImage()
        } else if (res.tapIndex === 1) {
          // 选择文档
          currentFileType.value = 'document'
          chooseDocument()
        }
      }
    })
  }

  // 选择图片
  function chooseImage() {
    uni.chooseMedia({
      count: 2,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success(res) {
        res.tempFiles.forEach(item => {
          processSelectedFile(item.tempFilePath, item.name || 'image.jpg')
        })
      },
      fail(err) {
        console.error('选择图片失败:', err)
        uni.showToast({ 
          title: t('order.select_image_failed'), 
          icon: 'none' 
        })
      }
    })
  }

  // 选择文档
  function chooseDocument() {
    const iOSFileSelect = uni.requireNativePlugin('YangChuan-YCiOSFileSelect'); 
       // apple document-types 文件类型参数 https://developer.apple.com/library/archive/documentation/Miscellaneous/Reference/UTIRef/Articles/System-DeclaredUniformTypeIdentifiers.html 
       // 只允许 PDF 和 Word 文档
       let params = { 
         "document-types":[
           "com.adobe.pdf",           // PDF
           "com.microsoft.word.doc",  // Word (.doc)
           "org.openxmlformats.wordprocessingml.document"  // Word (.docx)
         ], 
         "isBase64":0 
       } 
       iOSFileSelect.show(params, result => { 
		   console.log('选取成功',result)
           let status = parseInt(result.status); 
           // 状态200选取成功
           if(status == 200){ 
               let url = result.url; 
               // 从 result 对象中获取文件名，如果没有则从 URL 中提取
               let fileName = result.name || result.fileName || ''
               
               if (!fileName) {
                 try {
                   // 从 URL 中提取文件名
                   const urlParts = url.split('/')
                   fileName = urlParts[urlParts.length - 1] || 'document'
                   // 如果文件名包含查询参数，移除它们
                   if (fileName.includes('?')) {
                     fileName = fileName.split('?')[0]
                   }
                   // 如果文件名包含编码，尝试解码
                   try {
                     fileName = decodeURIComponent(fileName)
                   } catch (e) {
                     // 解码失败，使用原文件名
                   }
                 } catch (e) {
                   console.error('提取文件名失败:', e)
                   fileName = 'document'
                 }
               }
               
               // 清理文件名：移除可能包含的 MIME 类型信息
               // 如果文件名包含 MIME 类型（如 vnd.openxmlformats-officedocument.wordprocessingml.document），需要清理
               fileName = fileName.replace(/\.vnd\.openxmlformats-officedocument\.wordprocessingml\.document$/i, '.docx')
               fileName = fileName.replace(/\.application\/msword$/i, '.doc')
               fileName = fileName.replace(/\.application\/pdf$/i, '.pdf')
               
               // 规范化文件名：确保扩展名正确
               const validExts = ['pdf', 'doc', 'docx']
               const currentExt = getFileExtension(fileName)
               
               // 如果当前扩展名不是有效的文档扩展名，需要修正
               if (!validExts.includes(currentExt)) {
                 // 尝试从 URL 或 result 中判断文件类型
                 let correctExt = ''
                 if (url.includes('.docx') || (result.type && result.type.includes('docx'))) {
                   correctExt = 'docx'
                 } else if (url.includes('.doc') || (result.type && result.type.includes('doc'))) {
                   correctExt = 'doc'
                 } else if (url.includes('.pdf') || (result.type && result.type.includes('pdf'))) {
                   correctExt = 'pdf'
                 } else {
                   // 默认使用 .docx
                   correctExt = 'docx'
                 }
                 
                 // 移除旧的扩展名（如果有），添加正确的扩展名
                 const nameWithoutExt = fileName.replace(/\.[^.]*$/, '')
                 fileName = nameWithoutExt + '.' + correctExt
               } else {
                 // 如果文件名没有扩展名，添加默认扩展名
                 if (!fileName.includes('.')) {
                   // 尝试从 URL 或 result 中判断文件类型
                   if (url.includes('.docx') || (result.type && result.type.includes('docx'))) {
                     fileName = fileName + '.docx'
                   } else if (url.includes('.doc') || (result.type && result.type.includes('doc'))) {
                     fileName = fileName + '.doc'
                   } else if (url.includes('.pdf') || (result.type && result.type.includes('pdf'))) {
                     fileName = fileName + '.pdf'
                   } else {
                     // 默认使用 .docx
                     fileName = fileName + '.docx'
                   }
                 }
               }
               
               console.log('提取的文件名:', fileName)
               
               uni.showLoading({ title: t('common.uploading'), mask: true })
               
               uni.downloadFile({ 
                 url: url, 
                 success: function(res) { 
                   if(res.statusCode == 200){ 
                     // filePath 可用于上传的路径
                     let filePath = res.tempFilePath
                     // 调用 processSelectedFile 处理文件上传
                     processSelectedFile(filePath, fileName)
                   } else {
                     uni.hideLoading()
                     uni.showToast({ 
                       title: t('order.download_file_failed'), 
                       icon: 'none' 
                     })
                   }
                 },
                 fail: function(err) {
                   uni.hideLoading()
                   console.error('下载文件失败:', err)
                   uni.showToast({ 
                     title: t('order.download_file_failed'), 
                     icon: 'none' 
                   })
                 }
               }); 
           } else {
             uni.showToast({ 
               title: t('order.select_file_failed'), 
               icon: 'none' 
             })
           }
       }); 
  }

  // 安全地获取文件扩展名（处理多个点的情况）
  function getFileExtension(fileName) {
    if (!fileName) return ''
    // 使用 lastIndexOf 获取最后一个点的位置，更可靠
    const lastDotIndex = fileName.lastIndexOf('.')
    if (lastDotIndex === -1 || lastDotIndex === fileName.length - 1) {
      return ''
    }
    return fileName.substring(lastDotIndex + 1).toLowerCase()
  }

  // 验证文件类型
  function validateFileType(fileName, expectedType) {
    if (!fileName) return false
    
    const ext = getFileExtension(fileName)
    
    if (expectedType === 'image') {
      // 只允许图片格式
      const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp']
      return imageExts.includes(ext)
    } else if (expectedType === 'document') {
      // 只允许 PDF 和 Word 文档
      const documentExts = ['pdf', 'doc', 'docx']
      return documentExts.includes(ext)
    }
    
    return false
  }

  // 处理选择的文件（图片或文档）转换为 base64
  function processSelectedFile(filePath, fileName) {
    console.log("processSelectedFile 被调用，filePath:", filePath, "fileName:", fileName)
    
    // 验证文件类型
    if (!validateFileType(fileName, currentFileType.value)) {
      uni.hideLoading()
      if (currentFileType.value === 'image') {
        uni.showToast({
          title: t('order.only_image_allowed') || '只能上传图片文件',
          icon: 'none'
        })
      } else if (currentFileType.value === 'document') {
        uni.showToast({
          title: t('order.only_pdf_word_allowed') || '只能上传 PDF 或 Word 文档',
          icon: 'none'
        })
      }
      return
    }
    
    // #ifdef APP-PLUS
    // App 端使用 plus.io 读取文件
    // 处理文件路径，确保格式正确
    let normalizedPath = filePath
    if (normalizedPath && !normalizedPath.startsWith('file://') && !normalizedPath.startsWith('/')) {
      // 如果路径不是以 file:// 或 / 开头，可能需要添加前缀
      normalizedPath = normalizedPath.startsWith('_') ? normalizedPath : '/' + normalizedPath
    }
    
    console.log("标准化后的文件路径：", normalizedPath)
    
    plus.io.resolveLocalFileSystemURL(normalizedPath, entry => {
      console.log("文件路径解析成功，entry:", entry)
      entry.file(file => {
        const reader = new plus.io.FileReader()
        reader.onloadend = e => {
          let base64Str = e.target.result // 获取完整的 Data URL

          // 根据文件扩展名确定正确的 MIME 类型
          // 注意：使用简单的 MIME 类型，避免后端从复杂的 MIME 类型中提取错误的扩展名
          const ext = getFileExtension(fileName)
          let correctMimeType = ''
          
          if (ext === 'pdf') {
            correctMimeType = 'application/pdf'
          } else if (ext === 'doc') {
            correctMimeType = 'application/msword'
          } else if (ext === 'docx') {
            // .docx 的正确 MIME 类型
            correctMimeType = 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
          } else if (['jpg', 'jpeg'].includes(ext)) {
            correctMimeType = 'image/jpeg'
          } else if (ext === 'png') {
            correctMimeType = 'image/png'
          } else if (ext === 'gif') {
            correctMimeType = 'image/gif'
          }
          
          // 关键步骤：移除 Base64 数据部分可能存在的换行符和回车符
          // 正则表达式 /\s/g 会匹配任何空白字符，包括空格、制表符、换行符等
          // 我们只清理逗号后面的数据部分，避免影响前面的 MIME 类型
          const parts = base64Str.split(',')
          if (parts.length > 1) {
            const header = parts[0]
            const data = parts[1].replace(/\s/g, '') // 清理数据部分
            
            // 如果识别到了正确的 MIME 类型，替换 header
            let finalHeader = header
            if (correctMimeType) {
              finalHeader = `data:${correctMimeType};base64`
            }
            
            const cleanedBase64Str = finalHeader + ',' + data // 重新拼接
            
            // 将文件名信息添加到上传数据中，以便后端使用正确的文件名
            // 注意：这里我们需要修改 uploadAndSaveFile 函数来接收文件名参数
            uploadAndSaveFile(cleanedBase64Str, fileName)
          } else {
            // 如果没有逗号，说明格式可能不对，尝试直接使用
            uploadAndSaveFile(base64Str, fileName)
          }
        }
        reader.onerror = err => {
          console.error('读取文件失败:', err)
          uni.hideLoading()
          uni.showToast({ 
            title: t('order.read_file_failed'), 
            icon: 'none' 
          })
        }
        reader.readAsDataURL(file)
      }, err => {
        console.error('获取文件对象失败:', err)
        uni.hideLoading()
        uni.showToast({ 
          title: t('order.read_file_failed'), 
          icon: 'none' 
        })
      })
    }, err => {
      console.error('解析文件路径失败:', err)
      uni.hideLoading()
      uni.showToast({ 
        title: t('order.read_file_failed'), 
        icon: 'none' 
      })
    })
    // #endif
    
    // #ifndef APP-PLUS
    // 非 App 端使用 uni.getFileSystemManager 读取文件
    uni.getFileSystemManager().readFile({
      filePath: filePath,
      encoding: 'base64',
      success: (res) => {
        // 根据文件扩展名确定 MIME 类型
        const ext = getFileExtension(fileName || filePath)
        let mimeType = 'application/octet-stream'
        
        if (ext === 'pdf') {
          mimeType = 'application/pdf'
        } else if (['jpg', 'jpeg'].includes(ext)) {
          mimeType = 'image/jpeg'
        } else if (ext === 'png') {
          mimeType = 'image/png'
        } else if (ext === 'gif') {
          mimeType = 'image/gif'
        } else if (ext === 'doc') {
          mimeType = 'application/msword'
        } else if (ext === 'docx') {
          mimeType = 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
        } else if (ext === 'xls' || ext === 'xlsx') {
          mimeType = 'application/vnd.ms-excel'
        } else if (ext === 'ppt' || ext === 'pptx') {
          mimeType = 'application/vnd.ms-powerpoint'
        }
        
        const base64Str = `data:${mimeType};base64,${res.data}`
        uploadAndSaveFile(base64Str, fileName)
      },
      fail: (err) => {
        console.error('读取文件失败:', err)
        uni.hideLoading()
        uni.showToast({ 
          title: t('order.read_file_failed'), 
          icon: 'none' 
        })
      }
    })
    // #endif
  }

  async function uploadAndSaveFile(file, fileName = '') {
    try {
      // 构建上传数据，包含 base64 数据
      const uploadData = {
        data: file
      }
      
      // 判断是否为文档文件（非图片），如果是文档则添加 file_name 参数
      if (fileName) {
        const ext = getFileExtension(fileName)
        const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp']
        const isImage = imageExts.includes(ext)
        
        // 只有非图片文件（文档）才传递 file_name 参数
        if (!isImage) {
          uploadData.file_name = fileName
        }
      }
      
      const res = await uploadInfoBase(uploadData)
      formData.files.push({
        name: res.result.save_name,
        url: res.result.url,
        id: res.result.id,
        save_name: res.result.save_name
      })
      uni.hideLoading()
      uni.showToast({ 
        title: t('common.success'), 
        icon: 'success',
        duration: 1500
      })
    } catch (e) {
      uni.hideLoading()
      uni.showToast({ title: t('common.upload_failed'), icon: 'none' })
    }
  }

  function removeFile(idx) {
    formData.files.splice(idx, 1)
  }

  function onPlanDayChange(e) {
    planDayIndex.value = e.detail.value
    formData.plan_day = daysOptions[planDayIndex.value]
  }

  function onPlanTimesChange(e) {
    planTimesIndex.value = e.detail.value
    formData.plan_ce = timesOptions[planTimesIndex.value]
  }
  // 根据当前语言获取显示文本
  const getDisplayText = (item) => {
    const currentLang = uni.getStorageSync('userLanguage') || 'en'
    if (currentLang === 'zh-Hans' || currentLang === 'zh') {
      return item.zh_name || item.name || item.label
    } else {
      return item.en_name || item.name || item.label
    }
  }

  // 统一的助手页面跳转函数 (核心修改)
  const gotoHelper = (type, titleKey, selectedRef, formField) => {
    const storageKey = `helper_selected_${type}`
    uni.removeStorageSync(storageKey) // 跳转前清空，避免干扰
    
    // 在函数内部创建一个对 getDisplayText 的引用，确保事件回调能访问到
    const displayTextFn = getDisplayText
    
    // 传递选中的数据对象数组
    const url = `/pages/order/zhuShouHelper?type=${type}&title=${encodeURIComponent(
      t(titleKey)
    )}&selected=${encodeURIComponent(JSON.stringify(selectedRef.value))}`

    uni.navigateTo({
      url,
      events: {
        helperSelected: selectedData => {
          // selectedData 现在是完整的数据对象数组
          selectedRef.value = selectedData

          if (formField) {
            // 根据当前语言显示对应的文本
            const displayTexts = selectedData.map(item => displayTextFn(item))
            formData[formField] = displayTexts.join('，')
            
            // 存储 id 集合（用于提交表单）
            const idsField = `${formField}_ids`
            if (formData.hasOwnProperty(idsField)) {
              formData[idsField] = selectedData.map(item => item.id || item.value).filter(id => id !== null && id !== undefined)
            }
          }
          uni.removeStorageSync(storageKey) // 成功返回后也清理一下
        }
      }
    })
  }

  const gotoZhusuHelper = () => gotoHelper('mainComplaint', 'order.main_complaint', zhusuSelected, 'main_complaint')
  const gotoJianchaHelper = () => gotoHelper('examination', 'order.inspect', jianchaSelected, 'inspect')
  const gotoZhengzhuangHelper = () => gotoHelper('symptom', 'order.symptom', zhengzhuangSelected, 'symptom')
  const gotoBodyHelper = () => gotoHelper('area', 'order.part', bodySelected, 'part')
  const gotoTreatmentmethodHelper = () => gotoHelper('method', 'order.method', treatmentmethodSelected, 'method')
  const gotoResultHelper = () => gotoHelper('outcome', 'order.result', resultSelected, 'result')

  function removeProduct(index) {
    selectedProducts.value.splice(index, 1)
    updateFormDataProducts()
  }

  function clearProductsByType(typeToClear) {
    selectedProducts.value = selectedProducts.value.filter(product => String(product.type) !== String(typeToClear))
    updateFormDataProducts()
  }

  const clearAcupunctureProducts = () => clearProductsByType('1')
  const clearMassageProducts = () => clearProductsByType('0')

  function getProductTypeText(type) {
    const typeStr = String(type)
    if (typeStr === '0') return t('order.purpose_massage')
    if (typeStr === '1') return t('order.purpose_acupuncture')
    return t('order.unknown')
  }
</script>

<style scoped>
  .container {
    background: #fff;
    min-height: 100vh;
    padding-bottom: 140rpx;
    /* 给底部按钮留空间 */
  }

  .card {
    background: #fafafa;
    margin: 24rpx;
    border-radius: 16rpx;
    box-shadow: 0 2rpx 8rpx #eee;
    padding: 24rpx;
    display: flex;
    flex-direction: column;
    gap: 16rpx;
  }

  .info view {
    font-size: 28rpx;
    color: #444;
    margin-bottom: 4rpx;
  }

  .form-section {
    margin: 0 24rpx 24rpx 24rpx;
    background: #f5f5f5;
    border-radius: 12rpx;
    padding: 16rpx;
    box-sizing: border-box;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  /* 只让产品选择和签名按钮在form-row.row-flex内上下居中 */
  .form-row.row-flex {
    flex-direction: row;
    align-items: center;
  }

  .form-row.row-flex .fill-helper-btn,
  .form-row.row-flex .signature-btn {
    align-self: center;
  }

  .collapse-header {
    cursor: pointer;
    user-select: none;
    display: flex;
    align-items: center;
    padding: 12rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
  }

  .collapse-arrow {
    margin-left: 12rpx;
    color: #888;
    font-size: 24rpx;
    margin-right: 12rpx;
  }

  .form-row {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    margin-bottom: 24rpx;
    flex-wrap: wrap;
    justify-content: center;
    min-height: 80rpx;
  }

  .row-flex {
    flex-direction: row !important;
    align-items: center !important;
    margin-bottom: 12rpx !important;
  }

  .form-label.full-width {
    width: 100%;
    font-weight: bold;
    color: #1976d2;
    font-size: 26rpx;
    margin-bottom: 12rpx;
  }

  .select-group {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
    margin-top: 8rpx;
  }

  .select-group.left-align {
    justify-content: flex-start;
  }

  .select-item {
    padding: 10rpx 28rpx;
    border-radius: 20rpx;
    background: #e3eaf7;
    color: #1976d2;
    font-size: 24rpx;
    margin-right: 12rpx;
    margin-bottom: 8rpx;
    border: 1rpx solid #e3eaf7;
    transition: all 0.2s;
  }

  .select-item.selected {
    background: #1976d2;
    color: #fff;
    border: 1rpx solid #1976d2;
  }

  .fixed-bottom-btn {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    background: #fff;
    padding: 16rpx 24rpx 32rpx 24rpx;
    z-index: 100;
    box-shadow: 0 -2rpx 8rpx #eee;
  }

  .fill-btn {
    width: 100%;
    background: #1976d2;
    color: #fff;
    border-radius: 8rpx;
    font-size: 30rpx;
    height: 80rpx;
    line-height: 80rpx;
    display: block;
  }

  .form-textarea {
    width: 100%;
    padding: 10rpx;
    border: 1rpx solid #ddd;
    border-radius: 8rpx;
    margin-top: 12rpx;
    margin-bottom: 16rpx;
    box-sizing: border-box;
    max-width: 100%;
  }

  .fill-helper-btn {
    background: #1976d2;
    color: #fff;
    border-radius: 8rpx;
    font-size: 26rpx;
    padding: 8rpx 20rpx;
    margin-left: 0;
    margin-right: 0;
    height: 56rpx;
    line-height: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    box-sizing: border-box;
  }

  .flex-spacer {
    flex: 1;
  }

  .form-label {
    font-weight: bold;
    color: #1976d2;
    font-size: 26rpx;
    margin-bottom: 0;
  }

  .signature-row {
    display: flex;
    align-items: center;
    width: 100%;
    position: relative;
    min-height: 48px;
  }

  .signature-thumb {
    display: block;
    margin: 0 auto;
    width: 30vw;
    max-width: 160px;
    min-width: 80px;
    height: 40px;
    object-fit: contain;
    flex-shrink: 0;
    /* 去掉边框 */
    border: none;
  }

  .signature-btn {
    margin-left: auto;
    /* 靠右 */
  }

  .member-btn {
    position: absolute;
    right: 16px;
    top: 16px;
    z-index: 2;
    background: #007aff;
    color: #fff;
    border-radius: 6px;
    padding: 0 16px;
    height: 32px;
    line-height: 32px;
    font-size: 14px;
  }

  .member-popup {
    width: 80vw;
    max-width: 340px;
    background: #fff;
    border-radius: 10px;
    padding: 16px;
  }

  .product-show {
    display: flex;
    align-items: center;
    width: 100%;
  }

  .product-info-group {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-shrink: 0;
  }

  .product-btn-right {
    margin-left: auto;
    flex-shrink: 0;
  }

  .product-thumb {
    width: 60px;
    height: 40px;
    object-fit: cover;
    border-radius: 6px;
  }

  .product-info {
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  .product-title {
    font-size: 16px;
    font-weight: bold;
    color: #333;
  }

  .product-meta {
    display: flex;
    gap: 8px;
    font-size: 14px;
    color: #888;
  }

  .product-price {
    color: #e54d42;
    font-weight: bold;
  }

  .product-duration {
    color: #007aff;
  }

  .product-type {
    font-size: 12px;
    color: #666;
    margin-left: 8px;
  }

  .debug-info {
    font-size: 10px;
    color: #999;
    margin-left: 4px;
  }

  .upload-area {
    width: 100%;
    min-height: 60px;
    border: 1px dashed #bbb;
    border-radius: 8rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #888;
    background: #fafafa;
    margin-top: 12rpx;
    margin-bottom: 16rpx;
    cursor: pointer;
  }

  .custom-picker {
    min-width: 36px;
    max-width: 44px;
    padding: 0 10rpx;
    height: 48rpx;
    line-height: 48rpx;
    border: 1px solid #ddd;
    border-radius: 8rpx;
    background: #fff;
    display: flex;
    align-items: center;
    position: relative;
    color: #1976d2;
    font-size: 26rpx;
    cursor: pointer;
    margin: 0 4rpx;
    justify-content: space-between;
    box-sizing: border-box;
    overflow: hidden;
  }

  .custom-picker .arrow {
    margin-left: 0;
    margin-right: 0;
    font-size: 22rpx;
    color: #888;
    margin-left: auto;
  }

  .custom-picker:active,
  .custom-picker:hover {
    border-color: #1976d2;
    background: #e3eaf7;
  }

  .uploaded-file {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8rpx 12rpx;
    background: #e0f2f7;
    border-radius: 8rpx;
    margin-bottom: 8rpx;
    font-size: 24rpx;
    color: #333;
  }

  .file-name {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    margin-right: 20rpx;
  }

  .delete-btn {
    background: #ff4d4f;
    color: #fff;
    border-radius: 6rpx;
    padding: 4rpx 18rpx;
    font-size: 22rpx;
    line-height: 28rpx;
    border: none;
    white-space: nowrap;
    margin-left: 12rpx;
    min-width: 60rpx;
    min-height: 36rpx;
    box-shadow: 0 2px 6px rgba(255, 77, 79, 0.08);
    transition: background 0.2s;
  }

  .delete-btn:active {
    background: #d9363e;
  }

  .section-header {
    display: flex;
    align-items: center;
    padding: 12rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
  }

  .section-title {
    font-size: 28rpx;
    font-weight: bold;
    color: #333;
    margin-left: 12rpx;
  }

  .selected-products-list {
    margin-top: 12rpx;
    padding: 12rpx 0;
    border-bottom: 1rpx solid #f0f0f0;
  }

  .selected-product-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12rpx 0;
    border-bottom: 1rpx dashed #eee;
  }

  .selected-product-item:last-child {
    border-bottom: none;
  }

  .remove-product-btn {
    background: #ff4d4f;
    color: #fff;
    border-radius: 6rpx;
    padding: 4rpx 18rpx;
    font-size: 22rpx;
    line-height: 28rpx;
    border: none;
    white-space: nowrap;
    margin-left: 12rpx;
    min-width: 60rpx;
    min-height: 36rpx;
    box-shadow: 0 2px 6px rgba(255, 77, 79, 0.08);
    transition: background 0.2s;
  }

  .remove-product-btn:active {
    background: #d9363e;
  }

  .product-selection-buttons {
    display: flex;
    gap: 16rpx;
    margin-top: 16rpx;
    padding-top: 16rpx;
    border-top: 1rpx dashed #eee;
  }

  .disabled-btn {
    opacity: 0.6;
    cursor: not-allowed;
  }

  .selection-tip {
    margin-top: 16rpx;
    padding: 12rpx 20rpx;
    background: #e0f2f7;
    border-radius: 8rpx;
    border: 1rpx dashed #bbb;
    color: #888;
    font-size: 24rpx;
    text-align: center;
  }

  .tip-text {
    font-size: 26rpx;
    color: #888;
  }
</style>
