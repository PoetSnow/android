<template>
  <view class="results-container">
    <view class="results-content">
      <view class="results-image-wrapper">
        <!-- 背景图加载前的占位 -->
        <view v-if="!isImageLoaded" class="image-loading-placeholder">
          <u-loading mode="flower" size="86"></u-loading>
        </view>
        <!-- 背景图 -->
        <image :src="props.photoPath" class="results-bg-image" :style="{
          height: calculatedImageHeight
        }" />

        <!-- 穴位点、标签和连线 -->
        <view v-if="isImageLoaded" class="acupoint-container">
          <!-- 所有穴位点 -->
          <view v-for="acup in currentGroupPoints" :key="acup.id" class="point"
            :class="{ active: currentPart === acup.id }" :style="{
              left: getScaledPosition(acup.xaxis, 'x') + 'px',
              top: getScaledPosition(acup.yaxis, 'y') + 'px'
            }"></view>

          <!-- 连线和标签 (左右布局) -->
          <view class="labels-container labels-left">
            <view class="labels-wrapper">
              <view v-for="acup in leftLabels" :key="`left-${acup.id}`" class="label-item">
                <text class="label" @click="switchAcupoint(acup)" :class="{ active: currentPart === acup.id }">
                  {{ acup.acupoint_name }}
                </text>
                <view class="line" :class="{ active: currentPart === acup.id }" :style="{
                  width: getLineWidth(acup, true),
                  transform: getLineRotation(acup, true)
                }"></view>
              </view>
            </view>
          </view>
          <view class="labels-container labels-right">
            <view class="labels-wrapper">
              <view v-for="acup in rightLabels" :key="`right-${acup.id}`" class="label-item">
                <view class="line" :class="{ active: currentPart === acup.id }" :style="{
                  width: getLineWidth(acup, false),
                  transform: getLineRotation(acup, false)
                }"></view>
                <text class="label" @click="switchAcupoint(acup)" :class="{ active: currentPart === acup.id }">
                  {{ acup.acupoint_name }}
                </text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="isImageLoaded" class="results-bottom-area">
        <view class="header">
          <view class="tag-group">
            <scroll-view scroll-x show-scrollbar="false">
              <text v-for="group in groupedAcupoints" :key="group.parentId" class="tag"
                :class="{ active: currentGroup === group.parentId }" @click="switchPart(group.parentId)">{{ group.name
                }}</text>
            </scroll-view>
          </view>
          <view v-if="props.showRestart" class="restart-btn" @click="restart">
            <view class="icon-placeholder">{{ t('zhen.restart_short') }}</view>
            <text>{{ t('zhen.restart') }}</text>
          </view>
        </view>
        <scroll-view class="desc" scroll-y v-if="is_doctor_show">
          {{ currentGroupDesc }}
        </scroll-view>
      </view>
    </view>
    
    <view class="footer-wrapper">
      <ReportFooter />
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick, getCurrentInstance } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import { useConfigStore } from '@/store/config.js'
import ReportFooter from '@/pages/common/ReportFooter.vue'

// 使用全局配置 store
const configStore = useConfigStore()
// 如果配置已加载（有缓存或接口返回），使用配置值；否则不显示（避免闪烁）
// 添加安全检查，确保 configStore 和其属性已初始化
const is_doctor_show = computed(() => {
  try {
    return configStore && configStore.configLoaded ? configStore.is_doctor_show : false
  } catch (e) {
    console.warn('访问 configStore 失败:', e)
    return false
  }
})
// --- Props & Emits ---
const props = defineProps({
  photoPath: { type: String, required: true },
  acupointList: { type: Array, required: true },
  showRestart: { type: Boolean, default: true },
  linkTo: { type: Object, default: () => ({}) }
})

const emit = defineEmits(['restart'])

// --- i18n ---
const { t } = useI18n()

// --- Component Instance ---
const instance = getCurrentInstance()
// 确保 instance 存在，如果不存在则使用 null（在某些情况下 getCurrentInstance 可能返回 null）
if (!instance) {
  console.warn('getCurrentInstance 返回 null，某些功能可能无法正常工作')
}

