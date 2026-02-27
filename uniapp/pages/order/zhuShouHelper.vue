<template>
  <view class="helper-page">
    <view class="header">
      <view class="title">{{ title }} {{ t('zhuShouHelper.selectedCount', [selectedItems.length]) }}</view>
      <button class="close-btn" @click="handleClose">{{ t('common.save') }}</button>
    </view>

    <view :class="['filter-bar', { 'filter-bar-active': showDropdown }]">
      <view class="filter-label">{{ t('zhuShouHelper.type') }}</view>
      <view class="flex-spacer"></view>
      <view class="filter-value" @click="toggleTypeSheet">
        {{ groupOptions[groupIndex] || t('zhuShouHelper.all') }}
        <text class="dropdown-arrow">{{ showDropdown ? '▲' : '▼' }}</text>
      </view>
    </view>

    <scroll-view scroll-y class="option-list">
      <view v-for="item in filteredOptions" :key="item.value || item.id" class="option-item" @click="toggleItem(item)">
        <checkbox :checked="isItemSelected(item)" @click.stop="toggleItem(item)" />
        <text class="option-label">{{ getDisplayName(item) }}</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
  import { ref, computed } from 'vue'
  import { onLoad } from '@dcloudio/uni-app'
  import { useI18n } from 'vue-i18n'
  import { getAssistant } from '@/api/order.js'

  // i18n
  const { t } = useI18n()

  // 状态
  const title = ref('助手')
  const type = ref('')
  const selectedItems = ref([]) // 存储完整的数据对象数组 {id, name, label, ...}
  const groupOptions = ref([])
  const groupIds = ref([])
  const groupIndex = ref(0)
  const innerOptions = ref([]) // 存储完整的数据对象
  const showDropdown = ref(false)
  let storageKey = ''

  // 计算属性
  const filteredOptions = computed(() => {
    if (!groupOptions.value.length || groupIndex.value === 0) return innerOptions.value
    const groupId = groupIds.value[groupIndex.value]
    return innerOptions.value.filter(opt => opt.group === groupId)
  })

  // 2. 使用 onLoad 钩子接收 options
  onLoad(options => {
    uni.setNavigationBarTitle({ title: uni.$t('order.fill_helper') })
    // 在这里 options 对象一定是可用的
    title.value = decodeURIComponent(options.title || '助手')
    type.value = options.type || ''
    storageKey = 'helper_selected_' + (type.value || 'default')

    // 初始化选中项（可能是完整对象数组或旧格式的字符串数组）
    if (options.selected) {
      try {
        const parsed = JSON.parse(decodeURIComponent(options.selected))
        // 如果是字符串数组（旧格式），需要转换为对象数组
        if (Array.isArray(parsed) && parsed.length > 0 && typeof parsed[0] === 'string') {
          // 旧格式，先设为空，等数据加载后再匹配
          selectedItems.value = []
        } else {
          selectedItems.value = parsed
        }
      } catch (e) {
        selectedItems.value = []
      }
    } else {
      const localSelected = uni.getStorageSync(storageKey)
      if (localSelected && Array.isArray(localSelected)) {
        // 检查是否为旧格式（字符串数组）
        if (localSelected.length > 0 && typeof localSelected[0] === 'string') {
          selectedItems.value = []
        } else {
          selectedItems.value = localSelected
        }
      } else {
        selectedItems.value = []
      }
    }

    // 只有在获取到正确的 type 之后才去请求数据
    if (type.value) {
      fetchData()
    } else {
      uni.showToast({ title: '参数错误', icon: 'error' })
    }
  })

  // 请求数据
  const fetchData = async () => {
    try {
      // console.log('✅ 成功收到 type:', type.value) // 在这里打印，确保收到了
      const res = await getAssistant(type.value)
      if (res.code === 200 && res.success) {
        groupOptions.value = [t('zhuShouHelper.all'), ...(res.result.sub_type_list || []).map(g => g.type)]
        groupIds.value = [null, ...(res.result.sub_type_list || []).map(g => g.id)]
        innerOptions.value = (res.result.item || []).map(item => ({
          id: item.id,
          name: item.name,
          label: item.name, // 保持兼容
          value: item.id, // 保持兼容
          group: item.sub_type,
          en_name: item.en_name || item.name, // 英文名称
          zh_name: item.zh_name || item.name // 中文名称
        }))
        
        // 如果有旧格式的选中项（字符串数组），需要转换为对象数组
        if (selectedItems.value.length > 0 && typeof selectedItems.value[0] === 'string') {
          const oldSelectedLabels = selectedItems.value
          selectedItems.value = innerOptions.value.filter(opt => 
            oldSelectedLabels.includes(opt.label)
          )
        }
        
        groupIndex.value = 0
      } else {
        uni.showToast({ title: res.message || t('common.data_load_failed'), icon: 'none' })
      }
    } catch (e) {
      uni.showToast({ title: t('common.502BadRequest'), icon: 'none' })
    }
  }

  // 切换类型选择
  const toggleTypeSheet = () => {
    showDropdown.value = true
    uni.showActionSheet({
      itemList: groupOptions.value,
      success: res => {
        groupIndex.value = res.tapIndex
      },
      complete: () => {
        showDropdown.value = false
      }
    })
  }

  // 获取显示名称（根据当前语言）
  const getDisplayName = (item) => {
    const currentLang = uni.getStorageSync('userLanguage') || 'en'
    if (currentLang === 'zh-Hans' || currentLang === 'zh') {
      return item.zh_name || item.name || item.label
    } else {
      return item.en_name || item.name || item.label
    }
  }

  // 检查选项是否已选中
  const isItemSelected = (item) => {
    return selectedItems.value.some(selected => 
      selected.id === item.id || selected.value === item.value
    )
  }

  // 切换选项（现在接收完整对象）
  const toggleItem = (item) => {
    const idx = selectedItems.value.findIndex(selected => 
      selected.id === item.id || selected.value === item.value
    )
    if (idx > -1) {
      selectedItems.value.splice(idx, 1)
    } else {
      // 添加完整的数据对象
      selectedItems.value.push({
        id: item.id,
        name: item.name,
        label: item.label,
        value: item.value,
        en_name: item.en_name,
        zh_name: item.zh_name
      })
    }
  }

  // 关闭页面
  // ======================= 核心修改部分 =======================
  const handleClose = () => {
    // console.log('--- [助手页] 准备关闭并返回数据 ---')

    // 1. 获取当前页面实例，这是最关键的一步
    const pages = getCurrentPages()
    const currentPage = pages[pages.length - 1]

    if (!currentPage) {
      console.error('错误：无法获取当前页面实例！')
      uni.navigateBack()
      return
    }

    // 2. 从当前页面实例获取 EventChannel
    const eventChannel = currentPage.getOpenerEventChannel()

    // 3. 检查 EventChannel 是否存在且有效
    //    Object.keys(eventChannel).length > 0 是为了确保它不是一个空对象
    if (eventChannel && Object.keys(eventChannel).length > 0) {
      // console.log(`✅ [助手页] 成功找到 EventChannel，准备发送 'helperSelected' 事件。`)
      // console.log('要发送的数据:', selectedItems.value)

      // 4. 发送事件！
      eventChannel.emit('helperSelected', selectedItems.value)
    } else {
      console.warn(`❌ [助手页] 未找到有效的 EventChannel！可能是热重载导致。将回退使用 Storage。`)
      // 如果 EventChannel 失败，使用 Storage 作为备用方案
      uni.setStorageSync(storageKey, selectedItems.value)
    }

    // 5. 返回上一页
    uni.navigateBack()
  }
