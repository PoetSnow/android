<!--
 * @Author: xiaobin
 * @Date: 2025-09-12 11:59:26
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-09-12 12:01:24
 * @FilePath: \uni5\pages\common\CustomLoading.vue
 * @Description: 注释
-->
<!-- components/CustomLoading.vue -->
<template>
  <!--
    加载组件的根容器，
    使用 position: fixed 实现全屏覆盖，确保它在最上层。
  -->
  <view class="loading-wrapper">
    <!--
      中间的白色小盒子，用于承载动画和文字
    -->
    <view class="loading-box">
      <!--
        这是用纯 CSS 实现的旋转动画
      -->
      <view class="spinner"></view>
      <!--
        加载时显示的文字，可以通过 props 自定义
      -->
    </view>
  </view>
</template>

<script setup>
  import { defineProps } from 'vue'

  // 定义 props，允许父组件传递自定义的加载文字
  defineProps({
    text: {
      type: String,
      default: '加载中...' // 默认文字
    }
  })
</script>

<style scoped>
  /* 全屏覆盖的容器样式 */
  .loading-wrapper {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    /* 半透明的背景，可以给用户一个“遮罩”的感觉 */

    /* 确保它在页面的最上层 */
    z-index: 999;
  }

  /* 中间的小盒子 */
  .loading-box {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px;

    border-radius: 10px;
    /* 加一点阴影让它看起来更立体 */
  }

  /* 旋转动画的实现 */
  .spinner {
    width: 40px;
    height: 40px;
    border: 4px solid rgba(0, 0, 0, 0.1);
    /* 这是旋转部分的颜色，您可以自定义 */
    border-left-color: #6c5ff8;
    border-radius: 50%;
    /* 应用下面的 spin 动画 */
    animation: spin 1s linear infinite;
    margin-bottom: 15px;
  }

  /* 定义旋转动画的关键帧 */
  @keyframes spin {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  /* 加载文字的样式 */
  .loading-text {
    font-size: 14px;
    color: #666;
  }
</style>