// 安全获取组件实例的辅助函数
const getSafeInstance = () => {
  // 尝试使用保存的 instance
  if (instance) {
    try {
      // 检查 instance 是否有效
      if (instance.ctx || instance.proxy || instance.setupState) {
        return instance
      }
    } catch (e) {
      // 忽略检查错误
    }
  }
  // 如果保存的 instance 无效，尝试重新获取
  try {
    const currentInstance = getCurrentInstance()
    if (currentInstance) {
      try {
        // 检查新获取的 instance 是否有效
        if (currentInstance.ctx || currentInstance.proxy || currentInstance.setupState) {
          return currentInstance
        }
      } catch (e) {
        // 忽略检查错误
      }
    }
  } catch (e) {
    console.warn('重新获取组件实例失败:', e)
  }
  return null
}

// --- Reactive State ---
const groupedAcupoints = ref([])
const currentGroup = ref(null)
const currentPart = ref(null)
const containerWidth = ref(0)
const containerHeight = ref(0)
const imageNaturalWidth = ref(0)
const imageNaturalHeight = ref(0)
const isImageLoaded = ref(false)
const labelPositions = ref({})
const imageWrapperRect = ref(null)
// 使用一个 computed 属性来计算图片高度，确保所有依赖都已就绪
const calculatedImageHeight = computed(() => {
  if (containerWidth.value > 0 && imageNaturalWidth.value > 0 && imageNaturalHeight.value > 0) {
    return (containerWidth.value / imageNaturalWidth.value) * imageNaturalHeight.value + 'px'
  }
  return '0px' // 默认高度为 0，防止无效计算
})
// --- Computed Properties ---
const currentGroupDesc = computed(() => {
  if (!currentPart.value || !props.acupointList.length) return t('zhen.select_acupoint_tip')
  const currentPoint = props.acupointList.find(item => item.id === currentPart.value)
  return currentPoint?.description || t('zhen.no_description')
})

const currentGroupPoints = computed(() => {
  if (!currentGroup.value) return []
  return props.acupointList.filter(item => item.body_part_id === currentGroup.value)
})

const leftLabels = computed(() => {
  const points = currentGroupPoints.value
  return points.slice(0, Math.ceil(points.length / 2))
})

const rightLabels = computed(() => {
  const points = currentGroupPoints.value
  return points.slice(Math.ceil(points.length / 2))
})

// 配置已从全局 store 获取，无需单独调用接口

// --- Methods (使用函数声明，确保在 watch 的 immediate: true 执行前可用) ---
function onWindowResize() {
  setTimeout(() => {
    onImageLoad()
  }, 100)
}

function restart() {
  emit('restart')
}

// 先定义 switchPart 和 switchAcupoint，因为它们会被 handleAcupointGroup 调用
function switchPart(parentId) {
  currentGroup.value = parentId
  const currentGroupData = groupedAcupoints.value.find(g => g.parentId === parentId)
  if (currentGroupData?.items.length > 0) {
    currentPart.value = currentGroupData.items[0].id
  }
  nextTick(getLabelPositions)
}

function switchAcupoint(acup) {
  currentPart.value = acup.id
}

function handleAcupointGroup() {
  const groups = {}
  props.acupointList.forEach(item => {
    if (!groups[item.body_part_id]) {
      groups[item.body_part_id] = {
        parentId: item.body_part_id,
        name: item.body_part_name,
        items: []
      }
    }
    groups[item.body_part_id].items.push(item)
  })
  groupedAcupoints.value = Object.values(groups)

  if (groupedAcupoints.value.length > 0) {
    switchPart(groupedAcupoints.value[0].parentId)
  } else {
    currentGroup.value = null
    currentPart.value = null
  }
}

// --- Watchers ---
watch(
  () => isImageLoaded.value,
  newVal => {
    if (newVal) {
      nextTick(getLabelPositions)
    }
  }
)

watch(
  () => props.acupointList,
  newList => {
    if (newList && newList.length > 0) {
      handleAcupointGroup()
      // 注意：loadsetting 已经在 onMounted 中调用，这里可以不再调用
      // 但如果需要在数据变化时重新获取配置，可以保留
      // loadsetting();
    }
  },
  { immediate: true } // 立即执行一次，确保组件挂载时如果 props 已有值也会触发
)

