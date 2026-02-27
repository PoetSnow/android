<template>
  <view v-if="!loading && imageList.length === 0">
    <text>{{ t('common.empty') || '暂无数据' }}</text>
  </view>
  <image 
    v-for="(item, index) in imageList" 
    :key="item.id || index"
    :src="item.img" 
    mode="widthFix"
    style="width: 100%;"
    @error="handleImageError" 
    @load="handleImageLoad"
  />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { onLoad } from '@dcloudio/uni-app'
import { getPostureGuide } from '@/api/common.js'

const { t } = useI18n()

const loading = ref(false)
const imageList = ref([])
const type = ref('')
const lang = ref('')


onLoad((options) => {
  type.value = options.type || '1'
  loadData()
})

onMounted(() => {
  uni.setNavigationBarTitle({
    title: t('zhen.posture') || '正确姿势'
  })
})

async function loadData() {
  loading.value = true
  try {
    const res = await getPostureGuide({
      type: type.value
    })
    
    if (res.code === 200 && res.result && res.result.items) {
      // 按照 sort 字段升序排序
      const sortedList = Array.isArray(res.result.items) 
        ? res.result.items.sort((a, b) => {
            const sortA = a.sort || 0
            const sortB = b.sort || 0
            return sortA - sortB
          })
        : []
      imageList.value = sortedList
    } else {
      uni.showToast({
        title: res.message || t('common.data_load_failed'),
        icon: 'none'
      })
    }
  } catch (err) {
    console.error('获取正确姿势指南失败:', err)
    uni.showToast({
      title: t('common.data_load_failed'),
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

function handleImageError(e) {
  console.error('图片加载失败:', e)
}

function handleImageLoad(e) {
  console.log('图片加载成功')
}
</script>


