<!-- /components/UpdateModal/UpdateModal.vue (最终版) -->
<template>
  <!-- 直接使用 u-modal 作为根组件，让它处理所有遮罩、定位和层级问题 -->
  <u-modal
    v-model="localShow"
    :title="updateInfo.title"
    :show-cancel-button="!updateInfo.isForce"
    :mask-close-able="!updateInfo.isForce"
    confirm-text="立即更新"
    cancel-text="稍后再说"
    @confirm="handleConfirm"
    @cancel="handleCancel">
    <!-- 我们只需要关心插槽里的内容 -->
    <view class="slot-content">
      <!-- 增加一个可滚动的视图，防止更新内容过长 -->
      <scroll-view scroll-y="true" style="max-height: 50vh">
        <rich-text :nodes="updateInfo.content"></rich-text>
      </scroll-view>
    </view>
  </u-modal>
</template>

<script setup>
  import { ref, watch } from 'vue'

  const props = defineProps({
    show: {
      type: Boolean,
      default: false
    },
    updateInfo: {
      type: Object,
      default: () => ({
        title: '发现新版本',
        content: '暂无更新内容',
        isForce: false,
        downloadUrl: ''
      })
    }
  })

  const emit = defineEmits(['update:show', 'confirm'])

  // 这个“中间变量”的逻辑是解决 v-model 警告的关键，必须保留
  const localShow = ref(props.show)

  watch(
    () => props.show,
    newValue => {
      localShow.value = newValue
    }
  )

  watch(localShow, newValue => {
    if (newValue !== props.show) {
      emit('update:show', newValue)
    }
  })

  const handleConfirm = () => {
    emit('confirm', props.updateInfo)
  }

  const handleCancel = () => {
    emit('update:show', false)
  }
</script>

<style lang="scss" scoped>
  /* 样式只针对插槽内部 */
  .slot-content {
    padding: 30rpx;
    font-size: 28rpx;
    color: $u-content-color;
    line-height: 1.7;
  }
</style>