const onImageLoad = async () => {
  isImageLoaded.value = false
  // console.log('找到', props)
  if (!props.photoPath) return

  try {
    const imgInfo = await new Promise((resolve, reject) => {
      uni.getImageInfo({ src: props.photoPath, success: resolve, fail: reject })
    })
    // console.log('图片信息', imgInfo)
    imageNaturalWidth.value = imgInfo.width
    imageNaturalHeight.value = imgInfo.height

    const safeInstance = getSafeInstance()
    if (!safeInstance) {
      console.error('组件实例不存在，无法查询 DOM')
      return
    }
    const data = await new Promise(resolve => {
      try {
        uni
          .createSelectorQuery()
          .in(safeInstance)
          .select('.results-image-wrapper')
          .boundingClientRect(d => resolve(d))
          .exec()
      } catch (err) {
        console.error('创建选择器查询失败:', err)
        resolve(null)
      }
    })
    if (data) {
      // console.log('div信息', data)
      containerWidth.value = data.width
      containerHeight.value = data.height
      imageWrapperRect.value = data
      isImageLoaded.value = true
    }
  } catch (e) {
    console.error('onImageLoad 失败:', e)
    uni.showToast({ title: t('zhen.image_load_failed'), icon: 'none' })
  }
}

const getScaledPosition = (value, axis) => {
  // 确保已经获取到容器宽度和图片自然宽度
  if (!containerWidth.value || !imageNaturalWidth.value || !imageNaturalHeight.value) {
    return 0
  }

  // 图片实际渲染的宽度始终是 containerWidth.value
  const renderedWidth = containerWidth.value

  // 图片实际渲染的高度是根据 renderedWidth 和图片原始比例计算的
  const renderedHeight = (renderedWidth / imageNaturalWidth.value) * imageNaturalHeight.value

  // 由于图片 width: 100%，它会撑满父容器的宽度，所以没有水平偏移
  const offsetX = 0

  // 计算垂直方向上的偏移量。
  // 因为图片的高度是动态计算的，可能小于或大于 imageWrapperRect.value.height。
  // 如果 imageWrapperRect.value.height 有固定值且图片高度小于它，则需要居中。
  // 如果图片高度大于 imageWrapperRect.value.height，则图片会溢出底部。
  // 根据你的 `results-image-wrapper` 样式，它有 `flex-grow: 1` 和 `align-items: center;` (如果设置了)
  // 那么图片应该在垂直方向上居中。
  let offsetY = 0
  if (imageWrapperRect.value && imageWrapperRect.value.height > renderedHeight) {
    // 如果容器高度大于图片实际渲染高度，计算垂直居中偏移
    offsetY = (imageWrapperRect.value.height - renderedHeight) / 2
  }

  // 计算缩放比例
  const scaleX = renderedWidth / imageNaturalWidth.value
  const scaleY = renderedHeight / imageNaturalHeight.value // 理论上 scaleX 和 scaleY 应该相等

  // 应用缩放和偏移
  return axis === 'x' ? value * scaleX + offsetX : value * scaleY + offsetY
}

// 刷新容器信息的辅助函数
const refreshContainerInfo = async () => {
  const safeInstance = getSafeInstance()
  if (!safeInstance || !props.photoPath) return false
  
  try {
    // 重新获取容器尺寸信息
    const data = await new Promise(resolve => {
      try {
        uni
          .createSelectorQuery()
          .in(safeInstance)
          .select('.results-image-wrapper')
          .boundingClientRect(d => resolve(d))
          .exec()
      } catch (err) {
        console.error('创建选择器查询失败:', err)
        resolve(null)
      }
    })
    if (data) {
      containerWidth.value = data.width
      containerHeight.value = data.height
      imageWrapperRect.value = data
      return true
    }
  } catch (e) {
    console.error('刷新容器信息失败:', e)
  }
  return false
}