</script>

<style scoped>
  /* 样式保持不变 */
  .helper-page {
    display: flex;
    flex-direction: column;
    height: 100vh;
    background: #f8f8f8;
  }
  .header {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    padding: 24rpx 32rpx;
    background: #fff;
    border-bottom: 1rpx solid #eee;
    position: relative;
  }
  .title {
    font-size: 32rpx;
    font-weight: bold;
    flex: 1;
    text-align: left;
  }
  .close-btn {
    position: absolute;
    right: 32rpx;
    top: 50%;
    transform: translateY(-50%);
    font-size: 28rpx;
    color: #1976d2;
    background: none;
    border: none;
  }
  .filter-bar {
    display: flex;
    align-items: center;
    padding: 20rpx 32rpx;
    background: #fff;
    border-bottom: 1rpx solid #eee;
    position: relative;
    transition: border-color 0.2s;
  }
  .filter-bar-active {
    border-bottom: 2rpx solid #1976d2 !important;
  }
  .filter-label {
    color: #888;
    font-size: 30rpx;
    margin-right: 12rpx;
  }
  .filter-value {
    color: #1976d2;
    font-size: 30rpx;
    margin-right: 0;
    margin-left: 0;
    cursor: pointer;
    background: #f5f5f5;
    border-radius: 12rpx;
    padding: 12rpx 32rpx;
    min-width: 120rpx;
    display: flex;
    align-items: center;
    min-height: 56rpx;
  }
  .dropdown-arrow {
    margin-left: 8rpx;
    font-size: 28rpx;
  }
  .flex-spacer {
    flex: 1;
  }
  .option-list {
    flex: 1;
    overflow-y: auto;
    padding: 8rpx 0 8rpx 0;
    background: #f8f8f8;
  }
  .option-item {
    display: flex;
    align-items: center;
    padding: 18rpx 32rpx;
    margin-bottom: 10rpx;
    border-radius: 12rpx;
    background: #fff;
    cursor: pointer;
    transition: background 0.2s;
  }
  .option-item:active {
    background: #f0f4fa;
  }
  .option-label {
    margin-left: 20rpx;
    font-size: 30rpx;
  }
</style>