function getLabelPositions() {
  setTimeout(() => {
    try {
      // 安全获取组件实例
      const safeInstance = getSafeInstance()
      let query
      
      if (safeInstance) {
        try {
          query = uni.createSelectorQuery().in(safeInstance)
        } catch (err) {
          console.warn('使用实例创建查询失败，尝试全局查询:', err)
          query = uni.createSelectorQuery()
        }
      } else {
        console.warn('组件实例不存在，使用全局查询')
        query = uni.createSelectorQuery()
      }

      // 同时查询所有 label-item 和它们的父容器 results-image-wrapper
      query.selectAll('.label-item').boundingClientRect()
      query.select('.results-image-wrapper').boundingClientRect()

      query.exec(res => {
        try {
          // res 是一个数组，包含了两次查询的结果
          // res[0] 是 selectAll('.label-item') 的结果
          // res[1] 是 select('.results-image-wrapper') 的结果
          const itemsData = res[0]
          const containerRect = res[1] // 这是最新的容器位置信息

          if (containerRect) {
            // 更新容器尺寸信息，确保使用最新的值
            containerWidth.value = containerRect.width
            containerHeight.value = containerRect.height
            imageWrapperRect.value = containerRect
          }

          if (itemsData && itemsData.length && containerRect) {
            const allLabels = [...leftLabels.value, ...rightLabels.value]
            const newPositions = {}

            itemsData.forEach((itemRect, index) => {
              // 这里有一个潜在的bug，allLabels 的顺序可能和 DOM 查询的顺序不一致。
              // 更好的做法是给 label-item 绑定一个 data-id 属性，然后通过 id 匹配。
              // 但如果你的 leftLabels 和 rightLabels 顺序是稳定的，暂时可以这样用。
              const point = allLabels[index]
              if (point) {
                newPositions[point.id] = {
                  // 使用刚刚查询到的最新的 containerRect 来计算相对位置
                  top: itemRect.top - containerRect.top,
                  left: itemRect.left - containerRect.left,
                  right: itemRect.right - containerRect.left,
                  bottom: itemRect.bottom - containerRect.top,
                  width: itemRect.width,
                  height: itemRect.height
                }
              }
            })
            labelPositions.value = newPositions
          }
        } catch (err) {
          console.error('处理查询结果失败:', err)
        }
      })
    } catch (err) {
      console.error('查询DOM元素失败:', err)
    }
  }, 150) // 保留延时以等待DOM渲染稳定
}
const getLineWidth = (acup, isLeft) => {
  if (!labelPositions.value[acup.id]) return '0px'
  const pointX = getScaledPosition(acup.xaxis, 'x')
  const pointY = getScaledPosition(acup.yaxis, 'y')
  const labelPos = labelPositions.value[acup.id]
  const labelY = labelPos.top + labelPos.height / 2
  const labelX = isLeft ? labelPos.right : labelPos.left
  const dx = pointX - labelX
  const dy = pointY - labelY
  return Math.sqrt(dx * dx + dy * dy) + 'px'
}

const getLineRotation = (acup, isLeft) => {
  if (!labelPositions.value[acup.id]) return 'rotate(0deg)'
  const pointX = getScaledPosition(acup.xaxis, 'x')
  const pointY = getScaledPosition(acup.yaxis, 'y')
  const labelPos = labelPositions.value[acup.id]
  const labelY = labelPos.top + labelPos.height / 2
  const labelX = isLeft ? labelPos.right : labelPos.left
  const dx = pointX - labelX
  const dy = pointY - labelY
  let angle = Math.atan2(dy, dx) * (180 / Math.PI)
  if (!isLeft) {
    angle += 180
  }
  return `rotate(${angle}deg)`
}

const openExternalLink = url => {
  // #ifdef H5
  window.open(url, '_blank')
  // #endif
  // #ifdef APP-PLUS
  plus.runtime.openURL(url)
  // #endif
  // #ifdef MP-WEIXIN
  uni.setClipboardData({
    data: url,
    success: () => {
      uni.showToast({
        title: t('common.copy_success') || 'Link copied',
        icon: 'none'
      })
    }
  })
  // #endif
}

// --- Lifecycle Hooks ---
onMounted(() => {
  onImageLoad()
  // 配置已在应用启动时从全局 store 加载，这里直接使用即可
  if (props.acupointList.length) handleAcupointGroup()
  uni.onWindowResize(onWindowResize)
})

// 页面显示时重新加载数据（解决返回后内容不加载的问题）
onShow(() => {
  // 重新加载图片和数据
  if (props.photoPath && props.acupointList.length) {
    onImageLoad()
    handleAcupointGroup()
  }
})

onUnmounted(() => {
  uni.offWindowResize(onWindowResize)
})
</script>

<style lang="scss" scoped>
/* 您的样式无需改动，保持原样即可 */
.results-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
}

.results-content {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  max-height: calc(100vh - 100px); /* 减去页脚高度，可根据实际调整 */
}

.results-image-wrapper {
  flex-shrink: 0; /* 图片区域不收缩 */
}

.footer-wrapper {
  flex-shrink: 0;
  width: 100%;
}

.results-image-wrapper {
  position: relative;

  // 4. (重要) 防止 flex: 1 无限放大，需要一个高度限制
  //    设置 overflow: hidden 可以在 flex 容器中创建 BFC，使其高度计算更稳定
  overflow: hidden;
}

.results-bg-image {
  width: 100%;
  display: block;
}

::v-deep .results-bg-image>img {
  opacity: 1 !important;
}

.results-bottom-area {
  background: #fff;
  padding: 10px;
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 0 -2px 5px rgba(0, 0, 0, 0.05);
  flex-shrink: 0; /* 防止被压缩 */
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.tag-group {
  flex: 1;
  overflow: hidden;

  scroll-view {
    width: 100%;
    white-space: nowrap;
  }

  .tag {
    display: inline-block;
    padding: 6px 10px;
    margin-right: 10px;
    border-radius: 7px;
    font-size: 14px;
    background: #f5f5f5;
    color: #666;
    transition: all 0.2s ease;

    &.active {
      background: #9177ff;
      color: #fff;
      font-weight: bold;
    }
  }
}

.restart-btn {
  border: 1px solid #333;
  display: flex;
  align-items: center;
  margin-left: 10px;
  border-radius: 6px;
  padding: 5px;
  flex-shrink: 0;

  .icon-placeholder {
    width: 20px;
    height: 20px;
    font-size: 12px;
    margin-right: 4px;
    background-color: #333;
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    color: #fff;
  }

  text {
    font-size: 14px;
    color: #333;
    font-weight: 500;
  }
}

.desc {
  font-size: 14px;
  line-height: 1.6;
  overflow-y: auto;
  color: #333;
  flex-shrink: 1;
  padding-bottom: 30px;
}


.results-action-buttons {
  position: absolute;
  top: 20px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  gap: 20px;
  z-index: 20;
}

.action-btn {
  background: rgba(232, 113, 113, 1);
  padding: 6px 18px;
  border-radius: 14px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);

  text {
    color: #fff;
    font-size: 16px;
    font-weight: 500;
  }

  &:active {
    opacity: 0.8;
  }
}

.acupoint-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.point {
  position: absolute;
  width: 6px;
  height: 6px;
  background-color: #9177ff;
  border: 1px solid white;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  pointer-events: auto;
  cursor: pointer;
  z-index: 15;
  transition: all 0.2s ease;

  &.active {
    background-color: #ff3e3e;
    width: 10px;
    height: 10px;
  }
}

.labels-container {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 120px;
  display: flex;
  align-items: center;
  z-index: 13;

  .labels-wrapper {
    width: 100%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    height: 80%;
  }
}

.label-item {
  position: relative;
  margin: 5px 0;
  display: flex;
  align-items: center;
  pointer-events: auto;
  width: 70px;

  .label {
    width: 70px;
    padding: 3px 0;
    background-color: rgba(145, 119, 255, 0.8);
    color: #fff;
    font-size: 12px;
    border-radius: 4px;
    white-space: nowrap;
    text-align: center;
    transition: all 0.2s ease;
    cursor: pointer;

    &.active {
      background-color: rgba(255, 62, 62, 0.9);
      transform: scale(1.1);
      font-weight: bold;
    }
  }

  .line {
    position: absolute;
    height: 1px;
    background-color: rgba(145, 119, 255, 0.8);
    transition: all 0.2s ease;

    &.active {
      background-color: rgba(255, 62, 62, 0.9);
      height: 2px;
    }
  }
}

.labels-left {
  left: 15px;

  .label-item {
    .line {
      left: 100%;
      transform-origin: left center;
    }
  }
}

.labels-right {
  right: 15px;

  .label-item {
    margin-left: auto;

    .line {
      right: 100%;
      transform-origin: right center;
    }
  }
}

.image-loading-placeholder {
  padding-top: 100px;
  text-align: center;
}
</style>
